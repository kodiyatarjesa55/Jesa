package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ElectricBlue400
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusActiveDarkText
import com.example.ui.theme.StatusExpiredDarkText
import com.example.ui.viewmodel.formatInr

@Composable
fun MemberProfileScreen(
    gym: GymTenant,
    member: MemberRecord?,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    darkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSwitchRole: () -> Unit
) {
    val strings = LocalAppStrings.current
    val primaryColor = Color(gym.brandPrimaryHex)

    PostLoginAnimatedBackdrop(accentColor = primaryColor, ambientGlowEnabled = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (member == null) {
                Text("Member record not found.", style = MaterialTheme.typography.titleMedium)
                return@Column
            }

            // VIP Dark Membership Glass Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                accentBorderColor = primaryColor.copy(alpha = 0.72f),
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GymLogoBadge(
                                initials = gym.logoInitials,
                                primaryColor = primaryColor,
                                secondaryColor = Color(gym.brandSecondaryHex),
                                size = 46.dp
                            )
                            Column {
                                Text(member.fullName, style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "${member.memberCode} · ${gym.gymName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusPill(status = member.status)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Active Plan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(member.planName, style = MaterialTheme.typography.titleMedium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Expiry Date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(member.expiryDate, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard(
                    title = "Visits This Month",
                    value = "${member.visitsThisMonth}",
                    subtitle = member.lastCheckIn,
                    icon = Icons.Rounded.EventAvailable,
                    accentColor = StatusActiveDarkText,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = strings.kpiPendingFees,
                    value = formatInr(member.feesDueInr),
                    subtitle = if (member.feesDueInr == 0) "All clear" else "Due at desk",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    accentColor = if (member.feesDueInr == 0) StatusActiveDarkText else StatusExpiredDarkText,
                    modifier = Modifier.weight(1f)
                )
            }

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("My Profile", style = MaterialTheme.typography.titleMedium)
                        TenantIsolationChip(tenantCode = "SELF ONLY")
                    }
                    DetailRow("Phone", member.phone)
                    DetailRow("Email", member.email)
                    DetailRow("Joined", member.joinDate)
                    DetailRow("Emergency Contact", member.emergencyContact)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Gym Contact", style = MaterialTheme.typography.labelLarge, color = primaryColor)
                    DetailRow("Desk Phone", gym.contactPhone)
                    DetailRow("Location", "${gym.city}, ${gym.state}")
                }
            }

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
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
                border = BorderStroke(1.dp, ElectricBlue400.copy(alpha = 0.48f))
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = ElectricBlue400)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.switchRole, color = PureWhite)
            }
        }
    }
}

@Composable
fun MemberPaymentsScreen(
    payments: List<PaymentRecord>
) {
    val strings = LocalAppStrings.current
    LuxuryBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(strings.navPayments, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(6.dp))
                NoticeBanner(
                    title = "Personal Payment History",
                    body = strings.paymentsDisclaimer,
                    icon = Icons.Rounded.Info,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (payments.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Text(
                            "No payment records found for your profile.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(payments, key = { it.paymentId }) { pay ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(pay.planName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${pay.paymentDate} · ${pay.method.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    pay.receiptNumber,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(formatInr(pay.amountInr), style = MaterialTheme.typography.titleMedium)
                                PaymentStatusPill(status = pay.status)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
