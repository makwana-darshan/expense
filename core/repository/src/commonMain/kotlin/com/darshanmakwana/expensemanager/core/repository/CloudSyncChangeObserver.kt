package com.darshanmakwana.expensemanager.core.repository

import com.darshanmakwana.expensemanager.core.model.Account
import com.darshanmakwana.expensemanager.core.model.Budget
import com.darshanmakwana.expensemanager.core.model.Category
import com.darshanmakwana.expensemanager.core.model.DebtEntry
import com.darshanmakwana.expensemanager.core.model.DebtPerson
import com.darshanmakwana.expensemanager.core.model.RecurringTransaction
import com.darshanmakwana.expensemanager.core.model.Transaction

/**
 * Observes local database mutations so Android cloud sync can push upserts, soft-delete
 * tombstones, and atomic account balance deltas without coupling shared repositories to Firebase.
 */
interface CloudSyncChangeObserver {
    suspend fun onAccountUpserted(account: Account)
    suspend fun onAccountsUpdated(accounts: List<Account>)
    suspend fun onAccountDeleted(accountId: String)

    suspend fun onCategoryUpserted(category: Category)
    suspend fun onCategoryDeleted(categoryId: String)

    suspend fun onTransactionAdded(transaction: Transaction)
    suspend fun onTransactionUpdated(previous: Transaction?, current: Transaction)
    suspend fun onTransactionDeleted(transaction: Transaction)

    suspend fun onBudgetUpserted(budget: Budget)
    suspend fun onBudgetDeleted(budgetId: String)

    suspend fun onRecurringUpserted(recurring: RecurringTransaction)
    suspend fun onRecurringDeleted(recurringId: String)

    suspend fun onDebtPersonUpserted(person: DebtPerson)
    suspend fun onDebtPersonDeleted(personId: String, reversedEntries: List<DebtEntry>)

    suspend fun onDebtEntryAdded(entry: DebtEntry)
    suspend fun onDebtEntryUpdated(previous: DebtEntry?, current: DebtEntry)
    suspend fun onDebtEntryDeleted(entry: DebtEntry)
}

object NoOpCloudSyncChangeObserver : CloudSyncChangeObserver {
    override suspend fun onAccountUpserted(account: Account) = Unit
    override suspend fun onAccountsUpdated(accounts: List<Account>) = Unit
    override suspend fun onAccountDeleted(accountId: String) = Unit

    override suspend fun onCategoryUpserted(category: Category) = Unit
    override suspend fun onCategoryDeleted(categoryId: String) = Unit

    override suspend fun onTransactionAdded(transaction: Transaction) = Unit
    override suspend fun onTransactionUpdated(previous: Transaction?, current: Transaction) = Unit
    override suspend fun onTransactionDeleted(transaction: Transaction) = Unit

    override suspend fun onBudgetUpserted(budget: Budget) = Unit
    override suspend fun onBudgetDeleted(budgetId: String) = Unit

    override suspend fun onRecurringUpserted(recurring: RecurringTransaction) = Unit
    override suspend fun onRecurringDeleted(recurringId: String) = Unit

    override suspend fun onDebtPersonUpserted(person: DebtPerson) = Unit
    override suspend fun onDebtPersonDeleted(personId: String, reversedEntries: List<DebtEntry>) = Unit

    override suspend fun onDebtEntryAdded(entry: DebtEntry) = Unit
    override suspend fun onDebtEntryUpdated(previous: DebtEntry?, current: DebtEntry) = Unit
    override suspend fun onDebtEntryDeleted(entry: DebtEntry) = Unit
}
