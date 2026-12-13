package com.darshanmakwana.expensemanager.feature.settings.advanced

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Reorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darshanmakwana.expensemanager.core.designsystem.em.EmBottomSheet
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButton
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButtonSize
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButtonVariant
import com.darshanmakwana.expensemanager.core.designsystem.em.EmCard
import com.darshanmakwana.expensemanager.core.designsystem.em.EmDivider
import com.darshanmakwana.expensemanager.core.designsystem.em.EmModalSheet
import com.darshanmakwana.expensemanager.core.designsystem.em.EmScaffold
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSection
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSettingItem
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSettingTrailing
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextField
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTopBar
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.darshanmakwana.expensemanager.core.designsystem.resources.Res as DesignRes
import com.darshanmakwana.expensemanager.core.designsystem.resources.cancel
import com.darshanmakwana.expensemanager.core.designsystem.theme.EmTheme
import com.darshanmakwana.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.darshanmakwana.expensemanager.core.model.LandingPage
import com.darshanmakwana.expensemanager.feature.filter.datefilter.DateFilterSelectionView
import com.darshanmakwana.expensemanager.feature.settings.R
import com.darshanmakwana.expensemanager.feature.settings.SelectionSettingItem
import com.darshanmakwana.expensemanager.feature.settings.labelResId
import org.jetbrains.compose.resources.stringResource as composeStringResource
import org.koin.compose.viewmodel.koinViewModel

// Settings → More → Preferences: defaults for new entries, Home, and the rare set-once items.
@Composable
fun AdvancedSettingsScreen(
    viewModel: AdvancedSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    AdvancedSettingsScaffoldView(
        state = state,
        onAction = viewModel::processAction,
    )
}

@Composable
private fun AdvancedSettingsScaffoldView(
    state: AdvancedSettingState,
    onAction: (AdvancedSettingAction) -> Unit,
) {
    if (state.showDateFilter) {
        EmModalSheet(
            onDismissRequest = {
                onAction.invoke(AdvancedSettingAction.DismissDateFilterDialog)
            },
        ) {
            DateFilterSelectionView(
                onComplete = {
                    onAction.invoke(AdvancedSettingAction.DismissDateFilterDialog)
                },
            )
        }
    }

    if (state.showNameSheet) {
        EmBottomSheet(
            onDismissRequest = { onAction.invoke(AdvancedSettingAction.DismissNameEditor) },
            title = stringResource(id = R.string.user_name_setting),
            actions = {
                EmButton(
                    text = composeStringResource(DesignRes.string.cancel),
                    onClick = { onAction.invoke(AdvancedSettingAction.DismissNameEditor) },
                    variant = EmButtonVariant.Secondary,
                    size = EmButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
                EmButton(
                    text = stringResource(id = R.string.user_name_save),
                    onClick = { onAction.invoke(AdvancedSettingAction.SaveUserName) },
                    size = EmButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                )
            },
        ) {
            EmTextField(
                value = state.nameInput,
                onValueChange = { onAction.invoke(AdvancedSettingAction.UpdateNameInput(it)) },
                label = stringResource(id = R.string.user_name_label),
                placeholder = stringResource(id = R.string.user_name_placeholder),
                leadingIcon = Icons.Outlined.Person,
                singleLine = true,
                selectAllOnFocus = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onAction.invoke(AdvancedSettingAction.SaveUserName) },
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    EmScaffold(
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = {
                    onAction.invoke(AdvancedSettingAction.ClosePage)
                },
                title = stringResource(R.string.preferences),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EmTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
        ) {
            Spacer(modifier = Modifier.height(0.dp))

            // New entries start from these.
            EmSection(title = stringResource(id = R.string.transaction_entry)) {
                EmCard {
                    state.selectedAccount?.takeIf { state.accounts.isNotEmpty() }?.let { selected ->
                        SelectionSettingItem(
                            label = stringResource(id = R.string.default_account),
                            selectedValue = selected.name,
                            icon = Icons.Outlined.AccountBalance,
                            items = state.accounts.map { it.name },
                            onItemSelected = { index ->
                                onAction.invoke(AdvancedSettingAction.SelectAccount(state.accounts[index]))
                            },
                        )
                    }
                    EmSettingItem(
                        icon = Icons.Outlined.Calculate,
                        title = stringResource(id = R.string.auto_open_calculator),
                        supporting = stringResource(id = R.string.auto_open_calculator_message),
                        trailing = EmSettingTrailing.Toggle(state.isAutoOpenCalculator, { onAction.invoke(AdvancedSettingAction.ToggleAutoOpenCalculator) }),
                    )
                }
            }

            EmSection(title = stringResource(id = R.string.landing_home)) {
                EmCard {
                    EmSettingItem(
                        icon = Icons.Outlined.Person,
                        title = stringResource(id = R.string.user_name_setting),
                        trailing = EmSettingTrailing.valueOrChevron(
                            state.userName?.takeIf { it.isNotBlank() }
                                ?: stringResource(id = R.string.user_name_not_set),
                        ),
                        onClick = { onAction.invoke(AdvancedSettingAction.OpenNameEditor) },
                    )
                    EmDivider()
                    val landingPages = LandingPage.entries.filter {
                        it != LandingPage.CATEGORIES && it != LandingPage.ANALYSIS
                    }
                    val effectiveLandingPage = if (
                        state.landingPage == LandingPage.CATEGORIES ||
                        state.landingPage == LandingPage.ANALYSIS
                    ) {
                        LandingPage.HOME
                    } else {
                        state.landingPage
                    }
                    SelectionSettingItem(
                        label = stringResource(id = R.string.landing_page),
                        selectedValue = stringResource(id = effectiveLandingPage.labelResId),
                        icon = Icons.Outlined.Home,
                        items = landingPages.map { stringResource(id = it.labelResId) },
                        onItemSelected = { index ->
                            onAction.invoke(AdvancedSettingAction.SelectLandingPage(landingPages[index]))
                        },
                    )
                    EmSettingItem(
                        icon = Icons.Outlined.DashboardCustomize,
                        title = stringResource(id = R.string.compact_summary),
                        supporting = stringResource(id = R.string.compact_summary_message),
                        trailing = EmSettingTrailing.Toggle(state.isCompactSummary, { onAction.invoke(AdvancedSettingAction.ToggleCompactSummary) }),
                    )
                }
            }

            EmSection(title = stringResource(id = R.string.others)) {
                EmCard {
                    EmSettingItem(
                        icon = Icons.Outlined.FilterAlt,
                        title = stringResource(id = R.string.filter),
                        supporting = stringResource(id = R.string.filter_message),
                        onClick = { onAction.invoke(AdvancedSettingAction.ShowDateFilterDialog) },
                    )
                    EmDivider()
                    EmSettingItem(
                        icon = Icons.Outlined.Reorder,
                        title = stringResource(id = R.string.accounts_re_order),
                        supporting = stringResource(id = R.string.accounts_re_order_message),
                        onClick = { onAction.invoke(AdvancedSettingAction.OpenAccountReOrder) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
        }
    }
}

@Preview
@Composable
fun AdvancedSettingsPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AdvancedSettingsScaffoldView(
            state = AdvancedSettingState(showDateFilter = false),
            onAction = {},
        )
    }
}
