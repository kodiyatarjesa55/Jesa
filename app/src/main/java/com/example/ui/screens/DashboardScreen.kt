package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.navigation.AppRoutes
import com.example.ui.theme.*
import com.example.ui.viewmodel.formatInr

@Composable
fun DashboardScreen(
    session: SessionUser,
    activeGym: GymTenant,
    allGyms: List<GymTenant>,
    members: List<MemberRecord>,
    allPlatformMembers: List<MemberRecord>,
    payments: List<PaymentRecord>,
    expenses: List<ExpenseRecord>,
    attendance: List<AttendanceRecord>,
    onSelectTenant: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onStageWhatsApp: (MemberRecord, WhatsAppTemplateType) -> Unit,
    isVerifiedSuperAdmin: Boolean = false,
    ambientGlowEnabled: Boolean = true
) {
    val strings = LocalAppStrings.current
    val isSuperAdmin = isVerifiedSuperAdmin
    val primaryColor = Color(activeGym.brandPrimaryHex)
    val secondaryColor = Color(activeGym.brandSecondaryHex)

    val activeMembers = members.count { it.status == MembershipStatus.ACTIVE }
    val expiringSoon = members.filter { it.status == MembershipStatus.EXPIRING_SOON || it.status == MembershipStatus.EXPIRED }
    val pendingFees = payments.filter { it.status != PaymentStatus.PAID }.sumOf { it.amountInr }
    val totalIncome = payments.filter { it.status == PaymentStatus.PAID }.sumOf { it.amountInr }
    val totalExpense = expenses.sumOf { it.amountInr }
    val netBalance = totalIncome - totalExpense
    val todayCheckIns = attendance.count { it.dateLabel == "Today" }

    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_gym_hero)
    } else null
    val heroImageRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_gym_hero)
            .allowHardware(false)
            .crossfade(true)
            .build()
    }

    val heroTransition = rememberInfiniteTransition(label = "hero_rim")
    val rimPulse by heroTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_rim_pulse"
    )

    PostLoginAnimatedBackdrop(
        accentColor = primaryColor,
        ambientGlowEnabled = ambientGlowEnabled
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isSuperAdmin) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${strings.kpiRegisteredGyms} (${allGyms.size}) · Active Scope",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(allGyms, key = { it.gymId }) { gym ->
                                val selected = gym.gymId == activeGym.gymId
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectTenant(gym.gymId) },
                                    colors = jesaFilterChipColors(Color(gym.brandPrimaryHex)),
                                    border = jesaFilterChipBorder(selected, Color(gym.brandPrimaryHex)),
                                    label = { Text(gym.gymName, maxLines = 1) },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(Color(gym.brandPrimaryHex))
                                        )
                                    },
                                    modifier = Modifier.testTag("switch_tenant_${gym.gymId}")
                                )
                            }
                        }
                    }
                }
            }

            // Luxury Obsidian Hero Card over architectural gym photography
            item {
                val heroShape = RoundedCornerShape(26.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(192.dp)
                        .shadow(
                            elevation = 18.dp,
                            shape = heroShape,
                            spotColor = primaryColor.copy(alpha = 0.30f)
                        )
                        .clip(heroShape)
                        .border(
                            width = 1.35.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    ElectricBlue400.copy(alpha = rimPulse),
                                    primaryColor.copy(alpha = 0.70f),
                                    Color(0xFF1A2E57),
                                    ElectricBlue400.copy(alpha = 0.25f)
                                )
                            ),
                            shape = heroShape
                        )
                        .background(MatteBlack)
                ) {
                    AsyncImage(
                        model = heroImageRequest,
                        contentDescription = activeGym.gymName,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MatteBlack.copy(alpha = 0.92f),
                                        Navy900.copy(alpha = 0.62f),
                                        primaryColor.copy(alpha = 0.20f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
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
                                    initials = activeGym.logoInitials,
                                    primaryColor = primaryColor,
                                    secondaryColor = secondaryColor,
                                    size = 44.dp
                                )
                                Column {
                                    Text(
                                        text = activeGym.gymName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${activeGym.city}, ${activeGym.state}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFC7D7EE)
                                    )
                                }
                            }
                            TenantIsolationChip(tenantCode = activeGym.tenantCode)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = strings.kpiNetProfit.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlue400
                                )
                                Text(
                                    text = formatInr(netBalance),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = PureWhite
                                )
                            }
                            Surface(
                                color = Navy900.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.8.dp, PureWhite.copy(alpha = 0.16f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCode2,
                                        contentDescription = null,
                                        tint = ElectricBlue400,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "$todayCheckIns ${strings.kpiTodayCheckIns}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2x2 Glass KPI Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiCard(
                            title = if (isSuperAdmin) strings.kpiRegisteredGyms else strings.kpiTotalMembers,
                            value = if (isSuperAdmin) "${allGyms.size}" else "${members.size}",
                            subtitle = if (isSuperAdmin) "${allPlatformMembers.size} platform members" else "$activeMembers ${strings.kpiActiveMembers}",
                            icon = if (isSuperAdmin) Icons.Rounded.Apartment else Icons.Rounded.Groups,
                            accentColor = primaryColor,
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            title = strings.kpiExpiringSoon,
                            value = "${expiringSoon.size}",
                            subtitle = "Renewal focus",
                            icon = Icons.Rounded.Schedule,
                            accentColor = StatusWarningDarkText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiCard(
                            title = strings.kpiMonthlyIncome,
                            value = formatInr(totalIncome),
                            subtitle = "Sample collected",
                            icon = Icons.Rounded.TrendingUp,
                            accentColor = StatusActiveDarkText,
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            title = strings.kpiPendingFees,
                            value = formatInr(pendingFees),
                            subtitle = "${payments.count { it.status != PaymentStatus.PAID }} invoices",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            accentColor = StatusExpiredDarkText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Quick Actions Glass Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionGlassTile(
                        label = strings.navMembers,
                        icon = Icons.Rounded.PersonAddAlt1,
                        color = primaryColor,
                        onClick = { onNavigate(AppRoutes.MEMBERS) },
                        modifier = Modifier.weight(1f),
                        testTag = "qa_members"
                    )
                    QuickActionGlassTile(
                        label = strings.navQr,
                        icon = Icons.Rounded.QrCodeScanner,
                        color = ElectricBlue400,
                        onClick = { onNavigate(AppRoutes.QR) },
                        modifier = Modifier.weight(1f),
                        testTag = "qa_qr"
                    )
                    QuickActionGlassTile(
                        label = strings.navFinance,
                        icon = Icons.Rounded.ReceiptLong,
                        color = StatusActiveDarkText,
                        onClick = { onNavigate(AppRoutes.FINANCE) },
                        modifier = Modifier.weight(1f),
                        testTag = "qa_finance"
                    )
                    QuickActionGlassTile(
                        label = if (isSuperAdmin) strings.navGyms else strings.navBranding,
                        icon = if (isSuperAdmin) Icons.Rounded.Apartment else Icons.Rounded.Palette,
                        color = ElectricBlue400,
                        onClick = { onNavigate(if (isSuperAdmin) AppRoutes.GYMS else AppRoutes.BRANDING) },
                        modifier = Modifier.weight(1f),
                        testTag = "qa_brand"
                    )
                }
            }

            // Income vs Expense Luxury Gradient Bar Chart
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${strings.kpiMonthlyIncome} vs ${strings.kpiMonthlyExpense}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Last 5 months · Sample ledger (INR)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onNavigate(AppRoutes.FINANCE) }) {
                            Text(strings.reportTab, color = primaryColor)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    IncomeExpenseChart(
                        labels = listOf("Aug", "Sep", "Oct", "Nov", "Dec"),
                        incomeValues = listOf(42000, 48500, 51200, 46000, totalIncome.coerceAtLeast(15000)),
                        expenseValues = listOf(31000, 34000, 32500, 35500, totalExpense.coerceAtLeast(10000)),
                        primaryColor = primaryColor
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ChartLegendDot(color = primaryColor, label = strings.kpiMonthlyIncome)
                        ChartLegendDot(color = Color(0xFF334A73), label = strings.kpiMonthlyExpense)
                    }
                }
            }

            // Weekly QR Attendance Area Chart
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Attendance Momentum",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Sample 7-day QR check-in volume",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = primaryColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "$todayCheckIns today",
                                style = MaterialTheme.typography.labelSmall,
                                color = primaryColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val boost = todayCheckIns.coerceAtLeast(1)
                    AttendanceTrendChart(
                        labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                        values = listOf(18, 24, 21, 27, 29, 22, 16 + boost),
                        accentColor = primaryColor
                    )
                }
            }

            // Expiring Soon / Renewal Follow-up List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.kpiExpiringSoon,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = { onNavigate(AppRoutes.MEMBERS) }) {
                        Text(strings.filterAll, color = primaryColor)
                    }
                }
            }

            if (expiringSoon.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Text(
                            text = "All memberships in ${activeGym.gymName} are active.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(expiringSoon.take(4), key = { it.memberId }) { member ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(primaryColor.copy(alpha = 0.16f))
                                    .border(0.8.dp, primaryColor.copy(alpha = 0.35f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = member.fullName.split(" ").take(2).joinToString("") { it.take(1) },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = primaryColor
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${member.planName} · Exp: ${member.expiryDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(status = member.status)
                            IconButton(
                                onClick = {
                                    onStageWhatsApp(
                                        member,
                                        if (member.status == MembershipStatus.EXPIRED) WhatsAppTemplateType.EXPIRY_ALERT
                                        else WhatsAppTemplateType.RENEWAL_REMINDER
                                    )
                                },
                                modifier = Modifier.testTag("draft_wa_${member.memberId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Chat,
                                    contentDescription = strings.stageWhatsApp,
                                    tint = WhatsAppGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Recent QR Check-ins
            item {
                Text(
                    text = strings.kpiTodayCheckIns,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(attendance.take(4), key = { it.attendanceId }) { log ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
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
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = log.memberName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${log.memberCode} · ${log.method}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "${log.dateLabel}, ${log.checkInTime}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun QuickActionGlassTile(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    GlassCard(
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        onClick = onClick,
        contentPadding = PaddingValues(vertical = 13.dp, horizontal = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(color.copy(alpha = 0.16f))
                    .border(0.6.dp, color.copy(alpha = 0.35f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
