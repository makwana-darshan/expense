package com.darshanmakwana.expensemanager.core.designsystem.em

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import com.darshanmakwana.expensemanager.core.designsystem.theme.EmTheme
import com.darshanmakwana.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme

@EmPreviews
@Composable
private fun EmPinPadPreview() {
    ExpenseManagerPreviewTheme {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.xl),
        ) {
            EmPinDots(pinLength = 4, enteredCount = 2)
            EmPinPad(
                onDigitClick = {},
                onBackspaceClick = {},
                onBiometricClick = {},
            )
        }
    }
}
