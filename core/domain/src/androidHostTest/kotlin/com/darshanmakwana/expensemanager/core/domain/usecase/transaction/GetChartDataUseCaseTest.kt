package com.darshanmakwana.expensemanager.core.domain.usecase.transaction

import app.cash.turbine.test
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.GetDateRangeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.GetTransactionGroupTypeUseCase
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.Amount
import com.darshanmakwana.expensemanager.core.model.CategoryType
import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.model.DateRangeModel
import com.darshanmakwana.expensemanager.core.model.DateRangeType
import com.darshanmakwana.expensemanager.core.model.GroupType
import com.darshanmakwana.expensemanager.core.model.Transaction
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.testing.FAKE_CATEGORY
import com.darshanmakwana.expensemanager.core.testing.FAKE_EXPENSE_TRANSACTION
import com.google.common.truth.Truth.assertThat
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class GetChartDataUseCaseTest {

    private val getCurrencyUseCase: GetCurrencyUseCase = mock()
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase = mock()
    private val getDateRangeUseCase: GetDateRangeUseCase = mock()
    private val getTransactionGroupTypeUseCase: GetTransactionGroupTypeUseCase = mock()
    private val getTransactionWithFilterUseCase: GetTransactionWithFilterUseCase = mock()

    private val currency = Currency("₹", "Indian Rupee")
    private val transactionsFlow = MutableStateFlow<List<Transaction>?>(emptyList())

    private suspend fun useCase(): GetChartDataUseCase {
        whenever(getCurrencyUseCase.invoke()).thenReturn(flowOf(currency))
        whenever(getFormattedAmountUseCase.invoke(any(), any())).thenAnswer { invocation ->
            val value = invocation.arguments[0] as Double
            Amount(value, "₹$value")
        }
        val dayStart = 1_796_000_000_000L
        val dayEnd = dayStart + 86_400_000L
        whenever(getDateRangeUseCase.invoke()).thenReturn(
            flowOf(DateRangeModel(DateRangeType.THIS_MONTH, listOf(dayStart, dayEnd))),
        )
        whenever(getTransactionGroupTypeUseCase.invoke(DateRangeType.THIS_MONTH)).thenReturn(GroupType.DATE)
        whenever(getTransactionWithFilterUseCase.invoke()).thenReturn(transactionsFlow)

        return GetChartDataUseCase(
            getCurrencyUseCase = getCurrencyUseCase,
            getFormattedAmountUseCase = getFormattedAmountUseCase,
            getDateRangeUseCase = getDateRangeUseCase,
            getTransactionGroupTypeUseCase = getTransactionGroupTypeUseCase,
            getTransactionWithFilterUseCase = getTransactionWithFilterUseCase,
            dispatcher = AppCoroutineDispatchers(
                Dispatchers.Unconfined,
                Dispatchers.Unconfined,
                Dispatchers.Unconfined,
            ),
        )
    }

    @Test
    fun `transfers with an expense category do not inflate chart expense or income totals`() = runTest {
        val ts = Instant.fromEpochMilliseconds(1_796_043_200_000L)
        val expenseCategory = FAKE_CATEGORY.copy(id = "exp", type = CategoryType.EXPENSE)
        val incomeCategory = FAKE_CATEGORY.copy(id = "inc", type = CategoryType.INCOME)

        transactionsFlow.value = listOf(
            FAKE_EXPENSE_TRANSACTION.copy(
                id = "e1",
                type = TransactionType.EXPENSE,
                category = expenseCategory,
                amount = Amount(120.0),
                createdOn = ts,
            ),
            FAKE_EXPENSE_TRANSACTION.copy(
                id = "i1",
                type = TransactionType.INCOME,
                category = incomeCategory,
                amount = Amount(500.0),
                createdOn = ts,
            ),
            FAKE_EXPENSE_TRANSACTION.copy(
                id = "t1",
                type = TransactionType.TRANSFER,
                category = expenseCategory,
                amount = Amount(999.0),
                createdOn = ts,
            ),
        )

        useCase().invoke().test {
            val data = awaitItem()
            assertThat(data.transactions).hasSize(3)
            val chart = data.chartData
            assertThat(chart).isNotNull()
            assertThat(chart!!.chartData[0].sumOf { it.total }).isEqualTo(120.0)
            assertThat(chart.chartData[1].sumOf { it.total }).isEqualTo(500.0)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `chartData is null when filtered transactions contain only transfers`() = runTest {
        val ts = Instant.fromEpochMilliseconds(1_796_043_200_000L)
        val expenseCategory = FAKE_CATEGORY.copy(id = "exp", type = CategoryType.EXPENSE)

        transactionsFlow.value = listOf(
            FAKE_EXPENSE_TRANSACTION.copy(
                id = "t1",
                type = TransactionType.TRANSFER,
                category = expenseCategory,
                amount = Amount(50.0),
                createdOn = ts,
            ),
        )

        useCase().invoke().test {
            val data = awaitItem()
            assertThat(data.transactions).hasSize(1)
            assertThat(data.chartData).isNull()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
