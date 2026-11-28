package com.example.easypay.ui.screens.auth

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.easypay.ui.components.BannerType
import com.example.easypay.ui.components.FeedbackBanner
import com.example.easypay.ui.components.PrimaryBankingButton
import com.example.easypay.ui.components.SwissSurfaceCard
import com.example.easypay.ui.components.SwissTextField
import com.example.easypay.ui.theme.EasyPayIcons
import com.example.easypay.ui.theme.EasyPayRadius
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.theme.EasyPayTextStyles
import com.example.easypay.ui.viewmodels.LoginState
import com.example.easypay.ui.viewmodels.LoginViewModel

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val isLoading = uiState is LoginState.Loading

    LaunchedEffect(uiState) {
        if (uiState is LoginState.Success) {
            onLoginSuccess()
        }
    }

    fun submitLogin() {
        val trimmedEmail = email.trim()
        emailError = when {
            trimmedEmail.isBlank() -> "Enter your email address."
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Enter a valid email address."
            else -> null
        }
        passwordError = if (password.isBlank()) "Enter your password." else null

        if (emailError == null && passwordError == null) {
            focusManager.clearFocus()
            viewModel.login(trimmedEmail, password)
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { paddingValues ->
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
                    .padding(horizontal = EasyPaySpacing.screenHorizontal, vertical = EasyPaySpacing.xxl)
            ) {
                // Brand Mark
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs)
                ) {
                    Text(
                        text = "EASYPAY",
                        style = EasyPayTextStyles.sectionOverline,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Spacer(modifier = Modifier.height(EasyPaySpacing.xxl))

                Text(
                    text = "Sign in",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(modifier = Modifier.height(EasyPaySpacing.xxs))
                Text(
                    text = "Access your EasyPay wallet, transfers, and transaction history.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                if (uiState is LoginState.Error) {
                    FeedbackBanner(
                        message = (uiState as LoginState.Error).message,
                        type = BannerType.Error,
                        title = "Sign in failed"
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
                                viewModel.clearError()
                            },
                            label = "Password",
                            errorText = passwordError,
                            enabled = !isLoading,
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { submitLogin() }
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

                        Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                        PrimaryBankingButton(
                            text = "Sign In",
                            onClick = { submitLogin() },
                            isLoading = isLoading,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(EasyPaySpacing.lg))

                // Subtle Security Reassurance
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = EasyPayIcons.ShieldCheck,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Your session is protected with encrypted credentials.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "New to EasyPay?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onNavigateToRegister,
                        enabled = !isLoading,
                        modifier = Modifier.heightIn(min = EasyPaySpacing.minTouchTarget)
                    ) {
                        Text(
                            text = "Create an account",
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
