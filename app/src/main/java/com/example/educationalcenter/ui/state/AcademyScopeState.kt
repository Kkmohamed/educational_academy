package com.example.educationalcenter.ui.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.educationalcenter.ui.model.ActivationProgressStep
import com.example.educationalcenter.ui.model.ActivationStepStatus
import com.example.educationalcenter.ui.model.CheckoutUiState
import com.example.educationalcenter.ui.model.LearningCourseItem
import com.example.educationalcenter.ui.model.LearningCourseStatus
import com.example.educationalcenter.ui.model.LearningFilterTab
import com.example.educationalcenter.ui.model.MyLearningUiState
import com.example.educationalcenter.ui.model.PaymentMethodType
import com.example.educationalcenter.ui.model.PaymentStatusUiState
import com.example.educationalcenter.ui.model.ProfileActionType
import com.example.educationalcenter.ui.model.ProfileUiState

enum class ScopeRoute(val label: String) {
    CHECKOUT("Checkout"),
    PAYMENT_STATUS("Status"),
    MY_LEARNING("My Learning"),
    PROFILE("Profile")
}

sealed interface ProfileDialogState {
    data object None : ProfileDialogState
    data object EditProfile : ProfileDialogState
    data object ChangePassword : ProfileDialogState
    data object NotificationsInfo : ProfileDialogState
    data object HelpSupport : ProfileDialogState
    data object ConfirmLogout : ProfileDialogState
}

class AcademyScopeStateHolder(
    initialRoute: ScopeRoute = ScopeRoute.CHECKOUT
) {
    var currentRoute by mutableStateOf(initialRoute)
        private set

    var checkoutState by mutableStateOf(
        CheckoutUiState(
            courseId = "mob_201",
            courseTitle = "Mobile Application Development",
            instructorName = "Dr. Donia Samir",
            courseMeta = "24 Lessons. 8 PDFs",
            lessonsCount = 24,
            pdfsCount = 8,
            totalAmountEgp = 650,
            isPriceConfirmed = true
        )
    )
        private set

    var paymentStatusState by mutableStateOf(PaymentStatusUiState())
        private set

    var learningState by mutableStateOf(MyLearningUiState())
        private set

    var profileState by mutableStateOf(ProfileUiState())
        private set

    var activeProfileDialog by mutableStateOf<ProfileDialogState>(ProfileDialogState.None)
        private set

    var feedbackMessage by mutableStateOf<String?>(null)
        private set

    fun clearFeedbackMessage() {
        feedbackMessage = null
    }

    fun navigateTo(route: ScopeRoute) {
        currentRoute = route
    }

    // --- Checkout Logic (Page 9) ---
    fun selectPaymentMethod(method: PaymentMethodType) {
        checkoutState = checkoutState.copy(selectedMethod = method)
    }

    fun updatePriceConfirmation(confirmed: Boolean) {
        checkoutState = checkoutState.copy(isPriceConfirmed = confirmed)
    }

    fun continueToPayment() {
        if (!checkoutState.canContinue) {
            feedbackMessage = "Please confirm the course price before continuing."
            return
        }

        val methodTitle = checkoutState.selectedMethodTitle
        val updatedSteps = listOf(
            ActivationProgressStep(
                title = "Payment Request Created",
                description = "Your order via $methodTitle is recorded.",
                status = ActivationStepStatus.COMPLETED
            ),
            ActivationProgressStep(
                title = "Admin Verification",
                description = "Waiting for confirmation of actual payment receipt.",
                status = ActivationStepStatus.CURRENT
            ),
            ActivationProgressStep(
                title = "Course Activated",
                description = "Your lessons and PDFs unlock after approval.",
                status = ActivationStepStatus.LOCKED
            )
        )

        paymentStatusState = paymentStatusState.copy(
            courseId = checkoutState.courseId,
            courseTitle = checkoutState.courseTitle,
            instructorName = checkoutState.instructorName,
            studentName = profileState.fullName,
            studentId = profileState.studentId,
            amountEgp = checkoutState.totalAmountEgp,
            paymentMethod = methodTitle,
            statusBadgeText = "Pending Confirmation",
            statusDescription = "Your payment request is waiting for the academy admin to verify receipt.",
            transferReference = "",
            isReferenceSubmitted = false,
            referenceError = null,
            activationSteps = updatedSteps
        )

        ensureCourseInMyLearningAsPending(
            courseId = checkoutState.courseId,
            title = checkoutState.courseTitle,
            instructorName = checkoutState.instructorName,
            lessonsCount = checkoutState.lessonsCount,
            pdfsCount = checkoutState.pdfsCount
        )

        currentRoute = ScopeRoute.PAYMENT_STATUS
    }

    // --- Payment Status Logic (Pages 10 - 11) ---
    fun onTransferReferenceChange(value: String) {
        paymentStatusState = paymentStatusState.copy(
            transferReference = value,
            isReferenceSubmitted = false,
            referenceError = null
        )
    }

    fun submitTransferReference() {
        val cleanedRef = paymentStatusState.transferReference.trim()
        if (cleanedRef.length < 4) {
            paymentStatusState = paymentStatusState.copy(
                referenceError = "Enter a valid transfer reference (at least 4 characters)."
            )
            return
        }

        paymentStatusState = paymentStatusState.copy(
            transferReference = cleanedRef,
            isReferenceSubmitted = true,
            referenceError = null
        )
        feedbackMessage = "Reference $cleanedRef submitted for admin review."
    }

    // --- My Learning Logic (Page 12) ---
    fun onLearningSearchChange(query: String) {
        learningState = learningState.copy(searchQuery = query)
    }

    fun onLearningFilterChange(tab: LearningFilterTab) {
        learningState = learningState.copy(selectedFilter = tab)
    }

    fun onLearningCourseClick(course: LearningCourseItem) {
        feedbackMessage = when (course.status) {
            LearningCourseStatus.ACTIVE ->
                "Resuming ${course.title} (${course.progressPercent ?: 0}% completed)"
            LearningCourseStatus.PENDING_CONFIRMATION ->
                "${course.title} is locked until payment approval."
        }
    }

    fun openPaymentStatusForCourse(course: LearningCourseItem) {
        paymentStatusState = paymentStatusState.copy(
            courseId = course.id,
            courseTitle = course.title,
            instructorName = course.instructorName,
            studentName = profileState.fullName,
            studentId = profileState.studentId
        )
        currentRoute = ScopeRoute.PAYMENT_STATUS
    }

    private fun ensureCourseInMyLearningAsPending(
        courseId: String,
        title: String,
        instructorName: String,
        lessonsCount: Int,
        pdfsCount: Int
    ) {
        val existingIndex = learningState.courses.indexOfFirst { it.id == courseId }
        val updatedCourses = if (existingIndex >= 0) {
            learningState.courses.mapIndexed { index, item ->
                if (index == existingIndex && item.status != LearningCourseStatus.ACTIVE) {
                    item.copy(
                        status = LearningCourseStatus.PENDING_CONFIRMATION,
                        lockedNotice = "Your lessons and materials will unlock after payment is confirmed by the admin."
                    )
                } else {
                    item
                }
            }
        } else {
            listOf(
                LearningCourseItem(
                    id = courseId,
                    title = title,
                    instructorName = instructorName,
                    lessonsCount = lessonsCount,
                    pdfsCount = pdfsCount,
                    status = LearningCourseStatus.PENDING_CONFIRMATION,
                    lockedNotice = "Your lessons and materials will unlock after payment is confirmed by the admin."
                )
            ) + learningState.courses
        }

        learningState = learningState.copy(courses = updatedCourses)
    }

    // --- Profile & Settings Logic (Pages 13 - 14) ---
    fun onProfileAction(action: ProfileActionType) {
        activeProfileDialog = when (action) {
            ProfileActionType.EDIT_PROFILE -> ProfileDialogState.EditProfile
            ProfileActionType.CHANGE_PASSWORD -> ProfileDialogState.ChangePassword
            ProfileActionType.NOTIFICATIONS -> ProfileDialogState.NotificationsInfo
            ProfileActionType.PAYMENT_HISTORY -> {
                currentRoute = ScopeRoute.PAYMENT_STATUS
                ProfileDialogState.None
            }
            ProfileActionType.HELP_SUPPORT -> ProfileDialogState.HelpSupport
        }
    }

    fun dismissProfileDialog() {
        activeProfileDialog = ProfileDialogState.None
    }

    fun saveProfileChanges(newFullName: String, newUsername: String) {
        val cleanName = newFullName.trim()
        val cleanUser = newUsername.trim().removeSuffix("@").trim()
        if (cleanName.isBlank() || cleanUser.isBlank()) {
            feedbackMessage = "Name and username cannot be empty."
            return
        }

        val initials = cleanName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "ST" }

        profileState = profileState.copy(
            fullName = cleanName,
            usernameHandle = "$cleanUser @",
            initials = initials
        )
        paymentStatusState = paymentStatusState.copy(studentName = cleanName)
        activeProfileDialog = ProfileDialogState.None
        feedbackMessage = "Profile updated."
    }

    fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String) {
        if (currentPassword.isBlank() || newPassword.length < 6) {
            feedbackMessage = "New password must be at least 6 characters."
            return
        }
        if (newPassword != confirmPassword) {
            feedbackMessage = "Password confirmation does not match."
            return
        }

        activeProfileDialog = ProfileDialogState.None
        feedbackMessage = "Password updated securely."
    }

    fun openLogoutConfirmation() {
        activeProfileDialog = ProfileDialogState.ConfirmLogout
    }

    fun confirmLogout() {
        activeProfileDialog = ProfileDialogState.None
        checkoutState = checkoutState.copy(isPriceConfirmed = false)
        currentRoute = ScopeRoute.CHECKOUT
        feedbackMessage = "You have been signed out."
    }
}

@Composable
fun rememberAcademyScopeState(
    initialRoute: ScopeRoute = ScopeRoute.CHECKOUT
): AcademyScopeStateHolder {
    return remember { AcademyScopeStateHolder(initialRoute = initialRoute) }
}