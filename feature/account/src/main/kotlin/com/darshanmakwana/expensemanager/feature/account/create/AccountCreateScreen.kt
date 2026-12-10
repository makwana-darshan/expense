package com.darshanmakwana.expensemanager.feature.account.create

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darshanmakwana.expensemanager.core.designsystem.components.IconAndColorComponent
import com.darshanmakwana.expensemanager.core.designsystem.em.EmAmountField
import com.darshanmakwana.expensemanager.core.designsystem.em.EmBottomActionBar
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButton
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButtonSize
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButtonVariant
import com.darshanmakwana.expensemanager.core.designsystem.em.EmCard
import com.darshanmakwana.expensemanager.core.designsystem.em.EmConfirm
import com.darshanmakwana.expensemanager.core.designsystem.em.EmDeleteConfirm
import com.darshanmakwana.expensemanager.core.designsystem.em.EmIcon
import com.darshanmakwana.expensemanager.core.designsystem.em.EmIconButton
import com.darshanmakwana.expensemanager.core.designsystem.em.EmPreviews
import com.darshanmakwana.expensemanager.core.designsystem.em.EmScaffold
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSection
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.darshanmakwana.expensemanager.core.designsystem.em.EmText
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextField
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextRole
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTopBar
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.darshanmakwana.expensemanager.core.designsystem.em.emColorOf
import com.darshanmakwana.expensemanager.core.designsystem.resources.Res
import com.darshanmakwana.expensemanager.core.designsystem.resources.ok
import com.darshanmakwana.expensemanager.core.designsystem.theme.EmTheme
import com.darshanmakwana.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.darshanmakwana.expensemanager.core.designsystem.theme.tint
import com.darshanmakwana.expensemanager.core.designsystem.ui.utils.rememberImagePickerActions
import com.darshanmakwana.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.darshanmakwana.expensemanager.core.model.AccountType
import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.model.TextFieldValue
import com.darshanmakwana.expensemanager.feature.account.R
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AccountCreateScreen(
    viewModel: AccountCreateViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { EmSnackbarHostState() }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    ObserveAsEvents(viewModel.errorMessage) { messageRes ->
        coroutineScope.launch { snackbarHostState.showSnackbar(context.getString(messageRes)) }
    }

    val imagePicker = rememberImagePickerActions(
        createCaptureUri = viewModel::createImageCaptureUri,
        onImagePicked = { viewModel.processAction(AccountCreateAction.ImagePicked(it)) },
    )

    AccountCreateScaffoldView(
        state = state,
        onAction = viewModel::processAction,
        onCaptureRequested = imagePicker.onCaptureRequested,
        onGalleryRequested = imagePicker.onGalleryRequested,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
private fun AccountCreateScaffoldView(
    state: AccountCreateState,
    onAction: (AccountCreateAction) -> Unit,
    onCaptureRequested: () -> Unit = {},
    onGalleryRequested: () -> Unit = {},
    snackbarHostState: EmSnackbarHostState = remember { EmSnackbarHostState() },
) {
    if (state.showDeleteDialog) {
        val impact = state.deleteImpact
        if (impact?.isLastAccount == true) {
            EmConfirm(
                title = stringResource(R.string.account_delete_last_title),
                message = stringResource(R.string.account_delete_last_message),
                confirmText = stringResource(Res.string.ok),
                onConfirm = { onAction.invoke(AccountCreateAction.DismissDeleteDialog) },
                onDismiss = { onAction.invoke(AccountCreateAction.DismissDeleteDialog) },
            )
        } else {
            EmDeleteConfirm(
                onConfirm = { onAction.invoke(AccountCreateAction.Delete) },
                onDismiss = { onAction.invoke(AccountCreateAction.DismissDeleteDialog) },
                message = when {
                    impact == null -> null

                    impact.transactionCount > 0 -> pluralStringResource(
                        R.plurals.account_delete_message_with_transactions,
                        impact.transactionCount,
                        impact.transactionCount,
                    )

                    else -> stringResource(R.string.account_delete_message_no_transactions)
                },
            )
        }
    }

    EmScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = {
                    onAction.invoke(AccountCreateAction.ClosePage)
                },
                title = if (state.showDeleteButton) {
                    stringResource(R.string.edit_account)
                } else {
                    stringResource(R.string.create_account)
                },
                actions = {
                    if (state.showDeleteButton) {
                        EmIconButton(
                            icon = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.delete),
                            onClick = { onAction.invoke(AccountCreateAction.ShowDeleteDialog) },
                            tint = EmTheme.colors.scheme.error,
                        )
                    }
                },
            )
        },
        bottomBar = {
            EmBottomActionBar(
                primaryText = stringResource(R.string.save),
                onPrimaryClick = { onAction.invoke(AccountCreateAction.Save) },
                primaryIcon = Icons.Default.Done,
            )
        },
    ) { innerPadding ->
        AccountCreateScreen(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            name = state.name,
            amount = state.amount,
            type = state.type,
            color = state.color,
            icon = state.icon,
            creditLimit = state.creditLimit,
            totalAmount = state.totalAmount,
            totalAmountBackgroundColor = state.totalAmountBackgroundColor,
            customImagePath = state.customImagePath,
            canPayBill = state.showDeleteButton && state.type.value == AccountType.CREDIT,
            onPayBill = { onAction.invoke(AccountCreateAction.PayBill) },
            onCaptureRequested = onCaptureRequested,
            onGalleryRequested = onGalleryRequested,
            onRemoveImage = { onAction.invoke(AccountCreateAction.RemoveImage) },
        )
    }
}

@Composable
private fun AccountCreateScreen(
    modifier: Modifier = Modifier,
    name: TextFieldValue<String>,
    amount: TextFieldValue<String>,
    type: TextFieldValue<AccountType>,
    color: TextFieldValue<String>,
    icon: TextFieldValue<String>,
    creditLimit: TextFieldValue<String>,
    totalAmount: String,
    totalAmountBackgroundColor: Int,
    customImagePath: String? = null,
    canPayBill: Boolean = false,
    onPayBill: () -> Unit = {},
    onCaptureRequested: () -> Unit = {},
    onGalleryRequested: () -> Unit = {},
    onRemoveImage: () -> Unit = {},
) {
    Column(
        modifier = modifier.padding(horizontal = EmTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
    ) {
        EmSection(
            title = stringResource(R.string.account_type),
            modifier = Modifier.padding(top = EmTheme.spacing.sm),
        ) {
            EmCard {
                Column(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                ) {
                    AccountTypeSelectionView(
                        modifier = Modifier.fillMaxWidth(),
                        selectedAccountType = type.value,
                        onAccountTypeChange = type.onValueChange!!,
                    )
                }
            }
        }

        // Details
        EmSection(title = stringResource(R.string.details)) {
            EmCard {
                Column(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.xs),
                ) {
                    EmTextField(
                        value = name.value,
                        onValueChange = { name.onValueChange?.invoke(it) },
                        label = stringResource(id = R.string.account_name),
                        modifier = Modifier.fillMaxWidth(),
                        isError = name.valueError,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        supportingText = if (name.valueError) stringResource(id = R.string.account_name_error) else null,
                        selectAllOnFocus = true,
                    )
                    BalanceSectionContent(
                        amount = amount,
                        type = type,
                        creditLimit = creditLimit,
                        totalAmount = totalAmount,
                        totalAmountBackgroundColor = totalAmountBackgroundColor,
                    )
                }
            }
        }

        if (canPayBill) {
            EmButton(
                text = stringResource(R.string.pay_credit_card_bill),
                onClick = onPayBill,
                variant = EmButtonVariant.Secondary,
                size = EmButtonSize.Large,
                leadingIcon = Icons.Rounded.CreditCard,
            )
        }

        EmSection(title = stringResource(R.string.appearance)) {
            EmCard {
                Column(
                    modifier = Modifier.padding(EmTheme.spacing.lg),
                ) {
                    IconAndColorComponent(
                        modifier = Modifier.fillMaxWidth(),
                        selectedColor = color.value,
                        selectedIcon = icon.value,
                        onColorSelection = color.onValueChange,
                        onIconSelection = icon.onValueChange,
                        customImagePath = customImagePath,
                        onCaptureRequested = onCaptureRequested,
                        onGalleryRequested = onGalleryRequested,
                        onRemoveImage = onRemoveImage,
                    )
                }
            }
        }

        // FAB clearance
        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun ColumnScope.BalanceSectionContent(
    amount: TextFieldValue<String>,
    type: TextFieldValue<AccountType>,
    creditLimit: TextFieldValue<String>,
    totalAmount: String,
    totalAmountBackgroundColor: Int,
) {
    EmAmountField(
        value = amount.value,
        onValueChange = { amount.onValueChange?.invoke(it) },
        label = stringResource(id = R.string.current_balance),
        modifier = Modifier.fillMaxWidth(),
        isError = amount.valueError,
        errorMessage = stringResource(id = R.string.current_balance_error),
        imeAction = ImeAction.Next,
    )

    // Credit limit — only for credit accounts
    AnimatedVisibility(
        visible = type.value == AccountType.CREDIT,
        enter = fadeIn(tween(200)) + expandVertically(tween(250)),
        exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
    ) {
        EmAmountField(
            value = creditLimit.value,
            onValueChange = { creditLimit.onValueChange?.invoke(it) },
            label = stringResource(id = R.string.credit_limit),
            modifier = Modifier.fillMaxWidth(),
            isError = creditLimit.valueError,
            errorMessage = stringResource(id = R.string.credit_limit_error),
            imeAction = ImeAction.Done,
        )
    }

    // Available balance summary
    AnimatedVisibility(
        visible = totalAmount.isNotBlank(),
        enter = fadeIn(tween(200)) + expandVertically(tween(250)),
        exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = EmTheme.spacing.md)
                .clip(EmTheme.shapes.md)
                .background(emColorOf(totalAmountBackgroundColor).tint()),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EmIcon(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    size = EmTheme.icons.md,
                    tint = emColorOf(totalAmountBackgroundColor),
                )
                Spacer(modifier = Modifier.width(EmTheme.spacing.md))
                EmText(
                    text = stringResource(id = R.string.available_balance),
                    modifier = Modifier.weight(1f),
                )
                EmText(
                    text = totalAmount,
                    role = EmTextRole.SectionTitle,
                    color = emColorOf(totalAmountBackgroundColor),
                )
            }
        }
    }
}

@EmPreviews
@Composable
private fun AccountCreateStatePreview() {
    val nameField = TextFieldValue(
        value = "",
        valueError = false,
        onValueChange = { },
    )
    val selectedColorField = TextFieldValue(
        value = "#000000",
        valueError = false,
        onValueChange = { },
    )
    val selectedIconField = TextFieldValue(
        value = "account_balance_wallet",
        valueError = false,
        onValueChange = { },
    )
    val accountField = TextFieldValue(
        value = AccountType.CREDIT,
        valueError = false,
        onValueChange = { },
    )
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AccountCreateScaffoldView(
            state = AccountCreateState(
                name = nameField,
                type = accountField,
                color = selectedColorField,
                icon = selectedIconField,
                creditLimit = nameField,
                currency = Currency("$", ""),
                totalAmount = "$ 0.0",
                totalAmountBackgroundColor = com.darshanmakwana.expensemanager.core.common.R.color.green_500,
                amount = nameField,
                showDeleteButton = false,
                showDeleteDialog = false,
            ),
            onAction = {},
        )
    }
}
