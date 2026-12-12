package com.example.educationalcenter.ui.viewmodel


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.educationalcenter.ui.model.PaymentRequest
import com.example.educationalcenter.ui.model.PaymentStatus

class AdminViewModel : ViewModel() {

    // Sample data (replace with real backend data later)
    val paymentRequests = mutableStateListOf(
        PaymentRequest("PAY-1042", "STU-2026-1042", "Ziad Zaza", "Mobile Application Development", 650.0, "InstaPay", "IP-784210", "Oct 28, 2026", PaymentStatus.PENDING),
        PaymentRequest("PAY-1043", "STU-2026-1043", "Omar Khaled", "General Chemistry", 500.0, "Vodafone Cash", "VC-552310", "Oct 29, 2026", PaymentStatus.PENDING),
        PaymentRequest("PAY-1044", "STU-2026-1044", "Mariam Ahmed", "Biology Fundamentals", 550.0, "InstaPay", "IP-784977", "Oct 27, 2026", PaymentStatus.VERIFIED),
        PaymentRequest("PAY-1045", "STU-2026-1045", "Youssef Ali", "Physics Essentials", 480.0, "Vodafone Cash", "VC-552999", "Oct 26, 2026", PaymentStatus.REJECTED)
    )

    var totalRevenue by mutableStateOf(84650.0)
        private set

    val totalStudents: Int = 248
    val activeCoursesCount: Int = 18

    fun verifyPayment(requestId: String, approved: Boolean) {
        val index = paymentRequests.indexOfFirst { it.requestId == requestId }
        if (index == -1) return
        val request = paymentRequests[index]
        if (request.status != PaymentStatus.PENDING) return

        paymentRequests[index] = request.copy(
            status = if (approved) PaymentStatus.VERIFIED else PaymentStatus.REJECTED
        )
        if (approved) totalRevenue += request.amountEgp
    }
}
