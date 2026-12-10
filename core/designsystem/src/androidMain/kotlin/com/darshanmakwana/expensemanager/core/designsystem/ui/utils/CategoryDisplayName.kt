package com.darshanmakwana.expensemanager.core.designsystem.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.darshanmakwana.expensemanager.core.common.utils.defaultCategoryTitleRes
import com.darshanmakwana.expensemanager.core.designsystem.resources.Res
import com.darshanmakwana.expensemanager.core.designsystem.resources.expense
import com.darshanmakwana.expensemanager.core.designsystem.resources.income
import com.darshanmakwana.expensemanager.core.designsystem.resources.transfer
import com.darshanmakwana.expensemanager.core.model.Category
import com.darshanmakwana.expensemanager.core.model.PieChartData
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.model.TransactionUiItem
import org.jetbrains.compose.resources.stringResource as composeStringResource

/*
 * The one way to show a category's name. Built-in categories (with a defaultKey) are shown in the
 * app's language; user-created ones show their stored name exactly as typed. When the UI moves to
 * Compose Multiplatform resources, only these functions change.
 */

@Composable
fun Category.displayName(): String = categoryName(defaultKey, name)

@Composable
fun TransactionUiItem.categoryDisplayName(): String = categoryName(categoryDefaultKey, categoryName)

@Composable
fun TransactionUiItem.displayTitle(): String {
    val trimmed = notes?.trim().orEmpty()
    if (trimmed.isNotEmpty()) return trimmed
    return when (transactionType) {
        TransactionType.INCOME -> composeStringResource(Res.string.income)
        TransactionType.EXPENSE -> composeStringResource(Res.string.expense)
        TransactionType.TRANSFER -> composeStringResource(Res.string.transfer)
    }
}

@Composable
fun PieChartData.displayName(): String = categoryName(categoryDefaultKey, name)

@Composable
private fun categoryName(defaultKey: String?, name: String): String = defaultCategoryTitleRes(defaultKey)?.let { stringResource(it) } ?: name
