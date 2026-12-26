package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.AiAdminRepository
import com.example.data.repository.SampleAiAdminRepository
import com.example.data.repository.StagedWhatsAppIntegrationAdapter
import com.example.data.repository.WhatsAppIntegrationService
import com.example.data.sample.SampleDataProvider
import com.example.data.security.AuthVerificationResult
import com.example.data.security.AuthVerificationService
import com.example.data.security.HybridAuthVerificationService
import com.example.data.security.ServerRoleToken
import com.example.data.security.VerificationMode
import com.example.data.security.VerifiedSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

sealed interface VerifiedAuthUiState {
    data object Idle : VerifiedAuthUiState
    data object Verifying : VerifiedAuthUiState
    data class Denied(val message: String) : VerifiedAuthUiState
    data class SuperAdminAuthorized(
        val email: String,
        val isServerVerified: Boolean,
        val mode: VerificationMode
    ) : VerifiedAuthUiState
}

data class JesaUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val darkTheme: Boolean = true,
    val currentSession: SessionUser? = null,
    val activeRoleToken: ServerRoleToken? = null,
    val authVerifyState: VerifiedAuthUiState = VerifiedAuthUiState.Idle,
    val activeTenantId: String = "gym_jesa_ahd",
    val gyms: List<GymTenant> = SampleDataProvider.gyms,
    val plans: List<MembershipPlan> = SampleDataProvider.plans,
    val members: List<MemberRecord> = SampleDataProvider.members,
    val attendanceLogs: List<AttendanceRecord> = SampleDataProvider.attendanceLogs,
    val payments: List<PaymentRecord> = SampleDataProvider.payments,
    val expenses: List<ExpenseRecord> = SampleDataProvider.expenses,
    val subscriptions: List<GymSubscriptionRecord> = SampleDataProvider.platformSubscriptions,
    val whatsappOutbox: List<WhatsAppNotificationDraft> = emptyList(),
    val aiMessages: List<AiChatMessage> = emptyList(),
    val isAiThinking: Boolean = false,
    val snackMessage: String? = null
)

class JesaViewModel @JvmOverloads constructor(
    application: Application,
    private val authService: AuthVerificationService = HybridAuthVerificationService()
) : AndroidViewModel(application) {
    private val prefsStore = UserPreferencesStore(application.applicationContext)
    val aiRepository: AiAdminRepository = SampleAiAdminRepository()
    private val whatsAppService: WhatsAppIntegrationService = StagedWhatsAppIntegrationAdapter()
    private var pendingSuperAdminSession: VerifiedSession? = null

    val isAuthBackendConfigured: Boolean
        get() = authService.isBackendConfigured

    val isPreviewMode: Boolean
        get() = authService.isPreviewMode

    val isSuperAdminConfigPresent: Boolean
        get() = authService.isBackendConfigured || authService.isSuperAdminEmailConfigured

    private val _uiState = MutableStateFlow(
        JesaUiState(
            whatsappOutbox = listOf(
                whatsAppService.buildDraft(
                    gymId = "gym_jesa_ahd",
                    gymName = "JESA Iron Club",
                    recipientName = "Priya Shah",
                    recipientPhone = "+91 98982 44210",
                    templateType = WhatsAppTemplateType.RENEWAL_REMINDER,
                    language = AppLanguage.ENGLISH,
                    expiryDate = "31 Dec 2026",
                    amountInr = 4800
                )
            )
        )
    )
    val uiState: StateFlow<JesaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsStore.languageFlow.collect { lang ->
                _uiState.update { it.copy(language = lang) }
            }
        }
        viewModelScope.launch {
            prefsStore.darkModeFlow.collect { dark ->
                _uiState.update { it.copy(darkTheme = dark) }
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch { prefsStore.setLanguage(language) }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        _uiState.update { it.copy(darkTheme = enabled) }
        viewModelScope.launch { prefsStore.setDarkMode(enabled) }
    }

    fun clearSnackMessage() {
        _uiState.update { it.copy(snackMessage = null) }
    }

    /**
     * Physically scoped Gym Owner demo entry. Cannot create a SUPER_ADMIN session.
     */
    fun loginAsGymOwner(gymId: String? = null) {
        val state = _uiState.value
        val selectedGym = state.gyms.firstOrNull { it.gymId == gymId }
            ?: state.gyms.firstOrNull { it.gymId == state.activeTenantId }
            ?: state.gyms.first()
        val verified = authService.createOwnerDemoSession(selectedGym)
        applyVerifiedSession(verified)
    }

    /**
     * Physically scoped Gym Member demo entry. Cannot create a GYM_OWNER or SUPER_ADMIN session.
     */
    fun loginAsGymMember(gymId: String? = null) {
        val state = _uiState.value
        val selectedGym = state.gyms.firstOrNull { it.gymId == gymId } ?: state.gyms.first()
        val firstMemberInGym = state.members.firstOrNull { it.gymId == selectedGym.gymId }
        val verified = authService.createMemberDemoSession(selectedGym, firstMemberInGym)
        applyVerifiedSession(verified)
    }

    /**
     * Verifies an authenticated identity through [authService] without accepting any client-side role.
     * The Super Admin option is revealed ONLY when the verifier grants a valid SUPER_ADMIN claim.
     */
    fun verifyAccountIdentity(identityEmail: String, bearerIdToken: String? = null) {
        pendingSuperAdminSession = null
        _uiState.update { it.copy(authVerifyState = VerifiedAuthUiState.Verifying) }
        viewModelScope.launch {
            val state = _uiState.value
            when (
                val result = authService.authenticateWithIdentity(
                    identityEmail = identityEmail,
                    bearerIdToken = bearerIdToken,
                    gyms = state.gyms,
                    members = state.members
                )
            ) {
                is AuthVerificationResult.Denied -> {
                    pendingSuperAdminSession = null
                    _uiState.update { it.copy(authVerifyState = VerifiedAuthUiState.Denied(result.message)) }
                }
                is AuthVerificationResult.Authorized -> {
                    val verified = result.verifiedSession
                    if (verified.sessionUser.role == UserRole.SUPER_ADMIN &&
                        authService.verifySuperAdminClaim(verified.sessionUser, verified.roleToken)
                    ) {
                        pendingSuperAdminSession = verified
                        _uiState.update {
                            it.copy(
                                authVerifyState = VerifiedAuthUiState.SuperAdminAuthorized(
                                    email = verified.sessionUser.email,
                                    isServerVerified = verified.roleToken.isServerVerified,
                                    mode = verified.verificationMode
                                )
                            )
                        }
                    } else {
                        // Gym Owners and Members enter their own scoped workspace and never see Super Admin.
                        pendingSuperAdminSession = null
                        _uiState.update { it.copy(authVerifyState = VerifiedAuthUiState.Idle) }
                        applyVerifiedSession(verified)
                    }
                }
            }
        }
    }

    /** Enters the Super Admin console ONLY if a valid verifier-issued token is held. */
    fun enterVerifiedSuperAdminWorkspace(): Boolean {
        val pending = pendingSuperAdminSession ?: return false
        if (!authService.verifySuperAdminClaim(pending.sessionUser, pending.roleToken)) {
            pendingSuperAdminSession = null
            _uiState.update {
                it.copy(authVerifyState = VerifiedAuthUiState.Denied("Authorization check failed."))
            }
            return false
        }
        pendingSuperAdminSession = null
        _uiState.update { it.copy(authVerifyState = VerifiedAuthUiState.Idle) }
        applyVerifiedSession(pending)
        return true
    }

    fun clearAuthVerifyState() {
        pendingSuperAdminSession?.let { authService.revokeToken(it.roleToken) }
        pendingSuperAdminSession = null
        _uiState.update { it.copy(authVerifyState = VerifiedAuthUiState.Idle) }
    }

    fun isCurrentSessionSuperAdmin(state: JesaUiState = _uiState.value): Boolean =
        authService.verifySuperAdminClaim(state.currentSession, state.activeRoleToken)

    fun isProductionSuperAdminActive(state: JesaUiState = _uiState.value): Boolean =
        authService.isProductionSuperAdminVerified(state.currentSession, state.activeRoleToken)

    private fun applyVerifiedSession(verified: VerifiedSession) {
        val state = _uiState.value
        val initialGreeting = when (state.language) {
            AppLanguage.ENGLISH -> "Hello! I am the JESA AI Admin Assistant. Ask me about pending fees, expiring memberships, or monthly income vs expenses."
            AppLanguage.HINDI -> "नमस्ते! मैं JESA AI एडमिन असिस्टेंट हूँ। बकाया फीस, एक्सपायरिंग सदस्यता या आय-व्यय रिपोर्ट के बारे में पूछें।"
            AppLanguage.GUJARATI -> "નમસ્તે! હું JESA AI એડમિન આસિસ્ટન્ટ છું. બાકી ફી, પૂરી થતી મેમ્બરશીપ અથવા આવક-ખર્ચ રિપોર્ટ વિશે પૂછો."
        }
        // Revoke previous token before issuing the new active session.
        authService.revokeToken(state.activeRoleToken)
        _uiState.update {
            it.copy(
                currentSession = verified.sessionUser,
                activeRoleToken = verified.roleToken,
                activeTenantId = verified.sessionUser.gymId ?: it.activeTenantId,
                aiMessages = if (it.aiMessages.isEmpty()) listOf(
                    AiChatMessage(
                        id = "ai_welcome",
                        isUser = false,
                        text = initialGreeting,
                        timestamp = "Now",
                        isSampleResponse = true
                    )
                ) else it.aiMessages
            )
        }
    }

    fun logoutToRolePicker() {
        authService.revokeToken(_uiState.value.activeRoleToken)
        pendingSuperAdminSession?.let { authService.revokeToken(it.roleToken) }
        pendingSuperAdminSession = null
        _uiState.update {
            it.copy(
                currentSession = null,
                activeRoleToken = null,
                authVerifyState = VerifiedAuthUiState.Idle
            )
        }
    }

    /** Strictly tenant-isolated gym resolver based on token-verified session. */
    fun currentGym(): GymTenant {
        val s = _uiState.value
        val id = when {
            isCurrentSessionSuperAdmin(s) -> s.activeTenantId
            s.currentSession != null -> s.currentSession.gymId ?: s.activeTenantId
            else -> s.activeTenantId
        }
        return s.gyms.firstOrNull { it.gymId == id } ?: s.gyms.first()
    }

    /** Strictly isolated member list per verified role & gymId. */
    fun visibleMembers(state: JesaUiState = _uiState.value): List<MemberRecord> {
        val session = state.currentSession ?: return emptyList()
        return when {
            isCurrentSessionSuperAdmin(state) -> state.members.filter { it.gymId == state.activeTenantId }
            session.role == UserRole.GYM_OWNER &&
                session.gymId != null &&
                authService.verifyTenantAccess(session, state.activeRoleToken, session.gymId) ->
                state.members.filter { it.gymId == session.gymId }
            session.role == UserRole.GYM_MEMBER &&
                session.gymId != null &&
                authService.verifyTenantAccess(session, state.activeRoleToken, session.gymId) ->
                state.members.filter { it.gymId == session.gymId && it.memberId == session.memberId }
            else -> emptyList()
        }
    }

    fun visiblePlans(state: JesaUiState = _uiState.value): List<MembershipPlan> {
        val session = state.currentSession ?: return emptyList()
        val tenantId = if (isCurrentSessionSuperAdmin(state)) state.activeTenantId else (session.gymId ?: return emptyList())
        if (!authService.verifyTenantAccess(session, state.activeRoleToken, tenantId)) return emptyList()
        return state.plans.filter { it.gymId == tenantId }
    }

    fun visibleAttendance(state: JesaUiState = _uiState.value): List<AttendanceRecord> {
        val session = state.currentSession ?: return emptyList()
        return when {
            isCurrentSessionSuperAdmin(state) -> state.attendanceLogs.filter { it.gymId == state.activeTenantId }
            session.role == UserRole.GYM_OWNER &&
                session.gymId != null &&
                authService.verifyTenantAccess(session, state.activeRoleToken, session.gymId) ->
                state.attendanceLogs.filter { it.gymId == session.gymId }
            session.role == UserRole.GYM_MEMBER &&
                session.gymId != null &&
                authService.verifyTenantAccess(session, state.activeRoleToken, session.gymId) ->
                state.attendanceLogs.filter { it.gymId == session.gymId && it.memberId == session.memberId }
            else -> emptyList()
        }
    }

    fun visiblePayments(state: JesaUiState = _uiState.value): List<PaymentRecord> {
        val session = state.currentSession ?: return emptyList()
        return when {
            isCurrentSessionSuperAdmin(state) -> state.payments.filter { it.gymId == state.activeTenantId }
            session.role == UserRole.GYM_OWNER &&
                session.gymId != null &&
                authService.verifyTenantAccess(session, state.activeRoleToken, session.gymId) ->
                state.payments.filter { it.gymId == session.gymId }
            session.role == UserRole.GYM_MEMBER &&
                session.gymId != null &&
                authService.verifyTenantAccess(session, state.activeRoleToken, session.gymId) ->
                state.payments.filter { it.gymId == session.gymId && it.memberId == session.memberId }
            else -> emptyList()
        }
    }

    fun visibleExpenses(state: JesaUiState = _uiState.value): List<ExpenseRecord> {
        val session = state.currentSession ?: return emptyList()
        return when {
            isCurrentSessionSuperAdmin(state) -> state.expenses.filter { it.gymId == state.activeTenantId }
            session.role == UserRole.GYM_OWNER &&
                session.gymId != null &&
                authService.verifyTenantAccess(session, state.activeRoleToken, session.gymId) ->
                state.expenses.filter { it.gymId == session.gymId }
            else -> emptyList() // Members & unverified sessions never see operational expenses
        }
    }

    fun visibleWhatsAppOutbox(state: JesaUiState = _uiState.value): List<WhatsAppNotificationDraft> {
        val session = state.currentSession ?: return emptyList()
        return when {
            isCurrentSessionSuperAdmin(state) -> state.whatsappOutbox.filter { it.gymId == state.activeTenantId }
            session.role == UserRole.GYM_OWNER &&
                session.gymId != null &&
                authService.verifyTenantAccess(session, state.activeRoleToken, session.gymId) ->
                state.whatsappOutbox.filter { it.gymId == session.gymId }
            else -> emptyList()
        }
    }

    fun selectActiveTenantForSuperAdmin(gymId: String): Boolean {
        if (!isCurrentSessionSuperAdmin(_uiState.value)) return false
        if (_uiState.value.gyms.none { it.gymId == gymId }) return false
        _uiState.update { it.copy(activeTenantId = gymId, snackMessage = "Switched tenant scope") }
        return true
    }

    fun addMember(fullName: String, phone: String, email: String, gender: String, planId: String) {
        val state = _uiState.value
        val session = state.currentSession ?: return
        if (session.role == UserRole.GYM_MEMBER) return
        val targetGymId = if (isCurrentSessionSuperAdmin(state)) state.activeTenantId else (session.gymId ?: return)
        if (!authService.verifyTenantAccess(session, state.activeRoleToken, targetGymId)) return
        val gym = state.gyms.firstOrNull { it.gymId == targetGymId } ?: return
        val plan = state.plans.firstOrNull { it.planId == planId && it.gymId == targetGymId }
            ?: state.plans.firstOrNull { it.gymId == targetGymId }
            ?: return

        val nextNum = state.members.count { it.gymId == targetGymId } + 1001
        val memberId = "mem_${System.currentTimeMillis()}"
        val member = MemberRecord(
            memberId = memberId,
            gymId = targetGymId,
            memberCode = "${gym.logoInitials}-$nextNum",
            fullName = fullName.trim(),
            phone = phone.trim(),
            email = email.trim().ifBlank { "${fullName.lowercase().replace(" ", ".")}@example.in" },
            gender = gender,
            joinDate = "26 Dec 2026",
            planId = plan.planId,
            planName = plan.name,
            expiryDate = "In ${plan.durationDays} days",
            daysRemaining = plan.durationDays,
            status = MembershipStatus.ACTIVE,
            feesDueInr = 0,
            lastCheckIn = "Not yet",
            visitsThisMonth = 0,
            emergencyContact = phone.trim()
        )
        val welcomeDraft = whatsAppService.buildDraft(
            gymId = targetGymId,
            gymName = gym.gymName,
            recipientName = member.fullName,
            recipientPhone = member.phone,
            templateType = WhatsAppTemplateType.WELCOME,
            language = state.language
        )
        val initialPayment = PaymentRecord(
            paymentId = "pay_${System.currentTimeMillis()}",
            gymId = targetGymId,
            memberId = memberId,
            memberName = member.fullName,
            planName = plan.name,
            amountInr = plan.priceInr,
            paymentDate = "26 Dec 2026",
            method = PaymentMethod.UPI,
            status = PaymentStatus.PAID,
            receiptNumber = "RCP-${gym.logoInitials}-${nextNum}",
            note = "New registration (sample)"
        )

        _uiState.update {
            it.copy(
                members = listOf(member) + it.members,
                payments = listOf(initialPayment) + it.payments,
                whatsappOutbox = listOf(welcomeDraft) + it.whatsappOutbox,
                snackMessage = "${member.fullName} registered (welcome WhatsApp staged)"
            )
        }
    }

    fun renewMember(memberId: String, planId: String, method: PaymentMethod) {
        val state = _uiState.value
        val member = state.members.firstOrNull { it.memberId == memberId } ?: return
        val session = state.currentSession ?: return
        if (session.role == UserRole.GYM_MEMBER) return
        if (!authService.verifyTenantAccess(session, state.activeRoleToken, member.gymId)) return

        val gym = state.gyms.firstOrNull { it.gymId == member.gymId } ?: return
        val plan = state.plans.firstOrNull { it.planId == planId && it.gymId == member.gymId } ?: return

        val updatedMembers = state.members.map {
            if (it.memberId == memberId) {
                it.copy(
                    planId = plan.planId,
                    planName = plan.name,
                    daysRemaining = plan.durationDays,
                    expiryDate = "In ${plan.durationDays} days",
                    status = MembershipStatus.ACTIVE,
                    feesDueInr = 0
                )
            } else it
        }
        val receipt = PaymentRecord(
            paymentId = "pay_${System.currentTimeMillis()}",
            gymId = member.gymId,
            memberId = member.memberId,
            memberName = member.fullName,
            planName = plan.name,
            amountInr = plan.priceInr,
            paymentDate = "26 Dec 2026",
            method = method,
            status = PaymentStatus.PAID,
            receiptNumber = "RNW-${gym.logoInitials}-${(1000..9999).random()}",
            note = "Sample renewal recorded"
        )
        val draft = whatsAppService.buildDraft(
            gymId = member.gymId,
            gymName = gym.gymName,
            recipientName = member.fullName,
            recipientPhone = member.phone,
            templateType = WhatsAppTemplateType.PAYMENT_RECEIPT,
            language = state.language,
            amountInr = plan.priceInr
        )
        _uiState.update {
            it.copy(
                members = updatedMembers,
                payments = listOf(receipt) + it.payments,
                whatsappOutbox = listOf(draft) + it.whatsappOutbox,
                snackMessage = "${member.fullName} renewed on ${plan.name} (₹${plan.priceInr})"
            )
        }
    }

    fun recordPayment(memberId: String, amountInr: Int, method: PaymentMethod, note: String) {
        val state = _uiState.value
        val member = state.members.firstOrNull { it.memberId == memberId } ?: return
        val session = state.currentSession ?: return
        if (session.role == UserRole.GYM_MEMBER) return
        if (!authService.verifyTenantAccess(session, state.activeRoleToken, member.gymId)) return

        val gym = state.gyms.firstOrNull { it.gymId == member.gymId } ?: return
        val payment = PaymentRecord(
            paymentId = "pay_${System.currentTimeMillis()}",
            gymId = member.gymId,
            memberId = member.memberId,
            memberName = member.fullName,
            planName = member.planName,
            amountInr = amountInr,
            paymentDate = "26 Dec 2026",
            method = method,
            status = PaymentStatus.PAID,
            receiptNumber = "RCP-${gym.logoInitials}-${(2500..9999).random()}",
            note = note.ifBlank { "Sample fee entry" }
        )
        val updatedMembers = state.members.map {
            if (it.memberId == memberId) it.copy(feesDueInr = maxOf(0, it.feesDueInr - amountInr)) else it
        }
        val waDraft = whatsAppService.buildDraft(
            gymId = member.gymId,
            gymName = gym.gymName,
            recipientName = member.fullName,
            recipientPhone = member.phone,
            templateType = WhatsAppTemplateType.PAYMENT_RECEIPT,
            language = state.language,
            amountInr = amountInr
        )
        _uiState.update {
            it.copy(
                payments = listOf(payment) + it.payments,
                members = updatedMembers,
                whatsappOutbox = listOf(waDraft) + it.whatsappOutbox,
                snackMessage = "Sample fee ₹$amountInr recorded for ${member.fullName}"
            )
        }
    }

    fun addExpense(title: String, category: ExpenseCategory, amountInr: Int, note: String) {
        val state = _uiState.value
        val session = state.currentSession ?: return
        if (session.role == UserRole.GYM_MEMBER) return
        val targetGymId = if (isCurrentSessionSuperAdmin(state)) state.activeTenantId else (session.gymId ?: return)
        if (!authService.verifyTenantAccess(session, state.activeRoleToken, targetGymId)) return
        val expense = ExpenseRecord(
            expenseId = "exp_${System.currentTimeMillis()}",
            gymId = targetGymId,
            title = title.trim(),
            category = category,
            amountInr = amountInr,
            expenseDate = "26 Dec 2026",
            note = note.trim()
        )
        _uiState.update {
            it.copy(
                expenses = listOf(expense) + it.expenses,
                snackMessage = "Expense ₹$amountInr added"
            )
        }
    }

    fun checkInByMemberCode(rawCode: String): Boolean {
        val state = _uiState.value
        val session = state.currentSession ?: return false
        val targetGymId = if (isCurrentSessionSuperAdmin(state)) state.activeTenantId else (session.gymId ?: return false)
        if (!authService.verifyTenantAccess(session, state.activeRoleToken, targetGymId)) return false
        val cleaned = rawCode.trim().uppercase()
        // Strict tenant isolation: reject QR codes belonging to other gyms
        val member = state.members.firstOrNull {
            it.gymId == targetGymId && (it.memberCode.uppercase() == cleaned || it.memberId == rawCode.trim())
        }
        if (member == null) {
            _uiState.update { it.copy(snackMessage = "Invalid or cross-tenant QR token rejected.") }
            return false
        }
        if (member.status == MembershipStatus.EXPIRED) {
            _uiState.update { it.copy(snackMessage = "${member.fullName}'s membership is expired. Renew first.") }
            return false
        }
        val log = AttendanceRecord(
            attendanceId = "att_${System.currentTimeMillis()}",
            gymId = targetGymId,
            memberId = member.memberId,
            memberName = member.fullName,
            memberCode = member.memberCode,
            checkInTime = "Just now",
            dateLabel = "Today",
            method = "QR Scan",
            qrTokenHash = "qr_${member.memberCode.lowercase()}_${(1000..9999).random()}"
        )
        val updatedMembers = state.members.map {
            if (it.memberId == member.memberId) it.copy(
                lastCheckIn = "Today, Just now",
                visitsThisMonth = it.visitsThisMonth + 1
            ) else it
        }
        _uiState.update {
            it.copy(
                attendanceLogs = listOf(log) + it.attendanceLogs,
                members = updatedMembers,
                snackMessage = "QR Verified: ${member.fullName} checked in"
            )
        }
        return true
    }

    fun stageWhatsAppReminder(member: MemberRecord, templateType: WhatsAppTemplateType) {
        val state = _uiState.value
        val gym = state.gyms.firstOrNull { it.gymId == member.gymId } ?: return
        val draft = whatsAppService.buildDraft(
            gymId = member.gymId,
            gymName = gym.gymName,
            recipientName = member.fullName,
            recipientPhone = member.phone,
            templateType = templateType,
            language = state.language,
            expiryDate = member.expiryDate,
            amountInr = member.feesDueInr.takeIf { it > 0 } ?: 1800
        )
        _uiState.update {
            it.copy(
                whatsappOutbox = listOf(draft) + it.whatsappOutbox,
                snackMessage = "WhatsApp draft staged (not sent yet)"
            )
        }
    }

    fun updateGymBranding(
        gymId: String,
        gymName: String,
        tagline: String,
        logoInitials: String,
        contactPhone: String,
        contactEmail: String,
        whatsappNumber: String,
        primaryHex: Long,
        secondaryHex: Long
    ) {
        val state = _uiState.value
        val session = state.currentSession ?: return
        if (session.role == UserRole.GYM_MEMBER) return
        if (!authService.verifyTenantAccess(session, state.activeRoleToken, gymId)) return

        val updated = _uiState.value.gyms.map { gym ->
            if (gym.gymId == gymId) {
                gym.copy(
                    gymName = gymName.trim().ifBlank { gym.gymName },
                    tagline = tagline.trim().ifBlank { gym.tagline },
                    logoInitials = logoInitials.trim().uppercase().take(2).ifBlank { gym.logoInitials },
                    contactPhone = contactPhone.trim().ifBlank { gym.contactPhone },
                    contactEmail = contactEmail.trim().ifBlank { gym.contactEmail },
                    whatsappNumber = whatsappNumber.trim().ifBlank { gym.whatsappNumber },
                    brandPrimaryHex = primaryHex,
                    brandSecondaryHex = secondaryHex
                )
            } else gym
        }
        _uiState.update {
            it.copy(
                gyms = updated,
                snackMessage = "Brand theme & contact details updated"
            )
        }
    }

    fun registerNewGymTenant(
        gymName: String,
        ownerName: String,
        city: String,
        stateName: String,
        phone: String,
        primaryHex: Long
    ): Boolean {
        if (!isCurrentSessionSuperAdmin(_uiState.value)) return false

        val slug = gymName.lowercase().replace(Regex("[^a-z0-9]"), "").take(14).ifBlank { "gymtenant" }
        val id = "gym_${slug}_${(10..99).random()}"
        val initials = gymName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "JG" }
        val tenant = GymTenant(
            gymId = id,
            tenantCode = "${initials}-${city.take(3).uppercase()}-${(10..99).random()}",
            gymName = gymName.trim(),
            tagline = "Branded Fitness Club",
            city = city.trim(),
            state = stateName.trim(),
            address = "${city.trim()}, ${stateName.trim()}",
            contactPhone = phone.trim(),
            contactEmail = "admin@$slug.in",
            whatsappNumber = phone.trim(),
            ownerName = ownerName.trim(),
            logoInitials = initials,
            brandPrimaryHex = primaryHex,
            brandSecondaryHex = 0xFF1D4ED8,
            isActive = true,
            registeredDate = "26 Dec 2026",
            appPackageId = "com.jesagymai.$slug"
        )
        val defaultPlan = MembershipPlan(
            planId = "plan_${slug}_1m",
            gymId = id,
            name = "Monthly Core",
            durationDays = 30,
            priceInr = 2000,
            description = "Full floor access",
            isPopular = true
        )
        val defaultSubscription = GymSubscriptionRecord(
            subscriptionId = "sub_${slug}_${(10..99).random()}",
            gymId = id,
            gymName = tenant.gymName,
            city = tenant.city,
            tier = PlatformSubscriptionTier.STARTER,
            status = PlatformSubscriptionStatus.TRIAL,
            monthlyFeeInr = PlatformSubscriptionTier.STARTER.monthlyFeeInr,
            renewalDate = "25 Jan 2027",
            seatsUsed = 0,
            seatsLimit = PlatformSubscriptionTier.STARTER.memberSeatLimit
        )
        val previewSuffix = if (isProductionSuperAdminActive(_uiState.value)) "" else " (preview demo only)"
        _uiState.update {
            it.copy(
                gyms = it.gyms + tenant,
                plans = it.plans + defaultPlan,
                subscriptions = it.subscriptions + defaultSubscription,
                activeTenantId = tenant.gymId,
                snackMessage = "Tenant ${tenant.gymName} registered$previewSuffix"
            )
        }
        return true
    }

    fun toggleGymTenantActive(gymId: String): Boolean {
        if (!isCurrentSessionSuperAdmin(_uiState.value)) return false
        val previewSuffix = if (isProductionSuperAdminActive(_uiState.value)) "" else " (preview demo only)"
        _uiState.update { state ->
            state.copy(
                gyms = state.gyms.map { if (it.gymId == gymId) it.copy(isActive = !it.isActive) else it },
                snackMessage = "Tenant status updated$previewSuffix"
            )
        }
        return true
    }

    fun updateGymSubscription(
        subscriptionId: String,
        tier: PlatformSubscriptionTier,
        status: PlatformSubscriptionStatus
    ): Boolean {
        if (!isCurrentSessionSuperAdmin(_uiState.value)) return false
        val current = _uiState.value.subscriptions.firstOrNull { it.subscriptionId == subscriptionId } ?: return false
        val previewSuffix = if (isProductionSuperAdminActive(_uiState.value)) "" else " (preview demo only)"
        _uiState.update { state ->
            state.copy(
                subscriptions = state.subscriptions.map { sub ->
                    if (sub.subscriptionId == subscriptionId) {
                        sub.copy(
                            tier = tier,
                            status = status,
                            monthlyFeeInr = tier.monthlyFeeInr,
                            seatsLimit = tier.memberSeatLimit
                        )
                    } else sub
                },
                snackMessage = "${current.gymName} updated to ${tier.label} · ${status.label}$previewSuffix"
            )
        }
        return true
    }

    fun sendAiAdminMessage(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        val state = _uiState.value
        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed,
            timestamp = "Now"
        )
        _uiState.update {
            it.copy(aiMessages = it.aiMessages + userMsg, isAiThinking = true)
        }
        viewModelScope.launch {
            val isVerifiedAdmin = isCurrentSessionSuperAdmin(state)
            val gym = if (isVerifiedAdmin) null else currentGym()
            val reply = aiRepository.askAdminAssistant(
                query = trimmed,
                language = state.language,
                gym = gym,
                members = if (gym == null) state.members else visibleMembers(state),
                payments = if (gym == null) state.payments else visiblePayments(state),
                expenses = if (gym == null) state.expenses else visibleExpenses(state)
            )
            val botMsg = AiChatMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                text = reply,
                timestamp = "Now",
                isSampleResponse = !aiRepository.isLiveAiConnected
            )
            _uiState.update {
                it.copy(aiMessages = it.aiMessages + botMsg, isAiThinking = false)
            }
        }
    }
}

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getIntegerInstance(Locale.Builder().setLanguage("en").setRegion("IN").build())
    return "₹${formatter.format(amount)}"
}
