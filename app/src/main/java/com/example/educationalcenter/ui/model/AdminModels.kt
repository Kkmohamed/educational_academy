package com.example.educationalcenter.ui.model


enum class PaymentStatus {
    PENDING,
    VERIFIED,
    REJECTED
}

data class PaymentRequest(
    val requestId: String,
    val studentId: String,
    val studentName: String,
    val courseTitle: String,
    val amountEgp: Double,
    val paymentMethod: String,
    val referenceNumber: String,
    val date: String,
    val status: PaymentStatus
)

