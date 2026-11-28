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

@Composable
fun RequestMoneyScreen(
    viewModel: TransferViewModel,
    initialRequester: String = "",
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val contacts by viewModel.contacts.collectAsState()
    val wallets by viewModel.wallets.collectAsState()

    val focusManager = LocalFocusManager.current
    val ext = EasyPayThemeTokens.colors

    var requester by rememberSaveable { mutableStateOf(initialRequester) }
    var amount by rememberSaveable { mutableStateOf("") }
    var isReviewing by rememberSaveable { mutableStateOf(false) }

    var requesterError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    val isSubmitting = uiState is TransferState.Loading
    val isSuccess = uiState is TransferState.Success
    val currencyCode = wallets.firstOrNull()?.currencyCode ?: "USD"

    val matchedContact = remember(contacts, requester) {
        contacts.find {
            it.id == requester ||
                it.target.id == requester ||
                it.target.displayName.equals(requester, ignoreCase = true)
        }
    }
    val requesterDisplayName = matchedContact?.target?.displayName
        ?: CurrencyFormatter.formatShortId(requester.trim())

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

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
        val trimmedRequester = requester.trim()
        val parsedAmount = CurrencyFormatter.parseAmountOrNull(amount)

        requesterError = if (trimmedRequester.isBlank()) {
            "Select a contact or enter their User ID."
        } else null

        amountError = when {
            amount.isBlank() -> "Enter an amount to request."
            parsedAmount == null -> "Enter a valid number."
            parsedAmount <= BigDecimal.ZERO -> "Amount must be greater than zero."
            else -> null
        }

        if (requesterError == null && amountError == null) {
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
                    title = if (isReviewing) "Review Request" else "Request Money",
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
                                text = "Request sent",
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
                                text = "Your payment request has been sent to $requesterDisplayName. You can track or cancel it anytime from your dashboard.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(horizontal = EasyPaySpacing.md, vertical = EasyPaySpacing.xs)) {
                                SwissDetailRow(
                                    label = "Requested From",
                                    value = requesterDisplayName,
                                    valueFontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "Amount",
                                    value = CurrencyFormatter.formatAmount(amount, currencyCode),
                                    valueFontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "Status",
                                    value = "Pending approval",
                                    valueColor = ext.warning,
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
                            stepLabel = "Review & send"
                        )

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(EasyPaySpacing.cardPadding),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "YOU ARE REQUESTING",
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
                                    label = "From",
                                    value = requesterDisplayName,
                                    valueFontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "Currency",
                                    value = currencyCode
                                )
                                HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                                SwissDetailRow(
                                    label = "Fee",
                                    value = "Free",
                                    valueColor = ext.positive,
                                    valueFontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.md))

                        FeedbackBanner(
                            message = "They will receive a notification and can choose to pay or decline your request.",
                            type = BannerType.Info
                        )

                        if (uiState is TransferState.Error) {
                            Spacer(modifier = Modifier.height(EasyPaySpacing.md))
                            FeedbackBanner(
                                title = "Request couldn't be sent",
                                message = (uiState as TransferState.Error).message,
                                type = BannerType.Error
                            )
                        }

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        PrimaryBankingButton(
                            text = "Send Request",
                            onClick = {
                                viewModel.requestMoney(
                                    requestedFromInput = requester,
                                    amount = amount,
                                    currency = currencyCode
                                )
                            },
                            isLoading = isSubmitting,
                            leadingIcon = EasyPayIcons.ArrowDownLeft,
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
                            stepLabel = "Request details"
                        )

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        if (contacts.isNotEmpty()) {
                            SwissSectionHeader(title = "Select from contacts")
                            Spacer(modifier = Modifier.height(EasyPaySpacing.xs))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(contacts, key = { it.id }) { contact ->
                                    val isSelected = requester == contact.id || requester == contact.target.id
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            requester = contact.target.id
                                            requesterError = null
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
                                    value = requester,
                                    onValueChange = {
                                        requester = it
                                        requesterError = null
                                        viewModel.clearError()
                                    },
                                    label = "Recipient User ID",
                                    placeholder = "Paste friend's User ID",
                                    helperText = "Select a saved contact above or paste their EasyPay User ID.",
                                    errorText = requesterError,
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
                                    text = "Review Request",
                                    onClick = { validateAndContinue() },
                                    enabled = requester.isNotBlank() && amount.isNotBlank(),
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
