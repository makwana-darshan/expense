package com.darshanmakwana.expensemanager.core.domain.usecase.settings.reminder

import com.darshanmakwana.expensemanager.core.model.ReminderTimeState
import com.darshanmakwana.expensemanager.core.repository.ReminderTimeRepository
import kotlinx.coroutines.flow.Flow

class GetReminderTimeUseCase(
    private val repository: ReminderTimeRepository,
) {
    operator fun invoke(): Flow<ReminderTimeState> = repository.getReminderTime()
}
