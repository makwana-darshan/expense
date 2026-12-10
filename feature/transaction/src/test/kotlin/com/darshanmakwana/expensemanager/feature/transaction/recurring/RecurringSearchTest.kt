package com.darshanmakwana.expensemanager.feature.transaction.recurring

import com.google.common.truth.Truth.assertThat
import com.darshanmakwana.expensemanager.core.model.Account
import com.darshanmakwana.expensemanager.core.model.AccountType
import com.darshanmakwana.expensemanager.core.model.Category
import com.darshanmakwana.expensemanager.core.model.CategoryType
import com.darshanmakwana.expensemanager.core.model.RecurringFrequency
import com.darshanmakwana.expensemanager.core.model.RecurringTransaction
import com.darshanmakwana.expensemanager.core.model.StoredIcon
import com.darshanmakwana.expensemanager.core.model.TransactionType
import kotlin.time.Clock
import org.junit.Test

class RecurringSearchTest {

    private val item = RecurringItemUi(
        rule = RecurringTransaction(
            id = "r",
            notes = "Netflix",
            categoryId = "c",
            fromAccountId = "a",
            toAccountId = null,
            type = TransactionType.EXPENSE,
            amount = 1200.0,
            frequency = RecurringFrequency.MONTHLY,
            startDate = Clock.System.now(),
            nextOccurrence = 1,
            nextDueDate = Clock.System.now(),
            createdOn = Clock.System.now(),
            updatedOn = Clock.System.now(),
            category = Category(
                id = "c",
                name = "Entertainment",
                type = CategoryType.EXPENSE,
                storedIcon = StoredIcon(name = "ic", backgroundColor = "#000000"),
                createdOn = Clock.System.now(),
                updatedOn = Clock.System.now(),
            ),
            fromAccount = Account(
                id = "a",
                name = "Credit Card",
                type = AccountType.CREDIT,
                storedIcon = StoredIcon(name = "ic", backgroundColor = "#000000"),
                createdOn = Clock.System.now(),
                updatedOn = Clock.System.now(),
            ),
        ),
        amount = "$1,200.00",
    )

    @Test
    fun `blank query matches everything`() {
        assertThat(item.matches("  ")).isTrue()
    }

    @Test
    fun `matches notes account and amount case-insensitively`() {
        assertThat(item.matches("netfl")).isTrue()
        assertThat(item.matches("credit")).isTrue()
        assertThat(item.matches("1,200")).isTrue()
        assertThat(item.matches("1200")).isTrue()
    }

    @Test
    fun `does not match hidden category or unrelated text`() {
        assertThat(item.matches("groceries")).isFalse()
        assertThat(item.matches("ENTERTAIN")).isFalse()
        assertThat(item.matches("मनोरंजन", translatedName)).isFalse()
    }

    // A built-in category is shown translated (e.g. in Hindi) but stores an English name.
    private val translatedName: (Category) -> String = { if (it.name == "Entertainment") "मनोरंजन" else it.name }
}
