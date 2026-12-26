package com.example

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.PlatformSubscriptionStatus
import com.example.data.model.PlatformSubscriptionTier
import com.example.data.model.SessionUser
import com.example.data.model.UserRole
import com.example.data.sample.SampleDataProvider
import com.example.data.security.AuthVerificationResult
import com.example.data.security.HybridAuthVerificationService
import com.example.data.security.ServerRoleToken
import com.example.data.security.VerificationMode
import com.example.ui.i18n.stringsFor
import com.example.ui.navigation.AppRoutes
import com.example.ui.navigation.destinationsForRole
import com.example.ui.viewmodel.JesaUiState
import com.example.ui.viewmodel.JesaViewModel
import com.example.ui.viewmodel.VerifiedAuthUiState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class JesaSecurityTest {

    private val app: Application
        get() = ApplicationProvider.getApplicationContext()

    private val gyms = SampleDataProvider.gyms
    private val members = SampleDataProvider.members
    private val authorizedEmail = "kodiyatarjesa55@gmail.com"

    @Test
    fun defaultConfigAuthorizesOnlyKodiyatarJesa55() = runBlocking {
        // Uses BuildConfig values injected from .env.example / AI Studio Secrets
        val verifier = HybridAuthVerificationService()
        assertFalse(verifier.isBackendConfigured)
        assertTrue(verifier.isPreviewMode)
        assertTrue(verifier.isSuperAdminEmailConfigured)

        // Authorized Super Admin email succeeds in PREVIEW mode only (prod Super Admin stays disabled)
        val ok = verifier.authenticateWithIdentity(authorizedEmail, null, gyms, members)
        assertTrue(ok is AuthVerificationResult.Authorized)
        val verified = (ok as AuthVerificationResult.Authorized).verifiedSession
        assertEquals(UserRole.SUPER_ADMIN, verified.sessionUser.role)
        assertEquals(VerificationMode.PREVIEW_CONFIG_MATCH, verified.verificationMode)
        assertFalse(verified.roleToken.isServerVerified)
        assertTrue(verifier.verifySuperAdminClaim(verified.sessionUser, verified.roleToken))
        assertFalse(verifier.isProductionSuperAdminVerified(verified.sessionUser, verified.roleToken))

        // Different email (including developer metadata email or strangers) is strictly denied
        val otherEmail = verifier.authenticateWithIdentity("kodiyatarram2222@gmail.com", null, gyms, members)
        assertTrue(otherEmail is AuthVerificationResult.Denied)
        val intruder = verifier.authenticateWithIdentity("intruder@example.com", null, gyms, members)
        assertTrue(intruder is AuthVerificationResult.Denied)

        // Revoking token immediately removes Super Admin privilege
        verifier.revokeToken(verified.roleToken)
        assertFalse(verifier.verifySuperAdminClaim(verified.sessionUser, verified.roleToken))
    }

    @Test
    fun failClosedWhenSuperAdminEmailUnconfigured() = runBlocking {
        val verifier = HybridAuthVerificationService(
            authApiBaseUrl = "",
            configuredSuperAdminEmail = "UNCONFIGURED"
        )
        assertFalse(verifier.isBackendConfigured)
        assertFalse(verifier.isSuperAdminEmailConfigured)

        val result = verifier.authenticateWithIdentity(authorizedEmail, null, gyms, members)
        assertTrue(result is AuthVerificationResult.Denied)
    }

    @Test
    fun serverClaimValidationEnforcesEmailVerifiedAndAllowlist() {
        val verifier = HybridAuthVerificationService(
            authApiBaseUrl = "https://auth.jesagym.in",
            configuredSuperAdminEmail = authorizedEmail
        )

        // 1. Valid verified Super Admin claim passes
        val validJson = """{"user_id":"u_1","email":"kodiyatarjesa55@gmail.com","email_verified":true,"role":"SUPER_ADMIN","display_name":"Platform Owner"}"""
        val validResult = verifier.parseAndValidateServerClaim(validJson, authorizedEmail)
        assertTrue(validResult is AuthVerificationResult.Authorized)
        val validSession = (validResult as AuthVerificationResult.Authorized).verifiedSession
        assertEquals(UserRole.SUPER_ADMIN, validSession.sessionUser.role)
        assertEquals(VerificationMode.SERVER_VERIFIED, validSession.verificationMode)
        assertTrue(verifier.verifySuperAdminClaim(validSession.sessionUser, validSession.roleToken))
        assertTrue(verifier.isProductionSuperAdminVerified(validSession.sessionUser, validSession.roleToken))

        // 2. Unverified email claiming SUPER_ADMIN is rejected
        val unverifiedJson = """{"user_id":"u_1","email":"kodiyatarjesa55@gmail.com","email_verified":false,"role":"SUPER_ADMIN"}"""
        assertTrue(verifier.parseAndValidateServerClaim(unverifiedJson, authorizedEmail) is AuthVerificationResult.Denied)

        // 3. Another email claiming SUPER_ADMIN is rejected even if email_verified=true
        val wrongAdminJson = """{"user_id":"u_2","email":"other@example.com","email_verified":true,"role":"SUPER_ADMIN"}"""
        assertTrue(verifier.parseAndValidateServerClaim(wrongAdminJson, "other@example.com") is AuthVerificationResult.Denied)

        // 4. Mismatched caller email is rejected
        assertTrue(verifier.parseAndValidateServerClaim(validJson, "spoofed@example.com") is AuthVerificationResult.Denied)

        // 5. Verified Gym Owner claim is accepted with strict tenant scope
        val ownerJson = """{"user_id":"u_own","email":"owner@iron.in","email_verified":true,"role":"GYM_OWNER","gym_id":"gym_jesa_ahd"}"""
        val ownerResult = verifier.parseAndValidateServerClaim(ownerJson, "owner@iron.in")
        assertTrue(ownerResult is AuthVerificationResult.Authorized)
        val ownerSession = (ownerResult as AuthVerificationResult.Authorized).verifiedSession
        assertEquals(UserRole.GYM_OWNER, ownerSession.sessionUser.role)
        assertFalse(verifier.verifySuperAdminClaim(ownerSession.sessionUser, ownerSession.roleToken))
        assertTrue(verifier.verifyTenantAccess(ownerSession.sessionUser, ownerSession.roleToken, "gym_jesa_ahd"))
        assertFalse(verifier.verifyTenantAccess(ownerSession.sessionUser, ownerSession.roleToken, "gym_surat_pulse"))
    }

    @Test
    fun allThreeRolesEnforceStrictAccessControlAndIsolation() = runBlocking {
        val verifier = HybridAuthVerificationService()
        val vm = JesaViewModel(app, verifier)

        // 1. SUPER_ADMIN account (kodiyatarjesa55@gmail.com)
        vm.verifyAccountIdentity(authorizedEmail, null)
        awaitCondition { vm.uiState.value.authVerifyState is VerifiedAuthUiState.SuperAdminAuthorized }
        assertTrue(vm.enterVerifiedSuperAdminWorkspace())
        assertTrue(vm.isPreviewMode)
        assertTrue(vm.isCurrentSessionSuperAdmin())
        assertFalse(vm.isProductionSuperAdminActive())
        assertEquals(UserRole.SUPER_ADMIN, vm.uiState.value.currentSession?.role)
        assertTrue(vm.selectActiveTenantForSuperAdmin(gyms[1].gymId))
        assertTrue(destinationsForRole(UserRole.SUPER_ADMIN, stringsFor(vm.uiState.value.language)).any { it.route == AppRoutes.SUPER_ADMIN_DASHBOARD })
        assertTrue(destinationsForRole(UserRole.SUPER_ADMIN, stringsFor(vm.uiState.value.language)).any { it.route == AppRoutes.GYMS })
        val subCountBefore = vm.uiState.value.subscriptions.size
        assertTrue(vm.registerNewGymTenant("Titan Vault", "Raj", "Rajkot", "GJ", "+91 98250 11223", 0xFF176BFF))
        assertEquals(subCountBefore + 1, vm.uiState.value.subscriptions.size)
        assertTrue(vm.uiState.value.snackMessage?.contains("preview demo only") == true)
        val firstSubId = vm.uiState.value.subscriptions.first().subscriptionId
        assertTrue(vm.updateGymSubscription(firstSubId, PlatformSubscriptionTier.ENTERPRISE, PlatformSubscriptionStatus.ACTIVE))
        assertTrue(vm.uiState.value.snackMessage?.contains("preview demo only") == true)
        assertEquals(PlatformSubscriptionTier.ENTERPRISE, vm.uiState.value.subscriptions.first { it.subscriptionId == firstSubId }.tier)
        val superAdminToken = vm.uiState.value.activeRoleToken
        vm.logoutToRolePicker()
        assertFalse(vm.isCurrentSessionSuperAdmin())
        assertFalse(verifier.verifySuperAdminClaim(
            SessionUser("usr_platform_owner", "Owner", authorizedEmail, UserRole.SUPER_ADMIN, null, null),
            superAdminToken
        ))

        // 2. GYM_OWNER account
        val gymOwnerEmail = gyms.first().contactEmail
        val ownerAuth = verifier.authenticateWithIdentity(gymOwnerEmail, null, gyms, members)
        assertTrue(ownerAuth is AuthVerificationResult.Authorized)
        assertEquals(UserRole.GYM_OWNER, (ownerAuth as AuthVerificationResult.Authorized).verifiedSession.sessionUser.role)

        vm.loginAsGymOwner(gyms.first().gymId)
        assertEquals(UserRole.GYM_OWNER, vm.uiState.value.currentSession?.role)
        assertFalse(vm.isCurrentSessionSuperAdmin())
        assertFalse(vm.selectActiveTenantForSuperAdmin(gyms[1].gymId))
        assertFalse(vm.registerNewGymTenant("Rogue Gym", "Eve", "Pune", "MH", "+91 90000 00000", 0xFF176BFF))
        assertFalse(vm.toggleGymTenantActive(gyms[1].gymId))
        assertFalse(vm.updateGymSubscription(firstSubId, PlatformSubscriptionTier.STARTER, PlatformSubscriptionStatus.SUSPENDED))
        assertTrue(destinationsForRole(UserRole.GYM_OWNER, stringsFor(vm.uiState.value.language)).none { it.route == AppRoutes.GYMS })
        assertTrue(destinationsForRole(UserRole.GYM_OWNER, stringsFor(vm.uiState.value.language)).none { it.route == AppRoutes.SUPER_ADMIN_DASHBOARD })
        val ownerGymId = gyms.first().gymId
        assertTrue(vm.visibleMembers().all { it.gymId == ownerGymId })
        assertTrue(vm.visiblePayments().all { it.gymId == ownerGymId })
        assertTrue(vm.visibleExpenses().all { it.gymId == ownerGymId })
        assertFalse(vm.checkInByMemberCode(members.first { it.gymId == gyms[1].gymId }.memberCode))

        // 3. GYM_MEMBER account
        val memberEmail = members.first().email
        val memberAuth = verifier.authenticateWithIdentity(memberEmail, null, gyms, members)
        assertTrue(memberAuth is AuthVerificationResult.Authorized)
        assertEquals(UserRole.GYM_MEMBER, (memberAuth as AuthVerificationResult.Authorized).verifiedSession.sessionUser.role)

        vm.loginAsGymMember(gyms[1].gymId)
        val memberSession = vm.uiState.value.currentSession!!
        assertEquals(UserRole.GYM_MEMBER, memberSession.role)
        assertFalse(vm.isCurrentSessionSuperAdmin())
        assertFalse(vm.selectActiveTenantForSuperAdmin(gyms.first().gymId))
        assertFalse(vm.registerNewGymTenant("Member Rogue", "Bob", "Surat", "GJ", "+91 90000 11111", 0xFF176BFF))
        assertFalse(vm.toggleGymTenantActive(gyms.first().gymId))
        assertFalse(vm.updateGymSubscription(firstSubId, PlatformSubscriptionTier.STARTER, PlatformSubscriptionStatus.SUSPENDED))
        assertTrue(destinationsForRole(UserRole.GYM_MEMBER, stringsFor(vm.uiState.value.language)).none { it.route == AppRoutes.GYMS })
        assertTrue(destinationsForRole(UserRole.GYM_MEMBER, stringsFor(vm.uiState.value.language)).none { it.route == AppRoutes.SUPER_ADMIN_DASHBOARD })
        assertTrue(destinationsForRole(UserRole.GYM_MEMBER, stringsFor(vm.uiState.value.language)).none { it.route == AppRoutes.FINANCE })
        assertTrue(vm.visibleMembers().all { it.gymId == gyms[1].gymId && it.memberId == memberSession.memberId })
        assertTrue(vm.visiblePayments().all { it.gymId == gyms[1].gymId && it.memberId == memberSession.memberId })
        assertTrue(vm.visibleAttendance().all { it.gymId == gyms[1].gymId && it.memberId == memberSession.memberId })
        assertTrue(vm.visibleExpenses().isEmpty())
    }

    @Test
    fun demoSessionsCannotImpersonateAuthorizedSuperAdmin() {
        val verifier = HybridAuthVerificationService()
        val spoofedGym = gyms.first().copy(contactEmail = authorizedEmail)
        val spoofedMember = members.first().copy(email = authorizedEmail)

        val ownerDemo = verifier.createOwnerDemoSession(spoofedGym)
        assertEquals(UserRole.GYM_OWNER, ownerDemo.sessionUser.role)
        assertNotEquals(authorizedEmail, ownerDemo.sessionUser.email)
        assertFalse(verifier.verifySuperAdminClaim(ownerDemo.sessionUser, ownerDemo.roleToken))

        val memberDemo = verifier.createMemberDemoSession(spoofedGym, spoofedMember)
        assertEquals(UserRole.GYM_MEMBER, memberDemo.sessionUser.role)
        assertNotEquals(authorizedEmail, memberDemo.sessionUser.email)
        assertFalse(verifier.verifySuperAdminClaim(memberDemo.sessionUser, memberDemo.roleToken))
    }

    @Test
    fun forgedClientSideSuperAdminSessionWithoutValidTokenIsRejected() {
        val verifier = HybridAuthVerificationService()
        val vm = JesaViewModel(app, verifier)
        val forgedSession = SessionUser(
            userId = "usr_fake",
            displayName = "Attacker",
            email = authorizedEmail,
            role = UserRole.SUPER_ADMIN,
            gymId = null,
            memberId = null
        )
        val forgedToken = ServerRoleToken(
            tokenId = "deadbeef",
            userId = forgedSession.userId,
            email = forgedSession.email,
            grantedRole = UserRole.SUPER_ADMIN,
            gymId = null,
            issuedAtMs = System.currentTimeMillis(),
            expiresAtMs = System.currentTimeMillis() + 60_000,
            isServerVerified = true,
            signature = "forged_signature"
        )
        val forgedState = JesaUiState(
            currentSession = forgedSession,
            activeRoleToken = forgedToken
        )

        assertFalse(verifier.verifySuperAdminClaim(forgedSession, null))
        assertFalse(verifier.verifySuperAdminClaim(forgedSession, forgedToken))
        assertFalse(vm.isCurrentSessionSuperAdmin(forgedState))
        assertTrue(vm.visibleMembers(forgedState).isEmpty())
        assertTrue(vm.visiblePayments(forgedState).isEmpty())
        assertTrue(vm.visibleExpenses(forgedState).isEmpty())
    }

    @Test
    fun privateAndCleartextBackendUrlsAreRejected() {
        val unsafeUrls = listOf(
            "http://api.jesagym.in",
            "https://localhost:8443",
            "https://127.0.0.1",
            "https://169.254.169.254/latest/meta-data",
            "https://10.0.0.5",
            "https://172.16.0.1",
            "https://172.31.255.1",
            "https://192.168.1.10",
            "https://[::1]/auth",
            "https://auth.internal",
            "https://auth.local"
        )
        unsafeUrls.forEach { url ->
            val v = HybridAuthVerificationService(authApiBaseUrl = url, configuredSuperAdminEmail = authorizedEmail)
            assertFalse("Expected unsafe URL rejected: $url", v.isBackendConfigured)
        }
        val safe = HybridAuthVerificationService(authApiBaseUrl = "https://auth.jesagym.in", configuredSuperAdminEmail = authorizedEmail)
        assertTrue(safe.isBackendConfigured)
    }

    private fun awaitCondition(timeoutMs: Long = 3_000L, predicate: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            if (predicate()) return
            Thread.sleep(20L)
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertTrue("Condition did not become true within ${timeoutMs}ms", predicate())
    }
}
