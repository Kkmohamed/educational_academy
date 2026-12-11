package com.example.educationalcenter.ui.model

import androidx.annotation.DrawableRes

enum class PaymentMethodType {
    INSTA_PAY,
    VODAFONE_CASH,
    CASH_AT_CENTER
}

data class PaymentMethodOption(
    val type: PaymentMethodType,
    val title: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int? = null
)

data class CheckoutUiState(
    val courseId: String = "mob_201",
    val courseTitle: String = "Mobile Application Development",
    val instructorName: String = "Dr. Donia Samir",
    val courseMeta: String = "24 Lessons. 8 PDFs",
    val lessonsCount: Int = 24,
    val pdfsCount: Int = 8,
    val totalAmountEgp: Int = 650,
    val paymentMethods: List<PaymentMethodOption> = listOf(
        PaymentMethodOption(
            type = PaymentMethodType.INSTA_PAY,
            title = "InstaPay",
            subtitle = "Transfer using the academy's configured details"
        ),
        PaymentMethodOption(
            type = PaymentMethodType.VODAFONE_CASH,
            title = "Vodafone Cash",
            subtitle = "Pay through the configured wallet details"
        ),
        PaymentMethodOption(
            type = PaymentMethodType.CASH_AT_CENTER,
            title = "Cash at Center",
            subtitle = "Book a visit and pay in person"
        )
    ),
    val selectedMethod: PaymentMethodType = PaymentMethodType.INSTA_PAY,
    val isPriceConfirmed: Boolean = false,
    val isSubmitting: Boolean = false
) {
    val selectedMethodTitle: String
        get() = paymentMethods.firstOrNull { it.type == selectedMethod }?.title ?: "InstaPay"

    val instructionTitle: String
        get() = "Pay with $selectedMethodTitle"

    val instructionBody: String
        get() = when (selectedMethod) {
            PaymentMethodType.INSTA_PAY ->
                "The academy's verified payment address and transfer instructions will appear here once configured by the admin."
            PaymentMethodType.VODAFONE_CASH ->
                "The academy's verified Vodafone Cash wallet number and instructions will appear here once configured by the admin."
            PaymentMethodType.CASH_AT_CENTER ->
                "Book an in-center appointment and pay in person once confirmed by the academy admin."
        }

    val canContinue: Boolean
        get() = isPriceConfirmed && !isSubmitting
}