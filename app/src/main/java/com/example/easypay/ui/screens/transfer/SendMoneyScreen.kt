package com.example.easypay.ui.screens.transfer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.easypay.ui.components.*
import com.example.easypay.ui.theme.EasyPayBorder
import com.example.easypay.ui.theme.EasyPayIcons
import com.example.easypay.ui.theme.EasyPayRadius
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.theme.EasyPayTextStyles
import com.example.easypay.ui.theme.EasyPayThemeTokens
import com.example.easypay.ui.viewmodels.TransferState
import com.example.easypay.ui.viewmodels.TransferViewModel
import com.example.easypay.utils.CurrencyFormatter
import java.math.BigDecimal

internal fun sanitizeDecimalInput(raw: String): String {
    val filtered = raw.filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    if (firstDot == -1) return filtered.take(12)
    val integerPart = filtered.substring(0, firstDot).take(10)
    val decimalPart = filtered.substring(firstDot + 1).replace(".", "").take(2)
    return "$integerPart.$decimalPart"
}

@Composable
fun SendMoneyScreen(
    viewModel: TransferViewModel,
    initialSenderWalletId: String? = null,
    initialRecipient: String = "",
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val contacts by viewModel.contacts.collectAsState()
    val wallets by viewModel.wallets.collectAsState()
    val isLoadingData by viewModel.isLoadingData.collectAsState()
    val dataError by viewModel.dataError.collectAsState()

    val focusManager = LocalFocusManager.current
    val ext = EasyPayThemeTokens.colors

    var senderWalletId by rememberSaveable { mutableStateOf(initialSenderWalletId ?: "") }
    var recipient by rememberSaveable { mutableStateOf(initialRecipient) }
    var amount by rememberSaveable { mutableStateOf("") }
    var isReviewing by rememberSaveable { mutableStateOf(false) }
    var showWalletPicker by remember { mutableStateOf(false) }

    var recipientError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    val isSubmitting = uiState is TransferState.Loading
    val isSuccess = uiState is TransferState.Success

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    LaunchedEffect(wallets) {
        if (senderWalletId.isBlank() && wallets.isNotEmpty()) {
            senderWalletId = wallets.first().id
        }
    }

    val currentWallet = remember(wallets, senderWalletId) {
        wallets.find { it.id == senderWalletId } ?: wallets.firstOrNull()
    }
    val currencyCode = currentWallet?.currencyCode ?: "USD"
    val availableBalanceDecimal = remember(currentWallet) {
        currentWallet?.balance?.let { CurrencyFormatter.parseAmountOrNull(it) }
    }
    val matchedContact = remember(contacts, recipient) {
        contacts.find { it.id == recipient || it.target.id == recipient }
    }
    val recipientDisplayName = matchedContact?.target?.displayName
        ?: CurrencyFormatter.formatShortId(recipient.trim())

    fun handleBack() {
        when {
            isSubmitting -> Unit
            isSuccess -> {
                viewModel.resetState()
                onNavigateBack()
            }
            isReviewing -> {
                viewModel.clearError()
                isReviewing = false
            }
            else -> onNavigateBack()
        }
    }

    BackHandler(enabled = isReviewing || isSuccess || isSubmitting) {
        handleBack()
    }

    fun validateAndContinue() {
        val trimmedRecipient = recipient.trim()
        val parsedAmount = CurrencyFormatter.parseAmountOrNull(amount)

        recipientError = when {
            trimmedRecipient.isBlank() -> "Enter a recipient wallet ID or choose a contact."
            currentWallet != null && trimmedRecipient == currentWallet.id ->
                "You cannot transfer to the same source wallet."
            else -> null
        }

        amountError = when {
            amount.isBlank() -> "Enter an amount to send."
            parsedAmount == null -> "Enter a valid number."
            parsedAmount <= BigDecimal.ZERO -> "Amount must be greater than zero."
            availableBalanceDecimal != null && parsedAmount > availableBalanceDecimal ->
                "Exceeds your available balance of ${CurrencyFormatter.formatAmount(currentWallet!!.balance, currencyCode)}."
            else -> null
        }

        if (recipientError == null && amountError == null && senderWalletId.isNotBlank()) {
            focusManager.clearFocus()
            viewModel.clearError()
            isReviewing = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (!isSuccess) {
                SwissTopAppBar(
                    title = if (isReviewing) "Review Transfer" else "Send Money",
                    onNavigateBack = { handleBack() }
                )
            }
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
                when {
                    isSuccess -> {
                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(EasyPayRadius.lg))
                                    .background(ext.positiveContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = ext.onPositiveContainer,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(EasyPaySpacing.lg))
                            Text(
                                text = "Transfer sent",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.semantics { heading() }
                            )
                            Spacer(modifier = Modifier.height(EasyPaySpacing.xxs))
                            Text(
                                text = CurrencyFormatter.formatAmount(amount, currencyCode),
                                style = EasyPayTextStyles.balanceHero,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(EasyPaySpacing.xs))
                            Text(
                                text = "Your payment has been submitted to $recipientDisplayName.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(horizontal = EasyPaySpacing.md, vertical = EasyPaySpacing.xs)) {
                                SwissDetailRow(
                                    label = "Recipient",
                                    value = recipientDisplayName,
                                    valueFontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "From Wallet",
                                    value = "$currencyCode Account"
                                )
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "Transfer Fee",
                                    value = "Free",
                                    valueColor = ext.positive,
                                    valueFontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "Status",
                                    value = "Completed",
                                    valueColor = ext.positive,
                                    valueFontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        PrimaryBankingButton(
                            text = "Back to Dashboard",
                            onClick = {
                                viewModel.resetState()
                                onNavigateBack()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    isReviewing -> {
                        StepProgressBar(
                            currentStep = 2,
                            totalSteps = 2,
                            stepLabel = "Review & confirm"
                        )

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        // Hero Amount Review Block
                        SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(EasyPaySpacing.cardPadding),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "YOU ARE SENDING",
                                    style = EasyPayTextStyles.sectionOverline,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(EasyPaySpacing.xs))
                                Text(
                                    text = CurrencyFormatter.formatAmount(amount, currencyCode),
                                    style = EasyPayTextStyles.balanceHero,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(EasyPaySpacing.lg))
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)

                                SwissDetailRow(
                                    label = "To",
                                    value = recipientDisplayName,
                                    valueFontWeight = FontWeight.SemiBold
                                )
                                if (matchedContact == null && recipient.trim().length > 14) {
                                    SwissDetailRow(
                                        label = "Recipient Wallet ID",
                                        value = recipient.trim(),
                                        valueIsMonospace = true
                                    )
                                }
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "From Account",
                                    value = "$currencyCode Wallet"
                                )
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "Available Balance",
                                    value = CurrencyFormatter.formatAmount(currentWallet?.balance ?: "0.00", currencyCode)
                                )
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "Transfer Fee",
                                    value = "Free",
                                    valueColor = ext.positive,
                                    valueFontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "Total Deducted",
                                    value = CurrencyFormatter.formatAmount(amount, currencyCode),
                                    valueColor = MaterialTheme.colorScheme.primary,
                                    valueFontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.md))

                        FeedbackBanner(
                            message = "Please double-check the recipient and amount. Completed transfers cannot be reversed.",
                            type = BannerType.Info
                        )

                        if (uiState is TransferState.Error) {
                            Spacer(modifier = Modifier.height(EasyPaySpacing.md))
                            FeedbackBanner(
                                title = "Transfer couldn't be completed",
                                message = (uiState as TransferState.Error).message,
                                type = BannerType.Error
                            )
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        PrimaryBankingButton(
                            text = "Confirm & Send ${CurrencyFormatter.formatAmount(amount, currencyCode)}",
                            onClick = {
                                viewModel.sendMoney(
                                    senderWalletId = senderWalletId,
                                    recipientInput = recipient,
                                    amount = amount,
                                    currency = currencyCode
                                )
                            },
                            isLoading = isSubmitting,
                            leadingIcon = EasyPayIcons.ArrowUpRight,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

                        SecondaryBankingButton(
                            text = "Edit Details",
                            onClick = {
                                viewModel.clearError()
                                isReviewing = false
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    else -> {
                        StepProgressBar(
                            currentStep = 1,
                            totalSteps = 2,
                            stepLabel = "Transfer details"
                        )

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        if (dataError != null) {
                            FeedbackBanner(
                                title = "Could not load wallets",
                                message = dataError!!,
                                type = BannerType.Error,
                                actionLabel = "Retry",
                                onAction = { viewModel.loadData() }
                            )
                            Spacer(modifier = Modifier.height(EasyPaySpacing.md))
                        }

                        // Source Wallet Section
                        SwissSectionHeader(title = "From account")
                        Spacer(modifier = Modifier.height(EasyPaySpacing.xs))

                        if (isLoadingData && wallets.isEmpty()) {
                            SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(EasyPaySpacing.md),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(EasyPaySpacing.sm))
                                    Text(
                                        text = "Loading your wallet…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else if (currentWallet != null) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                SwissSurfaceCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = if (wallets.size > 1) {
                                        { showWalletPicker = true }
                                    } else null
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(EasyPaySpacing.md),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${currentWallet.currencyCode} Wallet",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Available: ${CurrencyFormatter.formatAmount(currentWallet.balance, currentWallet.currencyCode)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (wallets.size > 1) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowDown,
                                                contentDescription = "Choose source wallet",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                DropdownMenu(
                                    expanded = showWalletPicker,
                                    onDismissRequest = { showWalletPicker = false },
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    wallets.forEach { wallet ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "${wallet.currencyCode} · ${CurrencyFormatter.formatAmount(wallet.balance, wallet.currencyCode)}",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            },
                                            onClick = {
                                                senderWalletId = wallet.id
                                                amountError = null
                                                showWalletPicker = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        // Saved contacts quick selector
                        if (contacts.isNotEmpty()) {
                            SwissSectionHeader(title = "Saved contacts")
                            Spacer(modifier = Modifier.height(EasyPaySpacing.xs))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(contacts, key = { it.id }) { contact ->
                                    val isSelected = recipient == contact.target.id || recipient == contact.id
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            recipient = contact.target.id
                                            recipientError = null
                                            viewModel.clearError()
                                        },
                                        label = {
                                            Text(
                                                text = contact.target.displayName,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        shape = RoundedCornerShape(EasyPayRadius.sm),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            labelColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(EasyPaySpacing.md))
                        }

                        SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(EasyPaySpacing.cardPadding)
                            ) {
                                SwissTextField(
                                    value = recipient,
                                    onValueChange = {
                                        recipient = it
                                        recipientError = null
                                        viewModel.clearError()
                                    },
                                    label = "Recipient Wallet ID or User ID",
                                    placeholder = "Paste recipient's wallet ID or user ID",
                                    helperText = "Select a contact above or paste the recipient's Wallet ID.",
                                    errorText = recipientError,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Text,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                    )
                                )

                                Spacer(modifier = Modifier.height(EasyPaySpacing.md))

                                SwissTextField(
                                    value = amount,
                                    onValueChange = { raw ->
                                        amount = sanitizeDecimalInput(raw)
                                        amountError = null
                                        viewModel.clearError()
                                    },
                                    label = "Amount ($currencyCode)",
                                    placeholder = "0.00",
                                    helperText = currentWallet?.let {
                                        "Available balance: ${CurrencyFormatter.formatAmount(it.balance, it.currencyCode)}"
                                    },
                                    errorText = amountError,
                                    textStyle = EasyPayTextStyles.monetaryInput,
                                    prefix = {
                                        Text(
                                            text = CurrencyFormatter.currencySymbol(currencyCode),
                                            style = EasyPayTextStyles.monetaryInput,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { validateAndContinue() }
                                    )
                                )

                                if (uiState is TransferState.Error) {
                                    Spacer(modifier = Modifier.height(EasyPaySpacing.md))
                                    FeedbackBanner(
                                        message = (uiState as TransferState.Error).message,
                                        type = BannerType.Error
                                    )
                                }

                                Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                                PrimaryBankingButton(
                                    text = "Review Transfer",
                                    onClick = { validateAndContinue() },
                                    enabled = senderWalletId.isNotBlank() && recipient.isNotBlank() && amount.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
