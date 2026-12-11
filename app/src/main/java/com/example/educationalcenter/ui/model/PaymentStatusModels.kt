package com.example.educationalcenter.ui.model

enum class ActivationStepStatus {
    COMPLETED,
    CURRENT,
    LOCKED
}

data class ActivationProgressStep(
    val title: String,
    val description: String,
    val status: ActivationStepStatus
)

data class PaymentStatusUiState(
    val courseId: String = "mob_201",
    val requestId: String = "PAY-1042",
    val statusBadgeText: String = "Pending Confirmation",
    val statusDescription: String = "Your payment request is waiting for the academy admin to verify receipt.",
    val amountEgp: Int = 650,
    val courseTitle: String = "Mobile Application Development",
    val instructorName: String = "Dr. Donia Samir",
    val studentName: String = "Ziad Zaza",
    val studentId: String = "STU-2026-1042",
    val paymentMethod: String = "InstaPay",
    val transferReference: String = "",
    val isReferenceSubmitted: Boolean = false,
    val referenceError: String? = null,
    val activationSteps: List<ActivationProgressStep> = listOf(
        ActivationProgressStep(
            title = "Payment Request Created",
            description = "Your order is recorded.",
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
    ),
    val lockedCourseNoticeTitle: String = "Course Currently Locked",
    val lockedCourseNoticeBody: String = "You can browse course details, but lessons, videos, PDFs and assessments remain unavailable until payment is approved."
)