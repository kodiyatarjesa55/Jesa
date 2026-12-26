package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.VerifiedAuthUiState

/**
 * Separate dedicated verified sign-in screen for private platform administration.
 * Never rendered to signed-in Gym Owners or Gym Members, never offers a role picker,
 * never hardcodes credentials, and explicitly keeps production Super Admin access
 * disabled when no live HTTPS backend is connected.
 */
@Composable
fun SuperAdminLoginScreen(
    authVerifyState: VerifiedAuthUiState,
    isBackendConfigured: Boolean,
    ambientGlowEnabled: Boolean = true,
    onBack: () -> Unit,
    onVerifyIdentity: (email: String, bearerIdToken: String?) -> Unit,
    onEnterAuthorizedDashboard: () -> Unit
) {
    BackHandler(onBack = onBack)

    var email by remember { mutableStateOf("") }
    var bearerToken by remember { mutableStateOf("") }

    PostLoginAnimatedBackdrop(ambientGlowEnabled = ambientGlowEnabled) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("super_admin_login_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite
                    )
                }
                Surface(
                    color = if (isBackendConfigured) ElectricBlue500.copy(alpha = 0.18f) else Navy850,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(
                        0.85.dp,
                        if (isBackendConfigured) ElectricBlue400.copy(alpha = 0.5f) else Slate400.copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isBackendConfigured) Icons.Rounded.VerifiedUser else Icons.Rounded.Science,
                            contentDescription = null,
                            tint = ElectricBlue400,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isBackendConfigured) "SERVER AUTH LIVE" else "PREVIEW MODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispInk
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .align(Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(ElectricBlue400, ElectricBlue700)
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = PureWhite.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = "Verified Account Sign-In",
                        tint = PureWhite,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Platform Verification",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureWhite
                    )
                    Text(
                        text = if (isBackendConfigured) {
                            "Authenticate with your verified account and server-issued ID token. Access roles are strictly resolved by the backend."
                        } else {
                            "Live backend authentication is not configured yet. Real Super Admin access remains disabled during preview testing."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400
                    )
                }

                if (!isBackendConfigured) {
                    NoticeBanner(
                        title = "PREVIEW MODE · Real Super Admin Disabled",
                        body = "AUTH_API_BASE_URL is not required during demo development. Verifying the configured owner email opens a sample-data UI preview only — never real production access.",
                        icon = Icons.Rounded.Science,
                        tint = ElectricBlue400
                    )
                }

                GlassCard(
                    shape = RoundedCornerShape(24.dp),
                    accentBorderColor = ElectricBlue500.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "Verified Account Credentials",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Authorized Email") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.AlternateEmail,
                                    contentDescription = null,
                                    tint = ElectricBlue400
                                )
                            },
                            singleLine = true,
                            colors = jesaTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("verified_email_input")
                        )

                        if (isBackendConfigured) {
                            OutlinedTextField(
                                value = bearerToken,
                                onValueChange = { bearerToken = it },
                                label = { Text("Server ID Token (Bearer)") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = null,
                                        tint = ElectricBlue400
                                    )
                                },
                                singleLine = true,
                                colors = jesaTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verified_token_input")
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = Slate400,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "No passwords or API keys stored on device. Client roles cannot be selected.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate400
                                )
                            }
                        }

                        when (authVerifyState) {
                            VerifiedAuthUiState.Idle -> Unit
                            VerifiedAuthUiState.Verifying -> {
                                Row(
                                    modifier = Modifier.padding(top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = ElectricBlue400
                                    )
                                    Text(
                                        text = "Verifying account authorization...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate300
                                    )
                                }
                            }
                            is VerifiedAuthUiState.Denied -> {
                                Surface(
                                    color = StatusExpiredDarkBg,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(0.8.dp, StatusExpiredDarkText.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.GppBad,
                                            contentDescription = null,
                                            tint = StatusExpiredDarkText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = authVerifyState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StatusExpiredDarkText,
                                            modifier = Modifier.testTag("verified_auth_denied_msg")
                                        )
                                    }
                                }
                            }
                            is VerifiedAuthUiState.SuperAdminAuthorized -> {
                                Surface(
                                    color = ElectricBlue500.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ElectricBlue400.copy(alpha = 0.6f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (authVerifyState.isServerVerified) Icons.Rounded.Verified else Icons.Rounded.Science,
                                                contentDescription = null,
                                                tint = ElectricBlue400,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = if (authVerifyState.isServerVerified) {
                                                    "Server-Verified Platform Access"
                                                } else {
                                                    "UI Preview Only · Prod Access Disabled"
                                                },
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                color = ElectricBlue400
                                            )
                                        }
                                        Text(
                                            text = authVerifyState.email,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PureWhite
                                        )
                                        if (!authVerifyState.isServerVerified) {
                                            Text(
                                                text = "Opens sample-data dashboard preview. Real Super Admin access activates only after deploying AUTH_API_BASE_URL.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Slate300
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (authVerifyState is VerifiedAuthUiState.SuperAdminAuthorized) {
                            ElectricPrimaryButton(
                                text = if (authVerifyState.isServerVerified) "Open Platform Dashboard" else "Open Dashboard Preview",
                                onClick = onEnterAuthorizedDashboard,
                                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("enter_verified_super_admin_btn")
                            )
                        } else {
                            ElectricPrimaryButton(
                                text = "Verify Identity",
                                onClick = { onVerifyIdentity(email, bearerToken.ifBlank { null }) },
                                enabled = email.isNotBlank() && authVerifyState != VerifiedAuthUiState.Verifying,
                                trailingIcon = Icons.Rounded.Shield,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verify_identity_submit_btn")
                            )
                        }
                    }
                }

                // Security safeguards summary card
                GlassCard(
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Backend Security Requirements",
                            style = MaterialTheme.typography.labelLarge,
                            color = CrispInk
                        )
                        SecurityChecklistLine("Server verifies signed OIDC/Google token & email_verified = true")
                        SecurityChecklistLine("PostgreSQL RLS blocks cross-tenant reads & self-elevation")
                        SecurityChecklistLine("Gym Owners & Members never see platform routes")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SecurityChecklistLine(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircleOutline,
            contentDescription = null,
            tint = ElectricBlue400,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Slate400
        )
    }
}
