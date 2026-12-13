package com.darshanmakwana.expensemanager.feature.dashboard

import com.darshanmakwana.expensemanager.core.model.DashboardSection
import com.darshanmakwana.expensemanager.core.model.DashboardSection.ACCOUNTS
import com.darshanmakwana.expensemanager.core.model.DashboardSection.BUDGETS
import com.darshanmakwana.expensemanager.core.model.DashboardSection.CATEGORIES
import com.darshanmakwana.expensemanager.core.model.DashboardSection.DEBTS
import com.darshanmakwana.expensemanager.core.model.DashboardSection.SUMMARY
import com.darshanmakwana.expensemanager.core.model.DashboardSection.TRANSACTIONS
import com.darshanmakwana.expensemanager.core.model.DashboardSection.UPCOMING
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DashboardSectionOrderTest {

    @Test
    fun `nothing saved gives the default order without categories, budgets, or upcoming`() {
        assertThat(DashboardSection.fromStored(null)).isEqualTo(DashboardSection.DEFAULT_ORDER)
        assertThat(DashboardSection.fromStored(emptyList())).isEqualTo(DashboardSection.DEFAULT_ORDER)
        assertThat(DashboardSection.DEFAULT_ORDER).doesNotContain(CATEGORIES)
        assertThat(DashboardSection.DEFAULT_ORDER).doesNotContain(BUDGETS)
        assertThat(DashboardSection.DEFAULT_ORDER).doesNotContain(UPCOMING)
    }

    @Test
    fun `a saved order is kept without categories, budgets, or upcoming`() {
        val saved = listOf(DEBTS, TRANSACTIONS, SUMMARY, ACCOUNTS)

        assertThat(DashboardSection.fromStored((saved + CATEGORIES + BUDGETS + UPCOMING).map { it.name })).isEqualTo(saved)
    }

    @Test
    fun `unknown and duplicate names are dropped and missing sections are added at the end`() {
        // Saved by an older version with duplicate entries and sections since removed.
        val stored = listOf("UPCOMING", "OLD_SECTION", "CATEGORIES", "BUDGETS", "SUMMARY", "SUMMARY")

        assertThat(DashboardSection.fromStored(stored))
            .containsExactly(SUMMARY, ACCOUNTS, TRANSACTIONS, DEBTS)
            .inOrder()
    }

    @Test
    fun `an order saved before debts could be moved puts debts last`() {
        val saved = listOf(TRANSACTIONS, SUMMARY, ACCOUNTS)

        assertThat(DashboardSection.fromStored(saved.map { it.name })).isEqualTo(saved + DEBTS)
    }
}
