package com.example.educationalcenter.ui.model

enum class ProfileActionType {
    EDIT_PROFILE,
    CHANGE_PASSWORD,
    NOTIFICATIONS,
    PAYMENT_HISTORY,
    HELP_SUPPORT
}

data class ProfileMenuItem(
    val type: ProfileActionType,
    val title: String,
    val subtitle: String,
    val badgeCount: Int? = null
)

data class ProfileUiState(
    val headerTitle: String = "MY PROFILE",
    val screenTitle: String = "Account & Settings",
    val initials: String = "ZZ",
    val fullName: String = "Ziad Zaza",
    val usernameHandle: String = "ziadzaza @",
    val studentId: String = "STU-2026-1042",
    val accountRoleLabel: String = "Student Account",
    val exampleNotice: String = "Example profile data for the app design.",
    val menuItems: List<ProfileMenuItem> = listOf(
        ProfileMenuItem(
            type = ProfileActionType.EDIT_PROFILE,
            title = "Personal Information",
            subtitle = "Edit Profile"
        ),
        ProfileMenuItem(
            type = ProfileActionType.CHANGE_PASSWORD,
            title = "Change Password",
            subtitle = "Update your account password"
        ),
        ProfileMenuItem(
            type = ProfileActionType.NOTIFICATIONS,
            title = "Notifications",
            subtitle = "Payment, course and exam updates"
        ),
        ProfileMenuItem(
            type = ProfileActionType.PAYMENT_HISTORY,
            title = "Payment History",
            subtitle = "View transactions and payment requests"
        ),
        ProfileMenuItem(
            type = ProfileActionType.HELP_SUPPORT,
            title = "Help & Support",
            subtitle = "Get help from the academy"
        )
    ),
    val securityTitle: String = "Account Security",
    val securityDescription: String = "Your password stays private. The admin can help recover your account but cannot view your existing password."
)