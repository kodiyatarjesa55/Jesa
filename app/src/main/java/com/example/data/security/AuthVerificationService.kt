package com.example.data.security

import com.example.BuildConfig
import com.example.data.model.GymTenant
import com.example.data.model.MemberRecord
import com.example.data.model.SessionUser
import com.example.data.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URI
import java.security.SecureRandom
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Opaque authorization claim issued strictly by [AuthVerificationService].
 * Client code cannot mint or escalate this token into SUPER_ADMIN on its own.
 */
data class ServerRoleToken(
    val tokenId: String,
    val userId: String,
    val email: String,
    val grantedRole: UserRole,
    val gymId: String?,
    val issuedAtMs: Long,
    val expiresAtMs: Long,
    val isServerVerified: Boolean,
    internal val signature: String
)

enum class VerificationMode {
    SERVER_VERIFIED,
    PREVIEW_CONFIG_MATCH,
    LOCAL_DEMO_SCOPED
}

data class VerifiedSession(
    val sessionUser: SessionUser,
    val roleToken: ServerRoleToken,
    val verificationMode: VerificationMode
)

sealed interface AuthVerificationResult {
    data class Authorized(val verifiedSession: VerifiedSession) : AuthVerificationResult
    data class Denied(val message: String) : AuthVerificationResult
}

interface AuthVerificationService {
    val isBackendConfigured: Boolean
    val isPreviewMode: Boolean
    val isSuperAdminEmailConfigured: Boolean

    /**
     * Verifies an authenticated identity without accepting any client-supplied role.
     * The backend (or configured preview verifier) is the sole authority for resolving roles.
     */
    suspend fun authenticateWithIdentity(
        identityEmail: String,
        bearerIdToken: String?,
        gyms: List<GymTenant>,
        members: List<MemberRecord>
    ): AuthVerificationResult

    /** Scoped strictly to [UserRole.GYM_OWNER] — physically cannot issue SUPER_ADMIN. */
    fun createOwnerDemoSession(gym: GymTenant): VerifiedSession

    /** Scoped strictly to [UserRole.GYM_MEMBER] — physically cannot issue SUPER_ADMIN or GYM_OWNER. */
    fun createMemberDemoSession(gym: GymTenant, member: MemberRecord?): VerifiedSession

    /** Server-aligned guard checked before every UI-preview or production platform view. */
    fun verifySuperAdminClaim(session: SessionUser?, token: ServerRoleToken?): Boolean

    /** Strictly true ONLY when a live HTTPS backend issued a server-verified claim. */
    fun isProductionSuperAdminVerified(session: SessionUser?, token: ServerRoleToken?): Boolean

    /** Checks tenant ownership bound inside the minted [ServerRoleToken]. */
    fun verifyTenantAccess(session: SessionUser?, token: ServerRoleToken?, targetGymId: String): Boolean

    /** Invalidates the active token upon sign-out. */
    fun revokeToken(token: ServerRoleToken?)
}

/**
 * Production-aligned hybrid auth verifier:
 * - When [authApiBaseUrl] is configured (must be public HTTPS), sends ONLY the bearer identity token
 *   to the backend `/v1/auth/verify-session` endpoint and trusts ONLY the server-returned role claim
 *   with `email_verified = true`.
 * - For `SUPER_ADMIN`, strictly enforces that the verified email matches [configuredSuperAdminEmail]
 *   (supplied via BuildConfig/Secrets from `.env.example` — never hardcoded passwords or API keys).
 * - When no backend URL is configured (preview/offline mode), **fails closed** for Super Admin unless
 *   [configuredSuperAdminEmail] is explicitly set and matches the submitted email exactly.
 * - Never trusts a client-side role parameter, never uses device model/ID, and never allows self-elevation.
 */
class HybridAuthVerificationService(
    authApiBaseUrl: String = BuildConfig.AUTH_API_BASE_URL,
    configuredSuperAdminEmail: String = BuildConfig.SUPER_ADMIN_EMAIL,
    private val clockMs: () -> Long = System::currentTimeMillis
) : AuthVerificationService {
    private val authApiBaseUrl: String = authApiBaseUrl.normalizeConfigValue()
    private val configuredSuperAdminEmail: String = configuredSuperAdminEmail.normalizeConfigValue().lowercase()

    // Ephemeral per-process HMAC key so forged in-memory SessionUser objects cannot bypass guards.
    private val ephemeralKeyBytes: ByteArray = ByteArray(32).also { SecureRandom().nextBytes(it) }
    private val activeTokenIds: MutableSet<String> = mutableSetOf()
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .followRedirects(false)
            .build()
    }

    override val isBackendConfigured: Boolean
        get() = isSafePublicHttpsUrl(authApiBaseUrl)

    override val isPreviewMode: Boolean
        get() = !isBackendConfigured

    override val isSuperAdminEmailConfigured: Boolean
        get() = configuredSuperAdminEmail.isNotBlank() && isValidEmailFormat(configuredSuperAdminEmail)

    private fun String.normalizeConfigValue(): String {
        val cleaned = trim().trim('"')
        return if (cleaned.equals("UNCONFIGURED", ignoreCase = true)) "" else cleaned
    }

    private fun isValidEmailFormat(email: String): Boolean {
        val at = email.indexOf('@')
        return at > 0 && at == email.lastIndexOf('@') && email.indexOf('.', at) > at + 1 && email.length <= 160
    }

    override suspend fun authenticateWithIdentity(
        identityEmail: String,
        bearerIdToken: String?,
        gyms: List<GymTenant>,
        members: List<MemberRecord>
    ): AuthVerificationResult = withContext(Dispatchers.IO) {
        val normalizedEmail = identityEmail.trim().lowercase()
        if (!isValidEmailFormat(normalizedEmail)) {
            return@withContext AuthVerificationResult.Denied("Enter a valid account email address.")
        }

        // 1. Live backend verification path — sends ONLY the caller's auth token, never a role.
        if (isBackendConfigured) {
            val token = bearerIdToken?.trim().orEmpty()
            if (token.isBlank()) {
                return@withContext AuthVerificationResult.Denied(
                    "Backend authentication requires a valid signed ID token."
                )
            }
            return@withContext verifyAgainstRemoteBackend(normalizedEmail, token)
        }

        // 2. Preview path when no remote backend is deployed yet.
        // Strictly matches exact configured authorized email from BuildConfig/Secrets; never trusts client role.
        if (isSuperAdminEmailConfigured && constantTimeEquals(normalizedEmail, configuredSuperAdminEmail)) {
            val sessionUser = SessionUser(
                userId = "usr_platform_owner",
                displayName = "JESA Platform Owner",
                email = normalizedEmail,
                role = UserRole.SUPER_ADMIN,
                gymId = null,
                memberId = null
            )
            val roleToken = mintToken(
                userId = sessionUser.userId,
                email = sessionUser.email,
                role = UserRole.SUPER_ADMIN,
                gymId = null,
                isServerVerified = false
            )
            return@withContext AuthVerificationResult.Authorized(
                VerifiedSession(sessionUser, roleToken, VerificationMode.PREVIEW_CONFIG_MATCH)
            )
        }

        // 3. Check Gym Owner accounts (never grants Super Admin).
        val ownerGym = gyms.firstOrNull { it.contactEmail.equals(normalizedEmail, ignoreCase = true) }
        if (ownerGym != null) {
            return@withContext AuthVerificationResult.Authorized(createOwnerDemoSession(ownerGym))
        }

        // 4. Check Gym Member accounts (never grants Owner or Super Admin).
        val member = members.firstOrNull { it.email.equals(normalizedEmail, ignoreCase = true) }
        if (member != null) {
            val memberGym = gyms.firstOrNull { it.gymId == member.gymId }
            if (memberGym != null) {
                return@withContext AuthVerificationResult.Authorized(createMemberDemoSession(memberGym, member))
            }
        }

        // Fail closed with a generic message so unauthorized users never learn the admin identity.
        return@withContext AuthVerificationResult.Denied(
            "Account not authorized. Check your email or connect the authentication backend."
        )
    }

    private fun verifyAgainstRemoteBackend(
        expectedEmail: String,
        bearerIdToken: String
    ): AuthVerificationResult {
        return try {
            val base = authApiBaseUrl.trimEnd('/')
            val request = Request.Builder()
                .url("$base/v1/auth/verify-session")
                .header("Authorization", "Bearer $bearerIdToken")
                .header("Accept", "application/json")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return AuthVerificationResult.Denied(
                        "Server rejected authentication (HTTP ${response.code})."
                    )
                }
                val body = response.body?.string().orEmpty()
                parseAndValidateServerClaim(body, expectedEmail)
            }
        } catch (_: Exception) {
            AuthVerificationResult.Denied("Unable to reach authentication server. Access denied.")
        }
    }

    /**
     * Validates the JSON claim returned by the trusted backend endpoint.
     * Enforces `email_verified = true`, matching identity email, and strict Super Admin allowlist check.
     */
    internal fun parseAndValidateServerClaim(
        body: String,
        expectedEmail: String
    ): AuthVerificationResult {
        if (body.isBlank()) {
            return AuthVerificationResult.Denied("Empty verification response from backend.")
        }
        return try {
            val json = JSONObject(body)
            val serverRoleRaw = json.optString("role").trim().uppercase()
            val serverRole = UserRole.entries.firstOrNull { it.name == serverRoleRaw }
                ?: return AuthVerificationResult.Denied("Unrecognized role returned by server.")
            val serverEmail = json.optString("email").trim().lowercase()
            val emailVerified = json.optBoolean("email_verified", false)
            val serverUserId = json.optString("user_id").trim()
            val serverDisplayName = json.optString("display_name").ifBlank { serverEmail }
            val serverGymId = json.optString("gym_id").takeIf { it.isNotBlank() && it != "null" }
            val serverMemberId = json.optString("member_id").takeIf { it.isNotBlank() && it != "null" }

            if (serverUserId.isBlank() ||
                !isValidEmailFormat(serverEmail) ||
                !constantTimeEquals(serverEmail, expectedEmail.trim().lowercase())
            ) {
                return AuthVerificationResult.Denied("Authenticated identity did not match backend claim.")
            }

            if (serverRole == UserRole.SUPER_ADMIN) {
                if (!emailVerified) {
                    return AuthVerificationResult.Denied("Verified email proof is required for platform access.")
                }
                if (!isSuperAdminEmailConfigured || !constantTimeEquals(serverEmail, configuredSuperAdminEmail)) {
                    return AuthVerificationResult.Denied("Account is not authorized for platform administration.")
                }
            }

            val sessionUser = SessionUser(
                userId = serverUserId,
                displayName = serverDisplayName,
                email = serverEmail,
                role = serverRole,
                gymId = if (serverRole == UserRole.SUPER_ADMIN) null else serverGymId,
                memberId = if (serverRole == UserRole.GYM_MEMBER) serverMemberId else null
            )
            val roleToken = mintToken(
                userId = sessionUser.userId,
                email = sessionUser.email,
                role = serverRole,
                gymId = sessionUser.gymId,
                isServerVerified = true
            )
            AuthVerificationResult.Authorized(
                VerifiedSession(sessionUser, roleToken, VerificationMode.SERVER_VERIFIED)
            )
        } catch (_: Exception) {
            AuthVerificationResult.Denied("Invalid verification payload from backend.")
        }
    }

    override fun createOwnerDemoSession(gym: GymTenant): VerifiedSession {
        val safeEmail = if (isSuperAdminEmailConfigured && gym.contactEmail.equals(configuredSuperAdminEmail, ignoreCase = true)) {
            "owner-${gym.gymId}@demo.local"
        } else {
            gym.contactEmail
        }
        val user = SessionUser(
            userId = "usr_owner_${gym.gymId}",
            displayName = gym.ownerName,
            email = safeEmail,
            role = UserRole.GYM_OWNER,
            gymId = gym.gymId,
            memberId = null
        )
        val token = mintToken(
            userId = user.userId,
            email = user.email,
            role = UserRole.GYM_OWNER,
            gymId = gym.gymId,
            isServerVerified = false
        )
        return VerifiedSession(user, token, VerificationMode.LOCAL_DEMO_SCOPED)
    }

    override fun createMemberDemoSession(gym: GymTenant, member: MemberRecord?): VerifiedSession {
        val rawEmail = member?.email ?: "member@example.in"
        val safeEmail = if (isSuperAdminEmailConfigured && rawEmail.equals(configuredSuperAdminEmail, ignoreCase = true)) {
            "member-${member?.memberId ?: "demo"}@demo.local"
        } else {
            rawEmail
        }
        val user = SessionUser(
            userId = "usr_member_${member?.memberId ?: "demo"}",
            displayName = member?.fullName ?: "Gym Member",
            email = safeEmail,
            role = UserRole.GYM_MEMBER,
            gymId = gym.gymId,
            memberId = member?.memberId
        )
        val token = mintToken(
            userId = user.userId,
            email = user.email,
            role = UserRole.GYM_MEMBER,
            gymId = gym.gymId,
            isServerVerified = false
        )
        return VerifiedSession(user, token, VerificationMode.LOCAL_DEMO_SCOPED)
    }

    override fun verifySuperAdminClaim(session: SessionUser?, token: ServerRoleToken?): Boolean {
        if (session == null || token == null) return false
        if (session.role != UserRole.SUPER_ADMIN) return false
        if (token.grantedRole != UserRole.SUPER_ADMIN) return false
        if (!isTokenStructurallyValid(session, token)) return false
        if (!isSuperAdminEmailConfigured) return false
        val matchesAuthorizedEmail = constantTimeEquals(session.email.lowercase(), configuredSuperAdminEmail) &&
            constantTimeEquals(token.email.lowercase(), configuredSuperAdminEmail)
        if (!matchesAuthorizedEmail) return false
        return if (isBackendConfigured) token.isServerVerified else true
    }

    override fun isProductionSuperAdminVerified(session: SessionUser?, token: ServerRoleToken?): Boolean {
        if (!isBackendConfigured) return false
        if (token == null || !token.isServerVerified) return false
        return verifySuperAdminClaim(session, token)
    }

    override fun verifyTenantAccess(
        session: SessionUser?,
        token: ServerRoleToken?,
        targetGymId: String
    ): Boolean {
        if (session == null || token == null) return false
        if (!isTokenStructurallyValid(session, token)) return false
        return when (token.grantedRole) {
            UserRole.SUPER_ADMIN -> verifySuperAdminClaim(session, token)
            UserRole.GYM_OWNER, UserRole.GYM_MEMBER ->
                token.gymId != null && token.gymId == targetGymId && session.gymId == targetGymId
        }
    }

    override fun revokeToken(token: ServerRoleToken?) {
        if (token != null) {
            activeTokenIds.remove(token.tokenId)
        }
    }

    private fun mintToken(
        userId: String,
        email: String,
        role: UserRole,
        gymId: String?,
        isServerVerified: Boolean
    ): ServerRoleToken {
        val now = clockMs()
        val idBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val tokenId = idBytes.toHexString()
        val expiresAt = now + TimeUnit.HOURS.toMillis(8)
        val sig = sign(tokenId, userId, email, role, gymId, now, expiresAt, isServerVerified)
        activeTokenIds.add(tokenId)
        return ServerRoleToken(
            tokenId = tokenId,
            userId = userId,
            email = email,
            grantedRole = role,
            gymId = gymId,
            issuedAtMs = now,
            expiresAtMs = expiresAt,
            isServerVerified = isServerVerified,
            signature = sig
        )
    }

    private fun isTokenStructurallyValid(session: SessionUser, token: ServerRoleToken): Boolean {
        val now = clockMs()
        if (token.tokenId !in activeTokenIds) return false
        if (now > token.expiresAtMs) return false
        if (token.userId != session.userId) return false
        if (!constantTimeEquals(token.email.lowercase(), session.email.lowercase())) return false
        if (token.grantedRole != session.role) return false
        val expectedSig = sign(
            token.tokenId,
            token.userId,
            token.email,
            token.grantedRole,
            token.gymId,
            token.issuedAtMs,
            token.expiresAtMs,
            token.isServerVerified
        )
        return constantTimeEquals(token.signature, expectedSig)
    }

    private fun sign(
        tokenId: String,
        userId: String,
        email: String,
        role: UserRole,
        gymId: String?,
        issuedAtMs: Long,
        expiresAtMs: Long,
        isServerVerified: Boolean
    ): String {
        val payload = "$tokenId|$userId|${email.lowercase()}|${role.name}|${gymId.orEmpty()}|$issuedAtMs|$expiresAtMs|$isServerVerified"
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(ephemeralKeyBytes, "HmacSHA256"))
        return mac.doFinal(payload.toByteArray(Charsets.UTF_8)).toHexString()
    }

    private fun ByteArray.toHexString(): String {
        val hexChars = "0123456789abcdef"
        val out = CharArray(size * 2)
        for (i in indices) {
            val v = this[i].toInt() and 0xFF
            out[i * 2] = hexChars[v ushr 4]
            out[i * 2 + 1] = hexChars[v and 0x0F]
        }
        return String(out)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        val aBytes = a.toByteArray(Charsets.UTF_8)
        val bBytes = b.toByteArray(Charsets.UTF_8)
        if (aBytes.size != bBytes.size) return false
        var diff = 0
        for (i in aBytes.indices) {
            diff = diff or (aBytes[i].toInt() xor bBytes[i].toInt())
        }
        return diff == 0
    }

    private fun isSafePublicHttpsUrl(raw: String): Boolean {
        if (raw.isBlank()) return false
        return try {
            val uri = URI(raw)
            if (!uri.scheme.equals("https", ignoreCase = true)) return false
            val host = uri.host?.lowercase()?.trim('[', ']') ?: return false
            if (host == "localhost" || host == "127.0.0.1" || host == "0.0.0.0" ||
                host == "::1" || host.startsWith("fe80:") || host.startsWith("fc") || host.startsWith("fd") ||
                host == "169.254.169.254" || host.startsWith("169.254.") ||
                host.startsWith("10.") || host.startsWith("127.") ||
                host.startsWith("192.168.") || isPrivate172Host(host) ||
                host.endsWith(".local") || host.endsWith(".internal")
            ) {
                return false
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun isPrivate172Host(host: String): Boolean {
        val parts = host.split(".")
        if (parts.size != 4) return false
        val first = parts[0].toIntOrNull() ?: return false
        val second = parts[1].toIntOrNull() ?: return false
        return first == 172 && second in 16..31
    }
}
