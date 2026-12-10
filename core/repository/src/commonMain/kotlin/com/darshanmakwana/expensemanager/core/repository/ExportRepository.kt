package com.darshanmakwana.expensemanager.core.repository

import com.darshanmakwana.expensemanager.core.model.ExportData
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.model.Transaction

interface ExportRepository {

    suspend fun createCsvFile(uri: String?, transactions: List<Transaction>): Resource<ExportData>

    suspend fun createPdfFile(uri: String?, transactions: List<Transaction>): Resource<ExportData>
}
