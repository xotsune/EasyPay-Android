package com.example.easypay.ui.screens.auth

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.easypay.ui.components.BannerType
import com.example.easypay.ui.components.FeedbackBanner
import com.example.easypay.ui.components.PrimaryBankingButton
import com.example.easypay.ui.components.SecondaryBankingButton
import com.example.easypay.ui.components.StepProgressBar
import com.example.easypay.ui.components.SwissSurfaceCard
import com.example.easypay.ui.components.SwissTextField
import com.example.easypay.ui.components.SwissTopAppBar
import com.example.easypay.ui.theme.EasyPayIcons
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.viewmodels.RegisterState
import com.example.easypay.ui.viewmodels.RegisterViewModel

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var displayName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirm by remember { mutableStateOf("") }
    var verificationInput by rememberSaveable { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }
    var tokenError by remember { mutableStateOf<String?>(null) }

    val isVerificationStep = uiState is RegisterState.VerificationRequired || uiState is RegisterState.VerifyingToken
    val isLoading = uiState is RegisterState.Loading
    val isVerifying = uiState is RegisterState.VerifyingToken

    LaunchedEffect(uiState) {
        if (uiState is RegisterState.VerificationSuccess) {
            Toast.makeText(context, "Account verified. You can now sign in.", Toast.LENGTH_LONG).show()
            viewModel.resetState()
            onRegisterSuccess()
        }
    }

    fun submitRegistration() {
        val trimmedName = displayName.trim()
        val trimmedEmail = email.trim()

        nameError = if (trimmedName.isBlank()) "Enter your full or display name." else null
        emailError = when {
            trimmedEmail.isBlank() -> "Enter your email address."
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Enter a valid email address."
            else -> null
        }
        passwordError = when {
            password.isBlank() -> "Create a password."
            password.length < 8 -> "Password must be at least 8 characters."
            else -> null
        }
        confirmError = when {
            passwordConfirm.isBlank() -> "Confirm your password."
            password != passwordConfirm -> "Passwords don't match."
            else -> null
        }

        if (nameError == null && emailError == null && passwordError == null && confirmError == null) {
            focusManager.clearFocus()
            viewModel.register(trimmedEmail, password, passwordConfirm, trimmedName)
        }
    }

    fun submitVerification() {
        val trimmed = verificationInput.trim()
        if (trimmed.isBlank()) {
            tokenError = "Enter or paste your verification code or link."
            return
        }
        tokenError = null
        focusManager.clearFocus()
        viewModel.verifyToken(trimmed)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SwissTopAppBar(
                title = if (isVerificationStep) "Verify Email" else "Create Account",
                onNavigateBack = onNavigateToLogin,
                backContentDescription = "Return to sign in"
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
                StepProgressBar(
                    currentStep = if (isVerificationStep) 2 else 1,
                    totalSteps = 2,
                    stepLabel = if (isVerificationStep) "Email verification" else "Account details"
                )

                Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                if (isVerificationStep) {
                    val verificationInfo = (uiState as? RegisterState.VerificationRequired)?.message
                        ?: "Activating your account…"
                    val verificationError = (uiState as? RegisterState.VerificationRequired)?.errorMessage

                    Text(
                        text = "Activate your account",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(EasyPaySpacing.xxs))
                    Text(
                        text = "Complete this final step so you can sign in and access your wallet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(EasyPaySpacing.lg))

                    FeedbackBanner(
                        title = "Account created",
                        message = verificationInfo,
                        type = BannerType.Info
                    )

                    if (!verificationError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(EasyPaySpacing.sm))
                        FeedbackBanner(
                            title = "Verification unsuccessful",
                            message = verificationError,
                            type = BannerType.Error
                        )
                    }

                    Spacer(modifier = Modifier.height(EasyPaySpacing.lg))

                    SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(EasyPaySpacing.cardPadding)
                        ) {
                            SwissTextField(
                                value = verificationInput,
                                onValueChange = {
                                    verificationInput = it
                                    tokenError = null
                                    viewModel.clearError()
                                },
                                label = "Verification code or link",
                                placeholder = "Paste the code or verification link",
                                helperText = "You can paste either the full verification URL or just the token.",
                                errorText = tokenError,
                                enabled = !isVerifying,
                                singleLine = false,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { submitVerification() }
                                )
                            )

                            Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                            PrimaryBankingButton(
                                text = "Verify & Activate",
                                onClick = { submitVerification() },
                                enabled = verificationInput.isNotBlank(),
                                isLoading = isVerifying,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

                            SecondaryBankingButton(
                                text = "Return to Sign In",
                                onClick = onNavigateToLogin,
                                enabled = !isVerifying,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Open your account",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(EasyPaySpacing.xxs))
                    Text(
                        text = "Enter your details below. All fields are required.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(EasyPaySpacing.lg))

                    if (uiState is RegisterState.Error) {
                        FeedbackBanner(
                            title = "Could not create account",
                            message = (uiState as RegisterState.Error).message,
                            type = BannerType.Error
                        )
                        Spacer(modifier = Modifier.height(EasyPaySpacing.md))
                    }

                    SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(EasyPaySpacing.cardPadding)
                        ) {
                            SwissTextField(
                                value = displayName,
                                onValueChange = {
                                    displayName = it
                                    nameError = null
                                    viewModel.clearError()
                                },
                                label = "Full name",
                                placeholder = "Alex Morgan",
                                helperText = "Shown to contacts when you send or receive money.",
                                errorText = nameError,
                                enabled = !isLoading,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                )
                            )

                            Spacer(modifier = Modifier.height(EasyPaySpacing.md))

                            SwissTextField(
                                value = email,
                                onValueChange = {
                                    email = it
                                    emailError = null
                                    viewModel.clearError()
                                },
                                label = "Email address",
                                placeholder = "name@example.com",
                                errorText = emailError,
                                enabled = !isLoading,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                )
                            )

                            Spacer(modifier = Modifier.height(EasyPaySpacing.md))

                            SwissTextField(
                                value = password,
                                onValueChange = {
                                    password = it
                                    passwordError = null
                                    if (passwordConfirm.isNotEmpty() && it == passwordConfirm) {
                                        confirmError = null
                                    }
                                    viewModel.clearError()
                                },
                                label = "Password",
                                helperText = "At least 8 characters. Avoid common words or numbers only.",
                                errorText = passwordError,
                                enabled = !isLoading,
                                visualTransformation = if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                ),
                                trailingIcon = {
                                    IconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        modifier = Modifier.sizeIn(
                                            minWidth = EasyPaySpacing.minTouchTarget,
                                            minHeight = EasyPaySpacing.minTouchTarget
                                        )
                                    ) {
                                        Icon(
                                            imageVector = if (passwordVisible) EasyPayIcons.VisibilityOff else EasyPayIcons.Visibility,
                                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(EasyPaySpacing.md))

                            SwissTextField(
                                value = passwordConfirm,
                                onValueChange = {
                                    passwordConfirm = it
                                    confirmError = if (it.isNotEmpty() && password != it) {
                                        "Passwords don't match."
                                    } else {
                                        null
                                    }
                                    viewModel.clearError()
                                },
                                label = "Confirm password",
                                errorText = confirmError,
                                enabled = !isLoading,
                                visualTransformation = if (confirmPasswordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { submitRegistration() }
                                ),
                                trailingIcon = {
                                    IconButton(
                                        onClick = { confirmPasswordVisible = !confirmPasswordVisible },
                                        modifier = Modifier.sizeIn(
                                            minWidth = EasyPaySpacing.minTouchTarget,
                                            minHeight = EasyPaySpacing.minTouchTarget
                                        )
                                    ) {
                                        Icon(
                                            imageVector = if (confirmPasswordVisible) EasyPayIcons.VisibilityOff else EasyPayIcons.Visibility,
                                            contentDescription = if (confirmPasswordVisible) "Hide confirmation password" else "Show confirmation password",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                            PrimaryBankingButton(
                                text = "Create Account",
                                onClick = { submitRegistration() },
                                isLoading = isLoading,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(EasyPaySpacing.lg))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Already have an account?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onNavigateToLogin,
                            enabled = !isLoading,
                            modifier = Modifier.heightIn(min = EasyPaySpacing.minTouchTarget)
                        ) {
                            Text(
                                text = "Sign in",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
