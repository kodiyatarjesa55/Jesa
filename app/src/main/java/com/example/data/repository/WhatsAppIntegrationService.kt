package com.example.data.repository

import com.example.data.model.AppLanguage
import com.example.data.model.WhatsAppNotificationDraft
import com.example.data.model.WhatsAppQueueStatus
import com.example.data.model.WhatsAppTemplateType

/**
 * Integration boundary for WhatsApp Business Cloud API / BSP messaging.
 *
 * IMPORTANT: No real messages are sent in this build, and no API secrets/tokens
 * are stored in the Android client. Production dispatch must go through a secure
 * backend webhook/worker holding the WhatsApp Business API token.
 */
interface WhatsAppIntegrationService {
    val isLiveConfigured: Boolean
    fun buildDraft(
        gymId: String,
        gymName: String,
        recipientName: String,
        recipientPhone: String,
        templateType: WhatsAppTemplateType,
        language: AppLanguage,
        expiryDate: String = "",
        amountInr: Int = 0
    ): WhatsAppNotificationDraft
}

class StagedWhatsAppIntegrationAdapter : WhatsAppIntegrationService {
    override val isLiveConfigured: Boolean = false

    override fun buildDraft(
        gymId: String,
        gymName: String,
        recipientName: String,
        recipientPhone: String,
        templateType: WhatsAppTemplateType,
        language: AppLanguage,
        expiryDate: String,
        amountInr: Int
    ): WhatsAppNotificationDraft {
        val message = when (templateType) {
            WhatsAppTemplateType.WELCOME -> when (language) {
                AppLanguage.ENGLISH -> "Welcome to $gymName, $recipientName! Your digital QR attendance pass is ready in the app."
                AppLanguage.HINDI -> "$gymName में आपका स्वागत है, $recipientName! आपका डिजिटल QR अटेंडेंस पास ऐप में तैयार है।"
                AppLanguage.GUJARATI -> "$gymName માં આપનું સ્વાગત છે, $recipientName! તમારો ડિજિટલ QR એટેન્ડન્સ પાસ એપમાં તૈયાર છે."
            }
            WhatsAppTemplateType.RENEWAL_REMINDER -> when (language) {
                AppLanguage.ENGLISH -> "Hi $recipientName, your membership at $gymName expires on $expiryDate. Renewal amount: ₹$amountInr."
                AppLanguage.HINDI -> "नमस्ते $recipientName, $gymName की आपकी सदस्यता $expiryDate को समाप्त हो रही है। नवीनीकरण शुल्क: ₹$amountInr।"
                AppLanguage.GUJARATI -> "નમસ્તે $recipientName, $gymName ની તમારી મેમ્બરશીપ $expiryDate ના રોજ પૂરી થાય છે. રિન્યુઅલ ફી: ₹$amountInr."
            }
            WhatsAppTemplateType.PAYMENT_RECEIPT -> when (language) {
                AppLanguage.ENGLISH -> "Payment sample receipt from $gymName for $recipientName: ₹$amountInr recorded. (Demo draft — not sent)"
                AppLanguage.HINDI -> "$gymName से $recipientName के लिए भुगतान रसीद ड्राफ्ट: ₹$amountInr दर्ज। (डेमो ड्राफ्ट — भेजा नहीं गया)"
                AppLanguage.GUJARATI -> "$gymName તરફથી $recipientName માટે પેમેન્ટ રસીદ ડ્રાફ્ટ: ₹$amountInr નોંધાયું. (ડેમો ડ્રાફ્ટ — મોકલેલ નથી)"
            }
            WhatsAppTemplateType.EXPIRY_ALERT -> when (language) {
                AppLanguage.ENGLISH -> "Reminder from $gymName: Your membership has expired. Visit the front desk to renew your plan."
                AppLanguage.HINDI -> "$gymName से सूचना: आपकी सदस्यता समाप्त हो चुकी है। नवीनीकरण के लिए रिसेप्शन पर संपर्क करें।"
                AppLanguage.GUJARATI -> "$gymName તરફથી સૂચના: તમારી મેમ્બરશીપ પૂરી થઈ ગઈ છે. રિન્યુઅલ માટે રિસેપ્શન પર સંપર્ક કરો."
            }
        }
        return WhatsAppNotificationDraft(
            id = "wa_${System.currentTimeMillis()}",
            gymId = gymId,
            recipientName = recipientName,
            recipientPhone = recipientPhone,
            templateType = templateType,
            language = language,
            messagePreview = message,
            status = WhatsAppQueueStatus.STAGED_NOT_SENT,
            createdAt = "Just now"
        )
    }
}
