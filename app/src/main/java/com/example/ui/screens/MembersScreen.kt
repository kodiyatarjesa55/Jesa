package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*
import com.example.ui.viewmodel.formatInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(
    activeGym: GymTenant,
    members: List<MemberRecord>,
    plans: List<MembershipPlan>,
    onAddMember: (fullName: String, phone: String, email: String, gender: String, planId: String) -> Unit,
    onRenewMember: (memberId: String, planId: String, method: PaymentMethod) -> Unit,
    onRecordPayment: (memberId: String, amount: Int, method: PaymentMethod, note: String) -> Unit,
    onStageWhatsApp: (MemberRecord, WhatsAppTemplateType) -> Unit
) {
    val strings = LocalAppStrings.current
    val primaryColor = Color(activeGym.brandPrimaryHex)
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<MembershipStatus?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedMember by remember { mutableStateOf<MemberRecord?>(null) }
    var showPlansSection by remember { mutableStateOf(false) }

    val filtered = remember(members, searchQuery, statusFilter) {
        members.filter { m ->
            val matchesFilter = statusFilter == null || m.status == statusFilter
            val matchesQuery = searchQuery.isBlank() ||
                m.fullName.contains(searchQuery, ignoreCase = true) ||
                m.memberCode.contains(searchQuery, ignoreCase = true) ||
                m.phone.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    LuxuryBackdrop(accentColor = primaryColor) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${activeGym.gymName} · ${members.size}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = strings.qrTenantIsolated,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { showPlansSection = !showPlansSection },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.plansTitle, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (showPlansSection) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(plans, key = { it.planId }) { plan ->
                                GlassCard(
                                    modifier = Modifier.width(196.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    accentBorderColor = if (plan.isPopular) primaryColor else null,
                                    contentPadding = PaddingValues(15.dp)
                                ) {
                                    Text(
                                        text = plan.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = formatInr(plan.priceInr),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = primaryColor
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${plan.durationDays} days · ${plan.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchMembersPlaceholder) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = primaryColor) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = jesaTextFieldColors(primaryColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("members_search_input")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = statusFilter == null,
                                onClick = { statusFilter = null },
                                colors = jesaFilterChipColors(primaryColor),
                                border = jesaFilterChipBorder(statusFilter == null, primaryColor),
                                label = { Text("${strings.filterAll} (${members.size})") },
                                modifier = Modifier.testTag("filter_all")
                            )
                        }
                        item {
                            val c = members.count { it.status == MembershipStatus.ACTIVE }
                            FilterChip(
                                selected = statusFilter == MembershipStatus.ACTIVE,
                                onClick = { statusFilter = MembershipStatus.ACTIVE },
                                colors = jesaFilterChipColors(primaryColor),
                                border = jesaFilterChipBorder(statusFilter == MembershipStatus.ACTIVE, primaryColor),
                                label = { Text("${strings.filterActive} ($c)") },
                                modifier = Modifier.testTag("filter_active")
                            )
                        }
                        item {
                            val c = members.count { it.status == MembershipStatus.EXPIRING_SOON }
                            FilterChip(
                                selected = statusFilter == MembershipStatus.EXPIRING_SOON,
                                onClick = { statusFilter = MembershipStatus.EXPIRING_SOON },
                                colors = jesaFilterChipColors(primaryColor),
                                border = jesaFilterChipBorder(statusFilter == MembershipStatus.EXPIRING_SOON, primaryColor),
                                label = { Text("${strings.filterExpiring} ($c)") },
                                modifier = Modifier.testTag("filter_expiring")
                            )
                        }
                        item {
                            val c = members.count { it.status == MembershipStatus.EXPIRED }
                            FilterChip(
                                selected = statusFilter == MembershipStatus.EXPIRED,
                                onClick = { statusFilter = MembershipStatus.EXPIRED },
                                colors = jesaFilterChipColors(primaryColor),
                                border = jesaFilterChipBorder(statusFilter == MembershipStatus.EXPIRED, primaryColor),
                                label = { Text("${strings.filterExpired} ($c)") },
                                modifier = Modifier.testTag("filter_expired")
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(32.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PersonSearch,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "No matching members found",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.memberId }) { member ->
                        MemberGlassItemCard(
                            member = member,
                            accentColor = primaryColor,
                            onClick = { selectedMember = member }
                        )
                    }
                }
            }

            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = primaryColor,
                contentColor = PureWhite,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_member_fab")
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = strings.addMember)
            }
        }
    }

    if (showAddDialog) {
        AddMemberDialog(
            plans = plans,
            onDismiss = { showAddDialog = false },
            onSave = { name, phone, email, gender, planId ->
                onAddMember(name, phone, email, gender, planId)
                showAddDialog = false
            }
        )
    }

    selectedMember?.let { current ->
        val latest = members.firstOrNull { it.memberId == current.memberId } ?: current
        ModalBottomSheet(
            onDismissRequest = { selectedMember = null },
            containerColor = Navy900,
            contentColor = CrispInk,
            dragHandle = {
                BottomSheetDefaults.DragHandle(color = ElectricBlue400.copy(alpha = 0.55f))
            }
        ) {
            MemberDetailSheetContent(
                gym = activeGym,
                member = latest,
                plans = plans,
                onRenew = { planId, method -> onRenewMember(latest.memberId, planId, method) },
                onRecordFee = { amt, method -> onRecordPayment(latest.memberId, amt, method, "Member detail entry") },
                onStageWhatsApp = { type -> onStageWhatsApp(latest, type) },
                onClose = { selectedMember = null }
            )
        }
    }
}

@Composable
private fun MemberGlassItemCard(
    member: MemberRecord,
    accentColor: Color,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_card_${member.memberCode}"),
        shape = RoundedCornerShape(20.dp),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(0.9.dp, accentColor.copy(alpha = 0.38f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.fullName.split(" ").take(2).joinToString("") { it.take(1) }.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = member.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = member.memberCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${member.planName} · Exp ${member.expiryDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = member.phone,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (member.feesDueInr > 0) {
                        Text(
                            text = "Due ${formatInr(member.feesDueInr)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusExpiredDarkText
                        )
                    }
                }
            }
            StatusPill(status = member.status)
        }
    }
}

@Composable
private fun MemberDetailSheetContent(
    gym: GymTenant,
    member: MemberRecord,
    plans: List<MembershipPlan>,
    onRenew: (String, PaymentMethod) -> Unit,
    onRecordFee: (Int, PaymentMethod) -> Unit,
    onStageWhatsApp: (WhatsAppTemplateType) -> Unit,
    onClose: () -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedPlanId by remember(member.memberId) { mutableStateOf(member.planId) }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.UPI) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(member.fullName, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${member.memberCode} · ${member.phone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(status = member.status)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QrMatrixCanvas(
                payload = "${gym.gymId}:${member.memberCode}",
                accentColor = Color(gym.brandPrimaryHex),
                modifier = Modifier.size(96.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TenantIsolationChip(tenantCode = gym.tenantCode)
                Text("Plan: ${member.planName}", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Expires: ${member.expiryDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Visits this month: ${member.visitsThisMonth} · Last: ${member.lastCheckIn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (member.feesDueInr > 0) {
                    Text(
                        "Pending Due: ${formatInr(member.feesDueInr)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = StatusExpiredDarkText
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(strings.renewPlan, style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(plans, key = { it.planId }) { plan ->
                FilterChip(
                    selected = selectedPlanId == plan.planId,
                    onClick = { selectedPlanId = plan.planId },
                    colors = jesaFilterChipColors(Color(gym.brandPrimaryHex)),
                    border = jesaFilterChipBorder(selectedPlanId == plan.planId, Color(gym.brandPrimaryHex)),
                    label = { Text("${plan.name} · ${formatInr(plan.priceInr)}") }
                )
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PaymentMethod.entries) { method ->
                FilterChip(
                    selected = selectedMethod == method,
                    onClick = { selectedMethod = method },
                    colors = jesaFilterChipColors(Color(gym.brandPrimaryHex)),
                    border = jesaFilterChipBorder(selectedMethod == method, Color(gym.brandPrimaryHex)),
                    label = { Text(method.displayName) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ElectricPrimaryButton(
                text = strings.renewPlan,
                onClick = { onRenew(selectedPlanId, selectedMethod) },
                leadingIcon = Icons.Rounded.Autorenew,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sheet_renew_btn")
            )
            if (member.feesDueInr > 0) {
                OutlinedButton(
                    onClick = { onRecordFee(member.feesDueInr, selectedMethod) },
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("sheet_pay_due_btn"),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Pay ${formatInr(member.feesDueInr)}")
                }
            }
        }

        OutlinedButton(
            onClick = {
                onStageWhatsApp(
                    if (member.status == MembershipStatus.EXPIRED) WhatsAppTemplateType.EXPIRY_ALERT
                    else WhatsAppTemplateType.RENEWAL_REMINDER
                )
                onClose()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("sheet_stage_wa_btn"),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.6f))
        ) {
            Icon(
                imageVector = Icons.Rounded.Chat,
                contentDescription = null,
                tint = WhatsAppGreen,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("${strings.stageWhatsApp} (Not Sent)", color = WhatsAppGreen)
        }
    }
}

@Composable
private fun AddMemberDialog(
    plans: List<MembershipPlan>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    val strings = LocalAppStrings.current
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+91 ") }
    var email by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var selectedPlanId by remember(plans) { mutableStateOf(plans.firstOrNull()?.planId ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Navy900,
        title = { Text(strings.addMember, color = PureWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    colors = jesaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("new_member_name")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = jesaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("new_member_phone")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (optional)") },
                    singleLine = true,
                    colors = jesaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female", "Other").forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            colors = jesaFilterChipColors(),
                            border = jesaFilterChipBorder(gender == g),
                            label = { Text(g) }
                        )
                    }
                }
                Text(strings.plansTitle, style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    plans.forEach { plan ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable { selectedPlanId = plan.planId },
                            shape = MaterialTheme.shapes.small,
                            color = if (selectedPlanId == plan.planId) ElectricBlue500.copy(alpha = 0.22f)
                            else Navy850
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(plan.name, style = MaterialTheme.typography.titleSmall, color = CrispInk)
                                Text(
                                    formatInr(plan.priceInr),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricBlue400
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isNotBlank() && phone.length >= 6) {
                        onSave(fullName, phone, email, gender, selectedPlanId)
                    }
                },
                enabled = fullName.isNotBlank(),
                modifier = Modifier.testTag("confirm_add_member")
            ) {
                Text(strings.addMember)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
