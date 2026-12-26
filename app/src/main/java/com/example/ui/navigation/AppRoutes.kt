package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.model.UserRole
import com.example.ui.i18n.AppStrings

object AppRoutes {
    const val DASHBOARD = "dashboard"
    const val SUPER_ADMIN_DASHBOARD = "super_admin_dashboard"
    const val MEMBERS = "members"
    const val GYMS = "gyms"
    const val QR = "qr"
    const val FINANCE = "finance"
    const val AI_ADMIN = "ai_admin"
    const val BRANDING = "branding"
    const val MEMBER_PROFILE = "member_profile"
    const val MEMBER_PAYMENTS = "member_payments"
}

data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

fun destinationsForRole(role: UserRole, strings: AppStrings): List<NavDestination> = when (role) {
    UserRole.SUPER_ADMIN -> listOf(
        NavDestination(AppRoutes.SUPER_ADMIN_DASHBOARD, strings.navDashboard, Icons.Rounded.SpaceDashboard, Icons.Outlined.SpaceDashboard),
        NavDestination(AppRoutes.GYMS, strings.navGyms, Icons.Rounded.Apartment, Icons.Outlined.Apartment),
        NavDestination(AppRoutes.MEMBERS, strings.navMembers, Icons.Rounded.Groups, Icons.Outlined.Groups),
        NavDestination(AppRoutes.FINANCE, strings.navFinance, Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
        NavDestination(AppRoutes.AI_ADMIN, strings.navAi, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome)
    )
    UserRole.GYM_OWNER -> listOf(
        NavDestination(AppRoutes.DASHBOARD, strings.navDashboard, Icons.Rounded.SpaceDashboard, Icons.Outlined.SpaceDashboard),
        NavDestination(AppRoutes.MEMBERS, strings.navMembers, Icons.Rounded.Groups, Icons.Outlined.Groups),
        NavDestination(AppRoutes.QR, strings.navQr, Icons.Rounded.QrCodeScanner, Icons.Outlined.QrCodeScanner),
        NavDestination(AppRoutes.FINANCE, strings.navFinance, Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
        NavDestination(AppRoutes.AI_ADMIN, strings.navAi, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome)
    )
    UserRole.GYM_MEMBER -> listOf(
        NavDestination(AppRoutes.MEMBER_PROFILE, strings.navMyProfile, Icons.Rounded.Person, Icons.Outlined.Person),
        NavDestination(AppRoutes.QR, strings.navQr, Icons.Rounded.QrCode2, Icons.Outlined.QrCode2),
        NavDestination(AppRoutes.MEMBER_PAYMENTS, strings.navPayments, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong)
    )
}
