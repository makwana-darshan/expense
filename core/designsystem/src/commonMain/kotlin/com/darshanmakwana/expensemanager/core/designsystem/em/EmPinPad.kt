package com.darshanmakwana.expensemanager.core.designsystem.em

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.darshanmakwana.expensemanager.core.designsystem.theme.EmTheme

/**
 * Row of PIN entry indicators showing how many digits have been entered out of [pinLength].
 */
@Composable
fun EmPinDots(
    pinLength: Int,
    enteredCount: Int,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    val colors = EmTheme.colors.scheme
    val motion = EmTheme.motion

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pinLength) { index ->
            val filled = index < enteredCount
            val fillColor by animateColorAsState(
                targetValue = when {
                    isError -> colors.error
                    filled -> colors.primary
                    else -> Color.Transparent
                },
                animationSpec = tween(durationMillis = motion.shortMillis),
                label = "pinDotFill",
            )
            val borderColor by animateColorAsState(
                targetValue = when {
                    isError -> colors.error
                    filled -> colors.primary
                    else -> colors.outlineVariant
                },
                animationSpec = tween(durationMillis = motion.shortMillis),
                label = "pinDotBorder",
            )

            Box(
                modifier = Modifier
                    .size(DOT_SIZE.dp)
                    .clip(EmTheme.shapes.pill)
                    .background(fillColor)
                    .border(BorderStroke(DOT_BORDER.dp, borderColor), EmTheme.shapes.pill),
            )
        }
    }
}

/**
 * Shared 3x4 numeric PIN keypad with an optional biometric unlock button on the bottom-left
 * and a backspace button on the bottom-right.
 */
@Composable
fun EmPinPad(
    onDigitClick: (Char) -> Unit,
    onBackspaceClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBiometricClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    backspaceContentDescription: String? = null,
    biometricContentDescription: String? = null,
) {
    val spacing = EmTheme.spacing

    Column(
        modifier = modifier.widthIn(max = KEYPAD_MAX_WIDTH.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        PIN_ROWS.forEach { digits ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.xl),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                digits.forEach { digit ->
                    PinDigitKey(
                        digit = digit,
                        onClick = { onDigitClick(digit) },
                        enabled = enabled,
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.xl),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBiometricClick != null) {
                PinIconKey(
                    onClick = onBiometricClick,
                    enabled = enabled,
                    contentDescription = biometricContentDescription,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Fingerprint,
                        contentDescription = null,
                        tint = EmTheme.colors.scheme.primary,
                        modifier = Modifier.size(EmTheme.icons.lg),
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(KEY_SIZE.dp))
            }

            PinDigitKey(
                digit = '0',
                onClick = { onDigitClick('0') },
                enabled = enabled,
            )

            PinIconKey(
                onClick = onBackspaceClick,
                enabled = enabled,
                contentDescription = backspaceContentDescription,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = null,
                    tint = EmTheme.colors.scheme.onSurfaceVariant,
                    modifier = Modifier.size(EmTheme.icons.lg),
                )
            }
        }
    }
}

@Composable
private fun PinDigitKey(
    digit: Char,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(KEY_SIZE.dp),
        shape = EmTheme.shapes.pill,
        color = EmTheme.colors.scheme.surfaceContainerHigh,
        contentColor = EmTheme.colors.scheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit.toString(),
                style = EmTheme.type.screenTitle,
            )
        }
    }
}

@Composable
private fun PinIconKey(
    onClick: () -> Unit,
    enabled: Boolean,
    contentDescription: String?,
    icon: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(KEY_SIZE.dp)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
        shape = EmTheme.shapes.pill,
        color = Color.Transparent,
        contentColor = EmTheme.colors.scheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center) {
            icon()
        }
    }
}

private val PIN_ROWS = listOf(
    listOf('1', '2', '3'),
    listOf('4', '5', '6'),
    listOf('7', '8', '9'),
)

private const val DOT_SIZE = 16
private const val DOT_BORDER = 2
private const val KEY_SIZE = 68
private const val KEYPAD_MAX_WIDTH = 300
