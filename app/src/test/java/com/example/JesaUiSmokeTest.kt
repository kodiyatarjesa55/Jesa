package com.example

import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.data.sample.SampleDataProvider
import com.example.ui.navigation.AppRoutes
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class JesaUiSmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun verifyLanguagesOwnerAndMemberDashboardsAndSuperAdminInvisibility() {
        // 1. Welcome screen renders & Gujarati / Hindi / English switching updates UI text
        composeRule.onNodeWithTag("welcome_get_started_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Get Started").assertIsDisplayed()

        composeRule.onNodeWithTag("lang_btn_hi").performScrollTo().performClick()
        composeRule.onNodeWithText("शुरू करें").assertIsDisplayed()

        composeRule.onNodeWithTag("lang_btn_gu").performScrollTo().performClick()
        composeRule.onNodeWithText("શરૂ કરો").assertIsDisplayed()

        // Verify selected Gujarati persists into LoginScreen, then switch back to Hindi and English
        composeRule.onNodeWithTag("welcome_get_started_btn").performScrollTo().performClick()
        composeRule.onNodeWithText("ડેમો ભૂમિકા પસંદ કરો").assertIsDisplayed()
        composeRule.onNodeWithTag("lang_btn_hi").performScrollTo().performClick()
        composeRule.onNodeWithText("डेमो भूमिका चुनें").assertIsDisplayed()
        composeRule.onNodeWithTag("lang_btn_en").performScrollTo().performClick()
        composeRule.onNodeWithText("Select Demo Role").assertIsDisplayed()

        // 2. Public Login hides Super Admin option completely & labels preview mode clearly
        composeRule.onNodeWithTag("role_super_admin").assertDoesNotExist()
        composeRule.onNodeWithText("PREVIEW MODE · Backend Not Connected").assertIsDisplayed()
        composeRule.onNodeWithTag("verified_account_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("login_theme_toggle").performScrollTo().performClick()
        composeRule.onNodeWithTag("login_theme_toggle").performScrollTo().performClick()

        // Back button to Welcome and back to Login works cleanly
        composeRule.onNodeWithTag("login_back_welcome_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("welcome_get_started_btn").performScrollTo().assertIsDisplayed().performClick()

        // 3. Gym Owner dashboard navigation & zero Super Admin visibility
        val firstGymId = SampleDataProvider.gyms.first().gymId
        composeRule.onNodeWithTag("role_gym_owner").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("enter_workspace_button").performScrollTo()
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("enter_workspace_button").performClick()
        composeRule.mainClock.advanceTimeBy(1_200)
        composeRule.mainClock.advanceTimeByFrame()

        // Preview-mode banner visible; Super Admin options & tenant switcher strictly invisible
        assertTextExists("PREVIEW · GYM OWNER")
        assertTextExists("PREVIEW MODE · Local sample data · Backend not connected")
        composeRule.onNodeWithTag("nav_${AppRoutes.GYMS}").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_${AppRoutes.SUPER_ADMIN_DASHBOARD}").assertDoesNotExist()
        composeRule.onNodeWithTag("switch_tenant_$firstGymId").assertDoesNotExist()
        composeRule.onNodeWithTag("role_super_admin").assertDoesNotExist()

        // Navigate all Gym Owner tabs
        composeRule.onNodeWithTag("nav_${AppRoutes.MEMBERS}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("nav_${AppRoutes.QR}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("nav_${AppRoutes.FINANCE}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("finance_tab_expenses").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("finance_tab_reports").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("nav_${AppRoutes.AI_ADMIN}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("topbar_branding_btn").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("save_branding_btn").assertExists()

        // Switch language to Gujarati inside Gym Owner Branding screen and verify nav updates
        composeRule.onNodeWithTag("lang_btn_gu").performScrollTo().performClick()
        settleNavigation(250)
        assertTextExists("સભ્યો")
        composeRule.onNodeWithTag("lang_btn_en").performScrollTo().performClick()
        settleNavigation(250)

        composeRule.onNodeWithTag("nav_${AppRoutes.DASHBOARD}").performClick()
        settleNavigation()

        // 4. Gym Member dashboard navigation & zero Super Admin / Owner-only options
        composeRule.onNodeWithTag("topbar_switch_role_btn").performClick()
        pumpUntilTagExists("role_gym_member")
        composeRule.mainClock.autoAdvance = true
        composeRule.onNodeWithTag("role_super_admin").assertDoesNotExist()
        composeRule.onNodeWithTag("role_gym_member").performScrollTo().performClick()
        composeRule.onNodeWithTag("enter_workspace_button").performScrollTo()
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("enter_workspace_button").performClick()
        settleNavigation(1_000)

        assertTextExists("PREVIEW · GYM MEMBER")
        composeRule.onNodeWithTag("nav_${AppRoutes.GYMS}").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_${AppRoutes.SUPER_ADMIN_DASHBOARD}").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_${AppRoutes.FINANCE}").assertDoesNotExist()
        composeRule.onNodeWithTag("topbar_branding_btn").assertDoesNotExist()

        composeRule.onNodeWithTag("nav_${AppRoutes.QR}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("nav_${AppRoutes.MEMBER_PAYMENTS}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("nav_${AppRoutes.MEMBER_PROFILE}").performClick()
        settleNavigation()

        // Verify Hindi language switch via TopBar translate menu inside Member Profile updates bottom nav
        composeRule.onNodeWithTag("topbar_lang_btn").performClick()
        settleNavigation(200)
        composeRule.onNodeWithText("हिन्दी").performClick()
        settleNavigation(250)
        assertTextExists("भुगतान")
    }

    @Test
    fun verifySuperAdminLoginDeniedAndPreviewOnlyAccess() {
        composeRule.onNodeWithTag("welcome_get_started_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("verified_account_btn").performScrollTo()
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("verified_account_btn").performClick()
        pumpUntilTagExists("verified_email_input")

        // Preview-mode safeguard banner clearly states real Super Admin is disabled
        assertTextExists("PREVIEW MODE · Real Super Admin Disabled")

        // Unauthorized email (including metadata user email) must be strictly denied
        composeRule.onNodeWithTag("verified_email_input").performTextInput("kodiyatarram2222@gmail.com")
        composeRule.onNodeWithTag("verify_identity_submit_btn").performClick()
        pumpUntilTagExists("verified_auth_denied_msg")
        composeRule.onNodeWithTag("enter_verified_super_admin_btn").assertDoesNotExist()

        // Authorized email shows UI Preview ONLY — NOT real production authentication
        composeRule.onNodeWithTag("verified_email_input").performTextClearance()
        composeRule.onNodeWithTag("verified_email_input").performTextInput("kodiyatarjesa55@gmail.com")
        composeRule.onNodeWithTag("verify_identity_submit_btn").performClick()
        pumpUntilTagExists("enter_verified_super_admin_btn")
        assertTextExists("UI Preview Only · Prod Access Disabled")
        assertTextExists("Open Dashboard Preview")

        // Back returns cleanly to public Login without exposing Super Admin
        composeRule.onNodeWithTag("super_admin_login_back_btn").performClick()
        pumpUntilTagExists("role_gym_owner")
        composeRule.onNodeWithTag("role_super_admin").assertDoesNotExist()
    }

    @Test
    fun verifySuperAdminDashboardFullNavigationAndLocalization() {
        val firstGymId = SampleDataProvider.gyms.first().gymId
        val firstSubId = SampleDataProvider.platformSubscriptions.first().subscriptionId

        composeRule.onNodeWithTag("welcome_get_started_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("verified_account_btn").performScrollTo()
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("verified_account_btn").performClick()
        pumpUntilTagExists("verified_email_input")

        composeRule.onNodeWithTag("verified_email_input").performTextInput("kodiyatarjesa55@gmail.com")
        composeRule.onNodeWithTag("verify_identity_submit_btn").performClick()
        pumpUntilTagExists("enter_verified_super_admin_btn")
        composeRule.onNodeWithTag("enter_verified_super_admin_btn").performClick()

        // Dashboard Overview shows unmistakable preview labeling & all 4 KPIs
        pumpUntilTagExists("super_tab_overview")
        settleNavigation()
        assertTextExists("PREVIEW · SUPER ADMIN")
        assertTextExists("PREVIEW MODE · Local sample data · Prod Super Admin disabled")
        assertTextExists("SAMPLE")
        assertTextExists("Registered Gyms")
        assertTextExists("Total Members")
        assertTextExists("Active Subscriptions")
        assertTextExists("Monthly Platform Rev")

        // Gyms tab -> Inspect Scope -> returns cleanly to Super Admin Dashboard
        composeRule.onNodeWithTag("super_tab_gyms").performClick()
        settleNavigation(300)
        composeRule.onNodeWithTag("super_open_full_gyms_btn").assertExists()
        composeRule.onNodeWithTag("super_inspect_$firstGymId").assertExists().performClick()
        settleNavigation()
        pumpUntilTagExists("switch_tenant_$firstGymId")

        // Navigate to Full Gyms Console (AppRoutes.GYMS) via bottom nav & verify FAB
        composeRule.onNodeWithTag("nav_${AppRoutes.GYMS}").performClick()
        settleNavigation()
        pumpUntilTagExists("add_gym_fab")

        // Return to Super Admin Dashboard -> Subscriptions tab -> verify controls exist
        composeRule.onNodeWithTag("nav_${AppRoutes.SUPER_ADMIN_DASHBOARD}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("super_tab_subscriptions").performClick()
        settleNavigation(300)
        assertTextExists("Subscription Management")
        pumpUntilTagExists("super_sub_tier_$firstSubId")
        composeRule.onNodeWithTag("super_sub_toggle_$firstSubId").assertExists()

        // Reports tab shows preview/disabled authorization posture
        composeRule.onNodeWithTag("super_tab_reports").performClick()
        settleNavigation(300)
        assertTextExists("Not Connected (Preview)")
        assertTextExists("Disabled in Preview")
        assertTextExists("Sample Data Only")

        // Verify remaining bottom nav destinations & TopBar Gujarati switch updates Super Admin dashboard tabs
        composeRule.onNodeWithTag("nav_${AppRoutes.MEMBERS}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("nav_${AppRoutes.FINANCE}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("nav_${AppRoutes.AI_ADMIN}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("nav_${AppRoutes.SUPER_ADMIN_DASHBOARD}").performClick()
        settleNavigation()
        composeRule.onNodeWithTag("topbar_lang_btn").performClick()
        settleNavigation(200)
        composeRule.onNodeWithText("ગુજરાતી").performClick()
        settleNavigation(300)
        assertTextExists("સારાંશ")
        assertTextExists("સબ્સ્ક્રિપ્શન")

        // Logout returns to public Login without exposing Super Admin role option
        composeRule.onNodeWithTag("topbar_switch_role_btn").performClick()
        pumpUntilTagExists("role_gym_owner")
        composeRule.onNodeWithTag("role_super_admin").assertDoesNotExist()
    }

    private fun settleNavigation(ms: Long = 800L) {
        composeRule.mainClock.advanceTimeBy(ms)
        composeRule.mainClock.advanceTimeByFrame()
    }

    private fun assertTextExists(text: String) {
        val found = composeRule.onAllNodesWithText(text, substring = true)
            .fetchSemanticsNodes()
            .isNotEmpty()
        assertTrue("Expected text containing '$text' to exist in UI tree", found)
    }

    private fun pumpUntilTagExists(tag: String, timeoutMs: Long = 3_000L) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            composeRule.mainClock.advanceTimeBy(100)
            composeRule.mainClock.advanceTimeByFrame()
            if (composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) {
                return
            }
            Thread.sleep(20L)
        }
        assertTrue("Tag '$tag' did not appear within ${timeoutMs}ms", composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty())
    }
}
