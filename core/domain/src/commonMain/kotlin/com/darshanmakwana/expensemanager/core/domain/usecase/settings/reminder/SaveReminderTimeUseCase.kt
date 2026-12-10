package com.darshanmakwana.expensemanager.core.domain.usecase.settings.reminder

import com.darshanmakwana.expensemanager.core.model.ReminderTimeState
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.ReminderTimeRepository

class SaveReminderTimeUseCase(
    private val repository: ReminderTimeRepository,
) {
    suspend operator fun invoke(reminderTimeState: ReminderTimeState): Resource<Boolean> = Resource.Success(repository.saveReminderTime(reminderTimeState))
}
