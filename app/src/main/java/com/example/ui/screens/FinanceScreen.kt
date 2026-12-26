package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*
import com.example.ui.viewmodel.formatInr

@Composable
fun FinanceScreen(
    activeGym: GymTenant,
    members: List<MemberRecord>,
    payments: List<PaymentRecord>,
    expenses: List<ExpenseRecord>,
    whatsappOutbox: List<WhatsAppNotificationDraft>,
    onRecordPayment: (memberId: String, amount: Int, method: PaymentMethod, note: String) -> Unit,
    onAddExpense: (title: String, category: ExpenseCategory, amount: Int, note: String) -> Unit
) {
    val strings = LocalAppStrings.current
    val primaryColor = Color(activeGym.brandPrimaryHex)
    var selectedTab by remember { mutableIntStateOf(0) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }

    val totalIncome = payments.filter { it.status == PaymentStatus.PAID }.sumOf { it.amountInr }
    val pendingAmount = payments.filter { it.status != PaymentStatus.PAID }.sumOf { it.amountInr }
    val totalExpense = expenses.sumOf { it.amountInr }
    val netProfit = totalIncome - totalExpense

    LuxuryBackdrop(accentColor = primaryColor) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MatteBlack.copy(alpha = 0.90f),
                    contentColor = ElectricBlue400,
                    divider = { HorizontalDivider(color = ElectricBlue500.copy(alpha = 0.25f)) }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        selectedContentColor = ElectricBlue400,
                        unselectedContentColor = Slate400,
                        text = { Text(strings.incomeTab, maxLines = 1) },
                        modifier = Modifier.testTag("finance_tab_fees")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        selectedContentColor = ElectricBlue400,
                        unselectedContentColor = Slate400,
                        text = { Text(strings.expensesTab, maxLines = 1) },
                        modifier = Modifier.testTag("finance_tab_expenses")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        selectedContentColor = ElectricBlue400,
                        unselectedContentColor = Slate400,
                        text = { Text(strings.reportTab, maxLines = 1) },
                        modifier = Modifier.testTag("finance_tab_reports")
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        NoticeBanner(
                            title = "Sample Financial Ledger",
                            body = strings.paymentsDisclaimer,
                            icon = Icons.Rounded.Info,
                            tint = primaryColor
                        )
                    }

                    when (selectedTab) {
                        0 -> {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    KpiCard(
                                        title = strings.paidBadge,
                                        value = formatInr(totalIncome),
                                        icon = Icons.Rounded.TrendingUp,
                                        accentColor = StatusActiveDarkText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    KpiCard(
                                        title = strings.kpiPendingFees,
                                        value = formatInr(pendingAmount),
                                        icon = Icons.Rounded.PendingActions,
                                        accentColor = StatusExpiredDarkText,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            items(payments, key = { it.paymentId }) { pay ->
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
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(pay.memberName, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${pay.planName} · ${pay.method.displayName} · ${pay.paymentDate}",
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
                                            Text(
                                                formatInr(pay.amountInr),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            PaymentStatusPill(status = pay.status)
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            item {
                                KpiCard(
                                    title = strings.kpiMonthlyExpense,
                                    value = formatInr(totalExpense),
                                    subtitle = "${expenses.size} entries recorded",
                                    icon = Icons.Rounded.TrendingDown,
                                    accentColor = StatusExpiredDarkText,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            items(expenses, key = { it.expenseId }) { exp ->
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
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(exp.title, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${exp.category.label} · ${exp.expenseDate}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (exp.note.isNotBlank()) {
                                                Text(
                                                    exp.note,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            formatInr(exp.amountInr),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = StatusExpiredDarkText
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            item {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    accentBorderColor = primaryColor.copy(alpha = 0.65f),
                                    contentPadding = PaddingValues(20.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            "${activeGym.gymName} · ${strings.kpiNetProfit}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = primaryColor
                                        )
                                        Text(
                                            formatInr(netProfit),
                                            style = MaterialTheme.typography.displayMedium.copy(fontFamily = DisplayFontFamily),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(strings.kpiMonthlyIncome, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(formatInr(totalIncome), style = MaterialTheme.typography.titleMedium, color = StatusActiveDarkText)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(strings.kpiMonthlyExpense, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(formatInr(totalExpense), style = MaterialTheme.typography.titleMedium, color = StatusExpiredDarkText)
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(22.dp),
                                    contentPadding = PaddingValues(18.dp)
                                ) {
                                    Text("Income vs Expenses (Sample)", style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    IncomeExpenseChart(
                                        labels = listOf("Aug", "Sep", "Oct", "Nov", "Dec"),
                                        incomeValues = listOf(42000, 48500, 51200, 46000, totalIncome.coerceAtLeast(12000)),
                                        expenseValues = listOf(31000, 34000, 32500, 35500, totalExpense.coerceAtLeast(9000)),
                                        primaryColor = primaryColor
                                    )
                                }
                            }

                            item {
                                Text(
                                    text = strings.whatsappQueueTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                NoticeBanner(
                                    title = strings.whatsappNoticeTitle,
                                    body = strings.whatsappNoticeBody,
                                    icon = Icons.Rounded.Chat,
                                    tint = WhatsAppGreen
                                )
                            }

                            items(whatsappOutbox, key = { it.id }) { draft ->
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    accentBorderColor = WhatsAppGreen.copy(alpha = 0.45f),
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${draft.recipientName} (${draft.language.shortCode})", style = MaterialTheme.typography.titleSmall)
                                            Surface(
                                                color = WhatsAppGreenSoft,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    "STAGED · NOT SENT",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = WhatsAppGreenDark,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            draft.templateType.templateKey,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            draft.messagePreview,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0 || selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick = { if (selectedTab == 0) showPaymentDialog = true else showExpenseDialog = true },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text(if (selectedTab == 0) strings.recordPayment else strings.addExpense) },
                    containerColor = primaryColor,
                    contentColor = PureWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .testTag(if (selectedTab == 0) "fab_record_fee" else "fab_add_expense")
                )
            }
        }
    }

    if (showPaymentDialog && members.isNotEmpty()) {
        var selectedMemberId by remember { mutableStateOf(members.first().memberId) }
        var amountStr by remember { mutableStateOf("1800") }
        var method by remember { mutableStateOf(PaymentMethod.UPI) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            containerColor = Navy900,
            title = { Text(strings.recordPayment, color = PureWhite) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Select Member", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(members.take(8), key = { it.memberId }) { m ->
                            FilterChip(
                                selected = selectedMemberId == m.memberId,
                                onClick = { selectedMemberId = m.memberId },
                                colors = jesaFilterChipColors(primaryColor),
                                border = jesaFilterChipBorder(selectedMemberId == m.memberId, primaryColor),
                                label = { Text(m.fullName.substringBefore(' ')) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it.filter(Char::isDigit) },
                        label = { Text("Amount (INR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = jesaTextFieldColors(primaryColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PaymentMethod.entries) { m ->
                            FilterChip(
                                selected = method == m,
                                onClick = { method = m },
                                colors = jesaFilterChipColors(primaryColor),
                                border = jesaFilterChipBorder(method == m, primaryColor),
                                label = { Text(m.displayName) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        colors = jesaTextFieldColors(primaryColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountStr.toIntOrNull() ?: 0
                        if (amt > 0) {
                            onRecordPayment(selectedMemberId, amt, method, note)
                            showPaymentDialog = false
                        }
                    }
                ) { Text(strings.recordPayment) }
            },
            dismissButton = {
                TextButton(onClick = { showPaymentDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showExpenseDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(ExpenseCategory.UTILITIES) }
        var amountStr by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showExpenseDialog = false },
            containerColor = Navy900,
            title = { Text(strings.addExpense, color = PureWhite) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Expense Title") },
                        singleLine = true,
                        colors = jesaTextFieldColors(primaryColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it.filter(Char::isDigit) },
                        label = { Text("Amount (INR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = jesaTextFieldColors(primaryColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ExpenseCategory.entries) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                colors = jesaFilterChipColors(primaryColor),
                                border = jesaFilterChipBorder(category == cat, primaryColor),
                                label = { Text(cat.label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        colors = jesaTextFieldColors(primaryColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountStr.toIntOrNull() ?: 0
                        if (title.isNotBlank() && amt > 0) {
                            onAddExpense(title, category, amt, note)
                            showExpenseDialog = false
                        }
                    },
                    enabled = title.isNotBlank() && (amountStr.toIntOrNull() ?: 0) > 0
                ) { Text(strings.addExpense) }
            },
            dismissButton = {
                TextButton(onClick = { showExpenseDialog = false }) { Text("Cancel") }
            }
        )
    }
}
