package com.darshanmakwana.expensemanager.core.domain.usecase.settings

import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.OnboardingRules
import com.darshanmakwana.expensemanager.core.model.DashboardSection
import com.darshanmakwana.expensemanager.core.model.OnboardingGoal
import com.darshanmakwana.expensemanager.core.model.OnboardingStep
import com.darshanmakwana.expensemanager.core.model.SetupChecklist
import com.darshanmakwana.expensemanager.core.model.SetupTask
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingRulesTest {

    @Test
    fun notificationStepOnlyWhenThereIsSomethingToAsk() {
        assertEquals(OnboardingStep.entries.toList(), OnboardingRules.steps(canAskForNotifications = true))
        assertFalse(OnboardingStep.NOTIFICATIONS in OnboardingRules.steps(canAskForNotifications = false))
    }

    @Test
    fun noGoalsGivesTheDefaultChecklist() {
        assertEquals(
            listOf(SetupTask.FIRST_TRANSACTION, SetupTask.BUDGET, SetupTask.REMINDER),
            OnboardingRules.checklist(emptySet(), notificationsAllowed = false, canAddWidget = true),
        )
    }

    @Test
    fun checklistIsCappedAndStartsWithTheFirstExpense() {
        val tasks = OnboardingRules.checklist(
            OnboardingGoal.entries.toSet(),
            notificationsAllowed = false,
            canAddWidget = true,
        )
        assertEquals(
            listOf(SetupTask.FIRST_TRANSACTION, SetupTask.BUDGET, SetupTask.BILL, SetupTask.DEBT),
            tasks,
        )
    }

    @Test
    fun trackGoalAddsTheWidgetOnlyWhenSupported() {
        val goals = setOf(OnboardingGoal.TRACK)
        assertEquals(
            listOf(SetupTask.FIRST_TRANSACTION, SetupTask.WIDGET),
            OnboardingRules.checklist(goals, notificationsAllowed = true, canAddWidget = true),
        )
        assertEquals(
            listOf(SetupTask.FIRST_TRANSACTION),
            OnboardingRules.checklist(goals, notificationsAllowed = true, canAddWidget = false),
        )
    }

    @Test
    fun goalSectionsFollowTheSummary() {
        val order = OnboardingRules.homeOrder(setOf(OnboardingGoal.DEBTS, OnboardingGoal.TRACK))
        assertEquals(
            listOf(DashboardSection.SUMMARY, DashboardSection.TRANSACTIONS, DashboardSection.DEBTS),
            order.take(3),
        )
        assertEquals(DashboardSection.DEFAULT_ORDER.toSet(), order.toSet())
        assertEquals(DashboardSection.DEFAULT_ORDER.size, order.size)
        assertEquals(DashboardSection.DEFAULT_ORDER, OnboardingRules.homeOrder(setOf(OnboardingGoal.BILLS)))
        assertEquals(DashboardSection.DEFAULT_ORDER, OnboardingRules.homeOrder(setOf(OnboardingGoal.BACKUP)))
    }

    @Test
    fun checklistHidesWhenClosedDoneOrOld() {
        val day = 24L * 60 * 60 * 1000
        val checklist = SetupChecklist(tasks = listOf(SetupTask.FIRST_TRANSACTION), startedAt = 0)
        assertTrue(OnboardingRules.isChecklistVisible(checklist, now = 13 * day))
        assertFalse(OnboardingRules.isChecklistVisible(checklist, now = 14 * day))
        assertFalse(OnboardingRules.isChecklistVisible(checklist.copy(isDismissed = true), now = 0))
        assertFalse(OnboardingRules.isChecklistVisible(checklist.copy(isCompleted = true), now = 0))
    }
}
