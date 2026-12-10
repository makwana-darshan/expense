package com.darshanmakwana.expensemanager.core.domain.usecase.transaction

import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.Category
import com.darshanmakwana.expensemanager.core.model.CategorySpend
import com.darshanmakwana.expensemanager.core.model.SpendingInsights
import com.darshanmakwana.expensemanager.core.model.Transaction
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.model.WeekdaySpend
import com.darshanmakwana.expensemanager.core.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Spending insights for the Analysis screen, over the same filtered transactions as its chart,
 * so every insight always agrees with what's plotted above it.
 */
class GetSpendingInsightsUseCase(
    private val getTransactionWithFilterUseCase: GetTransactionWithFilterUseCase,
    private val categoryRepository: CategoryRepository,
    private val dispatchers: AppCoroutineDispatchers,
) {
    operator fun invoke(): Flow<SpendingInsights> = combine(
        getTransactionWithFilterUseCase.invoke(),
        categoryRepository.getCategories(),
    ) { transactions, categories ->
        calculateSpendingInsights(
            transactions = transactions.orEmpty(),
            categoriesById = categories.associateBy { it.id },
            zone = TimeZone.currentSystemDefault(),
        )
    }.flowOn(dispatchers.computation)
}

/** Pure calculation behind [GetSpendingInsightsUseCase]; unit-tested. */
fun calculateSpendingInsights(
    transactions: List<Transaction>,
    categoriesById: Map<String, Category>,
    zone: TimeZone,
    maxBiggest: Int = 5,
): SpendingInsights {
    val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
    val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount.amount }
    val totalExpense = expenses.sumOf { it.amount.amount }

    val categories = expenses
        .groupBy { it.categoryId }
        .mapNotNull { (categoryId, items) ->
            val category = categoriesById[categoryId] ?: return@mapNotNull null
            val total = items.sumOf { it.amount.amount }
            CategorySpend(
                category = category,
                total = total,
                share = if (totalExpense > 0) (total / totalExpense).toFloat() else 0f,
                count = items.size,
            )
        }
        .sortedByDescending { it.total }

    val byWeekday = expenses.groupBy { it.createdOn.toLocalDateTime(zone).dayOfWeek }
    val weekdays = DayOfWeek.entries.map { day ->
        WeekdaySpend(day, byWeekday[day].orEmpty().sumOf { it.amount.amount })
    }

    return SpendingInsights(
        totalExpense = totalExpense,
        totalIncome = income,
        savingsRate = if (income > 0) ((income - totalExpense) / income).toFloat() else null,
        categories = categories,
        weekdays = weekdays,
        busiestWeekday = weekdays.filter { it.total > 0 }.maxByOrNull { it.total }?.dayOfWeek,
        biggestExpenses = expenses
            .sortedByDescending { it.amount.amount }
            .take(maxBiggest),
    )
}
