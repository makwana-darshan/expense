package com.darshanmakwana.expensemanager.feature.account.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darshanmakwana.expensemanager.core.common.utils.getAmountTextColor
import com.darshanmakwana.expensemanager.core.domain.usecase.account.GetAllAccountsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.model.AccountType
import com.darshanmakwana.expensemanager.core.model.AccountUiModel
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.model.getAvailableCreditLimit
import com.darshanmakwana.expensemanager.core.model.toAccountUiModel
import com.darshanmakwana.expensemanager.core.navigation.AppComposeNavigator
import com.darshanmakwana.expensemanager.core.navigation.ExpenseManagerScreens
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update

class AccountListViewModel(
    getAllAccountsUseCase: GetAllAccountsUseCase,
    getCurrencyUseCase: GetCurrencyUseCase,
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase,
    private val appComposeNavigator: AppComposeNavigator,
) : ViewModel() {

    private val _state = MutableStateFlow(
        AccountListState(
            accounts = emptyList(),
            showReOrder = false,
        ),
    )
    val state = _state.asStateFlow()

    init {
        combine(
            getCurrencyUseCase.invoke(),
            getAllAccountsUseCase.invoke(),
        ) { currency, accounts ->
            val list = accounts.map {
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

            val assets = accounts.filter { it.amount > 0 }.sumOf { it.amount }
            val liabilities = accounts.filter { it.amount < 0 }.sumOf { -it.amount }
            val total = assets - liabilities

            _state.update {
                it.copy(
                    accounts = list,
                    assetsAmount = getFormattedAmountUseCase.invoke(assets, currency),
                    liabilitiesAmount = getFormattedAmountUseCase.invoke(liabilities, currency),
                    totalAmount = getFormattedAmountUseCase.invoke(total, currency),
                    totalAmountTextColor = total.getAmountTextColor(),
                    showReOrder = accounts.isNotEmpty() && accounts.size > 1,
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun openCreateScreen(account: AccountUiModel?) {
        appComposeNavigator.navigate(
            ExpenseManagerScreens.AccountCreate(account?.id),
        )
    }

    private fun closePage() {
        appComposeNavigator.popBackStack()
    }

    private fun openAccountReOrderScreen() {
        appComposeNavigator.navigate(ExpenseManagerScreens.AccountReOrderScreen)
    }

    private fun openPayCardBill(account: AccountUiModel) {
        appComposeNavigator.navigate(
            ExpenseManagerScreens.TransactionCreate(
                id = null,
                payCardAccountId = account.id,
            ),
        )
    }

    private fun openAddMoney(account: AccountUiModel) {
        appComposeNavigator.navigate(
            ExpenseManagerScreens.TransactionCreate(
                id = null,
                initialType = TransactionType.INCOME.name,
                fromAccountId = account.id,
            ),
        )
    }

    private fun openTransfer() {
        val accounts = _state.value.accounts
        val regular = accounts.filter { it.type != AccountType.CREDIT }
        val pair = if (regular.size >= 2) {
            val cash = regular.firstOrNull { it.name.trim().equals("cash", ignoreCase = true) }
            if (cash != null) {
                cash to regular.first { it.id != cash.id }
            } else {
                regular[0] to regular[1]
            }
        } else if (accounts.size >= 2) {
            accounts[0] to accounts[1]
        } else {
            null
        }
        appComposeNavigator.navigate(
            ExpenseManagerScreens.TransactionCreate(
                id = null,
                initialType = TransactionType.TRANSFER.name,
                fromAccountId = pair?.first?.id,
                toAccountId = pair?.second?.id,
            ),
        )
    }

    fun processAction(action: AccountListAction) {
        when (action) {
            AccountListAction.ClosePage -> closePage()
            AccountListAction.CreateAccount -> openCreateScreen(null)
            is AccountListAction.EditAccount -> openCreateScreen(action.accountUiModel)
            AccountListAction.OpenReOrder -> openAccountReOrderScreen()
            is AccountListAction.PayBill -> openPayCardBill(action.accountUiModel)
            is AccountListAction.AddMoney -> openAddMoney(action.accountUiModel)
            AccountListAction.TransferMoney -> openTransfer()
        }
    }
}
