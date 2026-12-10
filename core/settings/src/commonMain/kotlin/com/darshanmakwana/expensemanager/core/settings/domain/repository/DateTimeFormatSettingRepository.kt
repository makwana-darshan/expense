package com.darshanmakwana.expensemanager.core.settings.domain.repository

import com.darshanmakwana.expensemanager.core.settings.domain.model.DateFormatType
import com.darshanmakwana.expensemanager.core.settings.domain.model.DateTimeFormat
import com.darshanmakwana.expensemanager.core.settings.domain.model.TimeFormatType
import kotlinx.coroutines.flow.Flow

interface DateTimeFormatSettingRepository {

    fun getDateTimeFormat(): Flow<DateTimeFormat>

    suspend fun saveDateFormat(type: DateFormatType)

    suspend fun saveTimeFormat(type: TimeFormatType)
}
