package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.GymTenant
import com.example.ui.components.*
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrandPalettePresets
import com.example.ui.theme.ElectricBlue400
import com.example.ui.theme.PureWhite

@Composable
fun BrandingScreen(
    gym: GymTenant,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    darkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSaveBranding: (
        gymId: String,
        gymName: String,
        tagline: String,
        logoInitials: String,
        contactPhone: String,
        contactEmail: String,
        whatsappNumber: String,
        primaryHex: Long,
        secondaryHex: Long
    ) -> Unit,
    onSwitchRole: () -> Unit
) {
    val strings = LocalAppStrings.current
    var gymName by remember(gym.gymId) { mutableStateOf(gym.gymName) }
    var tagline by remember(gym.gymId) { mutableStateOf(gym.tagline) }
    var initials by remember(gym.gymId) { mutableStateOf(gym.logoInitials) }
    var phone by remember(gym.gymId) { mutableStateOf(gym.contactPhone) }
    var email by remember(gym.gymId) { mutableStateOf(gym.contactEmail) }
    var whatsapp by remember(gym.gymId) { mutableStateOf(gym.whatsappNumber) }
    var primaryHex by remember(gym.gymId) { mutableStateOf(gym.brandPrimaryHex) }
    var secondaryHex by remember(gym.gymId) { mutableStateOf(gym.brandSecondaryHex) }

    LuxuryBackdrop(accentColor = Color(primaryHex), ambientGlowEnabled = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(strings.brandingTitle, style = MaterialTheme.typography.headlineSmall)
                Text(
                    strings.brandingSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Live White-Label Preview Glass Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                accentBorderColor = Color(primaryHex),
                contentPadding = PaddingValues(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GymLogoBadge(
                        initials = initials.ifBlank { "JG" },
                        primaryColor = Color(primaryHex),
                        secondaryColor = Color(secondaryHex),
                        size = 58.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            gymName.ifBlank { "Gym Name" },
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            tagline.ifBlank { "Fitness Studio" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            gym.appPackageId,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(primaryHex)
                        )
                    }
                }
            }

            // Color Palette Swatches
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Brand Accent Color", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BrandPalettePresets.forEach { preset ->
                            val selected = primaryHex == preset.primaryHex
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.primaryHex))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) PureWhite else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        primaryHex = preset.primaryHex
                                        secondaryHex = preset.secondaryHex
                                    }
                                    .testTag("brand_color_${preset.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = preset.label,
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Details form inside glass card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    OutlinedTextField(
                        value = gymName,
                        onValueChange = { gymName = it },
                        label = { Text("Branded Gym Name") },
                        singleLine = true,
                        colors = jesaTextFieldColors(Color(primaryHex)),
                        modifier = Modifier.fillMaxWidth().testTag("brand_gym_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = initials,
                            onValueChange = { initials = it.take(2).uppercase() },
                            label = { Text("Logo (2 Letters)") },
                            singleLine = true,
                            colors = jesaTextFieldColors(Color(primaryHex)),
                            modifier = Modifier.width(120.dp)
                        )
                        OutlinedTextField(
                            value = tagline,
                            onValueChange = { tagline = it },
                            label = { Text("Tagline") },
                            singleLine = true,
                            colors = jesaTextFieldColors(Color(primaryHex)),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Contact Phone") },
                        singleLine = true,
                        colors = jesaTextFieldColors(Color(primaryHex)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Contact Email") },
                        singleLine = true,
                        colors = jesaTextFieldColors(Color(primaryHex)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it },
                        label = { Text("WhatsApp Business Number (Future)") },
                        singleLine = true,
                        colors = jesaTextFieldColors(Color(primaryHex)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ElectricPrimaryButton(
                        text = strings.saveBranding,
                        leadingIcon = Icons.Rounded.Palette,
                        onClick = {
                            onSaveBranding(gym.gymId, gymName, tagline, initials, phone, email, whatsapp, primaryHex, secondaryHex)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_branding_btn")
                    )
                }
            }

            // Preferences
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium)
                    LanguageSelectorRow(selected = selectedLanguage, onSelect = onSelectLanguage)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ambient Blue Glow", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (darkTheme) "Electric neon accents active" else "Stealth matte obsidian mode",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = darkTheme, onCheckedChange = onToggleDarkTheme)
                    }
                }
            }

            OutlinedButton(
                onClick = onSwitchRole,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue400.copy(alpha = 0.48f))
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = ElectricBlue400)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.switchRole, color = PureWhite)
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
