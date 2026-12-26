package com.example.data.model

enum class AppLanguage(val code: String, val nativeName: String, val shortCode: String) {
    ENGLISH("en", "English", "EN"),
    HINDI("hi", "हिन्दी", "HI"),
    GUJARATI("gu", "ગુજરાતી", "GU")
}

enum class UserRole {
    SUPER_ADMIN,
    GYM_OWNER,
    GYM_MEMBER
}

enum class MembershipStatus {
    ACTIVE,
    EXPIRING_SOON,
    EXPIRED
}

enum class PaymentMethod(val displayName: String) {
    UPI("UPI"),
    CASH("Cash"),
    CARD("Card"),
    BANK_TRANSFER("Bank Transfer")
}

enum class PaymentStatus {
    PAID,
    PENDING,
    OVERDUE
}

enum class ExpenseCategory(val label: String) {
    RENT("Rent"),
    UTILITIES("Utilities"),
    SALARIES("Staff Salaries"),
    EQUIPMENT_MAINTENANCE("Maintenance"),
    MARKETING("Marketing"),
    OTHER("Other")
}

enum class WhatsAppTemplateType(val templateKey: String, val title: String) {
    WELCOME("jesa_member_welcome_v1", "Welcome Message"),
    RENEWAL_REMINDER("jesa_renewal_reminder_v1", "Renewal Reminder"),
    PAYMENT_RECEIPT("jesa_payment_receipt_v1", "Payment Receipt"),
    EXPIRY_ALERT("jesa_expiry_alert_v1", "Expiry Alert")
}

enum class WhatsAppQueueStatus {
    STAGED_NOT_SENT,
    INTEGRATION_REQUIRED
}

data class GymTenant(
    val gymId: String,
    val tenantCode: String,
    val gymName: String,
    val tagline: String,
    val city: String,
    val state: String,
    val address: String,
    val contactPhone: String,
    val contactEmail: String,
    val whatsappNumber: String,
    val ownerName: String,
    val logoInitials: String,
    val brandPrimaryHex: Long,
    val brandSecondaryHex: Long,
    val isActive: Boolean = true,
    val registeredDate: String,
    val appPackageId: String
)

data class MembershipPlan(
    val planId: String,
    val gymId: String,
    val name: String,
    val durationDays: Int,
    val priceInr: Int,
    val description: String,
    val isPopular: Boolean = false
)

data class MemberRecord(
    val memberId: String,
    val gymId: String,
    val memberCode: String,
    val fullName: String,
    val phone: String,
    val email: String,
    val gender: String,
    val joinDate: String,
    val planId: String,
    val planName: String,
    val expiryDate: String,
    val daysRemaining: Int,
    val status: MembershipStatus,
    val feesDueInr: Int,
    val lastCheckIn: String,
    val visitsThisMonth: Int,
    val emergencyContact: String
)

data class AttendanceRecord(
    val attendanceId: String,
    val gymId: String,
    val memberId: String,
    val memberName: String,
    val memberCode: String,
    val checkInTime: String,
    val dateLabel: String,
    val method: String,
    val qrTokenHash: String
)

data class PaymentRecord(
    val paymentId: String,
    val gymId: String,
    val memberId: String,
    val memberName: String,
    val planName: String,
    val amountInr: Int,
    val paymentDate: String,
    val method: PaymentMethod,
    val status: PaymentStatus,
    val receiptNumber: String,
    val note: String = ""
)

data class ExpenseRecord(
    val expenseId: String,
    val gymId: String,
    val title: String,
    val category: ExpenseCategory,
    val amountInr: Int,
    val expenseDate: String,
    val note: String = ""
)

data class WhatsAppNotificationDraft(
    val id: String,
    val gymId: String,
    val recipientName: String,
    val recipientPhone: String,
    val templateType: WhatsAppTemplateType,
    val language: AppLanguage,
    val messagePreview: String,
    val status: WhatsAppQueueStatus = WhatsAppQueueStatus.STAGED_NOT_SENT,
    val createdAt: String
)

data class SessionUser(
    val userId: String,
    val displayName: String,
    val email: String,
    val role: UserRole,
    val gymId: String?,        // Null only for SUPER_ADMIN
    val memberId: String?      // Non-null only for GYM_MEMBER
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: String,
    val isSampleResponse: Boolean = false
)

enum class PlatformSubscriptionTier(val label: String, val monthlyFeeInr: Int, val memberSeatLimit: Int) {
    STARTER("Starter", 2499, 150),
    PRO("Pro", 4999, 500),
    ENTERPRISE("Enterprise", 9999, 2000)
}

enum class PlatformSubscriptionStatus(val label: String) {
    ACTIVE("Active"),
    TRIAL("Trial"),
    PAST_DUE("Past Due"),
    SUSPENDED("Suspended")
}

data class GymSubscriptionRecord(
    val subscriptionId: String,
    val gymId: String,
    val gymName: String,
    val city: String,
    val tier: PlatformSubscriptionTier,
    val status: PlatformSubscriptionStatus,
    val monthlyFeeInr: Int,
    val renewalDate: String,
    val seatsUsed: Int,
    val seatsLimit: Int
)
