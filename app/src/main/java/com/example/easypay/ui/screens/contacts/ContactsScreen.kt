package com.example.easypay.ui.screens.contacts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.easypay.data.models.Contact
import com.example.easypay.ui.components.*
import com.example.easypay.ui.theme.EasyPayBorder
import com.example.easypay.ui.theme.EasyPayIcons
import com.example.easypay.ui.theme.EasyPayRadius
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.theme.EasyPayTextStyles
import com.example.easypay.ui.theme.EasyPayThemeTokens
import com.example.easypay.ui.viewmodels.MainViewModel
import com.example.easypay.utils.CurrencyFormatter
import kotlinx.coroutines.launch

@Composable
fun ContactsScreen(
    viewModel: MainViewModel,
    onNavigateToSendMoney: (String) -> Unit,
    onNavigateToRequestMoney: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val contacts by viewModel.contacts.collectAsState()
    val isLoading by viewModel.isContactsLoading.collectAsState()
    val errorMessage by viewModel.contactsError.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedContact by remember { mutableStateOf<Contact?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadContacts()
    }

    val filteredContacts = remember(contacts, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) contacts
        else contacts.filter { contact ->
            contact.target.displayName.contains(q, ignoreCase = true) ||
                contact.target.id.contains(q, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            SwissTopAppBar(
                title = "Contacts",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(EasyPayRadius.md),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 4.dp
                ),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text(
                        text = "Add Contact",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = EasyPaySpacing.maxContentWidth)
            ) {
                if (contacts.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = EasyPaySpacing.screenHorizontal,
                                vertical = EasyPaySpacing.sm
                            )
                    ) {
                        SwissTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = "Search contacts",
                            placeholder = "Name, nickname, or User ID",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = if (searchQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Clear search",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else null
                        )
                    }
                }

                when {
                    isLoading && contacts.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 2.5.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(EasyPaySpacing.sm))
                                Text(
                                    text = "Loading contacts…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    errorMessage != null && contacts.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorStateView(
                                title = "Couldn't load contacts",
                                message = errorMessage!!,
                                onRetry = { viewModel.loadContacts() }
                            )
                        }
                    }

                    contacts.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyStateView(
                                icon = EasyPayIcons.People,
                                title = "No saved contacts",
                                subtitle = "Add friends and frequent recipients using their EasyPay User ID for faster payments.",
                                actionLabel = "Add Contact",
                                onAction = { showAddDialog = true }
                            )
                        }
                    }

                    filteredContacts.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyStateView(
                                icon = Icons.Outlined.Search,
                                title = "No matching contacts",
                                subtitle = "No contacts match \"$searchQuery\".",
                                actionLabel = "Clear Search",
                                onAction = { searchQuery = "" }
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(
                                start = EasyPaySpacing.screenHorizontal,
                                end = EasyPaySpacing.screenHorizontal,
                                top = EasyPaySpacing.xxs,
                                bottom = 96.dp // Safe clearance for Extended FAB
                            ),
                            verticalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs)
                        ) {
                            items(
                                items = filteredContacts,
                                key = { it.id }
                            ) { contact ->
                                ContactRow(
                                    contact = contact,
                                    onClick = { selectedContact = contact }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AddContactDialog(
                onDismiss = { showAddDialog = false },
                onAddContact = { targetUserId, onError ->
                    viewModel.addContact(targetUserId, null) { success, errMsg ->
                        if (success) {
                            showAddDialog = false
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Contact added.")
                            }
                        } else {
                            onError(errMsg ?: "We couldn't add this contact. Please check the User ID.")
                        }
                    }
                }
            )
        }

        selectedContact?.let { contact ->
            ContactDetailSheet(
                contact = contact,
                onSendAction = { targetId -> onNavigateToSendMoney(targetId) },
                onRequestAction = { targetId -> onNavigateToRequestMoney(targetId) },
                onDelete = { onDone ->
                    viewModel.deleteContact(contact.id) { success, errMsg ->
                        onDone(success, errMsg)
                        if (success) {
                            selectedContact = null
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Contact removed.")
                            }
                        } else {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(errMsg ?: "Couldn't remove contact.")
                            }
                        }
                    }
                },
                onDismiss = { selectedContact = null }
            )
        }
    }
}

@Composable
private fun ContactRow(
    contact: Contact,
    onClick: () -> Unit
) {
    val primaryName = contact.target.displayName
    val secondaryLine = "ID: ${CurrencyFormatter.formatShortId(contact.target.id)}"

    SwissSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(EasyPayRadius.md),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = EasyPaySpacing.md, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SwissMonogramAvatar(name = primaryName, size = 42.dp)
            Spacer(modifier = Modifier.width(EasyPaySpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primaryName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = secondaryLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailSheet(
    contact: Contact,
    onSendAction: (String) -> Unit,
    onRequestAction: (String) -> Unit,
    onDelete: ((Boolean, String?) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ext = EasyPayThemeTokens.colors

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }

    val headingName = contact.target.displayName

    ModalBottomSheet(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = EasyPayRadius.xl, topEnd = EasyPayRadius.xl)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = EasyPaySpacing.screenHorizontal)
                .padding(bottom = EasyPaySpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SwissMonogramAvatar(name = headingName, size = 56.dp)
            Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

            Text(
                text = headingName,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )

            Spacer(modifier = Modifier.height(EasyPaySpacing.lg))

            // Details Card
            SwissSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(horizontal = EasyPaySpacing.md, vertical = EasyPaySpacing.xs)) {
                    SwissDetailRow(
                        label = "Account Name",
                        value = contact.target.displayName
                    )
                    HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                    SwissDetailRow(
                        label = "User ID",
                        value = CurrencyFormatter.formatShortId(contact.target.id),
                        valueIsMonospace = true,
                        trailingContent = {
                            IconButton(
                                onClick = {
                                    copyTextToClipboard(
                                        context = context,
                                        label = "User ID",
                                        text = contact.target.id,
                                        confirmationMessage = "User ID copied"
                                    )
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = EasyPayIcons.Copy,
                                    contentDescription = "Copy User ID",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(EasyPaySpacing.lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.sm)
            ) {
                PrimaryBankingButton(
                    text = "Send Money",
                    leadingIcon = EasyPayIcons.ArrowUpRight,
                    onClick = {
                        onDismiss()
                        onSendAction(contact.target.id)
                    },
                    modifier = Modifier.weight(1f)
                )
                SecondaryBankingButton(
                    text = "Request",
                    leadingIcon = EasyPayIcons.ArrowDownLeft,
                    onClick = {
                        onDismiss()
                        onRequestAction(contact.target.id)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

            SecondaryBankingButton(
                text = "Copy Full User ID",
                leadingIcon = EasyPayIcons.Copy,
                onClick = {
                    copyTextToClipboard(
                        context = context,
                        label = "User ID",
                        text = contact.target.id,
                        confirmationMessage = "User ID copied"
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

            SecondaryBankingButton(
                text = "Delete Contact",
                isDestructive = true,
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDeleteConfirm) {
        SwissConfirmDialog(
            title = "Remove contact?",
            message = "Remove $headingName from your saved contacts? Your past transaction history will not be affected.",
            confirmLabel = "Delete",
            isDestructive = true,
            isLoading = isDeleting,
            onConfirm = {
                isDeleting = true
                onDelete { _, _ ->
                    isDeleting = false
                    showDeleteConfirm = false
                }
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
fun AddContactDialog(
    onDismiss: () -> Unit,
    onAddContact: (String, (String) -> Unit) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var targetUser by remember { mutableStateOf("") }
    var userIdError by remember { mutableStateOf<String?>(null) }
    var serverError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    fun submit() {
        val cleanedId = targetUser.trim()
        if (cleanedId.isBlank()) {
            userIdError = "Enter your contact's EasyPay User ID."
            return
        }
        userIdError = null
        serverError = null
        isSubmitting = true
        onAddContact(cleanedId) { err ->
            isSubmitting = false
            serverError = err
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        shape = RoundedCornerShape(EasyPayRadius.lg),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Add Contact",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Ask your friend for their User ID from their Profile screen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(EasyPaySpacing.md))

                SwissTextField(
                    value = targetUser,
                    onValueChange = {
                        targetUser = it
                        userIdError = null
                        serverError = null
                    },
                    label = "User ID",
                    placeholder = "Paste EasyPay User ID",
                    errorText = userIdError,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { submit() }
                    )
                )

                if (!serverError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(EasyPaySpacing.sm))
                    FeedbackBanner(
                        message = serverError!!,
                        type = BannerType.Error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { submit() },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(EasyPayRadius.sm),
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Add Contact", style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting,
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}
