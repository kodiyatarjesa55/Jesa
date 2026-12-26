package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*

@Composable
fun QrAttendanceScreen(
    session: SessionUser,
    activeGym: GymTenant,
    members: List<MemberRecord>,
    attendance: List<AttendanceRecord>,
    onCheckInByCode: (String) -> Boolean
) {
    val strings = LocalAppStrings.current
    val primaryColor = Color(activeGym.brandPrimaryHex)
    val isMember = session.role == UserRole.GYM_MEMBER
    var codeInput by remember { mutableStateOf(members.firstOrNull { it.status == MembershipStatus.ACTIVE }?.memberCode ?: "") }

    LuxuryBackdrop(accentColor = primaryColor) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isMember) {
                val myProfile = members.firstOrNull()
                if (myProfile != null) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            accentBorderColor = primaryColor,
                            contentPadding = PaddingValues(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                                        GymLogoBadge(
                                            initials = activeGym.logoInitials,
                                            primaryColor = primaryColor,
                                            secondaryColor = Color(activeGym.brandSecondaryHex),
                                            size = 40.dp
                                        )
                                        Column {
                                            Text(activeGym.gymName, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                strings.qrPassTitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    StatusPill(status = myProfile.status)
                                }

                                QrMatrixCanvas(
                                    payload = "${activeGym.gymId}:${myProfile.memberCode}:v1",
                                    accentColor = primaryColor,
                                    modifier = Modifier.size(220.dp)
                                )

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = myProfile.fullName,
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Text(
                                        text = "${myProfile.memberCode} · ${myProfile.planName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = primaryColor
                                    )
                                }

                                TenantIsolationChip(tenantCode = activeGym.tenantCode)
                            }
                        }
                    }
                }
            } else {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        accentBorderColor = primaryColor.copy(alpha = 0.6f),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Front-Desk QR Check-In", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        strings.qrTenantIsolated,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TenantIsolationChip(tenantCode = activeGym.tenantCode)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                QrMatrixCanvas(
                                    payload = "DESK:${activeGym.gymId}:${codeInput.ifBlank { "READY" }}",
                                    accentColor = primaryColor,
                                    modifier = Modifier.size(168.dp)
                                )
                            }

                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = it.uppercase() },
                                label = { Text("Enter or Scan Member Code") },
                                leadingIcon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = ElectricBlue400) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = jesaTextFieldColors(primaryColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("qr_code_input")
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(members.take(5), key = { it.memberId }) { m ->
                                    SuggestionChip(
                                        onClick = { codeInput = m.memberCode },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = Navy900.copy(alpha = 0.85f),
                                            labelColor = CrispInk
                                        ),
                                        border = BorderStroke(0.85.dp, primaryColor.copy(alpha = 0.42f)),
                                        label = { Text("${m.memberCode} (${m.fullName.substringBefore(' ')})") }
                                    )
                                }
                            }

                            ElectricPrimaryButton(
                                text = strings.qrSimulateCheckIn,
                                leadingIcon = Icons.Rounded.VerifiedUser,
                                onClick = { onCheckInByCode(codeInput) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("qr_verify_button")
                            )

                            Text(
                                text = "Note: Demo mode verifies tokens inside ${activeGym.gymName} only. Cross-tenant codes are automatically rejected.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Attendance Log (${attendance.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (attendance.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Text(
                            "No attendance logs recorded yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(attendance, key = { it.attendanceId }) { log ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = StatusActiveDarkText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(log.memberName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${log.memberCode} · ${log.method} · ${log.qrTokenHash}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(log.checkInTime, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    log.dateLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
