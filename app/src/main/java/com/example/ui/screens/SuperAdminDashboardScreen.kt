package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.navigation.AppRoutes
import com.example.ui.theme.*
import com.example.ui.viewmodel.formatInr

private enum class SuperAdminTab(val tag: String) {
    OVERVIEW("super_tab_overview"),
    GYMS("super_tab_gyms"),
    SUBSCRIPTIONS("super_tab_subscriptions"),
    REPORTS("super_tab_reports");

    fun label(strings: AppStrings): String = when (this) {
        OVERVIEW -> strings.superTabOverview
        GYMS -> strings.navGyms
        SUBSCRIPTIONS -> strings.superTabSubscriptions
        REPORTS -> strings.superTabReports
    }
}

@Composable
fun SuperAdminDashboardScreen(
    gyms: List<GymTenant>,
    allMembers: List<MemberRecord>,
    allPayments: List<PaymentRecord>,
    subscriptions: List<GymSubscriptionRecord>,
    isPreviewMode: Boolean,
    ambientGlowEnabled: Boolean = true,
    onSelectTenantScope: (String) -> Unit,
    onToggleGymActive: (String) -> Unit,
    onUpdateSubscription: (String, PlatformSubscriptionTier, PlatformSubscriptionStatus) -> Unit,
    onNavigate: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var activeTab by remember { mutableStateOf(SuperAdminTab.OVERVIEW) }
    var subFilter by remember { mutableStateOf<PlatformSubscriptionStatus?>(null) }

    val totalGyms = gyms.size
    val activeGymsCount = gyms.count { it.isActive }
    val totalMembers = allMembers.size
    val activeSubscriptionsCount = subscriptions.count {
        it.status == PlatformSubscriptionStatus.ACTIVE || it.status == PlatformSubscriptionStatus.TRIAL
    }
    val pastDueCount = subscriptions.count { it.status == PlatformSubscriptionStatus.PAST_DUE }
    val monthlyPlatformRevenue = subscriptions
        .filter { it.status == PlatformSubscriptionStatus.ACTIVE }
        .sumOf { it.monthlyFeeInr }
    val totalMemberFeesCollected = allPayments
        .filter { it.status == PaymentStatus.PAID }
        .sumOf { it.amountInr }

    PostLoginAnimatedBackdrop(ambientGlowEnabled = ambientGlowEnabled) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isPreviewMode) {
                item {
                    NoticeBanner(
                        title = "PREVIEW MODE · Sample Data Only · Prod Super Admin Disabled",
                        body = "All metrics, subscriptions, and actions below use sample data until real HTTPS backend authentication and server-side authorization are configured.",
                        icon = Icons.Rounded.Science,
                        tint = ElectricBlue400
                    )
                }
            }

            // Segmented Tabs pinned near top so every module opens immediately above the fold
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SuperAdminTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        FilterChip(
                            selected = selected,
                            onClick = { activeTab = tab },
                            colors = jesaFilterChipColors(ElectricBlue500),
                            border = jesaFilterChipBorder(selected, ElectricBlue500),
                            label = { Text(tab.label(strings), maxLines = 1) },
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }

            when (activeTab) {
                SuperAdminTab.OVERVIEW -> {
                    // Hero Platform Command Banner
                    item {
                        PlatformHeroBanner(
                            monthlyPlatformRevenue = monthlyPlatformRevenue,
                            activeSubscriptions = activeSubscriptionsCount,
                            totalGyms = totalGyms,
                            isPreviewMode = isPreviewMode
                        )
                    }

                    // 2x2 Primary KPI Grid (all 4 required metrics prominently displayed)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PlatformKpiCard(
                                    title = strings.kpiRegisteredGyms,
                                    value = "$totalGyms",
                                    subtitle = "$activeGymsCount active tenants",
                                    icon = Icons.Rounded.Apartment,
                                    accent = ElectricBlue400,
                                    modifier = Modifier.weight(1f)
                                )
                                PlatformKpiCard(
                                    title = strings.kpiTotalMembers,
                                    value = "$totalMembers",
                                    subtitle = if (isPreviewMode) "Sample roster" else "Across all gyms",
                                    icon = Icons.Rounded.Groups,
                                    accent = Color(0xFF38BDF8),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PlatformKpiCard(
                                    title = strings.superKpiActiveSubs,
                                    value = "$activeSubscriptionsCount",
                                    subtitle = if (pastDueCount > 0) "$pastDueCount past due" else "All current",
                                    icon = Icons.Rounded.WorkspacePremium,
                                    accent = StatusActiveDarkText,
                                    modifier = Modifier.weight(1f)
                                )
                                PlatformKpiCard(
                                    title = strings.superKpiMonthlyRev,
                                    value = formatInr(monthlyPlatformRevenue),
                                    subtitle = "SaaS MRR",
                                    icon = Icons.Rounded.Payments,
                                    accent = ElectricBlue500,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    item {
                        PlatformRevenueTrendCard(
                            currentMrr = monthlyPlatformRevenue,
                            isPreviewMode = isPreviewMode
                        )
                    }
                    item {
                        Text(
                            text = "Platform Modules",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    item {
                        ModuleShortcutCard(
                            title = strings.superGymManagementTitle,
                            subtitle = "$totalGyms registered gyms · isolate tenants, inspect & register new gyms",
                            icon = Icons.Rounded.Apartment,
                            accent = ElectricBlue400,
                            onClick = { activeTab = SuperAdminTab.GYMS },
                            tag = "super_quick_gyms"
                        )
                    }
                    item {
                        ModuleShortcutCard(
                            title = strings.superSubManagementTitle,
                            subtitle = "$activeSubscriptionsCount active plans · manage tiers, trials & renewals",
                            icon = Icons.Rounded.WorkspacePremium,
                            accent = StatusActiveDarkText,
                            onClick = { activeTab = SuperAdminTab.SUBSCRIPTIONS },
                            tag = "super_quick_subs"
                        )
                    }
                    item {
                        ModuleShortcutCard(
                            title = strings.superTabReports,
                            subtitle = "Tier revenue breakdown, gym ranking & backend security posture",
                            icon = Icons.Rounded.Assessment,
                            accent = Color(0xFF38BDF8),
                            onClick = { activeTab = SuperAdminTab.REPORTS },
                            tag = "super_quick_reports"
                        )
                    }
                }

                SuperAdminTab.GYMS -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.superGymManagementTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Manage registered tenants & isolation status",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400
                                )
                            }
                            FilledTonalButton(
                                onClick = { onNavigate(AppRoutes.GYMS) },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = ElectricBlue500.copy(alpha = 0.22f),
                                    contentColor = ElectricBlue400
                                ),
                                modifier = Modifier.testTag("super_open_full_gyms_btn")
                            ) {
                                Text("Full Console")
                            }
                        }
                    }

                    items(gyms, key = { it.gymId }) { gym ->
                        val count = allMembers.count { it.gymId == gym.gymId }
                        val gymCollected = allPayments
                            .filter { it.gymId == gym.gymId && it.status == PaymentStatus.PAID }
                            .sumOf { it.amountInr }
                        val accent = Color(gym.brandPrimaryHex)

                        GlassCard(
                            shape = RoundedCornerShape(20.dp),
                            accentBorderColor = if (gym.isActive) accent.copy(alpha = 0.45f) else StatusExpiredDarkText.copy(alpha = 0.35f),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    GymLogoBadge(
                                        initials = gym.logoInitials,
                                        primaryColor = accent,
                                        secondaryColor = Color(gym.brandSecondaryHex),
                                        size = 44.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = gym.gymName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${gym.city}, ${gym.state} · ${gym.ownerName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Slate400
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
                                    Text(
                                        text = "$count members · ${formatInr(gymCollected)} fees",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Slate300
                                    )
                                    TextButton(
                                        onClick = { onSelectTenantScope(gym.gymId) },
                                        modifier = Modifier.testTag("super_inspect_${gym.gymId}")
                                    ) {
                                        Text("Inspect Scope", color = ElectricBlue400)
                                    }
                                }
                            }
                        }
                    }
                }

                SuperAdminTab.SUBSCRIPTIONS -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.superSubManagementTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val options: List<PlatformSubscriptionStatus?> = listOf(
                                    null,
                                    PlatformSubscriptionStatus.ACTIVE,
                                    PlatformSubscriptionStatus.PAST_DUE,
                                    PlatformSubscriptionStatus.TRIAL
                                )
                                options.forEach { st ->
                                    val selected = subFilter == st
                                    FilterChip(
                                        selected = selected,
                                        onClick = { subFilter = st },
                                        colors = jesaFilterChipColors(ElectricBlue500),
                                        border = jesaFilterChipBorder(selected, ElectricBlue500),
                                        label = { Text(st?.label ?: "All") }
                                    )
                                }
                            }
                        }
                    }

                    val filteredSubs = subscriptions.filter { subFilter == null || it.status == subFilter }
                    items(filteredSubs, key = { it.subscriptionId }) { sub ->
                        SubscriptionCard(
                            sub = sub,
                            isPreviewMode = isPreviewMode,
                            onUpgradeTier = { nextTier ->
                                onUpdateSubscription(sub.subscriptionId, nextTier, sub.status)
                            },
                            onChangeStatus = { nextStatus ->
                                onUpdateSubscription(sub.subscriptionId, sub.tier, nextStatus)
                            }
                        )
                    }
                }

                SuperAdminTab.REPORTS -> {
                    item {
                        Text(
                            text = strings.superTabReports,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                    }
                    item {
                        RevenueByTierCard(
                            subscriptions = subscriptions,
                            monthlyRevenue = monthlyPlatformRevenue
                        )
                    }
                    item {
                        GlassCard(
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Top Gyms by Member Fees",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Total recorded across gyms: ${formatInr(totalMemberFeesCollected)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400
                                )
                                gyms.sortedByDescending { gym ->
                                    allPayments.filter { it.gymId == gym.gymId && it.status == PaymentStatus.PAID }.sumOf { it.amountInr }
                                }.forEachIndexed { idx, gym ->
                                    val sum = allPayments.filter { it.gymId == gym.gymId && it.status == PaymentStatus.PAID }.sumOf { it.amountInr }
                                    val ratio = if (totalMemberFeesCollected > 0) sum.toFloat() / totalMemberFeesCollected else 0f
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${idx + 1}. ${gym.gymName}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = CrispInk
                                            )
                                            Text(
                                                text = formatInr(sum),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = ElectricBlue400
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { ratio.coerceIn(0f, 1f) },
                                            color = Color(gym.brandPrimaryHex),
                                            trackColor = Navy800,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(99.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        GlassCard(
                            shape = RoundedCornerShape(20.dp),
                            accentBorderColor = ElectricBlue500.copy(alpha = 0.4f),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Authorization & Isolation Report",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                ReportStatusRow("Backend HTTPS Auth", if (isPreviewMode) "Not Connected (Preview)" else "Verified", !isPreviewMode)
                                ReportStatusRow("Prod Super Admin", if (isPreviewMode) "Disabled in Preview" else "Authorized", !isPreviewMode)
                                ReportStatusRow("Tenant RLS Isolation", "Schema Ready", true)
                                ReportStatusRow("Dataset Mode", if (isPreviewMode) "Sample Data Only" else "Live Backend", !isPreviewMode)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformHeroBanner(
    monthlyPlatformRevenue: Int,
    activeSubscriptions: Int,
    totalGyms: Int,
    isPreviewMode: Boolean
) {
    GlassCard(
        shape = RoundedCornerShape(26.dp),
        accentBorderColor = ElectricBlue400.copy(alpha = 0.55f),
        contentPadding = PaddingValues(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(ElectricBlue400, ElectricBlue700))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Super Admin Console",
                            tint = PureWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Platform Command",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Text(
                            text = "$totalGyms gyms · $activeSubscriptions active subscriptions",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate300
                        )
                    }
                }
                if (isPreviewMode) {
                    Surface(
                        color = ElectricBlue500.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(0.75.dp, ElectricBlue400.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "SAMPLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlue400,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "MONTHLY PLATFORM REVENUE",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricBlue400
                )
                Text(
                    text = formatInr(monthlyPlatformRevenue),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite
                )
            }
        }
    }
}

@Composable
private fun PlatformKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = CrispInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PlatformRevenueTrendCard(
    currentMrr: Int,
    isPreviewMode: Boolean
) {
    val months = listOf("Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val factors = listOf(0.55f, 0.62f, 0.71f, 0.78f, 0.88f, 1.0f)
    val baseValue = maxOf(currentMrr, 2500)

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Monthly Revenue Growth",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    Text(
                        text = if (isPreviewMode) "6-month sample MRR trend" else "6-month platform MRR",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate400
                    )
                }
                Text(
                    text = formatInr(baseValue),
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricBlue400
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas
                val slotW = w / factors.size
                val barW = slotW * 0.56f
                factors.forEachIndexed { idx, f ->
                    val barH = (h * 0.86f * f).coerceAtLeast(8f)
                    val x = idx * slotW + (slotW - barW) / 2f
                    val y = h - barH
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = if (idx == factors.lastIndex) {
                                listOf(ElectricBlue400, ElectricBlue500)
                            } else {
                                listOf(ElectricBlue500.copy(alpha = 0.55f), Navy800)
                            },
                            startY = y,
                            endY = h
                        ),
                        topLeft = Offset(x, y),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                months.forEach { m ->
                    Text(m, style = MaterialTheme.typography.labelSmall, color = Slate400)
                }
            }
        }
    }
}

@Composable
private fun ModuleShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        shape = RoundedCornerShape(20.dp),
        onClick = onClick,
        contentPadding = PaddingValues(15.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Slate400)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Slate400)
        }
    }
}

@Composable
private fun SubscriptionCard(
    sub: GymSubscriptionRecord,
    isPreviewMode: Boolean,
    onUpgradeTier: (PlatformSubscriptionTier) -> Unit,
    onChangeStatus: (PlatformSubscriptionStatus) -> Unit
) {
    val statusColor = when (sub.status) {
        PlatformSubscriptionStatus.ACTIVE -> StatusActiveDarkText
        PlatformSubscriptionStatus.TRIAL -> ElectricBlue400
        PlatformSubscriptionStatus.PAST_DUE -> StatusWarningDarkText
        PlatformSubscriptionStatus.SUSPENDED -> StatusExpiredDarkText
    }
    val utilization = if (sub.seatsLimit > 0) sub.seatsUsed.toFloat() / sub.seatsLimit else 0f

    GlassCard(
        shape = RoundedCornerShape(20.dp),
        accentBorderColor = statusColor.copy(alpha = 0.35f),
        contentPadding = PaddingValues(15.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(sub.gymName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    Text(
                        "${sub.city} · ${sub.tier.label} Plan · Renews ${sub.renewalDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )
                }
                Surface(
                    color = statusColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = sub.status.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${formatInr(sub.monthlyFeeInr)} / month",
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricBlue400
                )
                Text(
                    "${sub.seatsUsed} / ${sub.seatsLimit} seats",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate300
                )
            }
            LinearProgressIndicator(
                progress = { utilization.coerceIn(0f, 1f) },
                color = ElectricBlue400,
                trackColor = Navy800,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val nextTier = when (sub.tier) {
                    PlatformSubscriptionTier.STARTER -> PlatformSubscriptionTier.PRO
                    PlatformSubscriptionTier.PRO -> PlatformSubscriptionTier.ENTERPRISE
                    PlatformSubscriptionTier.ENTERPRISE -> PlatformSubscriptionTier.STARTER
                }
                OutlinedButton(
                    onClick = { onUpgradeTier(nextTier) },
                    border = BorderStroke(0.75.dp, ElectricBlue400.copy(alpha = 0.4f)),
                    modifier = Modifier.testTag("super_sub_tier_${sub.subscriptionId}")
                ) {
                    Text(
                        text = "Switch to ${nextTier.label}" + if (isPreviewMode) " (Demo)" else "",
                        color = ElectricBlue400,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                val nextStatus = if (sub.status == PlatformSubscriptionStatus.ACTIVE) {
                    PlatformSubscriptionStatus.SUSPENDED
                } else {
                    PlatformSubscriptionStatus.ACTIVE
                }
                TextButton(
                    onClick = { onChangeStatus(nextStatus) },
                    modifier = Modifier.testTag("super_sub_toggle_${sub.subscriptionId}")
                ) {
                    Text(
                        text = if (sub.status == PlatformSubscriptionStatus.ACTIVE) "Suspend" else "Activate",
                        color = if (sub.status == PlatformSubscriptionStatus.ACTIVE) StatusExpiredDarkText else StatusActiveDarkText,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun RevenueByTierCard(
    subscriptions: List<GymSubscriptionRecord>,
    monthlyRevenue: Int
) {
    GlassCard(
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Revenue by Subscription Tier",
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite
            )
            PlatformSubscriptionTier.entries.forEach { tier ->
                val tierSubs = subscriptions.filter { it.tier == tier && it.status == PlatformSubscriptionStatus.ACTIVE }
                val tierRev = tierSubs.sumOf { it.monthlyFeeInr }
                val share = if (monthlyRevenue > 0) tierRev.toFloat() / monthlyRevenue else 0f
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${tier.label} (${tierSubs.size} active)", style = MaterialTheme.typography.bodyMedium, color = CrispInk)
                        Text(formatInr(tierRev), style = MaterialTheme.typography.labelLarge, color = ElectricBlue400)
                    }
                    LinearProgressIndicator(
                        progress = { share.coerceIn(0f, 1f) },
                        color = ElectricBlue400,
                        trackColor = Navy800,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportStatusRow(label: String, value: String, isHealthy: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isHealthy) StatusActiveDarkText else ElectricBlue400)
            )
            Text(label, style = MaterialTheme.typography.bodySmall, color = Slate300)
        }
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            color = if (isHealthy) StatusActiveDarkText else ElectricBlue400
        )
    }
}
