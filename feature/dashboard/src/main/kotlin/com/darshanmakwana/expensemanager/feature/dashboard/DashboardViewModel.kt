package com.darshanmakwana.expensemanager.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darshanmakwana.expensemanager.core.common.utils.AppShareLink
import com.darshanmakwana.expensemanager.core.domain.usecase.account.GetAllAccountsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.ObserveCloudSyncStateUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.debt.GetDebtTotalsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.recurring.GetUpcomingRecurringUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.GetDateRangeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.reminder.SuggestReminderTime
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.reminder.UpdateReminderStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetTransactionWithFilterUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.toTransactionUIModel
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.foundation.toLocalDateIn
import com.darshanmakwana.expensemanager.core.model.AccountType
import com.darshanmakwana.expensemanager.core.model.ExpenseFlowState
import com.darshanmakwana.expensemanager.core.model.RecurringFrequency
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.model.getAvailableCreditLimit
import com.darshanmakwana.expensemanager.core.model.milliToDouble
import com.darshanmakwana.expensemanager.core.model.needsAttention
import com.darshanmakwana.expensemanager.core.model.toAccountUiModel
import com.darshanmakwana.expensemanager.core.navigation.AppComposeNavigator
import com.darshanmakwana.expensemanager.core.navigation.ExpenseManagerScreens
import com.darshanmakwana.expensemanager.core.notification.NotificationScheduler
import com.darshanmakwana.expensemanager.core.repository.AnalyticsEvents
import com.darshanmakwana.expensemanager.core.repository.AnalyticsParams
import com.darshanmakwana.expensemanager.core.repository.AnalyticsRepository
import com.darshanmakwana.expensemanager.core.repository.AutoBackupRepository
import com.darshanmakwana.expensemanager.core.repository.FeedbackRepository
import com.darshanmakwana.expensemanager.core.repository.ReminderTimeRepository
import com.darshanmakwana.expensemanager.core.repository.SettingsRepository
import com.darshanmakwana.expensemanager.feature.dashboard.notifications.LATEST_WHATS_NEW_VERSION
import java.util.concurrent.TimeUnit
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn

class DashboardViewModel(
    getTransactionWithFilterUseCase: GetTransactionWithFilterUseCase,
    getCurrencyUseCase: GetCurrencyUseCase,
    getFormattedAmountUseCase: GetFormattedAmountUseCase,
    getAllAccountsUseCase: GetAllAccountsUseCase,
    appCoroutineDispatchers: AppCoroutineDispatchers,
    getDateRangeUseCase: GetDateRangeUseCase,
    settingsRepository: SettingsRepository,
    private val appComposeNavigator: AppComposeNavigator,
    private val feedbackRepository: FeedbackRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val autoBackupRepository: AutoBackupRepository,
    getUpcomingRecurringUseCase: GetUpcomingRecurringUseCase,
    private val reminderTimeRepository: ReminderTimeRepository,
    private val updateReminderStatusUseCase: UpdateReminderStatusUseCase,
    private val notificationScheduler: NotificationScheduler,
    getDebtTotalsUseCase: GetDebtTotalsUseCase,
    observeCloudSyncStateUseCase: ObserveCloudSyncStateUseCase? = null,
) : ViewModel() {

    private val _state = MutableStateFlow(
        DashboardState(
            expenseFlowState = ExpenseFlowState(),
            transactions = emptyList(),
            accounts = emptyList(),
            transactionPeriod = null,
        ),
    )
    val state = _state.asStateFlow()

    init {
        feedbackRepository.getTransactionCreatedCount()
            .onEach { count ->
                _state.update { it.copy(transactionCount = count) }
            }
            .launchIn(viewModelScope)

        observeCloudSyncStateUseCase?.invoke()
            ?.onEach { syncState ->
                _state.update { it.copy(cloudSyncState = syncState) }
            }
            ?.launchIn(viewModelScope)

        // "Automatic backup failed" banner. The snooze time is checked when settings change;
        // a snooze that ran out shows the banner again next time Home is created.
        autoBackupRepository.getSettings()
            .onEach { settings ->
                val warning = settings.lastError.takeIf { settings.needsAttention(System.currentTimeMillis()) }
                _state.update { it.copy(backupWarning = warning) }
            }
            .launchIn(viewModelScope)

        // "What's new" dot. A fresh install has nothing "new" to read, so its notes start as
        // seen; anyone who updated sees the dot until they open the notes once.
        viewModelScope.launch {
            if (feedbackRepository.getLastSeenWhatsNew().first() == null && feedbackRepository.isFreshInstall()) {
                feedbackRepository.setLastSeenWhatsNew(LATEST_WHATS_NEW_VERSION)
            }
            // Dot on the bell: unread release notes, or an insight posted since the last visit.
            combine(
                feedbackRepository.getLastSeenWhatsNew(),
                feedbackRepository.getInsights(),
                feedbackRepository.getNotificationCentreOpenedAt(),
            ) { seenRelease, insights, openedAt ->
                seenRelease != LATEST_WHATS_NEW_VERSION || insights.any { it.postedAt > openedAt }
            }
                .onEach { unread -> _state.update { it.copy(hasUnreadNotifications = unread) } }
                .launchIn(viewModelScope)
        }

        // "Daily reminders are off" banner: from the install's second day, so it never meets the
        // first-save reminder ask; "Not now" snoozes it, and after a couple it stops asking.
        combine(
            reminderTimeRepository.isReminderOn(),
            feedbackRepository.getReminderBannerHiddenUntil(),
            feedbackRepository.getReminderBannerDismissCount(),
            feedbackRepository.isFirstSaveCelebrationPending(),
            feedbackRepository.getNotificationPermissionAsks(),
        ) { reminderOn, hiddenUntil, dismissCount, firstSavePending, asks ->
            val now = System.currentTimeMillis()
            val startOfToday = Clock.System.now().toLocalDateIn().atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds()
            val installedBeforeToday = feedbackRepository.getFirstInstallTime().let { it in 1 until startOfToday }
            _state.update {
                it.copy(
                    isReminderOn = reminderOn,
                    notificationPermissionAsks = asks,
                    reminderBannerEligible = installedBeforeToday &&
                        !firstSavePending &&
                        dismissCount < REMINDER_BANNER_MAX_DISMISSALS &&
                        now >= hiddenUntil,
                )
            }
        }.launchIn(viewModelScope)

        // When the user usually logs, for the banner's suggested reminder time.
        feedbackRepository.getRecentSaveMinutes()
            .onEach { minutes ->
                val suggested = SuggestReminderTime.from(minutes, is24Hour = false)
                _state.update { it.copy(suggestedReminderTime = suggested) }
            }
            .launchIn(viewModelScope)

        // People & debts card: only while someone owes the user or the user owes someone.
        combine(getDebtTotalsUseCase(), getCurrencyUseCase.invoke()) { totals, currency ->
            totals.takeIf { it.hasOpenDebts }?.let {
                DebtTotalsUi(
                    toGet = getFormattedAmountUseCase(it.toGetMilli.milliToDouble(), currency).amountString.orEmpty(),
                    toGive = getFormattedAmountUseCase(it.toGiveMilli.milliToDouble(), currency).amountString.orEmpty(),
                )
            }
        }.onEach { debts -> _state.update { it.copy(debtTotals = debts, debtsLoaded = true) } }
            .launchIn(viewModelScope)

        settingsRepository.getDashboardOrder()
            .onEach { order -> _state.update { it.copy(sectionOrder = order) } }
            .launchIn(viewModelScope)

        feedbackRepository.getShareBannerHiddenUntil()
            .onEach { until -> _state.update { it.copy(shareBannerHiddenUntil = until) } }
            .launchIn(viewModelScope)

        combine(
            getCurrencyUseCase.invoke(),
            getTransactionWithFilterUseCase.invoke(),
            getAllAccountsUseCase.invoke(),
            getDateRangeUseCase.invoke(),
        ) { currency, transactions, accounts, dateRange ->

            val filteredTransactions = (
                transactions?.map {
                    it.toTransactionUIModel(
                        getFormattedAmountUseCase.invoke(
                            it.amount.amount,
                            currency,
                        ),
                    )
                } ?: emptyList()
                ).take(MAX_TRANSACTIONS_IN_LIST)

            val accountsConverted = accounts.map {
                it.toAccountUiModel(
                    getFormattedAmountUseCase.invoke(
                        it.amount,
                        currency,
                    ),
                    if (it.type == AccountType.CREDIT) {
                        getFormattedAmountUseCase.invoke(
                            it.getAvailableCreditLimit(),
                            currency,
                        )
                    } else {
                        null
                    },
                )
            }

            val incomeValue = transactions?.filter { it.type == TransactionType.INCOME }?.sumOf {
                it.amount.amount
            } ?: 0.0

            val expenseValue = transactions?.filter { it.type == TransactionType.EXPENSE }?.sumOf {
                it.amount.amount
            } ?: 0.0

            _state.update {
                it.copy(
                    expenseFlowState = it.expenseFlowState.copy(
                        income = getFormattedAmountUseCase.invoke(
                            incomeValue,
                            currency,
                        ).amountString.orEmpty(),
                        expense = getFormattedAmountUseCase.invoke(
                            expenseValue,
                            currency,
                        ).amountString.orEmpty(),
                        balance = getFormattedAmountUseCase.invoke(
                            (incomeValue - expenseValue),
                            currency,
                        ).amountString.orEmpty(),
                    ),
                    transactions = filteredTransactions,
                    accounts = accountsConverted,
                    transactionPeriod = dateRange,
                )
            }
        }.flowOn(appCoroutineDispatchers.computation)
            .launchIn(viewModelScope)

        // Upcoming card. Rules and their totals don't depend on the selected period or filters.
        combine(
            getUpcomingRecurringUseCase.invoke(),
            getCurrencyUseCase.invoke(),
        ) { upcoming, currency ->
            val format = { value: Double -> getFormattedAmountUseCase.invoke(value, currency).amountString.orEmpty() }
            UpcomingUi(
                items = upcoming.rules.take(MAX_UPCOMING_IN_LIST).map { UpcomingItemUi(it, format(it.amount)) },
                expenseDue = upcoming.expenseDue.takeIf { it > 0.0 }?.let(format),
                incomeDue = upcoming.incomeDue.takeIf { it > 0.0 }?.let(format),
                windowDays = upcoming.windowDays,
            )
        }.onEach { upcoming ->
            _state.update { it.copy(upcoming = upcoming) }
        }.flowOn(appCoroutineDispatchers.computation)
            .launchIn(viewModelScope)

        settingsRepository.getHomeSummaryCompact().onEach { compact ->
            _state.update { it.copy(isCompactSummary = compact) }
        }.launchIn(viewModelScope)
    }

    private fun openSettings() {
        appComposeNavigator.navigate(ExpenseManagerScreens.Settings)
    }

    private fun openAccountList() {
        appComposeNavigator.navigate(ExpenseManagerScreens.AccountList)
    }

    private fun openAccountCreate(accountId: String?) {
        appComposeNavigator.navigate(ExpenseManagerScreens.AccountCreate(accountId))
    }

    private fun openTransactionList() {
        appComposeNavigator.navigate(ExpenseManagerScreens.TransactionList)
    }

    private fun openTransactionCreate(transactionId: String? = null) {
        appComposeNavigator.navigate(ExpenseManagerScreens.TransactionCreate(transactionId))
    }

    // share_banner_shown is logged once per visit to Home, not on every recomposition.
    private var shareBannerLogged = false

    // Same for reminder_banner_shown.
    private var reminderBannerLogged = false

    // The user asked for it (banner's "Turn on"), so switching the reminder on is what they want.

    /** Whether the banner offered a time based on when the user logs. */
    private fun suggestedTimeParam(): Map<String, String> = mapOf(
        AnalyticsParams.SUGGESTED_TIME to (_state.value.suggestedReminderTime != null).toString(),
    )

    private suspend fun turnOnReminder() {
        updateReminderStatusUseCase.invoke(true)
        notificationScheduler.checkAndRestartReminder()
    }

    fun processAction(action: DashboardAction) {
        when (action) {
            is DashboardAction.OpenAccountEdit -> openAccountCreate(action.account.id)

            is DashboardAction.PayCardBill -> appComposeNavigator.navigate(
                ExpenseManagerScreens.TransactionCreate(
                    id = null,
                    payCardAccountId = action.account.id,
                ),
            )

            DashboardAction.OpenAccountList -> openAccountList()

            DashboardAction.OpenSettings -> openSettings()

            DashboardAction.OpenCloudSync -> appComposeNavigator.navigate(ExpenseManagerScreens.CloudSync)

            is DashboardAction.OpenTransactionEdit -> openTransactionCreate(action.transaction?.id)

            DashboardAction.OpenTransactionList -> openTransactionList()

            DashboardAction.FixAutoBackup -> {
                analyticsRepository.logEvent(
                    AnalyticsEvents.AUTO_BACKUP_FIX_OPENED,
                    mapOf(AnalyticsParams.SOURCE to "home_banner"),
                )
                appComposeNavigator.navigate(ExpenseManagerScreens.AutoBackupScreen)
            }

            DashboardAction.ReminderBannerShown -> if (!reminderBannerLogged) {
                reminderBannerLogged = true
                analyticsRepository.logEvent(AnalyticsEvents.REMINDER_BANNER_SHOWN, suggestedTimeParam())
            }

            is DashboardAction.ReminderBannerTurnOn -> viewModelScope.launch {
                analyticsRepository.logEvent(
                    AnalyticsEvents.REMINDER_BANNER_TURN_ON,
                    mapOf(AnalyticsParams.METHOD to action.method) + suggestedTimeParam(),
                )
                // The button said "Remind me at 9:00 PM", so the reminder moves there.
                _state.value.suggestedReminderTime?.let {
                    reminderTimeRepository.saveReminderTime(it.copy(is24Hour = action.is24Hour))
                }
                if (action.method == REMINDER_METHOD_DIALOG) feedbackRepository.recordNotificationPermissionAsk()
            }

            is DashboardAction.ReminderPermissionResult -> {
                analyticsRepository.logEvent(
                    AnalyticsEvents.NOTIFICATION_PERMISSION_RESULT,
                    mapOf(
                        AnalyticsParams.GRANTED to action.granted.toString(),
                        AnalyticsParams.SOURCE to REMINDER_BANNER_SOURCE,
                    ),
                )
                if (action.granted) viewModelScope.launch { turnOnReminder() }
            }

            DashboardAction.NotificationsAllowed -> viewModelScope.launch {
                if (_state.value.isReminderOn) notificationScheduler.checkAndRestartReminder()
            }

            DashboardAction.DismissReminderBanner -> viewModelScope.launch {
                analyticsRepository.logEvent(AnalyticsEvents.REMINDER_BANNER_DISMISSED, suggestedTimeParam())
                feedbackRepository.dismissReminderBanner(
                    System.currentTimeMillis() + TimeUnit.DAYS.toMillis(REMINDER_BANNER_SNOOZE_DAYS),
                )
            }

            DashboardAction.OpenNotifications -> {
                analyticsRepository.logEvent(
                    AnalyticsEvents.WHATS_NEW_OPENED,
                    mapOf(AnalyticsParams.SOURCE to if (_state.value.hasUnreadNotifications) "unread" else "read"),
                )
                // The centre marks everything as read when it opens.
                appComposeNavigator.navigate(ExpenseManagerScreens.NotificationCentre)
            }

            DashboardAction.OpenCustomiseDashboard ->
                appComposeNavigator.navigate(ExpenseManagerScreens.DashboardReOrder)

            DashboardAction.ShareBannerShown -> if (!shareBannerLogged) {
                shareBannerLogged = true
                analyticsRepository.logEvent(AnalyticsEvents.SHARE_BANNER_SHOWN, emptyMap())
            }

            DashboardAction.ShareAppFromBanner -> viewModelScope.launch {
                analyticsRepository.logEvent(
                    AnalyticsEvents.SHARE_APP,
                    mapOf(AnalyticsParams.SOURCE to AppShareLink.MEDIUM_HOME_BANNER),
                )
                // Asked once and they shared: don't ask again.
                feedbackRepository.hideShareBanner(Long.MAX_VALUE)
            }

            DashboardAction.DismissShareBanner -> viewModelScope.launch {
                analyticsRepository.logEvent(AnalyticsEvents.SHARE_BANNER_DISMISSED, emptyMap())
                feedbackRepository.hideShareBanner(
                    System.currentTimeMillis() + TimeUnit.DAYS.toMillis(SHARE_BANNER_SNOOZE_DAYS),
                )
            }

            DashboardAction.OpenRecurringList ->
                appComposeNavigator.navigate(ExpenseManagerScreens.RecurringTransactions)

            DashboardAction.OpenDebts -> appComposeNavigator.navigate(ExpenseManagerScreens.DebtList)

            is DashboardAction.AddDebt -> appComposeNavigator.navigate(
                ExpenseManagerScreens.DebtEntry(kind = action.kind.name),
            )

            is DashboardAction.OpenRecurringEdit ->
                appComposeNavigator.navigate(ExpenseManagerScreens.RecurringTransactionEdit(action.id))

            DashboardAction.PlanRecurring -> appComposeNavigator.navigate(
                ExpenseManagerScreens.TransactionCreate(id = null, repeat = RecurringFrequency.MONTHLY.name),
            )

            DashboardAction.SnoozeAutoBackupWarning -> viewModelScope.launch {
                autoBackupRepository.snoozeFailureWarning(
                    System.currentTimeMillis() + AutoBackupRepository.WARNING_SNOOZE_MILLIS,
                )
            }
        }
    }

    companion object {
        private const val MAX_TRANSACTIONS_IN_LIST = 5
        private const val MAX_UPCOMING_IN_LIST = 3
        private const val REMINDER_BANNER_SOURCE = "home_banner"
        const val REMINDER_METHOD_DIALOG = "dialog"
        const val REMINDER_METHOD_SETTINGS = "settings"
    }
}
