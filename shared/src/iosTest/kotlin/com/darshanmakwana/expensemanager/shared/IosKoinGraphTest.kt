package com.darshanmakwana.expensemanager.shared

import com.darshanmakwana.expensemanager.core.domain.usecase.account.AddAccountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.account.CheckAccountValidationUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.account.DeleteAccountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.account.FindAccountByIdUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.account.GetAccountDeleteImpactUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.account.GetAllAccountsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.account.UpdateAccountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.account.UpdateAllAccountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.budget.AddBudgetUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.budget.DeleteBudgetUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.budget.FindBudgetByIdUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.budget.GetBudgetDetailUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.budget.GetBudgetTransactionsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.budget.GetBudgetsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.budget.UpdateBudgetUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.category.AddCategoryUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.category.DeleteCategoryUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.category.FindCategoryByIdFlowUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.category.FindCategoryByIdUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.category.GetAllCategoryUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.category.GetCategoryByNameUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.category.UpdateCategoryUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.country.GetCountriesUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.debt.GetDebtActivityUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetDefaultCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.PreselectCountryCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.SaveCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.GetAllDateRangeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.GetDateRangeByTypeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.GetDateRangeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.GetTransactionGroupTypeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.MoveDateRangeBackwardUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.MoveDateRangeForwardUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.SaveDateRangeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.SetDateRangesUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.GetOnboardingStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.GetPreloadStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.PreloadDefaultDataUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.SetOnboardingStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.SetPreloadStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.AddTransactionUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.DeleteTransactionUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.FindTransactionByIdUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetAmountStateUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetAverageDataUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetChartDataUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetExpenseAmountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetExportTransactionsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetFrequentTransactionsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetIncomeAmountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetPayeeSuggestionsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetPeriodComparisonUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetSpendingInsightsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetTransactionGroupByCategoryUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetTransactionWithFilterUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.UpdateTransactionUseCase
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.DateRangeType
import com.darshanmakwana.expensemanager.core.repository.AccountRepository
import com.darshanmakwana.expensemanager.core.repository.BudgetRepository
import com.darshanmakwana.expensemanager.core.repository.CalendarWeeksRepository
import com.darshanmakwana.expensemanager.core.repository.CategoryRepository
import com.darshanmakwana.expensemanager.core.repository.CountryRepository
import com.darshanmakwana.expensemanager.core.repository.CurrencyRepository
import com.darshanmakwana.expensemanager.core.repository.DateRangeFilterRepository
import com.darshanmakwana.expensemanager.core.repository.DebtRepository
import com.darshanmakwana.expensemanager.core.repository.DevicePropertyRepository
import com.darshanmakwana.expensemanager.core.repository.OnboardingRepository
import com.darshanmakwana.expensemanager.core.repository.RecurringTransactionRepository
import com.darshanmakwana.expensemanager.core.repository.RegionGuess
import com.darshanmakwana.expensemanager.core.repository.ReminderTimeRepository
import com.darshanmakwana.expensemanager.core.repository.SettingsRepository
import com.darshanmakwana.expensemanager.core.repository.TransactionListFilterRepository
import com.darshanmakwana.expensemanager.core.repository.TransactionRepository
import com.darshanmakwana.expensemanager.core.settings.domain.repository.NumberFormatRepository
import kotlin.reflect.KClass
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory

/**
 * The iOS Koin graph on the simulator (OpenSpec change wire-koin-for-ios, design D7): what iOS must
 * resolve today, the default data, and a real round trip through the database and the stores.
 * Each test gets a fresh folder; Koin is stopped after each (one DataStore per file).
 */
class IosKoinGraphTest {

    private lateinit var directory: String

    @BeforeTest
    fun createDirectory() {
        directory = NSTemporaryDirectory() + "koin-graph-" + Uuid.random().toString()
    }

    @OptIn(ExperimentalForeignApi::class)
    @AfterTest
    fun stopAndClean() {
        SharedApp.stop()
        NSFileManager.defaultManager.removeItemAtPath(directory, error = null)
    }

    @Test
    fun theListedDefinitionsResolve() {
        SharedApp.startIn(directory)
        val koin = KoinPlatform.getKoin()

        val failures = MUST_RESOLVE.mapNotNull { type ->
            runCatching { koin.get<Any>(type) }.exceptionOrNull()?.let { "${type.simpleName}: $it" }
        }

        assertEquals(emptyList(), failures)
    }

    @OptIn(KoinInternalApi::class)
    @Test
    fun reportsWhichUseCasesNeedAnIosRepositoryStill() {
        SharedApp.startIn(directory)
        val koin = KoinPlatform.getKoin()

        val missing = koin.instanceRegistry.instances.values
            .map { it.beanDefinition.primaryType }
            .filter { it.simpleName.orEmpty().endsWith("UseCase") }
            .distinct()
            .filter { type -> runCatching { koin.get<Any>(type) }.isFailure }
            .mapNotNull { it.simpleName }
            .sorted()

        // Informational: the roadmap lists these until their repositories exist on iOS.
        println("USE_CASES_NOT_ON_IOS_YET ${missing.size} $missing")
        assertTrue(MUST_RESOLVE.none { it.simpleName in missing })
    }

    @Test
    fun defaultDataIsSeededOnce() = runBlocking {
        SharedApp.startIn(directory)
        SharedApp.stop()
        SharedApp.startIn(directory)

        val summary = SmokeData().summary()

        assertEquals(11, summary.categoryCount)
        // Accounts are ordered by `sequence`, which the defaults leave equal: compare as a set.
        assertEquals(setOf("Cash", "Card-xxx", "Bank Account"), summary.accounts.map { it.name }.toSet())
        assertEquals(3, summary.accounts.size)
        assertEquals(0, summary.transactionCount)
    }

    @Test
    fun dataSurvivesARestart() = runBlocking {
        SharedApp.startIn(directory)
        val accountId = SmokeData().addAccount("Wallet", 100.0)
        SmokeData().addExpense(accountId, 25.0, "Coffee")
        SharedApp.stop()

        SharedApp.startIn(directory)
        val summary = SmokeData().summary()

        val wallet = summary.accounts.single { it.id == accountId }
        assertEquals("Wallet", wallet.name)
        assertEquals(75.0, wallet.balance)
        assertEquals(1, summary.transactionCount)
        assertEquals(4, summary.accounts.size)
    }

    @Test
    fun theSelectedPeriodFiltersTransactions() = runBlocking {
        SharedApp.startIn(directory)
        val koin = KoinPlatform.getKoin()
        koin.get<DateRangeFilterRepository>().setDateRangeFilterType(DateRangeType.THIS_MONTH)
        val data = SmokeData()
        val accountId = data.addAccount("Wallet", 100.0)
        data.addExpense(accountId, 25.0, "This month")
        val transactions = koin.get<GetTransactionWithFilterUseCase>()

        // The query is shared and replays its last list, so wait for the expected one.
        val thisMonth = withTimeout(timeMillis = 10_000) { transactions().first { !it.isNullOrEmpty() } }
        assertEquals(listOf("This month"), thisMonth.orEmpty().map { it.notes })

        koin.get<MoveDateRangeBackwardUseCase>().invoke(DateRangeType.THIS_MONTH)
        val lastMonth = withTimeout(timeMillis = 10_000) { transactions().first { it != null && it.isEmpty() } }
        assertEquals(emptyList(), lastMonth.orEmpty())
    }

    @Test
    fun countriesLoadAndTheRegionPreselectsItsCurrency() = runBlocking {
        SharedApp.startIn(directory)
        val koin = KoinPlatform.getKoin()

        // countries.json has 246 entries; Gambia has no currency and is skipped, as on Android.
        assertEquals(245, koin.get<GetCountriesUseCase>().invoke().size)

        // The simulator's region could be anywhere: pretend the device is in India.
        loadKoinModules(
            module {
                single<DevicePropertyRepository> { IndiaDevice() }
            },
        )
        val preselected = koin.get<PreselectCountryCurrencyUseCase>().invoke()

        assertEquals("INR", preselected?.country?.currencyCode)
        assertEquals("locale", preselected?.source)
    }

    private class IndiaDevice : DevicePropertyRepository {
        override fun getDeviceName(): String = "test"

        override fun getDeviceBrandName(): String = "test"

        override fun getDeviceOsVersion(): String = "0"

        override fun getDeviceOsVersionNumber(): String = "0"

        override fun getAppVersion(): String = "0"

        override fun getRegionCountryCodes(): List<RegionGuess> = listOf(RegionGuess("IN", "locale"))
    }

    private companion object {
        val MUST_RESOLVE: List<KClass<*>> = listOf(
            AppCoroutineDispatchers::class,
            NumberFormatRepository::class,
            AccountRepository::class,
            BudgetRepository::class,
            CategoryRepository::class,
            CurrencyRepository::class,
            DebtRepository::class,
            RecurringTransactionRepository::class,
            ReminderTimeRepository::class,
            SettingsRepository::class,
            OnboardingRepository::class,
            TransactionListFilterRepository::class,
            TransactionRepository::class,
            AddAccountUseCase::class,
            CheckAccountValidationUseCase::class,
            DeleteAccountUseCase::class,
            FindAccountByIdUseCase::class,
            GetAccountDeleteImpactUseCase::class,
            GetAllAccountsUseCase::class,
            UpdateAccountUseCase::class,
            UpdateAllAccountUseCase::class,
            AddCategoryUseCase::class,
            DeleteCategoryUseCase::class,
            FindCategoryByIdFlowUseCase::class,
            FindCategoryByIdUseCase::class,
            GetAllCategoryUseCase::class,
            GetCategoryByNameUseCase::class,
            UpdateCategoryUseCase::class,
            AddTransactionUseCase::class,
            DeleteTransactionUseCase::class,
            FindTransactionByIdUseCase::class,
            GetFrequentTransactionsUseCase::class,
            GetPayeeSuggestionsUseCase::class,
            UpdateTransactionUseCase::class,
            AddBudgetUseCase::class,
            DeleteBudgetUseCase::class,
            FindBudgetByIdUseCase::class,
            GetBudgetTransactionsUseCase::class,
            UpdateBudgetUseCase::class,
            GetOnboardingStatusUseCase::class,
            SetOnboardingStatusUseCase::class,
            GetPreloadStatusUseCase::class,
            SetPreloadStatusUseCase::class,
            PreloadDefaultDataUseCase::class,
            GetCurrencyUseCase::class,
            GetDefaultCurrencyUseCase::class,
            GetFormattedAmountUseCase::class,
            SaveCurrencyUseCase::class,
            // The date-range filter and what's built on it (make-date-range-filter-multiplatform).
            DateRangeFilterRepository::class,
            GetAllDateRangeUseCase::class,
            GetDateRangeByTypeUseCase::class,
            GetDateRangeUseCase::class,
            GetTransactionGroupTypeUseCase::class,
            MoveDateRangeBackwardUseCase::class,
            MoveDateRangeForwardUseCase::class,
            SaveDateRangeUseCase::class,
            SetDateRangesUseCase::class,
            GetTransactionWithFilterUseCase::class,
            GetExpenseAmountUseCase::class,
            GetIncomeAmountUseCase::class,
            GetAmountStateUseCase::class,
            GetChartDataUseCase::class,
            GetTransactionGroupByCategoryUseCase::class,
            GetPeriodComparisonUseCase::class,
            GetSpendingInsightsUseCase::class,
            GetExportTransactionsUseCase::class,
            GetBudgetsUseCase::class,
            GetBudgetDetailUseCase::class,
            GetDebtActivityUseCase::class,
            // The repositories iOS implements itself (add-ios-platform-repositories).
            CountryRepository::class,
            CalendarWeeksRepository::class,
            DevicePropertyRepository::class,
            GetCountriesUseCase::class,
            PreselectCountryCurrencyUseCase::class,
            GetAverageDataUseCase::class,
        )
    }
}
