package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.GymTenant
import com.example.ui.components.*
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*

private enum class PublicDemoRole {
    GYM_OWNER,
    GYM_MEMBER
}

@Composable
fun LoginScreen(
    gyms: List<GymTenant>,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    darkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    isBackendConfigured: Boolean,
    onBackToWelcome: (() -> Unit)? = null,
    onEnterGymOwner: (String?) -> Unit,
    onEnterGymMember: (String?) -> Unit,
    onOpenVerifiedLogin: () -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedRole by remember { mutableStateOf(PublicDemoRole.GYM_OWNER) }
    var selectedGymId by remember(gyms) { mutableStateOf(gyms.firstOrNull()?.gymId) }

    if (onBackToWelcome != null) {
        BackHandler(onBack = onBackToWelcome)
    }

    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_login_lobby)
    } else null
    val lobbyImageRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_login_lobby)
            .allowHardware(false)
            .crossfade(true)
            .build()
    }

    LuxuryBackdrop(ambientGlowEnabled = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Futuristic dark architectural gym lobby photography banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(262.dp)
                    .background(MatteBlack)
            ) {
                AsyncImage(
                    model = lobbyImageRequest,
                    contentDescription = "JESA Gym Lobby",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to MatteBlack.copy(alpha = 0.56f),
                                    0.50f to Navy900.copy(alpha = 0.52f),
                                    1.0f to MatteBlack.copy(alpha = 0.96f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBackToWelcome != null) {
                        IconButton(
                            onClick = onBackToWelcome,
                            modifier = Modifier.testTag("login_back_welcome_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = PureWhite
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        LanguageSelectorRow(
                            selected = selectedLanguage,
                            onSelect = onSelectLanguage,
                            onDarkSurface = true
                        )
                    }
                    IconButton(
                        onClick = { onToggleDarkTheme(!darkTheme) },
                        modifier = Modifier.testTag("login_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Rounded.AutoAwesome else Icons.Rounded.Brightness2,
                            contentDescription = if (darkTheme) "Ambient Blue Glow" else "Stealth Matte",
                            tint = if (darkTheme) ElectricBlue400 else Slate300,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GymLogoBadge(
                            initials = "JG",
                            primaryColor = ElectricBlue500,
                            secondaryColor = ElectricBlue700,
                            size = 46.dp
                        )
                        Column {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.headlineLarge,
                                color = PureWhite
                            )
                            Text(
                                text = strings.platformSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFC2D4EE)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 18.dp, vertical = 18.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                NoticeBanner(
                    title = if (!isBackendConfigured) "PREVIEW MODE · Backend Not Connected" else strings.securityIsolationBadge,
                    body = if (!isBackendConfigured) {
                        "UI testing runs without AUTH_API_BASE_URL. Production Super Admin access is disabled until real backend authentication, verified email sign-in, and server-side authorization are configured."
                    } else {
                        strings.demoModeNotice
                    },
                    icon = if (!isBackendConfigured) Icons.Rounded.Science else Icons.Rounded.Info,
                    tint = ElectricBlue400
                )

                Text(
                    text = strings.selectRoleTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )

                // Public role cards: ONLY Gym Owner and Gym Member are exposed.
                LuxuryRoleCard(
                    title = strings.roleGymOwner,
                    description = strings.roleGymOwnerDesc,
                    icon = Icons.Rounded.Storefront,
                    selected = selectedRole == PublicDemoRole.GYM_OWNER,
                    onClick = { selectedRole = PublicDemoRole.GYM_OWNER },
                    testTag = "role_gym_owner"
                )

                LuxuryRoleCard(
                    title = strings.roleGymMember,
                    description = strings.roleGymMemberDesc,
                    icon = Icons.Rounded.Badge,
                    selected = selectedRole == PublicDemoRole.GYM_MEMBER,
                    onClick = { selectedRole = PublicDemoRole.GYM_MEMBER },
                    testTag = "role_gym_member"
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Select Gym Tenant",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    gyms.forEach { gym ->
                        val isChosen = gym.gymId == selectedGymId
                        val tenantAccent = Color(gym.brandPrimaryHex)
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tenant_pick_${gym.gymId}"),
                            shape = RoundedCornerShape(18.dp),
                            accentBorderColor = if (isChosen) tenantAccent else null,
                            onClick = { selectedGymId = gym.gymId },
                            contentPadding = PaddingValues(13.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GymLogoBadge(
                                    initials = gym.logoInitials,
                                    primaryColor = tenantAccent,
                                    secondaryColor = Color(gym.brandSecondaryHex),
                                    size = 40.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = gym.gymName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${gym.city}, ${gym.state} · ${gym.tenantCode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isChosen) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = tenantAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                ElectricPrimaryButton(
                    text = strings.enterDemoButton,
                    onClick = {
                        when (selectedRole) {
                            PublicDemoRole.GYM_OWNER -> onEnterGymOwner(selectedGymId)
                            PublicDemoRole.GYM_MEMBER -> onEnterGymMember(selectedGymId)
                        }
                    },
                    trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("enter_workspace_button")
                )

                // Neutral verified-account sign-in link (never advertises private roles).
                TextButton(
                    onClick = onOpenVerifiedLogin,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("verified_account_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sign in with Verified Account",
                        style = MaterialTheme.typography.labelLarge,
                        color = Slate400
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun LuxuryRoleCard(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        accentBorderColor = if (selected) ElectricBlue500 else null,
        onClick = onClick,
        contentPadding = PaddingValues(15.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (selected) Brush.linearGradient(listOf(ElectricBlue400, ElectricBlue700))
                        else Brush.linearGradient(listOf(Navy800, Navy850))
                    )
                    .border(
                        width = 0.75.dp,
                        color = if (selected) PureWhite.copy(alpha = 0.30f) else ElectricBlue400.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) PureWhite else ElectricBlue400,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) ElectricBlue500 else Color.Transparent)
                    .border(
                        width = if (selected) 0.dp else 1.5.dp,
                        color = if (selected) Color.Transparent else ElectricBlue400.copy(alpha = 0.35f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
