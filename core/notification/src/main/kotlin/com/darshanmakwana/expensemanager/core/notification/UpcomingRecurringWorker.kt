package com.darshanmakwana.expensemanager.core.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.darshanmakwana.expensemanager.core.domain.usecase.recurring.GetRecurringTransactionsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.recurring.rulesAddedOn
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.foundation.toLocalDateIn
import com.darshanmakwana.expensemanager.core.model.RecurringTransaction
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.repository.AnalyticsEvents
import com.darshanmakwana.expensemanager.core.repository.AnalyticsParams
import com.darshanmakwana.expensemanager.core.repository.AnalyticsRepository
import com.darshanmakwana.expensemanager.core.repository.ReminderTimeRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus

/**
 * Runs at [UPCOMING_ALERT_HOUR] each evening: if any weekly, monthly or yearly recurring entry is added
 * tomorrow, shows one heads-up ("Tomorrow: Rent", "₹15,000 will be added automatically"), or a
 * list when there are several. Then schedules tomorrow evening's run. Stays quiet when the user
 * switched "Upcoming payment alerts" off, and never notifies twice on the same evening.
 */
class UpcomingRecurringWorker(
    private val context: Context,
    workerParams: WorkerParameters,
    private val getRecurringTransactionsUseCase: GetRecurringTransactionsUseCase,
    private val getCurrencyUseCase: GetCurrencyUseCase,
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase,
    private val reminderTimeRepository: ReminderTimeRepository,
    private val notificationScheduler: NotificationScheduler,
    private val analyticsRepository: AnalyticsRepository,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        if (!reminderTimeRepository.isUpcomingAlertOn().first()) return Result.success()
        try {
            val today = Clock.System.now().toLocalDateIn()
            val todayEpochDay = today.toEpochDays().toLong()
            if (reminderTimeRepository.getLastUpcomingAlertDay().first() != todayEpochDay) {
                val tomorrow = rulesAddedOn(getRecurringTransactionsUseCase().first(), today.plus(1, DateTimeUnit.DAY))
                if (tomorrow.isNotEmpty()) {
                    notifyAbout(tomorrow)
                    reminderTimeRepository.setLastUpcomingAlertDay(todayEpochDay)
                    analyticsRepository.logEvent(
                        AnalyticsEvents.UPCOMING_ALERT_SHOWN,
                        mapOf(AnalyticsParams.COUNT to tomorrow.size.toString()),
                    )
                }
            }
        } finally {
            // Always line up tomorrow evening's check, even if this one failed.
            notificationScheduler.scheduleUpcomingAlert()
        }
        return Result.success()
    }

    private suspend fun notifyAbout(rules: List<RecurringTransaction>) {
        val currency = getCurrencyUseCase.invoke().first()
        fun amountOf(rule: RecurringTransaction): String {
            val formatted = getFormattedAmountUseCase.invoke(rule.amount, currency).amountString.orEmpty()
            return if (rule.type == TransactionType.INCOME) "+$formatted" else formatted
        }

        val single = rules.singleOrNull()
        if (single != null) {
            notificationScheduler.showUpcomingRecurringNotification(
                title = context.getString(R.string.upcoming_alert_title_one, nameOf(single)),
                lines = listOf(context.getString(R.string.upcoming_alert_body_one, amountOf(single))),
                summary = "",
            )
        } else {
            notificationScheduler.showUpcomingRecurringNotification(
                title = context.resources.getQuantityString(
                    R.plurals.upcoming_alert_title_many,
                    rules.size,
                    rules.size,
                ),
                lines = rules.map { context.getString(R.string.upcoming_alert_line, nameOf(it), amountOf(it)) },
                summary = context.getString(R.string.upcoming_alert_body_many),
            )
        }
    }

    /** The title ("Rent") when set, otherwise the account name. */
    private fun nameOf(rule: RecurringTransaction): String = rule.notes.ifBlank {
        rule.fromAccount?.name.orEmpty()
    }
}
