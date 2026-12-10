package com.darshanmakwana.expensemanager.core.data.repository.export

import com.darshanmakwana.expensemanager.core.model.ExportData
import com.darshanmakwana.expensemanager.core.model.ExportFileType
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.model.Transaction

interface ExportStrategy {

    fun getFileType(): ExportFileType

    fun export(uri: String?, transactions: List<Transaction>): Resource<ExportData>
}
