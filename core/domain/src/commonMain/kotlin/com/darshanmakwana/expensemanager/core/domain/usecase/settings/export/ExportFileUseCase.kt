package com.darshanmakwana.expensemanager.core.domain.usecase.settings.export

import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetExportTransactionsUseCase
import com.darshanmakwana.expensemanager.core.model.AccountUiModel
import com.darshanmakwana.expensemanager.core.model.DateRangeType
import com.darshanmakwana.expensemanager.core.model.ExportData
import com.darshanmakwana.expensemanager.core.model.ExportFileType
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.ExportRepository

class ExportFileUseCase(
    private val exportRepository: ExportRepository,
    private val getExportTransactionsUseCase: GetExportTransactionsUseCase,
) {

    suspend operator fun invoke(
        exportFileType: ExportFileType,
        uri: String?,
        dateRangeType: DateRangeType,
        accounts: List<AccountUiModel>,
        isAllAccountsSelected: Boolean,
    ): Resource<ExportData> = when (
        val transactions = getExportTransactionsUseCase.invoke(
            dateRangeType,
            accounts.map { it.id },
            isAllAccountsSelected,
        )
    ) {
        is Resource.Error -> {
            transactions
        }

        is Resource.Success -> {
            when (exportFileType) {
                ExportFileType.CSV -> {
                    exportRepository.createCsvFile(uri, transactions.data)
                }

                ExportFileType.PDF -> {
                    exportRepository.createPdfFile(uri, transactions.data)
                }
            }
        }
    }
}
