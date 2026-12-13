package com.darshanmakwana.expensemanager.core.data.repository

import android.util.Log
import com.darshanmakwana.expensemanager.core.database.dao.AccountDao
import com.darshanmakwana.expensemanager.core.database.dao.BudgetDao
import com.darshanmakwana.expensemanager.core.database.dao.CategoryDao
import com.darshanmakwana.expensemanager.core.database.dao.DebtDao
import com.darshanmakwana.expensemanager.core.database.dao.RecurringTransactionDao
import com.darshanmakwana.expensemanager.core.database.dao.TransactionDao
import com.darshanmakwana.expensemanager.core.database.entity.AccountEntity
import com.darshanmakwana.expensemanager.core.database.entity.BudgetEntity
import com.darshanmakwana.expensemanager.core.database.entity.CategoryEntity
import com.darshanmakwana.expensemanager.core.database.entity.DebtEntryEntity
import com.darshanmakwana.expensemanager.core.database.entity.DebtPersonEntity
import com.darshanmakwana.expensemanager.core.database.entity.RecurringTransactionEntity
import com.darshanmakwana.expensemanager.core.database.entity.TransactionEntity
import com.darshanmakwana.expensemanager.core.datastore.CloudSyncDataStore
import com.darshanmakwana.expensemanager.core.datastore.PendingSyncQueue
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.Account
import com.darshanmakwana.expensemanager.core.model.AccountType
import com.darshanmakwana.expensemanager.core.model.Budget
import com.darshanmakwana.expensemanager.core.model.BudgetPeriod
import com.darshanmakwana.expensemanager.core.model.Category
import com.darshanmakwana.expensemanager.core.model.CategoryType
import com.darshanmakwana.expensemanager.core.model.CloudSyncState
import com.darshanmakwana.expensemanager.core.model.CloudSyncStatus
import com.darshanmakwana.expensemanager.core.model.CloudSyncUser
import com.darshanmakwana.expensemanager.core.model.DebtEntry
import com.darshanmakwana.expensemanager.core.model.DebtPerson
import com.darshanmakwana.expensemanager.core.model.RecurringFrequency
import com.darshanmakwana.expensemanager.core.model.RecurringTransaction
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.model.Transaction
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.model.isIncome
import com.darshanmakwana.expensemanager.core.model.isTransfer
import com.darshanmakwana.expensemanager.core.model.milliToDouble
import com.darshanmakwana.expensemanager.core.repository.CloudSyncChangeObserver
import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.pipeline.Expression
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs
import kotlin.math.max
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class CloudSyncRepositoryImpl(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val cloudSyncDataStore: CloudSyncDataStore,
    private val accountDao: AccountDao,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val recurringTransactionDao: RecurringTransactionDao,
    private val debtDao: DebtDao,
    private val dispatchers: AppCoroutineDispatchers,
) : CloudSyncRepository,
    CloudSyncChangeObserver {

    private val syncScope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val syncMutex = Mutex()
    private val listenerLock = Any()

    private val statusState = MutableStateFlow(CloudSyncStatus.SIGNED_OUT)
    private val errorMessageState = MutableStateFlow<String?>(null)
    private val activeListeners = mutableListOf<ListenerRegistration>()
    private var activeListenerUid: String? = null
    private var persistenceConfigured = false

    @Volatile
    private var lastAutoSyncAtMs: Long = 0L

    override fun observeSyncState(): Flow<CloudSyncState> = combine(
        cloudSyncDataStore.observeMetadata(),
        statusState,
        errorMessageState,
    ) { metadata, status, errorMessage ->
        val firebaseUser = runCatching { firebaseAuth.currentUser }.getOrNull()
        val effectiveUser = when {
            firebaseUser != null -> firebaseUser.toCloudSyncUser()

            metadata.isEnabled && metadata.lastSyncedUid != null -> CloudSyncUser(
                uid = metadata.lastSyncedUid!!,
                email = metadata.userEmail,
                displayName = metadata.userDisplayName,
                photoUrl = metadata.userPhotoUrl,
            )

            else -> null
        }
        val effectiveStatus = when {
            effectiveUser == null -> CloudSyncStatus.SIGNED_OUT
            status == CloudSyncStatus.SIGNED_OUT -> CloudSyncStatus.IDLE
            else -> status
        }
        CloudSyncState(
            user = effectiveUser,
            isEnabled = effectiveUser != null && metadata.isEnabled,
            isAutoSyncEnabled = metadata.autoSyncEnabled,
            status = effectiveStatus,
            lastSyncedAt = metadata.lastSyncedAt,
            pendingChangesCount = metadata.pendingQueue.totalPendingCount,
            errorMessage = errorMessage,
        )
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): Resource<CloudSyncUser> = withContext(dispatchers.io) {
        signInInternal {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            firebaseAuth.signInWithCredential(credential).await()
        }
    }

    override suspend fun signInWithEmail(email: String, password: String): Resource<CloudSyncUser> = withContext(dispatchers.io) {
        signInInternal {
            firebaseAuth.signInWithEmailAndPassword(email.trim(), password).await()
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String): Resource<CloudSyncUser> = withContext(dispatchers.io) {
        signInInternal {
            firebaseAuth.createUserWithEmailAndPassword(email.trim(), password).await()
        }
    }

    private suspend inline fun signInInternal(
        crossinline authCall: suspend () -> com.google.firebase.auth.AuthResult,
    ): Resource<CloudSyncUser> {
        return try {
            val result = authCall()
            val firebaseUser = result.user
                ?: return Resource.Error(IllegalStateException("Authentication succeeded without a user"))
            val syncUser = firebaseUser.toCloudSyncUser()
            cloudSyncDataStore.setSignedInSession(
                uid = syncUser.uid,
                email = syncUser.email,
                displayName = syncUser.displayName,
                photoUrl = syncUser.photoUrl,
            )
            errorMessageState.value = null
            when (val syncResult = syncNow()) {
                is Resource.Error -> {
                    errorMessageState.value = syncResult.exception.message
                    statusState.value = CloudSyncStatus.ERROR
                }

                is Resource.Success -> Unit
            }
            attachRealtimeListeners(syncUser.uid)
            Resource.Success(syncUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Sign-in failed", e)
            Resource.Error(e)
        }
    }

    override suspend fun signOut(): Resource<Unit> = withContext(dispatchers.io) {
        return@withContext try {
            stopRealtimeSync()
            runCatching { firebaseAuth.signOut() }
            cloudSyncDataStore.clearSession()
            lastAutoSyncAtMs = 0L
            statusState.value = CloudSyncStatus.SIGNED_OUT
            errorMessageState.value = null
            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

    override suspend fun syncNow(): Resource<Unit> = withContext(dispatchers.io) {
        val currentUser = runCatching { firebaseAuth.currentUser }.getOrNull()
            ?: return@withContext Resource.Error(IllegalStateException("Not signed in"))

        syncMutex.withLock {
            return@withLock try {
                lastAutoSyncAtMs = System.currentTimeMillis()
                ensurePersistenceConfigured()
                statusState.value = CloudSyncStatus.SYNCING
                errorMessageState.value = null

                cloudSyncDataStore.setSignedInSession(
                    uid = currentUser.uid,
                    email = currentUser.email,
                    displayName = currentUser.displayName,
                    photoUrl = currentUser.photoUrl?.toString(),
                )

                val metadata = cloudSyncDataStore.getMetadata()
                val uid = currentUser.uid
                val isFirstSyncForDevice = metadata.lastSyncedAt == null

                if (isFirstSyncForDevice) {
                    val hasCloudData = hasAnyCloudData(uid)
                    val isUntouchedLocal = isLocalUntouchedDefaultState()
                    if (hasCloudData && isUntouchedLocal) {
                        wipeLocalDefaultSeedData()
                        cloudSyncDataStore.clearAllPending()
                    } else {
                        // Queue all local records that have not yet been synced so first-time
                        // sign-in on an existing device merges cleanly into the cloud.
                        enqueueAllLocalRecordsForUpload()
                    }
                }

                // 1. Flush offline pending mutations & account deltas BEFORE pulling remote changes.
                flushPendingQueueLocked(uid)

                // 2. Pull remote state via Firestore Enterprise Pipeline API.
                val sinceMillis = metadata.lastSyncedAt?.let { max(0L, it - SKEW_OVERLAP_MS) }
                val pullResult = pullRemoteChangesLocked(uid, sinceMillis)

                // 3. Ensure user profile metadata exists / is updated on Firestore.
                val syncTimestamp = max(pullResult, System.currentTimeMillis())
                upsertUserProfileLocked(currentUser, syncTimestamp)
                cloudSyncDataStore.recordSyncCompleted(uid, syncTimestamp)

                statusState.value = if (activeListenerUid == uid) {
                    CloudSyncStatus.REALTIME_ACTIVE
                } else {
                    CloudSyncStatus.IDLE
                }
                Resource.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "syncNow failed", e)
                statusState.value = CloudSyncStatus.ERROR
                errorMessageState.value = e.message ?: "Sync failed"
                Resource.Error(e)
            }
        }
    }

    override suspend fun setAutoSyncEnabled(enabled: Boolean) {
        cloudSyncDataStore.setAutoSyncEnabled(enabled)
        if (enabled) {
            startRealtimeSync()
        } else {
            stopRealtimeSync()
        }
    }

    override fun syncOnAppOpen() {
        triggerAutoSyncInternal(forceBypassDebounce = false)
    }

    override fun startRealtimeSync() {
        triggerAutoSyncInternal(forceBypassDebounce = true)
    }

    private fun triggerAutoSyncInternal(forceBypassDebounce: Boolean) {
        val currentUser = runCatching { firebaseAuth.currentUser }.getOrNull() ?: return
        ensurePersistenceConfigured()
        syncScope.launch {
            val metadata = cloudSyncDataStore.getMetadata()
            if (!metadata.autoSyncEnabled) {
                return@launch
            }
            attachRealtimeListeners(currentUser.uid)
            val now = System.currentTimeMillis()
            val shouldSync = forceBypassDebounce ||
                statusState.value == CloudSyncStatus.ERROR ||
                now - lastAutoSyncAtMs >= AUTO_SYNC_DEBOUNCE_MS
            if (shouldSync && !syncMutex.isLocked) {
                lastAutoSyncAtMs = now
                syncNow()
            }
        }
    }

    override fun stopRealtimeSync() {
        synchronized(listenerLock) {
            activeListeners.forEach { runCatching { it.remove() } }
            activeListeners.clear()
            activeListenerUid = null
        }
        val signedIn = runCatching { firebaseAuth.currentUser != null }.getOrDefault(false)
        statusState.value = if (signedIn) CloudSyncStatus.IDLE else CloudSyncStatus.SIGNED_OUT
    }

    // =========================================================================
    // CloudSyncChangeObserver (local mutations -> Firestore + offline queue)
    // =========================================================================

    override suspend fun onAccountUpserted(account: Account) {
        enqueueAndTriggerFlush(COL_ACCOUNTS, account.id, System.currentTimeMillis())
    }

    override suspend fun onAccountsUpdated(accounts: List<Account>) {
        val now = System.currentTimeMillis()
        accounts.forEach { account ->
            cloudSyncDataStore.enqueueUpsert(COL_ACCOUNTS, account.id, now)
        }
        triggerFlushIfSignedIn()
    }

    override suspend fun onAccountDeleted(accountId: String) {
        enqueueDeleteAndTriggerFlush(COL_ACCOUNTS, accountId)
    }

    override suspend fun onCategoryUpserted(category: Category) {
        enqueueAndTriggerFlush(COL_CATEGORIES, category.id, System.currentTimeMillis())
    }

    override suspend fun onCategoryDeleted(categoryId: String) {
        enqueueDeleteAndTriggerFlush(COL_CATEGORIES, categoryId)
    }

    override suspend fun onTransactionAdded(transaction: Transaction) {
        val now = System.currentTimeMillis()
        cloudSyncDataStore.enqueueUpsert(COL_TRANSACTIONS, transaction.id, now)
        recordTransactionDeltas(transaction, sign = 1)
        triggerFlushIfSignedIn()
    }

    override suspend fun onTransactionUpdated(previous: Transaction?, current: Transaction) {
        val now = System.currentTimeMillis()
        cloudSyncDataStore.enqueueUpsert(COL_TRANSACTIONS, current.id, now)
        if (previous != null) {
            recordTransactionDeltas(previous, sign = -1)
        }
        recordTransactionDeltas(current, sign = 1)
        triggerFlushIfSignedIn()
    }

    override suspend fun onTransactionDeleted(transaction: Transaction) {
        val now = System.currentTimeMillis()
        cloudSyncDataStore.enqueueDelete(COL_TRANSACTIONS, transaction.id, now)
        recordTransactionDeltas(transaction, sign = -1)
        triggerFlushIfSignedIn()
    }

    override suspend fun onBudgetUpserted(budget: Budget) {
        enqueueAndTriggerFlush(COL_BUDGETS, budget.id, System.currentTimeMillis())
    }

    override suspend fun onBudgetDeleted(budgetId: String) {
        enqueueDeleteAndTriggerFlush(COL_BUDGETS, budgetId)
    }

    override suspend fun onRecurringUpserted(recurring: RecurringTransaction) {
        enqueueAndTriggerFlush(COL_RECURRING, recurring.id, System.currentTimeMillis())
    }

    override suspend fun onRecurringDeleted(recurringId: String) {
        enqueueDeleteAndTriggerFlush(COL_RECURRING, recurringId)
    }

    override suspend fun onDebtPersonUpserted(person: DebtPerson) {
        enqueueAndTriggerFlush(COL_DEBT_PEOPLE, person.id, System.currentTimeMillis())
    }

    override suspend fun onDebtPersonDeleted(personId: String, reversedEntries: List<DebtEntry>) {
        val now = System.currentTimeMillis()
        cloudSyncDataStore.enqueueDelete(COL_DEBT_PEOPLE, personId, now)
        reversedEntries.forEach { entry ->
            cloudSyncDataStore.enqueueDelete(COL_DEBT_ENTRIES, entry.id, now)
            recordDebtEntryDelta(entry, sign = -1)
        }
        triggerFlushIfSignedIn()
    }

    override suspend fun onDebtEntryAdded(entry: DebtEntry) {
        val now = System.currentTimeMillis()
        cloudSyncDataStore.enqueueUpsert(COL_DEBT_ENTRIES, entry.id, now)
        recordDebtEntryDelta(entry, sign = 1)
        triggerFlushIfSignedIn()
    }

    override suspend fun onDebtEntryUpdated(previous: DebtEntry?, current: DebtEntry) {
        val now = System.currentTimeMillis()
        cloudSyncDataStore.enqueueUpsert(COL_DEBT_ENTRIES, current.id, now)
        if (previous != null) {
            recordDebtEntryDelta(previous, sign = -1)
        }
        recordDebtEntryDelta(current, sign = 1)
        triggerFlushIfSignedIn()
    }

    override suspend fun onDebtEntryDeleted(entry: DebtEntry) {
        val now = System.currentTimeMillis()
        cloudSyncDataStore.enqueueDelete(COL_DEBT_ENTRIES, entry.id, now)
        recordDebtEntryDelta(entry, sign = -1)
        triggerFlushIfSignedIn()
    }

    private suspend fun recordTransactionDeltas(transaction: Transaction, sign: Int) {
        val amount = transaction.amount.amount.takeIf { it.isFinite() } ?: return
        val baseDelta = if (transaction.type.isIncome()) amount else -amount
        cloudSyncDataStore.addAccountDelta(transaction.fromAccountId, baseDelta * sign)
        if (transaction.type.isTransfer()) {
            val toId = transaction.toAccountId?.takeIf { it.isNotBlank() }
            if (toId != null) {
                cloudSyncDataStore.addAccountDelta(toId, -baseDelta * sign)
            }
        }
    }

    private suspend fun recordDebtEntryDelta(entry: DebtEntry, sign: Int) {
        val accountId = entry.accountId?.takeIf { it.isNotBlank() } ?: return
        val delta = entry.kind.accountSign * entry.amountMilli.milliToDouble() * sign
        cloudSyncDataStore.addAccountDelta(accountId, delta)
    }

    private suspend fun enqueueAndTriggerFlush(collection: String, id: String, timestamp: Long) {
        cloudSyncDataStore.enqueueUpsert(collection, id, timestamp)
        triggerFlushIfSignedIn()
    }

    private suspend fun enqueueDeleteAndTriggerFlush(collection: String, id: String) {
        cloudSyncDataStore.enqueueDelete(collection, id, System.currentTimeMillis())
        triggerFlushIfSignedIn()
    }

    private fun triggerFlushIfSignedIn() {
        val uid = runCatching { firebaseAuth.currentUser?.uid }.getOrNull() ?: return
        syncScope.launch {
            val metadata = cloudSyncDataStore.getMetadata()
            if (!metadata.isEnabled || !metadata.autoSyncEnabled) return@launch
            syncMutex.withLock {
                try {
                    flushPendingQueueLocked(uid)
                    errorMessageState.value = null
                    if (activeListenerUid == uid) {
                        statusState.value = CloudSyncStatus.REALTIME_ACTIVE
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Background sync flush deferred: ${e.message}")
                }
            }
        }
    }

    // =========================================================================
    // Flush local queue -> Firestore
    // =========================================================================

    private suspend fun flushPendingQueueLocked(uid: String) {
        val queue: PendingSyncQueue = cloudSyncDataStore.getMetadata().pendingQueue
        if (queue.isEmpty()) return

        val upsertsByCollection = mutableMapOf<String, MutableList<Pair<String, Long>>>()
        queue.upserts.forEach { (key, ts) ->
            val (col, id) = CloudSyncDataStore.parseOpKey(key) ?: return@forEach
            upsertsByCollection.getOrPut(col) { mutableListOf() }.add(id to ts)
        }

        // Upload parent collections first so remote state stays ordered.
        val uploadOrder = listOf(
            COL_CATEGORIES,
            COL_ACCOUNTS,
            COL_DEBT_PEOPLE,
            COL_TRANSACTIONS,
            COL_BUDGETS,
            COL_RECURRING,
            COL_DEBT_ENTRIES,
        )

        val uploadedFullAccounts = mutableSetOf<String>()

        for (col in uploadOrder) {
            val items = upsertsByCollection[col].orEmpty()
            for ((id, ts) in items) {
                val now = max(ts, System.currentTimeMillis())
                val uploaded = pushUpsertDocument(uid, col, id, now)
                if (uploaded && col == COL_ACCOUNTS) {
                    uploadedFullAccounts.add(id)
                }
                cloudSyncDataStore.clearPendingUpsert(col, id, ts)
            }
        }

        // Apply atomic account balance increments for transactions/debt entries.
        for ((accountId, delta) in queue.accountDeltas) {
            if (abs(delta) < 1e-9) continue
            if (accountId in uploadedFullAccounts) {
                // The full AccountEntity uploaded above already contains Room's latest balance.
                cloudSyncDataStore.clearAccountDelta(accountId, delta)
                continue
            }
            val now = System.currentTimeMillis()
            val accountRef = userCollection(uid, COL_ACCOUNTS).document(accountId)
            try {
                accountRef.update(
                    mapOf(
                        "amount" to FieldValue.increment(delta),
                        "updatedAt" to now,
                    ),
                ).await()
                cloudSyncDataStore.clearAccountDelta(accountId, delta)
            } catch (e: FirebaseFirestoreException) {
                val missingRemote = e.code == FirebaseFirestoreException.Code.NOT_FOUND ||
                    (
                        e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                            !remoteDocumentExists(uid, COL_ACCOUNTS, accountId)
                    )
                if (missingRemote) {
                    // Account not yet in Firestore; upload full entity (already has updated balance).
                    pushUpsertDocument(uid, COL_ACCOUNTS, accountId, now)
                    cloudSyncDataStore.clearAccountDelta(accountId, delta)
                } else {
                    Log.w(TAG, "Account delta update failed for $accountId", e)
                    throw e
                }
            }
        }

        // Apply soft-delete tombstones.
        for ((key, ts) in queue.deletes) {
            val (col, id) = CloudSyncDataStore.parseOpKey(key) ?: continue
            val now = max(ts, System.currentTimeMillis())
            pushDeleteTombstone(uid, col, id, now)
            cloudSyncDataStore.clearPendingDelete(col, id, ts)
        }
    }

    private suspend fun pushUpsertDocument(
        uid: String,
        collection: String,
        id: String,
        nowMillis: Long,
    ): Boolean {
        val docRef = userCollection(uid, collection).document(id)
        val payload: Map<String, Any?> = when (collection) {
            COL_ACCOUNTS -> accountDao.findById(id)?.toFirestoreMap(uid, nowMillis)

            COL_CATEGORIES -> categoryDao.findById(id)?.toFirestoreMap(uid, nowMillis)

            COL_TRANSACTIONS -> transactionDao.findEntityById(id)?.toFirestoreMap(uid, nowMillis)

            COL_BUDGETS -> {
                val budget = budgetDao.findById(id)
                if (budget != null) {
                    val accounts = budgetDao.getBudgetAccounts(id).map { it.accountId }
                    val categories = budgetDao.getBudgetCategories(id).map { it.categoryId }
                    budget.toFirestoreMap(uid, accounts, categories, nowMillis)
                } else {
                    null
                }
            }

            COL_RECURRING -> recurringTransactionDao.findById(id)?.toFirestoreMap(uid, nowMillis)

            COL_DEBT_PEOPLE -> debtDao.findPerson(id)?.toFirestoreMap(uid, nowMillis)

            COL_DEBT_ENTRIES -> debtDao.findEntry(id)?.toFirestoreMap(uid, nowMillis)

            else -> null
        } ?: return false

        writeDocumentRespectingImmutables(docRef, payload)
        return true
    }

    private suspend fun pushDeleteTombstone(
        uid: String,
        collection: String,
        id: String,
        nowMillis: Long,
    ) {
        val docRef = userCollection(uid, collection).document(id)
        try {
            docRef.update(
                mapOf(
                    "isDeleted" to true,
                    "deletedAt" to nowMillis,
                    "updatedAt" to nowMillis,
                ),
            ).await()
        } catch (e: FirebaseFirestoreException) {
            val missingRemote = e.code == FirebaseFirestoreException.Code.NOT_FOUND ||
                (
                    e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                        !remoteDocumentExists(uid, collection, id)
                )
            if (missingRemote) {
                // Never existed remotely (created & deleted locally before upload).
                return
            }
            Log.w(TAG, "pushDeleteTombstone failed for $collection/$id", e)
            throw e
        }
    }

    private suspend fun remoteDocumentExists(
        uid: String,
        collection: String,
        id: String,
    ): Boolean {
        return firestore.pipeline()
            .documents("${userCollectionPath(uid, collection)}/$id")
            .limit(1)
            .execute()
            .await()
            .results
            .isNotEmpty()
    }

    private suspend fun writeDocumentRespectingImmutables(
        docRef: DocumentReference,
        payload: Map<String, Any?>,
    ) {
        try {
            docRef.set(payload).await()
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                // Existing doc had a different immutable createdOn (e.g. default IDs "1".."3"
                // created independently on two devices). Update mutable fields only.
                val mutableOnly = payload.toMutableMap().apply {
                    remove("id")
                    remove("uid")
                    remove("createdOn")
                }
                docRef.update(mutableOnly).await()
            } else {
                throw e
            }
        }
    }

    // =========================================================================
    // Pull via Firestore Enterprise Pipeline API + Realtime Listeners
    // =========================================================================

    private suspend fun hasAnyCloudData(uid: String): Boolean {
        val collectionsToCheck = listOf(
            COL_ACCOUNTS,
            COL_CATEGORIES,
            COL_TRANSACTIONS,
            COL_BUDGETS,
            COL_RECURRING,
            COL_DEBT_PEOPLE,
        )
        for (col in collectionsToCheck) {
            val snap = firestore.pipeline()
                .collection(userCollectionPath(uid, col))
                .limit(1)
                .execute()
                .await()
            if (snap.results.isNotEmpty()) return true
        }
        return false
    }

    private suspend fun pullRemoteChangesLocked(uid: String, sinceMillis: Long?): Long {
        val pendingQueue = cloudSyncDataStore.getMetadata().pendingQueue

        val categories = queryCollectionWithPipeline(uid, COL_CATEGORIES, sinceMillis)
        val accounts = queryCollectionWithPipeline(uid, COL_ACCOUNTS, sinceMillis)
        val debtPeople = queryCollectionWithPipeline(uid, COL_DEBT_PEOPLE, sinceMillis)
        val transactions = queryCollectionWithPipeline(uid, COL_TRANSACTIONS, sinceMillis)
        val budgets = queryCollectionWithPipeline(uid, COL_BUDGETS, sinceMillis)
        val recurring = queryCollectionWithPipeline(uid, COL_RECURRING, sinceMillis)
        val debtEntries = queryCollectionWithPipeline(uid, COL_DEBT_ENTRIES, sinceMillis)

        var maxTimestamp = sinceMillis ?: 0L

        // Apply creates/updates in parent-first dependency order.
        for ((docId, data) in categories) {
            maxTimestamp = max(maxTimestamp, data.longValue("updatedAt") ?: 0L)
            if (data.boolValue("isDeleted") != true) {
                applyCategoryDoc(docId, data)
            }
        }
        for ((docId, data) in accounts) {
            maxTimestamp = max(maxTimestamp, data.longValue("updatedAt") ?: 0L)
            if (data.boolValue("isDeleted") != true) {
                applyAccountDoc(docId, data, pendingQueue.accountDeltas[docId] ?: 0.0)
            }
        }
        for ((docId, data) in debtPeople) {
            maxTimestamp = max(maxTimestamp, data.longValue("updatedAt") ?: 0L)
            if (data.boolValue("isDeleted") != true) {
                applyDebtPersonDoc(docId, data)
            }
        }
        for ((docId, data) in transactions) {
            maxTimestamp = max(maxTimestamp, data.longValue("updatedAt") ?: 0L)
            if (data.boolValue("isDeleted") != true) {
                applyTransactionDoc(docId, data)
            }
        }
        for ((docId, data) in budgets) {
            maxTimestamp = max(maxTimestamp, data.longValue("updatedAt") ?: 0L)
            if (data.boolValue("isDeleted") != true) {
                applyBudgetDoc(docId, data)
            }
        }
        for ((docId, data) in recurring) {
            maxTimestamp = max(maxTimestamp, data.longValue("updatedAt") ?: 0L)
            if (data.boolValue("isDeleted") != true) {
                applyRecurringDoc(docId, data)
            }
        }
        for ((docId, data) in debtEntries) {
            maxTimestamp = max(maxTimestamp, data.longValue("updatedAt") ?: 0L)
            if (data.boolValue("isDeleted") != true) {
                applyDebtEntryDoc(docId, data)
            }
        }

        // Apply soft-deletes in child-first order.
        for ((docId, data) in debtEntries) {
            if (data.boolValue("isDeleted") == true) debtDao.deleteEntryRow(docId)
        }
        for ((docId, data) in recurring) {
            if (data.boolValue("isDeleted") == true) recurringTransactionDao.deleteById(docId)
        }
        for ((docId, data) in budgets) {
            if (data.boolValue("isDeleted") == true) {
                budgetDao.findById(docId)?.let { budgetDao.delete(it) }
            }
        }
        for ((docId, data) in transactions) {
            if (data.boolValue("isDeleted") == true) {
                transactionDao.findEntityById(docId)?.let { transactionDao.delete(it) }
            }
        }
        for ((docId, data) in debtPeople) {
            if (data.boolValue("isDeleted") == true) debtDao.deletePersonRow(docId)
        }
        for ((docId, data) in accounts) {
            if (data.boolValue("isDeleted") == true) {
                accountDao.findById(docId)?.let { accountDao.delete(it) }
            }
        }
        for ((docId, data) in categories) {
            if (data.boolValue("isDeleted") == true) {
                categoryDao.findById(docId)?.let { categoryDao.delete(it) }
            }
        }

        return maxTimestamp
    }

    private suspend fun queryCollectionWithPipeline(
        uid: String,
        collection: String,
        sinceMillis: Long?,
    ): List<Pair<String, Map<String, Any?>>> {
        val basePipeline = firestore.pipeline().collection(userCollectionPath(uid, collection))
        val pipeline = if (sinceMillis != null) {
            basePipeline.where(Expression.field("updatedAt").greaterThan(sinceMillis))
        } else {
            basePipeline
        }
        val snapshot = pipeline.execute().await()
        return snapshot.results.mapNotNull { result ->
            val data = result.getData()
            val id = result.getId() ?: data.stringValue("id") ?: return@mapNotNull null
            id to data
        }
    }

    private fun attachRealtimeListeners(uid: String) {
        synchronized(listenerLock) {
            if (activeListenerUid == uid && activeListeners.isNotEmpty()) return
            activeListeners.forEach { runCatching { it.remove() } }
            activeListeners.clear()
            activeListenerUid = uid

            val collections = listOf(
                COL_CATEGORIES,
                COL_ACCOUNTS,
                COL_DEBT_PEOPLE,
                COL_TRANSACTIONS,
                COL_BUDGETS,
                COL_RECURRING,
                COL_DEBT_ENTRIES,
            )

            collections.forEach { col ->
                val registration = userCollection(uid, col)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            Log.w(TAG, "Realtime listener error for $col", error)
                            if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                                statusState.value = CloudSyncStatus.ERROR
                                errorMessageState.value = error.message
                            }
                            return@addSnapshotListener
                        }
                        if (snapshot == null || snapshot.metadata.hasPendingWrites()) return@addSnapshotListener
                        val changes = snapshot.documentChanges
                            .filter { it.type != DocumentChange.Type.REMOVED }
                            .map { it.document.id to it.document.data }
                        if (changes.isEmpty()) return@addSnapshotListener

                        syncScope.launch {
                            handleRealtimeBatch(uid, col, changes)
                        }
                    }
                activeListeners.add(registration)
            }
        }
    }

    private suspend fun handleRealtimeBatch(
        uid: String,
        collection: String,
        changes: List<Pair<String, Map<String, Any?>>>,
    ) {
        var needsOrderedFullPull = false
        syncMutex.withLock {
            val currentUid = runCatching { firebaseAuth.currentUser?.uid }.getOrNull()
            if (currentUid != uid) return

            val pendingQueue = cloudSyncDataStore.getMetadata().pendingQueue
            for ((docId, data) in changes) {
                val isDeleted = data.boolValue("isDeleted") == true
                when (collection) {
                    COL_CATEGORIES -> if (isDeleted) {
                        categoryDao.findById(docId)?.let { categoryDao.delete(it) }
                    } else {
                        applyCategoryDoc(docId, data)
                    }

                    COL_ACCOUNTS -> if (isDeleted) {
                        accountDao.findById(docId)?.let { accountDao.delete(it) }
                    } else {
                        applyAccountDoc(docId, data, pendingQueue.accountDeltas[docId] ?: 0.0)
                    }

                    COL_DEBT_PEOPLE -> if (isDeleted) {
                        debtDao.deletePersonRow(docId)
                    } else {
                        applyDebtPersonDoc(docId, data)
                    }

                    COL_TRANSACTIONS -> if (isDeleted) {
                        transactionDao.findEntityById(docId)?.let { transactionDao.delete(it) }
                    } else {
                        if (!applyTransactionDoc(docId, data)) {
                            needsOrderedFullPull = true
                        }
                    }

                    COL_BUDGETS -> if (isDeleted) {
                        budgetDao.findById(docId)?.let { budgetDao.delete(it) }
                    } else {
                        applyBudgetDoc(docId, data)
                    }

                    COL_RECURRING -> if (isDeleted) {
                        recurringTransactionDao.deleteById(docId)
                    } else {
                        if (!applyRecurringDoc(docId, data)) {
                            needsOrderedFullPull = true
                        }
                    }

                    COL_DEBT_ENTRIES -> if (isDeleted) {
                        debtDao.deleteEntryRow(docId)
                    } else {
                        if (!applyDebtEntryDoc(docId, data)) {
                            needsOrderedFullPull = true
                        }
                    }
                }
            }
            if (statusState.value != CloudSyncStatus.SYNCING) {
                statusState.value = CloudSyncStatus.REALTIME_ACTIVE
                errorMessageState.value = null
            }
        }
        if (needsOrderedFullPull) {
            syncNow()
        }
    }

    // =========================================================================
    // Document -> Room Entity Mappers (raw DAO writes to avoid double-counting)
    // =========================================================================

    private suspend fun applyAccountDoc(
        docId: String,
        data: Map<String, Any?>,
        pendingLocalDelta: Double,
    ) {
        val name = data.stringValue("name")?.takeIf { it.isNotBlank() } ?: return
        val typeName = data.stringValue("type") ?: AccountType.REGULAR.name
        val type = AccountType.entries.firstOrNull { it.name == typeName } ?: AccountType.REGULAR
        val color = data.stringValue("iconBackgroundColor") ?: "#4CAF50"
        val icon = data.stringValue("iconName") ?: "savings"
        val cloudAmount = data.doubleValue("amount") ?: 0.0
        val creditLimit = data.doubleValue("creditLimit") ?: 0.0
        val sequence = (data.longValue("sequence") ?: 0L).toInt()
        val createdOn = Instant.fromEpochMilliseconds(data.longValue("createdOn") ?: 0L)
        val updatedOn = Instant.fromEpochMilliseconds(data.longValue("updatedOn") ?: 0L)

        val existing = accountDao.findById(docId)
        val effectiveAmount = cloudAmount + pendingLocalDelta
        val entity = AccountEntity(
            id = docId,
            name = name,
            type = type,
            iconBackgroundColor = color,
            iconName = icon,
            amount = effectiveAmount,
            creditLimit = creditLimit,
            sequence = sequence,
            createdOn = existing?.createdOn ?: createdOn,
            updatedOn = updatedOn,
            customImagePath = existing?.customImagePath,
        )
        if (existing == null) {
            accountDao.insert(entity)
        } else {
            accountDao.update(entity)
        }
    }

    private suspend fun applyCategoryDoc(docId: String, data: Map<String, Any?>) {
        val name = data.stringValue("name")?.takeIf { it.isNotBlank() } ?: return
        val typeName = data.stringValue("type") ?: CategoryType.EXPENSE.name
        val type = CategoryType.entries.firstOrNull { it.name == typeName } ?: CategoryType.EXPENSE
        val color = data.stringValue("iconBackgroundColor") ?: "#4CAF50"
        val icon = data.stringValue("iconName") ?: "savings"
        val defaultKey = data.stringValue("defaultCategoryKey")
        val createdOn = Instant.fromEpochMilliseconds(data.longValue("createdOn") ?: 0L)
        val updatedOn = Instant.fromEpochMilliseconds(data.longValue("updatedOn") ?: 0L)

        val existing = categoryDao.findById(docId)
        val entity = CategoryEntity(
            id = docId,
            name = name,
            type = type,
            iconName = icon,
            iconBackgroundColor = color,
            createdOn = existing?.createdOn ?: createdOn,
            updatedOn = updatedOn,
            defaultCategoryKey = defaultKey,
            customImagePath = existing?.customImagePath,
        )
        if (existing == null) {
            categoryDao.insert(entity)
        } else {
            categoryDao.update(entity)
        }
    }

    private suspend fun applyTransactionDoc(docId: String, data: Map<String, Any?>): Boolean {
        val categoryId = data.stringValue("categoryId")?.takeIf { it.isNotBlank() } ?: return true
        val fromAccountId = data.stringValue("fromAccountId")?.takeIf { it.isNotBlank() } ?: return true
        val toAccountId = data.stringValue("toAccountId")?.takeIf { it.isNotBlank() }

        // Foreign keys require parent Category and Account rows to exist first.
        if (categoryDao.findById(categoryId) == null) return false
        if (accountDao.findById(fromAccountId) == null) return false
        if (toAccountId != null && accountDao.findById(toAccountId) == null) return false

        val typeName = data.stringValue("type") ?: TransactionType.EXPENSE.name
        val type = TransactionType.entries.firstOrNull { it.name == typeName } ?: TransactionType.EXPENSE
        val amount = (data.doubleValue("amount") ?: 0.0).coerceAtLeast(0.0)
        val notes = data.stringValue("notes") ?: ""
        val createdOn = Instant.fromEpochMilliseconds(data.longValue("createdOn") ?: 0L)
        val updatedOn = Instant.fromEpochMilliseconds(data.longValue("updatedOn") ?: 0L)

        val existing = transactionDao.findEntityById(docId)
        val entity = TransactionEntity(
            id = docId,
            notes = notes,
            categoryId = categoryId,
            fromAccountId = fromAccountId,
            type = type,
            amount = amount,
            imagePath = existing?.imagePath ?: "",
            createdOn = existing?.createdOn ?: createdOn,
            updatedOn = updatedOn,
            toAccountId = toAccountId,
        )
        if (existing == null) {
            transactionDao.insert(entity)
        } else {
            transactionDao.update(entity)
        }
        return true
    }

    private suspend fun applyBudgetDoc(docId: String, data: Map<String, Any?>) {
        val selectedMonth = data.stringValue("selectedMonth")?.takeIf { it.isNotBlank() } ?: return
        val name = data.stringValue("name")?.trim()?.takeIf { it.isNotEmpty() }
        val amount = (data.doubleValue("amount") ?: 0.0).coerceAtLeast(0.0)
        val periodType = (data.longValue("periodType") ?: 0L).toInt().coerceIn(0, BudgetPeriod.entries.lastIndex)
        val isAllAccounts = data.boolValue("isAllAccountsSelected") ?: true
        val isAllCategories = data.boolValue("isAllCategoriesSelected") ?: true
        val createdOn = Instant.fromEpochMilliseconds(data.longValue("createdOn") ?: 0L)
        val updatedOn = Instant.fromEpochMilliseconds(data.longValue("updatedOn") ?: 0L)

        val existingAccountIds = accountDao.getAccounts().first().map { it.id }.toSet()
        val existingCategoryIds = categoryDao.getAllValues().map { it.id }.toSet()
        val accountIds = data.stringList("accountIds").filter { it in existingAccountIds }
        val categoryIds = data.stringList("categoryIds").filter { it in existingCategoryIds }

        val existing = budgetDao.findById(docId)
        val entity = BudgetEntity(
            id = docId,
            selectedMonth = selectedMonth,
            name = name,
            amount = amount,
            periodType = periodType,
            isAllAccountsSelected = isAllAccounts,
            isAllCategoriesSelected = isAllCategories,
            createdOn = existing?.createdOn ?: createdOn,
            updatedOn = updatedOn,
        )
        if (existing == null) {
            budgetDao.insertBudget(entity, categoryIds, accountIds)
        } else {
            budgetDao.updateBudget(entity, categoryIds, accountIds)
        }
    }

    private suspend fun applyRecurringDoc(docId: String, data: Map<String, Any?>): Boolean {
        val categoryId = data.stringValue("categoryId")?.takeIf { it.isNotBlank() } ?: return true
        val fromAccountId = data.stringValue("fromAccountId")?.takeIf { it.isNotBlank() } ?: return true
        val toAccountId = data.stringValue("toAccountId")?.takeIf { it.isNotBlank() }

        if (categoryDao.findById(categoryId) == null) return false
        if (accountDao.findById(fromAccountId) == null) return false
        if (toAccountId != null && accountDao.findById(toAccountId) == null) return false

        val frequencyName = data.stringValue("frequency") ?: RecurringFrequency.MONTHLY.name
        if (RecurringFrequency.entries.none { it.name == frequencyName }) return true

        val typeName = data.stringValue("type") ?: TransactionType.EXPENSE.name
        val type = TransactionType.entries.firstOrNull { it.name == typeName } ?: TransactionType.EXPENSE
        val amount = (data.doubleValue("amount") ?: 0.0).coerceAtLeast(0.0)
        val notes = data.stringValue("notes") ?: ""
        val startDate = Instant.fromEpochMilliseconds(data.longValue("startDate") ?: 0L)
        val nextOccurrence = (data.longValue("nextOccurrence") ?: 0L).toInt().coerceAtLeast(0)
        val nextDueDate = Instant.fromEpochMilliseconds(data.longValue("nextDueDate") ?: 0L)
        val createdOn = Instant.fromEpochMilliseconds(data.longValue("createdOn") ?: 0L)
        val updatedOn = Instant.fromEpochMilliseconds(data.longValue("updatedOn") ?: 0L)

        val existing = recurringTransactionDao.findById(docId)
        val entity = RecurringTransactionEntity(
            id = docId,
            notes = notes,
            categoryId = categoryId,
            fromAccountId = fromAccountId,
            toAccountId = toAccountId,
            type = type,
            amount = amount,
            frequency = frequencyName,
            startDate = startDate,
            nextOccurrence = nextOccurrence,
            nextDueDate = nextDueDate,
            createdOn = existing?.createdOn ?: createdOn,
            updatedOn = updatedOn,
        )
        if (existing == null) {
            recurringTransactionDao.insert(entity)
        } else {
            recurringTransactionDao.update(entity)
        }
        return true
    }

    private suspend fun applyDebtPersonDoc(docId: String, data: Map<String, Any?>) {
        val name = data.stringValue("name")?.takeIf { it.isNotBlank() } ?: return
        val createdOn = Instant.fromEpochMilliseconds(data.longValue("createdOn") ?: 0L)
        val updatedOn = Instant.fromEpochMilliseconds(data.longValue("updatedOn") ?: 0L)

        val existing = debtDao.findPerson(docId)
        val entity = DebtPersonEntity(
            id = docId,
            name = name,
            createdOn = existing?.createdOn ?: createdOn,
            updatedOn = updatedOn,
        )
        if (existing == null) {
            debtDao.upsertPerson(entity)
        } else {
            debtDao.updatePerson(entity)
        }
    }

    private suspend fun applyDebtEntryDoc(docId: String, data: Map<String, Any?>): Boolean {
        val personId = data.stringValue("personId")?.takeIf { it.isNotBlank() } ?: return true
        if (debtDao.findPerson(personId) == null) return false

        val rawAccountId = data.stringValue("accountId")?.takeIf { it.isNotBlank() }
        val accountId = rawAccountId?.takeIf { accountDao.findById(it) != null }
        val kind = data.stringValue("kind") ?: return true
        val amountMilli = (data.longValue("amountMilli") ?: 0L).coerceAtLeast(0L)
        val date = Instant.fromEpochMilliseconds(data.longValue("date") ?: 0L)
        val dueDate = data.longValue("dueDate")?.let { Instant.fromEpochMilliseconds(it) }
        val note = data.stringValue("note") ?: ""
        val createdOn = Instant.fromEpochMilliseconds(data.longValue("createdOn") ?: 0L)
        val updatedOn = Instant.fromEpochMilliseconds(data.longValue("updatedOn") ?: 0L)

        val existing = debtDao.findEntry(docId)
        val entity = DebtEntryEntity(
            id = docId,
            personId = personId,
            kind = kind,
            amountMilli = amountMilli,
            accountId = accountId,
            date = date,
            dueDate = dueDate,
            note = note,
            createdOn = existing?.createdOn ?: createdOn,
            updatedOn = updatedOn,
        )
        if (existing == null) {
            debtDao.insertEntryRow(entity)
        } else {
            debtDao.updateEntryRow(entity)
        }
        return true
    }

    // =========================================================================
    // Initial Install Detection & Profile Maintenance
    // =========================================================================

    private suspend fun isLocalUntouchedDefaultState(): Boolean {
        if (transactionDao.getAllTransaction().first().isNotEmpty()) return false
        if (budgetDao.getBudgets().first().isNotEmpty()) return false
        if (recurringTransactionDao.getAll().first().isNotEmpty()) return false
        if (debtDao.getPeople().first().isNotEmpty()) return false
        if (debtDao.getEntriesOnce().isNotEmpty()) return false

        val accounts = accountDao.getAccounts().first()
        val onlyDefaultAccounts = accounts.all {
            it.id in DEFAULT_ACCOUNT_IDS && abs(it.amount) < 1e-6 && abs(it.creditLimit) < 1e-6
        }
        if (!onlyDefaultAccounts) return false

        val categories = categoryDao.getAllValues()
        return categories.all { it.id in DEFAULT_CATEGORY_IDS || it.defaultCategoryKey != null }
    }

    private suspend fun wipeLocalDefaultSeedData() {
        accountDao.getAccounts().first().forEach { accountDao.delete(it) }
        categoryDao.getAllValues().forEach { categoryDao.delete(it) }
    }

    private suspend fun enqueueAllLocalRecordsForUpload() {
        val now = System.currentTimeMillis()
        categoryDao.getAllValues().forEach {
            cloudSyncDataStore.enqueueUpsert(COL_CATEGORIES, it.id, now)
        }
        accountDao.getAccounts().first().forEach {
            cloudSyncDataStore.enqueueUpsert(COL_ACCOUNTS, it.id, now)
        }
        transactionDao.getAllTransaction().first().forEach {
            cloudSyncDataStore.enqueueUpsert(COL_TRANSACTIONS, it.transactionEntity.id, now)
        }
        budgetDao.getBudgets().first().forEach {
            cloudSyncDataStore.enqueueUpsert(COL_BUDGETS, it.id, now)
        }
        recurringTransactionDao.getAll().first().forEach {
            cloudSyncDataStore.enqueueUpsert(COL_RECURRING, it.id, now)
        }
        debtDao.getPeople().first().forEach {
            cloudSyncDataStore.enqueueUpsert(COL_DEBT_PEOPLE, it.id, now)
        }
        debtDao.getEntriesOnce().forEach {
            cloudSyncDataStore.enqueueUpsert(COL_DEBT_ENTRIES, it.id, now)
        }
    }

    private suspend fun upsertUserProfileLocked(user: FirebaseUser, nowMillis: Long) {
        val uid = user.uid
        val docRef = firestore.collection(COL_USERS).document(uid)
        val safeEmail = user.email?.trim()?.takeIf { it.isNotEmpty() }?.take(254)
        val safeDisplayName = user.displayName?.take(120)
        val safePhotoUrl = user.photoUrl?.toString()
            ?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
            ?.take(1000)

        val exists = runCatching {
            firestore.pipeline()
                .documents("users/$uid")
                .limit(1)
                .execute()
                .await()
                .results
                .isNotEmpty()
        }.getOrDefault(false)

        if (!exists) {
            docRef.set(
                mapOf(
                    "uid" to uid,
                    "email" to safeEmail,
                    "displayName" to safeDisplayName,
                    "photoUrl" to safePhotoUrl,
                    "lastSyncedAt" to nowMillis.coerceAtLeast(0L),
                    "createdAt" to nowMillis.coerceAtLeast(0L),
                    "updatedAt" to nowMillis.coerceAtLeast(0L),
                ),
            ).await()
        } else {
            docRef.update(
                mapOf(
                    "email" to safeEmail,
                    "displayName" to safeDisplayName,
                    "photoUrl" to safePhotoUrl,
                    "lastSyncedAt" to nowMillis.coerceAtLeast(0L),
                    "updatedAt" to nowMillis.coerceAtLeast(0L),
                ),
            ).await()
        }
    }

    private fun ensurePersistenceConfigured() {
        if (persistenceConfigured) return
        persistenceConfigured = true
        runCatching {
            firestore.firestoreSettings = firestoreSettings {
                setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
            }
        }
    }

    private fun userCollectionPath(uid: String, collection: String): String = "$COL_USERS/$uid/$collection"

    private fun userCollection(uid: String, collection: String) = firestore.collection(COL_USERS).document(uid).collection(collection)

    // =========================================================================
    // Firestore Payload Serialization
    // =========================================================================

    private fun AccountEntity.toFirestoreMap(uid: String, nowMillis: Long): Map<String, Any?> = mapOf(
        "id" to id.take(128),
        "uid" to uid,
        "name" to name.ifBlank { "Account" }.take(120),
        "type" to type.name,
        "iconBackgroundColor" to iconBackgroundColor.ifBlank { "#4CAF50" }.take(32),
        "iconName" to iconName.ifBlank { "savings" }.take(80),
        "amount" to (amount.takeIf { it.isFinite() } ?: 0.0),
        "creditLimit" to (creditLimit.takeIf { it.isFinite() } ?: 0.0).coerceAtLeast(0.0),
        "sequence" to sequence.coerceAtLeast(0),
        "createdOn" to createdOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedOn" to updatedOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedAt" to nowMillis.coerceAtLeast(0L),
        "isDeleted" to false,
        "deletedAt" to null,
    )

    private fun CategoryEntity.toFirestoreMap(uid: String, nowMillis: Long): Map<String, Any?> = mapOf(
        "id" to id.take(128),
        "uid" to uid,
        "name" to name.ifBlank { "Category" }.take(120),
        "type" to type.name,
        "iconBackgroundColor" to iconBackgroundColor.ifBlank { "#4CAF50" }.take(32),
        "iconName" to iconName.ifBlank { "savings" }.take(80),
        "defaultCategoryKey" to defaultCategoryKey?.take(80),
        "createdOn" to createdOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedOn" to updatedOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedAt" to nowMillis.coerceAtLeast(0L),
        "isDeleted" to false,
        "deletedAt" to null,
    )

    private fun TransactionEntity.toFirestoreMap(uid: String, nowMillis: Long): Map<String, Any?> = mapOf(
        "id" to id.take(128),
        "uid" to uid,
        "notes" to notes.take(2000),
        "categoryId" to categoryId.ifBlank { "1" }.take(128),
        "fromAccountId" to fromAccountId.ifBlank { "1" }.take(128),
        "toAccountId" to toAccountId?.takeIf { it.isNotBlank() }?.take(128),
        "type" to type.name,
        "amount" to (amount.takeIf { it.isFinite() } ?: 0.0).coerceAtLeast(0.0),
        "createdOn" to createdOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedOn" to updatedOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedAt" to nowMillis.coerceAtLeast(0L),
        "isDeleted" to false,
        "deletedAt" to null,
    )

    private fun BudgetEntity.toFirestoreMap(
        uid: String,
        accountIds: List<String>,
        categoryIds: List<String>,
        nowMillis: Long,
    ): Map<String, Any?> = mapOf(
        "id" to id.take(128),
        "uid" to uid,
        "selectedMonth" to selectedMonth.ifBlank { "1970-01" }.take(32),
        "name" to name?.trim()?.takeIf { it.isNotEmpty() }?.take(120),
        "amount" to (amount.takeIf { it.isFinite() } ?: 0.0).coerceAtLeast(0.0),
        "periodType" to periodType.coerceIn(0, 1),
        "isAllAccountsSelected" to isAllAccountsSelected,
        "isAllCategoriesSelected" to isAllCategoriesSelected,
        "accountIds" to accountIds.filter { it.isNotBlank() }.map { it.take(128) }.take(200),
        "categoryIds" to categoryIds.filter { it.isNotBlank() }.map { it.take(128) }.take(200),
        "createdOn" to createdOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedOn" to updatedOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedAt" to nowMillis.coerceAtLeast(0L),
        "isDeleted" to false,
        "deletedAt" to null,
    )

    private fun RecurringTransactionEntity.toFirestoreMap(uid: String, nowMillis: Long): Map<String, Any?> = mapOf(
        "id" to id.take(128),
        "uid" to uid,
        "notes" to notes.take(2000),
        "categoryId" to categoryId.ifBlank { "1" }.take(128),
        "fromAccountId" to fromAccountId.ifBlank { "1" }.take(128),
        "toAccountId" to toAccountId?.takeIf { it.isNotBlank() }?.take(128),
        "type" to type.name,
        "amount" to (amount.takeIf { it.isFinite() } ?: 0.0).coerceAtLeast(0.0),
        "frequency" to frequency,
        "startDate" to startDate.toEpochMilliseconds().coerceAtLeast(0L),
        "nextOccurrence" to nextOccurrence.coerceAtLeast(0),
        "nextDueDate" to nextDueDate.toEpochMilliseconds().coerceAtLeast(0L),
        "createdOn" to createdOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedOn" to updatedOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedAt" to nowMillis.coerceAtLeast(0L),
        "isDeleted" to false,
        "deletedAt" to null,
    )

    private fun DebtPersonEntity.toFirestoreMap(uid: String, nowMillis: Long): Map<String, Any?> = mapOf(
        "id" to id.take(128),
        "uid" to uid,
        "name" to name.ifBlank { "Person" }.take(120),
        "createdOn" to createdOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedOn" to updatedOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedAt" to nowMillis.coerceAtLeast(0L),
        "isDeleted" to false,
        "deletedAt" to null,
    )

    private fun DebtEntryEntity.toFirestoreMap(uid: String, nowMillis: Long): Map<String, Any?> = mapOf(
        "id" to id.take(128),
        "uid" to uid,
        "personId" to personId.ifBlank { "1" }.take(128),
        "kind" to kind,
        "amountMilli" to amountMilli.coerceAtLeast(0L),
        "accountId" to accountId?.takeIf { it.isNotBlank() }?.take(128),
        "date" to date.toEpochMilliseconds().coerceAtLeast(0L),
        "dueDate" to dueDate?.toEpochMilliseconds()?.coerceAtLeast(0L),
        "note" to note.take(2000),
        "createdOn" to createdOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedOn" to updatedOn.toEpochMilliseconds().coerceAtLeast(0L),
        "updatedAt" to nowMillis.coerceAtLeast(0L),
        "isDeleted" to false,
        "deletedAt" to null,
    )

    private fun FirebaseUser.toCloudSyncUser(): CloudSyncUser = CloudSyncUser(
        uid = uid,
        email = email,
        displayName = displayName,
        photoUrl = photoUrl?.toString(),
    )

    private fun Map<String, Any?>.stringValue(key: String): String? = this[key] as? String

    private fun Map<String, Any?>.boolValue(key: String): Boolean? = this[key] as? Boolean

    private fun Map<String, Any?>.longValue(key: String): Long? = (this[key] as? Number)?.toLong()

    private fun Map<String, Any?>.doubleValue(key: String): Double? = (this[key] as? Number)?.toDouble()

    private fun Map<String, Any?>.stringList(key: String): List<String> = (this[key] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

    companion object {
        private const val TAG = "CloudSyncRepository"
        private const val SKEW_OVERLAP_MS = 60_000L
        private const val AUTO_SYNC_DEBOUNCE_MS = 3_000L

        private const val COL_USERS = "users"
        const val COL_ACCOUNTS = "accounts"
        const val COL_CATEGORIES = "categories"
        const val COL_TRANSACTIONS = "transactions"
        const val COL_BUDGETS = "budgets"
        const val COL_RECURRING = "recurring_transactions"
        const val COL_DEBT_PEOPLE = "debt_people"
        const val COL_DEBT_ENTRIES = "debt_entries"

        private val DEFAULT_ACCOUNT_IDS = setOf("1", "2", "3")
        private val DEFAULT_CATEGORY_IDS = (1..11).map { it.toString() }.toSet()
    }
}
