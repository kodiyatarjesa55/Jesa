package com.example.data.repository

import com.example.data.model.AppLanguage
import com.example.data.model.GymTenant
import com.example.data.model.MemberRecord
import com.example.data.model.MembershipStatus
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.ExpenseRecord
import kotlinx.coroutines.delay

/**
 * Single repository interface for the AI Admin Assistant (business operations only).
 * Explicitly excludes AI Fitness Trainer, workout recommendations, and Smart Gym Automation.
 */
interface AiAdminRepository {
    val isLiveAiConnected: Boolean
    suspend fun askAdminAssistant(
        query: String,
        language: AppLanguage,
        gym: GymTenant?,
        members: List<MemberRecord>,
        payments: List<PaymentRecord>,
        expenses: List<ExpenseRecord>
    ): String
}

/**
 * Placeholder implementation used while Firebase AI Logic is not enabled.
 * Always produces clearly labeled sample responses based on the active tenant's sample data.
 */
class SampleAiAdminRepository : AiAdminRepository {
    override val isLiveAiConnected: Boolean = false

    override suspend fun askAdminAssistant(
        query: String,
        language: AppLanguage,
        gym: GymTenant?,
        members: List<MemberRecord>,
        payments: List<PaymentRecord>,
        expenses: List<ExpenseRecord>
    ): String {
        delay(450)
        val q = query.lowercase()
        val gymLabel = gym?.gymName ?: "All Registered Gyms"
        val activeCount = members.count { it.status == MembershipStatus.ACTIVE }
        val expiringCount = members.count { it.status == MembershipStatus.EXPIRING_SOON }
        val expiredCount = members.count { it.status == MembershipStatus.EXPIRED }
        val pendingFees = payments.filter { it.status != PaymentStatus.PAID }.sumOf { it.amountInr }
        val totalIncome = payments.filter { it.status == PaymentStatus.PAID }.sumOf { it.amountInr }
        val totalExpense = expenses.sumOf { it.amountInr }
        val netProfit = totalIncome - totalExpense

        val badge = when (language) {
            AppLanguage.ENGLISH -> "[Sample Response — Connect Firebase AI Logic for live Gemini]"
            AppLanguage.HINDI -> "[सैंपल उत्तर — लाइव Gemini के लिए Firebase AI Logic जोड़ें]"
            AppLanguage.GUJARATI -> "[નમૂના જવાબ — લાઇવ Gemini માટે Firebase AI Logic જોડો]"
        }

        val body = when {
            q.contains("workout") || q.contains("fitness") || q.contains("diet") || q.contains("exercise") -> {
                when (language) {
                    AppLanguage.ENGLISH -> "I am strictly an administrative assistant for $gymLabel. I do not provide workout recommendations, AI fitness training, or smart gym automation. Ask me about memberships, fees, renewals, attendance, or expenses."
                    AppLanguage.HINDI -> "मैं केवल $gymLabel के लिए एक एडमिनिस्ट्रेटिव असिस्टेंट हूँ। मैं वर्कआउट सलाह या AI फिटनेस ट्रेनिंग नहीं देता। कृपया सदस्यता, फीस, रिन्यूअल या खर्चों के बारे में पूछें।"
                    AppLanguage.GUJARATI -> "હું ફક્ત $gymLabel માટે એડમિનિસ્ટ્રેટિવ આસિસ્ટન્ટ છું. હું વર્કઆઉટ સલાહ કે AI ફિટનેસ ટ્રેનિંગ આપતો નથી. કૃપા કરીને મેમ્બરશીપ, ફી, રિન્યુઅલ અથવા ખર્ચ વિશે પૂછો."
                }
            }
            q.contains("fee") || q.contains("due") || q.contains("pending") || q.contains("फ़ीस") || q.contains("ફી") -> {
                val names = members.filter { it.feesDueInr > 0 }.take(3).joinToString(", ") { "${it.fullName} (₹${it.feesDueInr})" }
                when (language) {
                    AppLanguage.ENGLISH -> "Pending fee balance for $gymLabel is ₹$pendingFees. Top accounts needing follow-up: ${names.ifBlank { "None" }}. You can stage WhatsApp reminder drafts from the Fees or Members tab."
                    AppLanguage.HINDI -> "$gymLabel में कुल बकाया फीस ₹$pendingFees है। प्रमुख सदस्य: ${names.ifBlank { "कोई नहीं" }}। आप Fees टैब से WhatsApp रिमाइंडर ड्राफ्ट तैयार कर सकते हैं।"
                    AppLanguage.GUJARATI -> "$gymLabel ની કુલ બાકી ફી ₹$pendingFees છે. મુખ્ય સભ્યો: ${names.ifBlank { "કોઈ નહીં" }}. તમે Fees ટેબમાંથી WhatsApp રિમાઇન્ડર ડ્રાફ્ટ તૈયાર કરી શકો છો."
                }
            }
            q.contains("expir") || q.contains("renew") || q.contains("रिन्यू") || q.contains("રિન્યુ") -> {
                val list = members.filter { it.status == MembershipStatus.EXPIRING_SOON || it.status == MembershipStatus.EXPIRED }
                    .take(4).joinToString("\n• ") { "${it.fullName} (${it.planName}) — ${it.status.name.replace('_', ' ')}" }
                when (language) {
                    AppLanguage.ENGLISH -> "$gymLabel has $expiringCount expiring soon and $expiredCount expired memberships:\n• ${list.ifBlank { "All members are active." }}"
                    AppLanguage.HINDI -> "$gymLabel में $expiringCount सदस्यताएँ जल्द समाप्त होने वाली हैं और $expiredCount समाप्त हो चुकी हैं:\n• ${list.ifBlank { "सभी सदस्य सक्रिय हैं।" }}"
                    AppLanguage.GUJARATI -> "$gymLabel માં $expiringCount મેમ્બરશીપ ટૂંક સમયમાં પૂરી થશે અને $expiredCount પૂરી થઈ ગઈ છે:\n• ${list.ifBlank { "બધા સભ્યો સક્રિય છે." }}"
                }
            }
            q.contains("profit") || q.contains("income") || q.contains("expense") || q.contains("revenue") || q.contains("report") || q.contains("खर्च") || q.contains("ખર્ચ") -> {
                when (language) {
                    AppLanguage.ENGLISH -> "Monthly snapshot for $gymLabel (sample data):\n• Recorded Income: ₹$totalIncome\n• Recorded Expenses: ₹$totalExpense\n• Net Operating Balance: ₹$netProfit\n• Active Members: $activeCount"
                    AppLanguage.HINDI -> "$gymLabel का मासिक सारांश (सैंपल डेटा):\n• कुल आय: ₹$totalIncome\n• कुल खर्च: ₹$totalExpense\n• शुद्ध बैलेंस: ₹$netProfit\n• सक्रिय सदस्य: $activeCount"
                    AppLanguage.GUJARATI -> "$gymLabel નો માસિક સારાંશ (નમૂના ડેટા):\n• કુલ આવક: ₹$totalIncome\n• કુલ ખર્ચ: ₹$totalExpense\n• ચોખ્ખો નફો: ₹$netProfit\n• સક્રિય સભ્યો: $activeCount"
                }
            }
            else -> {
                when (language) {
                    AppLanguage.ENGLISH -> "Summary for $gymLabel:\n• Active Members: $activeCount | Expiring Soon: $expiringCount | Expired: $expiredCount\n• Collected Income: ₹$totalIncome | Pending Fees: ₹$pendingFees\n• Net Balance (Income − Expenses): ₹$netProfit\n\nTry asking about \"pending fees\", \"expiring memberships\", or \"monthly profit report\"."
                    AppLanguage.HINDI -> "$gymLabel का सारांश:\n• सक्रिय सदस्य: $activeCount | जल्द समाप्त: $expiringCount | समाप्त: $expiredCount\n• प्राप्त आय: ₹$totalIncome | बकाया फीस: ₹$pendingFees\n• शुद्ध बैलेंस: ₹$netProfit\n\n\"बकाया फीस\", \"एक्सपायरिंग सदस्यता\" या \"मासिक रिपोर्ट\" के बारे में पूछें।"
                    AppLanguage.GUJARATI -> "$gymLabel નો સારાંશ:\n• સક્રિય સભ્યો: $activeCount | ટૂંક સમયમાં પૂરા: $expiringCount | પૂરા થયેલ: $expiredCount\n• મળેલ આવક: ₹$totalIncome | બાકી ફી: ₹$pendingFees\n• ચોખ્ખું બેલેન્સ: ₹$netProfit\n\n\"બાકી ફી\", \"રિન્યુઅલ\" અથવા \"માસિક રિપોર્ટ\" વિશે પૂછો."
                }
            }
        }
        return "$badge\n\n$body"
    }
}
