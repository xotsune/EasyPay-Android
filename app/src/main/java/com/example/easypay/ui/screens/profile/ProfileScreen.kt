package com.example.easypay.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.easypay.ui.components.*
import com.example.easypay.ui.theme.EasyPayBorder
import com.example.easypay.ui.theme.EasyPayIcons
import com.example.easypay.ui.theme.EasyPayRadius
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.theme.EasyPayTextStyles
import com.example.easypay.ui.theme.EasyPayThemeTokens
import com.example.easypay.ui.viewmodels.MainViewModel
import com.example.easypay.utils.CurrencyFormatter
import com.example.easypay.utils.ThemeMode
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val profile by viewModel.profile.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val ext = EasyPayThemeTokens.colors

    var editMode by remember { mutableStateOf(false) }
    var editedName by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var isSavingProfile by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        if (!editMode) {
            editedName = profile?.displayName ?: ""
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadDashboardData()
    }

    fun saveDisplayName() {
        val cleaned = editedName.trim()
        if (cleaned.isBlank()) {
            nameError = "Display name cannot be empty."
            return
        }
        focusManager.clearFocus()
        isSavingProfile = true
        nameError = null
        viewModel.updateProfile(cleaned) { success, errMsg ->
            isSavingProfile = false
            if (success) {
                editMode = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Display name updated.")
                }
            } else {
                nameError = errMsg ?: "We couldn't update your profile right now."
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            SwissTopAppBar(
                title = "Profile & Settings",
                onNavigateBack = onNavigateBack
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = EasyPaySpacing.maxContentWidth)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = EasyPaySpacing.screenHorizontal, vertical = EasyPaySpacing.lg)
            ) {
                if (errorMessage != null) {
                    FeedbackBanner(
                        title = "Unable to refresh profile",
                        message = errorMessage!!,
                        type = BannerType.Error,
                        actionLabel = "Retry",
                        onAction = { viewModel.loadDashboardData() }
                    )
                    Spacer(modifier = Modifier.height(EasyPaySpacing.md))
                }

                // 1. Account Identity Section
                SwissSectionHeader(title = "Account identity")
                Spacer(modifier = Modifier.height(EasyPaySpacing.xs))

                SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(EasyPaySpacing.cardPadding)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SwissMonogramAvatar(
                                name = profile?.displayName ?: "EP",
                                size = 56.dp
                            )
                            Spacer(modifier = Modifier.width(EasyPaySpacing.md))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.displayName
                                        ?: if (isLoading) "Loading account…" else "EasyPay Member",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = profile?.email ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (!profile?.createdAt.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(EasyPaySpacing.md))
                            HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                            SwissDetailRow(
                                label = "Member Since",
                                value = CurrencyFormatter.formatShortDate(profile!!.createdAt)
                            )
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

                        if (editMode) {
                            HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                            Spacer(modifier = Modifier.height(EasyPaySpacing.md))
                            SwissTextField(
                                value = editedName,
                                onValueChange = {
                                    editedName = it
                                    nameError = null
                                },
                                label = "Display name",
                                errorText = nameError,
                                enabled = !isSavingProfile,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { saveDisplayName() })
                            )
                            Spacer(modifier = Modifier.height(EasyPaySpacing.sm))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs)
                            ) {
                                SecondaryBankingButton(
                                    text = "Cancel",
                                    onClick = {
                                        editMode = false
                                        editedName = profile?.displayName ?: ""
                                        nameError = null
                                    },
                                    enabled = !isSavingProfile,
                                    modifier = Modifier.weight(1f)
                                )
                                PrimaryBankingButton(
                                    text = "Save",
                                    onClick = { saveDisplayName() },
                                    isLoading = isSavingProfile,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            SecondaryBankingButton(
                                text = "Edit Display Name",
                                leadingIcon = Icons.Outlined.Edit,
                                enabled = profile != null,
                                onClick = { editMode = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                // 2. Shareable User ID Section
                SwissSectionHeader(title = "Your EasyPay ID")
                Spacer(modifier = Modifier.height(EasyPaySpacing.xs))

                SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(EasyPaySpacing.cardPadding)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(EasyPayRadius.sm),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(EasyPayBorder.hairline, ext.subtleDivider)
                        ) {
                            Text(
                                text = profile?.userId ?: if (isLoading) "Loading…" else "Unavailable",
                                style = EasyPayTextStyles.monospaceId,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(EasyPaySpacing.md)
                            )
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

                        Text(
                            text = "Share this User ID with contacts so they can add you or send you payment requests.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(EasyPaySpacing.md))

                        SecondaryBankingButton(
                            text = "Copy User ID",
                            leadingIcon = EasyPayIcons.Copy,
                            enabled = !profile?.userId.isNullOrBlank(),
                            onClick = {
                                profile?.userId?.let { uid ->
                                    copyTextToClipboard(
                                        context = context,
                                        label = "User ID",
                                        text = uid,
                                        confirmationMessage = "User ID copied"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                // 3. Appearance / Theme Switcher Section
                SwissSectionHeader(title = "Appearance")
                Spacer(modifier = Modifier.height(EasyPaySpacing.xs))

                SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(EasyPaySpacing.cardPadding)) {
                        Text(
                            text = "Theme preference",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Choose how EasyPay looks on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(EasyPaySpacing.md))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs)
                        ) {
                            ThemeModeOption(
                                mode = ThemeMode.SYSTEM,
                                icon = EasyPayIcons.SystemTheme,
                                selected = themeMode == ThemeMode.SYSTEM,
                                onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeModeOption(
                                mode = ThemeMode.LIGHT,
                                icon = EasyPayIcons.Sun,
                                selected = themeMode == ThemeMode.LIGHT,
                                onClick = { onThemeModeChange(ThemeMode.LIGHT) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeModeOption(
                                mode = ThemeMode.DARK,
                                icon = EasyPayIcons.Moon,
                                selected = themeMode == ThemeMode.DARK,
                                onClick = { onThemeModeChange(ThemeMode.DARK) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                // 4. Session & Security
                SwissSectionHeader(title = "Session")
                Spacer(modifier = Modifier.height(EasyPaySpacing.xs))

                SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(EasyPaySpacing.cardPadding)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs)
                        ) {
                            Icon(
                                imageVector = EasyPayIcons.ShieldCheck,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Encrypted session active on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.md))

                        SecondaryBankingButton(
                            text = "Sign Out",
                            leadingIcon = Icons.AutoMirrored.Filled.ExitToApp,
                            isDestructive = true,
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(EasyPaySpacing.xxl))
            }
        }
    }

    if (showLogoutDialog) {
        SwissConfirmDialog(
            title = "Sign out of EasyPay?",
            message = "You will need to enter your email and password again to access your wallet.",
            confirmLabel = "Sign Out",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun ThemeModeOption(
    mode: ThemeMode,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        EasyPayThemeTokens.colors.cardBorder
    }

    Surface(
        modifier = modifier
            .heightIn(min = 68.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            ),
        shape = RoundedCornerShape(EasyPayRadius.md),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(
            width = if (selected) EasyPayBorder.focus else EasyPayBorder.hairline,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = mode.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
