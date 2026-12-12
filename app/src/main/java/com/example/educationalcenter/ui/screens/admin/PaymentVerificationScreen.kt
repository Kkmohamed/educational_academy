package com.example.educationalcenter.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.PaymentRequest
import com.example.educationalcenter.ui.model.PaymentStatus
import com.example.educationalcenter.ui.viewmodel.AdminViewModel

private val PayNavy = AdminColors.Surface
private val PayBg = AdminColors.Background
private val PayGreen = AdminColors.Accent
private val PayRed = AdminColors.Danger
private val PayAmber = AdminColors.Warning

private enum class PayTab(val label: String, val status: PaymentStatus?) {
    ALL("All", null),
    REJECTED("Rejected", PaymentStatus.REJECTED),
    VERIFIED("Verified", PaymentStatus.VERIFIED),
    PENDING("Pending", PaymentStatus.PENDING)
}

private val rejectionReasons = listOf(
    "Reference number not found",
    "Amount does not match",
    "Receipt unclear or invalid",
    "Duplicate request",
    "Other"
)

private fun payStatusColor(s: PaymentStatus): Color = when (s) {
    PaymentStatus.PENDING -> PayAmber
    PaymentStatus.VERIFIED -> AdminColors.Success
    PaymentStatus.REJECTED -> PayRed
}

private fun payStatusLabel(s: PaymentStatus): String =
    s.name.lowercase().replaceFirstChar { it.uppercase() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentVerificationScreen(
    viewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val all = viewModel.paymentRequests
    var tab by remember { mutableStateOf(PayTab.PENDING) }
    var selectedId by remember { mutableStateOf<String?>(null) }

    val filtered = all.filter { tab.status == null || it.status == tab.status }
    val selected: PaymentRequest? = filtered.firstOrNull { it.requestId == selectedId } ?: filtered.firstOrNull()

    Column(
        Modifier
            .fillMaxSize()
            .background(PayBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Column(Modifier.fillMaxWidth().background(PayNavy, RoundedCornerShape(20.dp)).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Column(Modifier.weight(1f)) {
                    Text("Payment Verification", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Review payments before granting course access.", color = Color.White.copy(0.7f), fontSize = 12.sp)
                }
                Icon(Icons.Default.AccountBalanceWallet, null, tint = Color.White)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PayStat("Rejected", all.count { it.status == PaymentStatus.REJECTED }, PayRed, Modifier.weight(1f))
                PayStat("Verified", all.count { it.status == PaymentStatus.VERIFIED }, PayGreen, Modifier.weight(1f))
                PayStat("Pending", all.count { it.status == PaymentStatus.PENDING }, PayAmber, Modifier.weight(1f))
            }
        }

        // Payment Requests
        PayCard("Payment Requests") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PayTab.entries.forEach { t ->
                    Text(
                        t.label,
                        fontSize = 12.sp,
                        fontWeight = if (tab == t) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (tab == t) AdminColors.Accent.copy(alpha = 0.18f) else Color.Transparent,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { tab = t; selectedId = null }
                            .padding(vertical = 8.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            if (filtered.isEmpty()) {
                Text("No payment requests in this tab.", color = AdminColors.TextSecondary, fontSize = 13.sp)
            }
            filtered.forEach { r ->
                PayRequestRow(r, r.requestId == selected?.requestId) { selectedId = r.requestId }
            }
        }

        // Review Payment
        selected?.let { r ->
            var notes by remember(r.requestId) { mutableStateOf("") }
            var reason by remember(r.requestId) { mutableStateOf<String?>(null) }
            var reasonOpen by remember(r.requestId) { mutableStateOf(false) }
            val isPending = r.status == PaymentStatus.PENDING

            PayCard("Review Payment") {
                PayTag(payStatusLabel(r.status), payStatusColor(r.status))

                Column(
                    Modifier.fillMaxWidth().background(PayBg, RoundedCornerShape(12.dp)).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PayDetail("Request ID", r.requestId)
                    PayDetail("Student", r.studentName)
                    PayDetail("Student ID", r.studentId)
                    HorizontalDivider()
                    PayDetail("Course to Unlock", r.courseTitle, bold = true)
                    PayDetail("Payment Method", r.paymentMethod)
                    PayDetail("Submitted Reference", r.referenceNumber)
                    PayDetail("Submission Date", "${r.date}")
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Amount Due", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("EGP ${r.amountEgp.toInt()}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PayGreen)
                }

                // Warning box
                Column(
                    Modifier.fillMaxWidth().background(AdminColors.Warning.copy(alpha = 0.12f), RoundedCornerShape(12.dp)).padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ErrorOutline, null, tint = PayAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Verify actual receipt", fontWeight = FontWeight.Bold, color = PayAmber, fontSize = 13.sp)
                    }
                    Text(
                        "Check the center's official account or transaction records. A screenshot, receipt upload, or reference number alone does not prove the funds arrived.",
                        fontSize = 11.sp, color = AdminColors.TextSecondary
                    )
                }

                if (isPending) {
                    OutlinedTextField(
                        value = notes, onValueChange = { notes = it },
                        label = { Text("Admin Verification Notes") },
                        placeholder = { Text("Enter transaction confirmation details") },
                        minLines = 2, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { viewModel.verifyPayment(r.requestId, true) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Accent, contentColor = AdminColors.OnAccent)
                    ) { Text("Confirm Payment Received") }

                    HorizontalDivider()

                    ExposedDropdownMenuBox(expanded = reasonOpen, onExpandedChange = { reasonOpen = it }) {
                        OutlinedTextField(
                            value = reason ?: "", onValueChange = {}, readOnly = true,
                            label = { Text("Rejection Reason") },
                            placeholder = { Text("Select a reason") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(reasonOpen) },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = reasonOpen, onDismissRequest = { reasonOpen = false }) {
                            rejectionReasons.forEach { opt ->
                                DropdownMenuItem(text = { Text(opt) }, onClick = { reason = opt; reasonOpen = false })
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.verifyPayment(r.requestId, false) },
                        enabled = reason != null,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        border = BorderStroke(1.dp, if (reason != null) PayRed else AdminColors.Border)
                    ) { Text("Reject Payment", color = if (reason != null) PayRed else AdminColors.TextSecondary) }
                } else {
                    Text(
                        if (r.status == PaymentStatus.VERIFIED) "This payment has been verified."
                        else "This payment was rejected.",
                        fontSize = 13.sp, color = AdminColors.TextSecondary
                    )
                }

                // Course Access Rules
                Column(
                    Modifier.fillMaxWidth().background(AdminColors.Accent.copy(alpha = 0.12f), RoundedCornerShape(12.dp)).padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, null, tint = AdminColors.Accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Course Access Rules", fontWeight = FontWeight.Bold, color = AdminColors.Accent, fontSize = 13.sp)
                    }
                    Text(
                        "Paid course content stays locked until an administrator verifies the payment and activates enrollment.",
                        fontSize = 11.sp, color = AdminColors.TextSecondary
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PayStat(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Column(modifier.background(AdminColors.Field, RoundedCornerShape(12.dp)).padding(12.dp)) {
        Text(label, fontSize = 11.sp, color = AdminColors.TextSecondary)
        Text("$value", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun PayRequestRow(r: PaymentRequest, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AdminColors.Surface),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) PayGreen else AdminColors.Border)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Text("EGP ${r.amountEgp.toInt()}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(r.studentName, fontWeight = FontWeight.Bold)
                Text("${r.requestId} · ${r.studentId}", fontSize = 11.sp, color = AdminColors.TextSecondary)
                Text(r.courseTitle, fontSize = 12.sp, color = AdminColors.TextSecondary)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PayTag(payStatusLabel(r.status), payStatusColor(r.status))
                    PayTag(r.paymentMethod, AdminColors.TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun PayDetail(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = AdminColors.TextSecondary)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun PayTag(text: String, color: Color) {
    Text(
        text, color = color, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun PayCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AdminColors.Surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}
