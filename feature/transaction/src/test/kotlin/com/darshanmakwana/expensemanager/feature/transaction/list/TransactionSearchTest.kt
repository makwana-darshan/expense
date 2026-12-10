package com.darshanmakwana.expensemanager.feature.transaction.list

import com.darshanmakwana.expensemanager.core.model.Amount
import com.darshanmakwana.expensemanager.core.model.Category
import com.darshanmakwana.expensemanager.core.testing.FAKE_ACCOUNT
import com.darshanmakwana.expensemanager.core.testing.FAKE_CATEGORY
import com.darshanmakwana.expensemanager.core.testing.FAKE_EXPENSE_TRANSACTION
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Search on the transaction list matches the title, account names, and the amount as shown or
 * as a plain number (categories are removed and no longer matched).
 */
class TransactionSearchTest {

    private val food = FAKE_CATEGORY.copy(name = "Food")
    private val bank = FAKE_ACCOUNT.copy(name = "HDFC Bank")
    private val transaction = FAKE_EXPENSE_TRANSACTION.copy(
        notes = "Lunch with team",
        category = food,
        fromAccount = bank,
    )
    private val hindiName: (Category) -> String = { if (it.name == "Food") "खाना" else it.name }

    @Test
    fun matchesTitleCaseInsensitively() {
        assertThat(transaction.matches("lunch")).isTrue()
        assertThat(transaction.matches("TEAM")).isTrue()
    }

    @Test
    fun matchesAccountNameCaseInsensitively() {
        assertThat(transaction.matches("hdfc")).isTrue()
    }

    @Test
    fun doesNotMatchHiddenCategoryName() {
        assertThat(transaction.matches("खाना", hindiName)).isFalse()
        assertThat(transaction.matches("food", hindiName)).isFalse()
    }

    @Test
    fun unrelatedTextDoesNotMatch() {
        assertThat(transaction.matches("किराया", hindiName)).isFalse()
    }

    // ₹1,200.50 as the list shows it.
    private val rent = FAKE_EXPENSE_TRANSACTION.copy(notes = "Rent", amount = Amount(1200.5))
    private val shown = "₹1,200.50"

    @Test
    fun matchesTheAmountAsShown() {
        assertThat(rent.matches("1,200", formattedAmount = shown)).isTrue()
        assertThat(rent.matches("₹1,200.50", formattedAmount = shown)).isTrue()
    }

    @Test
    fun matchesTheAmountAsAPlainNumber() {
        assertThat(rent.matches("1200")).isTrue()
        assertThat(rent.matches("1200.5")).isTrue()
    }

    @Test
    fun aWholeAmountMatchesWithoutDecimals() {
        assertThat(FAKE_EXPENSE_TRANSACTION.copy(notes = "").matches("200")).isTrue()
    }

    @Test
    fun aDifferentAmountDoesNotMatch() {
        assertThat(rent.matches("1300", formattedAmount = shown)).isFalse()
    }
}
