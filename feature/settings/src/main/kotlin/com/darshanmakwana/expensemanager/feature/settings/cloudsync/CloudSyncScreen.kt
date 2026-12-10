package com.darshanmakwana.expensemanager.feature.settings.cloudsync

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.darshanmakwana.expensemanager.core.designsystem.em.EmBottomSheet
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButton
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButtonSize
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButtonVariant
import com.darshanmakwana.expensemanager.core.designsystem.em.EmCard
import com.darshanmakwana.expensemanager.core.designsystem.em.EmCardVariant
import com.darshanmakwana.expensemanager.core.designsystem.em.EmConfirm
import com.darshanmakwana.expensemanager.core.designsystem.em.EmDivider
import com.darshanmakwana.expensemanager.core.designsystem.em.EmIcon
import com.darshanmakwana.expensemanager.core.designsystem.em.EmIconButton
import com.darshanmakwana.expensemanager.core.designsystem.em.EmPreviews
import com.darshanmakwana.expensemanager.core.designsystem.em.EmProgress
import com.darshanmakwana.expensemanager.core.designsystem.em.EmScaffold
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSection
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSettingItem
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSettingTrailing
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.darshanmakwana.expensemanager.core.designsystem.em.EmText
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextColor
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextField
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextRole
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTopBar
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.darshanmakwana.expensemanager.core.designsystem.resources.Res as DesignRes
import com.darshanmakwana.expensemanager.core.designsystem.resources.cancel
import com.darshanmakwana.expensemanager.core.designsystem.theme.EmTheme
import com.darshanmakwana.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.darshanmakwana.expensemanager.core.designsystem.theme.tint
import com.darshanmakwana.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.darshanmakwana.expensemanager.core.model.CloudSyncState
import com.darshanmakwana.expensemanager.core.model.CloudSyncStatus
import com.darshanmakwana.expensemanager.core.model.CloudSyncUser
import com.darshanmakwana.expensemanager.feature.settings.R
import com.darshanmakwana.expensemanager.feature.settings.autobackup.CircleIcon
import com.darshanmakwana.expensemanager.feature.settings.autobackup.rememberBackupTimeFormatter
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource as composeStringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CloudSyncScreen(
    viewModel: CloudSyncViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { EmSnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val resources = LocalResources.current
    val webClientId = stringResource(R.string.cloud_sync_web_client_id)

    fun launchGoogleSignIn() {
        coroutineScope.launch {
            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val result = credentialManager.getCredential(
                    context = context,
                    request = request,
                )
                val credential = result.credential
                if ((credential is CustomCredential) &&
                    (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
                ) {
                    val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    viewModel.processAction(CloudSyncAction.GoogleIdTokenReceived(googleCredential.idToken))
                } else {
                    viewModel.processAction(CloudSyncAction.GoogleSignInFailed(null))
                }
            } catch (_: GetCredentialCancellationException) {
                viewModel.processAction(CloudSyncAction.GoogleSignInCancelled)
            } catch (_: NoCredentialException) {
                viewModel.processAction(CloudSyncAction.GoogleNoCredential)
            } catch (e: GetCredentialException) {
                Log.w(TAG, "Credential Manager sign-in failed", e)
                viewModel.processAction(CloudSyncAction.GoogleSignInFailed(e.errorMessage?.toString()))
            } catch (e: Exception) {
                Log.w(TAG, "Unexpected Google Sign-In failure", e)
                viewModel.processAction(CloudSyncAction.GoogleSignInFailed(e.message))
            }
        }
    }

    ObserveAsEvents(viewModel.event) { event ->
        when (event) {
            CloudSyncEvent.LaunchGoogleSignIn -> launchGoogleSignIn()

            is CloudSyncEvent.ShowMessageRes -> coroutineScope.launch {
                snackbarHostState.showSnackbar(resources.getString(event.messageResId))
            }

            is CloudSyncEvent.ShowMessageText -> coroutineScope.launch {
                snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    CloudSyncScreenScaffold(
        state = state,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::processAction,
    )
}

@Composable
private fun CloudSyncScreenScaffold(
    state: CloudSyncUiState,
    snackbarHostState: EmSnackbarHostState = remember { EmSnackbarHostState() },
    onAction: (CloudSyncAction) -> Unit,
) {
    if (state.showSignOutConfirm) {
        EmConfirm(
            title = stringResource(R.string.cloud_sync_sign_out_title),
            message = stringResource(R.string.cloud_sync_sign_out_message),
            confirmText = stringResource(R.string.cloud_sync_sign_out),
            onConfirm = { onAction(CloudSyncAction.ConfirmSignOut) },
            onDismiss = { onAction(CloudSyncAction.DismissSignOut) },
        )
    }

    if (state.showEmailSheet) {
        EmailAuthBottomSheet(
            state = state,
            onAction = onAction,
        )
    }

    EmScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            EmTopBar(
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = { onAction(CloudSyncAction.ClosePage) },
                title = stringResource(R.string.cloud_sync_title),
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

            val user = state.syncState.user
            if (user == null) {
                SignedOutCard(
                    isAuthenticating = state.isAuthenticating,
                    onAction = onAction,
                )
            } else {
                SignedInStatusCard(
                    syncState = state.syncState,
                    isSyncingManual = state.isSyncingManual,
                    onSyncNow = { onAction(CloudSyncAction.SyncNow) },
                )

                EmSection(title = stringResource(R.string.cloud_sync_options_section)) {
                    EmCard(variant = EmCardVariant.Filled) {
                        EmSettingItem(
                            icon = Icons.Outlined.CloudSync,
                            title = stringResource(R.string.cloud_sync_auto_sync_title),
                            supporting = stringResource(R.string.cloud_sync_auto_sync_subtitle),
                            trailing = EmSettingTrailing.Toggle(
                                checked = state.syncState.isAutoSyncEnabled,
                                onCheckedChange = { onAction(CloudSyncAction.ToggleAutoSync(it)) },
                            ),
                        )
                    }
                }

                EmSection(title = stringResource(R.string.cloud_sync_account_section)) {
                    EmCard(variant = EmCardVariant.Filled) {
                        EmSettingItem(
                            icon = Icons.Outlined.AccountCircle,
                            title = user.displayName?.takeIf { it.isNotBlank() }
                                ?: user.email?.takeIf { it.isNotBlank() }
                                ?: stringResource(R.string.cloud_sync_signed_in_as),
                            supporting = user.email?.takeIf { it.isNotBlank() } ?: user.uid,
                        )
                        EmDivider(inset = true)
                        EmSettingItem(
                            icon = Icons.AutoMirrored.Outlined.Logout,
                            title = stringResource(R.string.cloud_sync_sign_out),
                            onClick = { onAction(CloudSyncAction.RequestSignOut) },
                        )
                    }
                }
            }

            HowSyncWorksCard()

            Spacer(modifier = Modifier.height(EmTheme.spacing.lg))
        }
    }
}

@Composable
private fun SignedOutCard(
    isAuthenticating: Boolean,
    onAction: (CloudSyncAction) -> Unit,
) {
    EmCard(
        modifier = Modifier.fillMaxWidth(),
        variant = EmCardVariant.Filled,
    ) {
        Column(
            modifier = Modifier.padding(EmTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
            ) {
                CircleIcon(icon = Icons.Outlined.CloudQueue)
                Column(modifier = Modifier.weight(1f)) {
                    EmText(
                        text = stringResource(R.string.cloud_sync_signed_out_title),
                        role = EmTextRole.SectionTitle,
                    )
                    Spacer(modifier = Modifier.height(EmTheme.spacing.xxs))
                    EmText(
                        text = stringResource(R.string.cloud_sync_signed_out_message),
                        role = EmTextRole.Supporting,
                        color = EmTextColor.Supporting,
                    )
                }
            }

            EmButton(
                text = stringResource(R.string.cloud_sync_continue_google),
                onClick = { onAction(CloudSyncAction.StartGoogleSignIn) },
                modifier = Modifier.fillMaxWidth(),
                size = EmButtonSize.Large,
                leadingIcon = Icons.Outlined.AccountCircle,
                loading = isAuthenticating,
            )

            EmButton(
                text = stringResource(R.string.cloud_sync_sign_in_email),
                onClick = { onAction(CloudSyncAction.OpenEmailSheet(signUp = false)) },
                modifier = Modifier.fillMaxWidth(),
                variant = EmButtonVariant.Secondary,
                size = EmButtonSize.Large,
                leadingIcon = Icons.Outlined.Email,
                enabled = !isAuthenticating,
            )

            EmButton(
                text = stringResource(R.string.cloud_sync_create_account),
                onClick = { onAction(CloudSyncAction.OpenEmailSheet(signUp = true)) },
                modifier = Modifier.fillMaxWidth(),
                variant = EmButtonVariant.Tertiary,
                size = EmButtonSize.Medium,
                enabled = !isAuthenticating,
            )
        }
    }
}

@Composable
private fun SignedInStatusCard(
    syncState: CloudSyncState,
    isSyncingManual: Boolean,
    onSyncNow: () -> Unit,
) {
    val formatTime = rememberBackupTimeFormatter()
    val isSyncing = isSyncingManual || syncState.status == CloudSyncStatus.SYNCING
    val isError = syncState.status == CloudSyncStatus.ERROR
    val contentColor = if (isError) {
        EmTheme.colors.scheme.onErrorContainer
    } else {
        EmTheme.colors.scheme.onPrimaryContainer
    }

    EmCard(
        modifier = Modifier.fillMaxWidth(),
        variant = if (isError) EmCardVariant.Error else EmCardVariant.Highlight,
    ) {
        if (isSyncing) {
            EmProgress(progress = null)
        }
        Column(
            modifier = Modifier.padding(EmTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
            ) {
                CircleIcon(
                    icon = when (syncState.status) {
                        CloudSyncStatus.REALTIME_ACTIVE -> Icons.Outlined.CloudDone
                        CloudSyncStatus.SYNCING -> Icons.Outlined.CloudSync
                        CloudSyncStatus.ERROR -> Icons.Outlined.CloudOff
                        else -> Icons.Outlined.CloudQueue
                    },
                    background = contentColor.tint(),
                    tint = contentColor,
                )
                Column(modifier = Modifier.weight(1f)) {
                    EmText(
                        text = stringResource(
                            when (syncState.status) {
                                CloudSyncStatus.REALTIME_ACTIVE -> R.string.cloud_sync_status_realtime

                                CloudSyncStatus.SYNCING -> R.string.cloud_sync_status_syncing

                                CloudSyncStatus.ERROR -> R.string.cloud_sync_status_error

                                else -> if (syncState.isAutoSyncEnabled) {
                                    R.string.cloud_sync_status_idle
                                } else {
                                    R.string.cloud_sync_status_manual
                                }
                            },
                        ),
                        role = EmTextRole.SectionTitle,
                        color = if (isError) EmTextColor.Error else EmTextColor.Primary,
                    )
                    val lastSynced = syncState.lastSyncedAt
                    EmText(
                        text = if (lastSynced != null) {
                            stringResource(R.string.cloud_sync_last_synced, formatTime(lastSynced))
                        } else {
                            stringResource(R.string.cloud_sync_never_synced)
                        },
                        role = EmTextRole.Supporting,
                    )
                    if (syncState.pendingChangesCount > 0) {
                        EmText(
                            text = stringResource(R.string.cloud_sync_pending_changes, syncState.pendingChangesCount),
                            role = EmTextRole.Supporting,
                        )
                    }
                    syncState.errorMessage?.takeIf { isError && it.isNotBlank() }?.let { err ->
                        EmText(
                            text = err,
                            role = EmTextRole.Supporting,
                            color = EmTextColor.Error,
                        )
                    }
                }
            }

            EmButton(
                text = stringResource(R.string.cloud_sync_sync_now),
                onClick = onSyncNow,
                modifier = Modifier.fillMaxWidth(),
                size = EmButtonSize.Large,
                leadingIcon = Icons.Outlined.Sync,
                loading = isSyncing,
            )
        }
    }
}

@Composable
private fun EmailAuthBottomSheet(
    state: CloudSyncUiState,
    onAction: (CloudSyncAction) -> Unit,
) {
    EmBottomSheet(
        onDismissRequest = { onAction(CloudSyncAction.DismissEmailSheet) },
        title = stringResource(
            if (state.isSignUpMode) {
                R.string.cloud_sync_email_sheet_sign_up
            } else {
                R.string.cloud_sync_email_sheet_sign_in
            },
        ),
        actions = {
            EmButton(
                text = composeStringResource(DesignRes.string.cancel),
                onClick = { onAction(CloudSyncAction.DismissEmailSheet) },
                variant = EmButtonVariant.Secondary,
                size = EmButtonSize.Medium,
                modifier = Modifier.weight(1f),
                enabled = !state.isAuthenticating,
            )
            EmButton(
                text = stringResource(
                    if (state.isSignUpMode) {
                        R.string.cloud_sync_email_submit_sign_up
                    } else {
                        R.string.cloud_sync_email_submit_sign_in
                    },
                ),
                onClick = { onAction(CloudSyncAction.SubmitEmailAuth) },
                variant = EmButtonVariant.Primary,
                size = EmButtonSize.Medium,
                modifier = Modifier.weight(1f),
                loading = state.isAuthenticating,
                enabled = state.email.isNotBlank() && state.password.isNotBlank(),
            )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
        ) {
            EmTextField(
                value = state.email,
                onValueChange = { onAction(CloudSyncAction.UpdateEmail(it)) },
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(R.string.cloud_sync_email_label),
                leadingIcon = Icons.Outlined.Email,
                enabled = !state.isAuthenticating,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
            )
            EmTextField(
                value = state.password,
                onValueChange = { onAction(CloudSyncAction.UpdatePassword(it)) },
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(R.string.cloud_sync_password_label),
                supportingText = if (state.isSignUpMode) stringResource(R.string.cloud_sync_password_hint) else null,
                leadingIcon = Icons.Outlined.Lock,
                trailing = {
                    EmIconButton(
                        icon = if (state.showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = stringResource(
                            if (state.showPassword) R.string.cloud_sync_hide_password else R.string.cloud_sync_show_password,
                        ),
                        onClick = { onAction(CloudSyncAction.TogglePasswordVisibility) },
                    )
                },
                enabled = !state.isAuthenticating,
                visualTransformation = if (state.showPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onAction(CloudSyncAction.SubmitEmailAuth) },
                ),
            )
            state.inlineErrorMessage?.takeIf { it.isNotBlank() }?.let { err ->
                EmText(
                    text = err,
                    role = EmTextRole.Supporting,
                    color = EmTextColor.Error,
                )
            }
            EmButton(
                text = stringResource(
                    if (state.isSignUpMode) {
                        R.string.cloud_sync_switch_to_sign_in
                    } else {
                        R.string.cloud_sync_switch_to_sign_up
                    },
                ),
                onClick = { onAction(CloudSyncAction.ToggleEmailMode) },
                variant = EmButtonVariant.Tertiary,
                size = EmButtonSize.Small,
                enabled = !state.isAuthenticating,
            )
        }
    }
}

@Composable
private fun HowSyncWorksCard() {
    EmCard(
        modifier = Modifier.fillMaxWidth(),
        variant = EmCardVariant.Filled,
    ) {
        Row(
            modifier = Modifier.padding(EmTheme.spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.md),
            verticalAlignment = Alignment.Top,
        ) {
            EmIcon(
                icon = Icons.Outlined.Info,
                contentDescription = null,
                tint = EmTheme.colors.scheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(EmTheme.spacing.xxs)) {
                EmText(
                    text = stringResource(R.string.cloud_sync_info_title),
                    role = EmTextRole.ItemTitle,
                )
                EmText(
                    text = stringResource(R.string.cloud_sync_info_message),
                    role = EmTextRole.Supporting,
                    color = EmTextColor.Supporting,
                )
            }
        }
    }
}

private const val TAG = "CloudSyncScreen"

@EmPreviews
@Composable
fun CloudSyncSignedOutPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        CloudSyncScreenScaffold(
            state = CloudSyncUiState(),
            onAction = {},
        )
    }
}

@EmPreviews
@Composable
fun CloudSyncSignedInPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        CloudSyncScreenScaffold(
            state = CloudSyncUiState(
                syncState = CloudSyncState(
                    user = CloudSyncUser(
                        uid = "uid123",
                        email = "user@example.com",
                        displayName = "Darshan",
                    ),
                    isEnabled = true,
                    status = CloudSyncStatus.REALTIME_ACTIVE,
                    lastSyncedAt = 1_760_000_000_000L,
                ),
            ),
            onAction = {},
        )
    }
}
