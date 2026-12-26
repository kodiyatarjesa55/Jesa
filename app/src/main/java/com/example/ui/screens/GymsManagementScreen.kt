package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GymTenant
import com.example.data.model.MemberRecord
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.PostgresSchemaReference
import com.example.ui.components.GlassCard
import com.example.ui.components.GymLogoBadge
import com.example.ui.components.LuxuryBackdrop
import com.example.ui.components.NoticeBanner
import com.example.ui.components.jesaTextFieldColors
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*
import com.example.ui.viewmodel.formatInr

@Composable
fun GymsManagementScreen(
    gyms: List<GymTenant>,
    activeTenantId: String,
    allMembers: List<MemberRecord>,
    allPayments: List<PaymentRecord>,
    isPreviewMode: Boolean = false,
    onSelectTenantScope: (String) -> Unit,
    onToggleGymActive: (String) -> Unit,
    onRegisterGym: (name: String, owner: String, city: String, state: String, phone: String, primaryHex: Long) -> Unit
) {
    val strings = LocalAppStrings.current
    var showRegisterDialog by remember { mutableStateOf(false) }
    var showSchema by remember { mutableStateOf(false) }

    LuxuryBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isPreviewMode) {
                    item {
                        NoticeBanner(
                            title = "PREVIEW MODE · Production Super Admin Disabled",
                            body = "No live backend is connected yet. Changes affect local sample data only until real authentication, verified email sign-in, and server-side authorization are configured.",
                            icon = Icons.Rounded.Science,
                            tint = ElectricBlue400
                        )
                    }
                }
                item {
                    Text(
                        text = "${strings.kpiRegisteredGyms} (${gyms.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Each gym has an isolated tenant ID, custom brand theme, and dedicated Android package.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(gyms, key = { it.gymId }) { gym ->
                    val memberCount = allMembers.count { it.gymId == gym.gymId }
                    val collected = allPayments.filter { it.gymId == gym.gymId && it.status == PaymentStatus.PAID }.sumOf { it.amountInr }
                    val isCurrentScope = gym.gymId == activeTenantId
                    val tenantColor = Color(gym.brandPrimaryHex)

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        accentBorderColor = if (isCurrentScope) tenantColor else null,
                        contentPadding = PaddingValues(15.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GymLogoBadge(
                                    initials = gym.logoInitials,
                                    primaryColor = tenantColor,
                                    secondaryColor = Color(gym.brandSecondaryHex),
                                    size = 48.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(gym.gymName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${gym.city}, ${gym.state} · Owner: ${gym.ownerName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        gym.appPackageId,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tenantColor
                                    )
                                }
                                Switch(
                                    checked = gym.isActive,
                                    onCheckedChange = { onToggleGymActive(gym.gymId) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Text("$memberCount members", style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        formatInr(collected),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StatusActiveDarkText
                                    )
                                }
                                TextButton(
                                    onClick = { onSelectTenantScope(gym.gymId) },
                                    modifier = Modifier.testTag("inspect_gym_${gym.gymId}")
                                ) {
                                    Text(
                                        text = if (isCurrentScope) "Active Scope" else "Inspect Tenant",
                                        color = tenantColor
                                    )
                                }
                            }
                        }
                    }
                }

                // PostgreSQL Multi-Tenant Schema Reference Card
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        accentBorderColor = ElectricBlue500.copy(alpha = 0.4f),
                        onClick = { showSchema = !showSchema },
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storage,
                                    contentDescription = null,
                                    tint = ElectricBlue400
                                )
                                Column {
                                    Text(
                                        strings.schemaReferenceTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        "Backend blueprint with Row-Level Security",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showSchema) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        AnimatedVisibility(visible = showSchema) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MatteBlack.copy(alpha = 0.88f))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = PostgresSchemaReference.schemaOverview,
                                    color = Color(0xFFBBD7FF),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    modifier = Modifier.horizontalScroll(rememberScrollState())
                                )
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showRegisterDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = PureWhite,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_gym_fab")
            ) {
                Icon(Icons.Rounded.AddBusiness, contentDescription = strings.addGym)
            }
        }
    }

    if (showRegisterDialog) {
        var name by remember { mutableStateOf("") }
        var owner by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("Vadodara") }
        var stateName by remember { mutableStateOf("Gujarat") }
        var phone by remember { mutableStateOf("+91 ") }
        var selectedHex by remember { mutableStateOf(BrandPalettePresets.first().primaryHex) }

        AlertDialog(
            onDismissRequest = { showRegisterDialog = false },
            containerColor = Navy900,
            title = { Text(strings.addGym, color = PureWhite) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Gym Name") }, singleLine = true, colors = jesaTextFieldColors())
                    OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Owner Name") }, singleLine = true, colors = jesaTextFieldColors())
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, colors = jesaTextFieldColors())
                    OutlinedTextField(value = stateName, onValueChange = { stateName = it }, label = { Text("State") }, singleLine = true, colors = jesaTextFieldColors())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, colors = jesaTextFieldColors())
                    Text("Brand Color", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BrandPalettePresets.take(5).forEach { opt ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(opt.primaryHex))
                                    .clickable { selectedHex = opt.primaryHex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selectedHex == opt.primaryHex) {
                                    Icon(Icons.Rounded.Check, contentDescription = opt.label, tint = PureWhite, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && owner.isNotBlank()) {
                            onRegisterGym(name, owner, city, stateName, phone, selectedHex)
                            showRegisterDialog = false
                        }
                    },
                    enabled = name.isNotBlank() && owner.isNotBlank()
                ) {
                    Text(strings.addGym)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegisterDialog = false }) { Text("Cancel") }
            }
        )
    }
}
