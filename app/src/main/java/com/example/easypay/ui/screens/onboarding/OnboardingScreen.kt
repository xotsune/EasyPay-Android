package com.example.easypay.ui.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.easypay.ui.components.PrimaryBankingButton
import com.example.easypay.ui.components.SwissSurfaceCard
import com.example.easypay.ui.theme.EasyPayBorder
import com.example.easypay.ui.theme.EasyPayIcons
import com.example.easypay.ui.theme.EasyPayRadius
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.theme.EasyPayTextStyles
import com.example.easypay.ui.theme.EasyPayThemeTokens

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val ext = EasyPayThemeTokens.colors

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = EasyPaySpacing.screenHorizontal, vertical = EasyPaySpacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PrimaryBankingButton(
                        text = "Get Started",
                        onClick = onFinish,
                        leadingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = EasyPaySpacing.maxContentWidth)
                    )
                }
            }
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
                    .fillMaxWidth()
                    .widthIn(max = EasyPaySpacing.maxContentWidth)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = EasyPaySpacing.screenHorizontal, vertical = EasyPaySpacing.xl)
            ) {
                // Swiss Brand Wordmark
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

                // Swiss Architectural Account Preview Visual (Theme-adaptive)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(EasyPayRadius.lg),
                    color = ext.heroCardBackground,
                    border = BorderStroke(EasyPayBorder.hairline, ext.heroCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(EasyPaySpacing.cardPadding)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DIGITAL WALLET",
                                style = EasyPayTextStyles.sectionOverline,
                                color = ext.heroCardMuted
                            )
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(EasyPayRadius.pill))
                                    .background(ext.heroCardAccent)
                            )
                        }
                        Spacer(modifier = Modifier.height(EasyPaySpacing.lg))
                        Text(
                            text = "Precision banking",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ext.heroCardContent
                        )
                        Spacer(modifier = Modifier.height(EasyPaySpacing.xxs))
                        Text(
                            text = "Clear balances, verified transfers, and transparent receipts in one place.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.heroCardMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(EasyPaySpacing.xxl))

                Text(
                    text = "Everyday banking,\nmade clear.",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

                Text(
                    text = "Manage your wallet, send and request money, and keep track of every transaction with zero clutter.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

                // 3 Crisp Swiss Capability Rows
                SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(EasyPaySpacing.md)) {
                        OnboardingFeatureRow(
                            icon = EasyPayIcons.ArrowUpRight,
                            title = "Direct Transfers",
                            subtitle = "Review fees and recipient details before you confirm."
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = EasyPaySpacing.sm),
                            thickness = EasyPayBorder.hairline,
                            color = ext.subtleDivider
                        )
                        OnboardingFeatureRow(
                            icon = EasyPayIcons.ArrowDownLeft,
                            title = "Payment Requests",
                            subtitle = "Request funds from contacts and track pending responses."
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = EasyPaySpacing.sm),
                            thickness = EasyPayBorder.hairline,
                            color = ext.subtleDivider
                        )
                        OnboardingFeatureRow(
                            icon = EasyPayIcons.Receipt,
                            title = "Complete History",
                            subtitle = "Filter transactions and inspect full payment receipts anytime."
                        )
                    }
                }

                Spacer(modifier = Modifier.height(EasyPaySpacing.md))
            }
        }
    }
}

@Composable
private fun OnboardingFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(EasyPayRadius.sm))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(EasyPaySpacing.sm))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
