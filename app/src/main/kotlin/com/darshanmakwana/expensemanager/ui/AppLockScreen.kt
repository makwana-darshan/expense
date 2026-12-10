package com.darshanmakwana.expensemanager.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.darshanmakwana.expensemanager.R
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButton
import com.darshanmakwana.expensemanager.core.designsystem.em.EmIcon
import com.darshanmakwana.expensemanager.core.designsystem.em.EmPinDots
import com.darshanmakwana.expensemanager.core.designsystem.em.EmPinPad
import com.darshanmakwana.expensemanager.core.designsystem.em.EmText
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextColor
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextRole
import com.darshanmakwana.expensemanager.core.designsystem.theme.EmTheme

@Composable
fun AppLockScreen(
    isPinSet: Boolean,
    enteredPin: String,
    isPinError: Boolean,
    showBiometricButton: Boolean,
    onDigitClick: (Char) -> Unit,
    onBackspaceClick: () -> Unit,
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().background(EmTheme.colors.scheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(EmTheme.spacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            EmIcon(
                icon = Icons.Outlined.Lock,
                contentDescription = null,
                size = EmTheme.icons.hero,
                tint = EmTheme.colors.scheme.primary,
            )

            Spacer(modifier = Modifier.height(EmTheme.spacing.xl))

            EmText(
                text = stringResource(id = R.string.app_name),
                role = EmTextRole.Display,
            )

            Spacer(modifier = Modifier.height(EmTheme.spacing.sm))

            EmText(
                text = stringResource(
                    id = if (isPinSet) {
                        R.string.app_lock_pin_description
                    } else {
                        R.string.app_lock_description
                    },
                ),
                color = EmTextColor.Supporting,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(EmTheme.spacing.xxl))

            if (isPinSet) {
                EmPinDots(
                    pinLength = 4,
                    enteredCount = enteredPin.length,
                    isError = isPinError,
                )

                Spacer(modifier = Modifier.height(EmTheme.spacing.md))

                if (isPinError) {
                    EmText(
                        text = stringResource(id = R.string.app_lock_pin_incorrect),
                        role = EmTextRole.Supporting,
                        color = EmTextColor.Error,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
                }

                Spacer(modifier = Modifier.height(EmTheme.spacing.lg))

                EmPinPad(
                    onDigitClick = onDigitClick,
                    onBackspaceClick = onBackspaceClick,
                    onBiometricClick = if (showBiometricButton) onUnlockClick else null,
                    backspaceContentDescription = stringResource(id = R.string.a11y_pin_backspace),
                    biometricContentDescription = stringResource(id = R.string.a11y_pin_biometric),
                )
            } else {
                Spacer(modifier = Modifier.height(EmTheme.spacing.md))

                EmButton(
                    text = stringResource(id = R.string.app_lock_unlock),
                    onClick = onUnlockClick,
                    leadingIcon = Icons.Outlined.Fingerprint,
                )
            }
        }
    }
}
