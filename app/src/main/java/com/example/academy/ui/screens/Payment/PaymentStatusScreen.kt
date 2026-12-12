package com.example.academy.ui.screens.Payment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.PayInfo
import com.example.academy.data.Payment
import com.example.academy.ui.screens.AppTextField
import com.example.academy.ui.theme.*

private data class Head(
    val icon: ImageVector,
    val tint: Color,
    val title: String,
    val message: String
)

@Composable
fun PaymentStatusScreen(
    payment: Payment,
    instructor: String,
    studentCode: String,
    payInfo: PayInfo = PayInfo(),
    onBack: () -> Unit = {},
    onSubmitReference: (String) -> Unit = {},
    onGoToLearning: () -> Unit = {}
) {
    val isCash = payment.method == "Cash at Center"
    val isInstaPay = payment.method == "InstaPay"
    val pending = payment.status == "PENDING"
    val approved = payment.status == "APPROVED"
    val rejected = payment.status == "REJECTED"

    var reference by remember(payment.reference) { mutableStateOf(payment.reference) }

    val head = when (payment.status) {
        "APPROVED" -> Head(
            Icons.Filled.CheckCircle, TealLight, "Payment Approved",
            "Your payment was confirmed and the course is now active."
        )
        "REJECTED" -> Head(
            Icons.Filled.Cancel, Color(0xFFFF8A80), "Payment Rejected",
            "The admin could not verify this payment. Please contact the academy."
        )
        else -> Head(
            Icons.Filled.Schedule, Color(0xFFF5B942), "Pending Confirmation",
            "Your payment request is waiting for the academy admin to verify receipt."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        //  Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Navy)
                .padding(14.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Receipt, null, tint = TealLight, modifier = Modifier.size(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Payment Status", color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 18.sp
                        )
                        Text("PAYMENT TRACKING", color = Color(0xFFB8C4D6), fontSize = 10.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.Filled.ArrowForward, null, tint = Color.White,
                        modifier = Modifier.size(20.dp).clickable { onBack() }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyCard)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(head.icon, null, tint = head.tint, modifier = Modifier.size(30.dp))
                Spacer(Modifier.height(6.dp))
                Text(head.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    head.message,
                    color = Color(0xFFD0D8E4), fontSize = 11.sp, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "EGP ${payment.amount}",
                    color = TealLight, fontWeight = FontWeight.Bold, fontSize = 28.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Request ID: PAY-" + payment.id.take(6).uppercase(),
                    color = Color(0xFFB8C4D6), fontSize = 10.sp
                )
            }
        }

        //  How to pay
        if (pending) {
            if (isCash) {
                CashCard(payment, payInfo)
            } else {
                TransferCard(isInstaPay, payment.amount, payInfo)
            }
        }

        //  Order details
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(14.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text("Order Details", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        payment.courseTitle,
                        fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark
                    )
                    Text("Instructor: $instructor", fontSize = 11.sp, color = TextMuted)
                    Text("Student: ${payment.studentName}", fontSize = 11.sp, color = TextMuted)
                    Text("Student ID: $studentCode", fontSize = 11.sp, color = TextMuted)
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFD9F5F1)),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.MenuBook, null, tint = Teal) }
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color(0xFFE2E5EC))
            DetailRow("Payment Method", payment.method)
            Spacer(Modifier.height(6.dp))
            DetailRow("Amount", "EGP ${payment.amount}")
            if (isCash && payment.queueNumber > 0) {
                Spacer(Modifier.height(6.dp))
                DetailRow("Queue Number", "#${payment.queueNumber}")
            }
        }

        //  Transfer reference
        if (!isCash && pending) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(14.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    "Transfer Reference",
                    fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark
                )
                Text(
                    "After you complete the transfer, enter its reference number so the admin can review it.",
                    fontSize = 11.sp, color = TextMuted, textAlign = TextAlign.End
                )
                if (payment.reference.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Reference submitted: ${payment.reference}",
                        fontSize = 12.sp, color = Teal, fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Transaction Reference",
                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(Modifier.height(6.dp))
                AppTextField(reference, { reference = it }, "Enter transfer reference")
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onSubmitReference(reference.trim()) },
                    enabled = reference.isNotBlank() && reference.trim() != payment.reference,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(23.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Teal,
                        disabledContainerColor = Color(0xFFF0F1F4),
                        disabledContentColor = TextMuted
                    )
                ) {
                    Text(
                        "Submit Reference for Review",
                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Submitting a reference does not automatically confirm payment.",
                    fontSize = 10.sp, color = TextMuted
                )
            }
        }

        //  Activation progress
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(14.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                "Activation Progress",
                fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark
            )
            Spacer(Modifier.height(10.dp))
            StepRow("Payment Request Created", "Your order is recorded.", done = true)
            StepRow(
                "Admin Verification",
                when {
                    approved -> "Payment receipt confirmed."
                    rejected -> "The payment could not be verified."
                    else -> "Waiting for confirmation of actual payment receipt."
                },
                done = approved
            )
            StepRow(
                "Course Activated",
                if (approved) "Your lessons and PDFs are unlocked."
                else "Your lessons and PDFs unlock after approval.",
                done = approved
            )
            Spacer(Modifier.height(8.dp))
            if (approved) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFD9F5F1))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Course Unlocked",
                            color = Teal, fontWeight = FontWeight.Bold, fontSize = 13.sp
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Filled.LockOpen, null,
                            tint = Teal, modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "You now have full access to this course.",
                        fontSize = 11.sp, color = Teal, textAlign = TextAlign.End
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(WarningBg)
                        .padding(12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Course Currently Locked",
                            color = Color(0xFF8A5A00), fontWeight = FontWeight.Bold, fontSize = 13.sp
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Filled.Lock, null,
                            tint = Color(0xFF8A5A00), modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "You can browse course details, but lessons, videos, PDFs and assessments remain unavailable until payment is approved.",
                        fontSize = 11.sp, color = Color(0xFF8A5A00), textAlign = TextAlign.End
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onGoToLearning,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(23.dp)
        ) { Text("Go to My Learning", color = TextDark, fontSize = 13.sp) }
    }
}

@Composable
private fun TransferCard(isInstaPay: Boolean, amount: Int, info: PayInfo) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            if (isInstaPay) "How to pay with InstaPay" else "How to pay with Vodafone Cash",
            fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Transfer the exact amount below, then enter the reference number in the section underneath.",
            fontSize = 11.sp, color = TextMuted, textAlign = TextAlign.End
        )
        Spacer(Modifier.height(10.dp))

        if (isInstaPay) {
            CopyRow(
                "InstaPay Address", info.instapayHandle,
                copied == info.instapayHandle
            ) {
                clipboard.setText(AnnotatedString(info.instapayHandle))
                copied = info.instapayHandle
            }
       
        Spacer(Modifier.height(8.dp))
        DetailRow("Account Name", info.instapayName)
    } else {
        CopyRow(
            "Wallet Number", info.vodafoneNumber,
            copied == info.vodafoneNumber
        ) {
            clipboard.setText(AnnotatedString(info.vodafoneNumber))
            copied = info.vodafoneNumber
        }
    }
    Spacer(Modifier.height(8.dp))
    DetailRow("Amount to transfer", "EGP $amount")
}
}

@Composable
private fun CashCard(payment: Payment, info: PayInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            "Pay at the Center",
            fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark
        )
        Spacer(Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFD9F5F1))
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("YOUR QUEUE NUMBER", fontSize = 10.sp, color = Teal, fontWeight = FontWeight.SemiBold)
            Text(
                if (payment.queueNumber > 0) "#${payment.queueNumber}" else "—",
                fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Navy
            )
            Text(
                "Show this number at the center",
                fontSize = 11.sp, color = TextMuted
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(info.centerAddress, fontSize = 12.sp, color = TextDark, textAlign = TextAlign.End)
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Filled.LocationOn, null, tint = Teal, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(info.centerHours, fontSize = 12.sp, color = TextDark, textAlign = TextAlign.End)
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Filled.AccessTime, null, tint = Teal, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Pay EGP ${payment.amount} in person. Your course activates after the admin confirms receipt.",
            fontSize = 11.sp, color = TextMuted, textAlign = TextAlign.End
        )
    }
}

@Composable
private fun CopyRow(label: String, value: String, copied: Boolean, onCopy: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF4F5FB))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onCopy, contentPadding = PaddingValues(horizontal = 8.dp)) {
            Icon(
                if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                null, tint = Teal, modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(if (copied) "Copied" else "Copy", color = Teal, fontSize = 12.sp)
        }
        Spacer(Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            Text(label, fontSize = 11.sp, color = TextMuted)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
        Text(label, fontSize = 12.sp, color = TextMuted)
    }
}
@Composable
private fun StepRow(title: String, desc: String, done: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
            Text(desc, fontSize = 11.sp, color = TextMuted, textAlign = TextAlign.End)
        }
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (done) Color(0xFFD9F5F1) else Color(0xFFEEF0FB)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (done) Icons.Filled.Check else Icons.Filled.Schedule,
                null,
                tint = if (done) Teal else Color(0xFF5B6B9A),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PaymentStatusPreview() {
    AcademyTheme {
        PaymentStatusScreen(
            payment = Payment(
                id = "abc123xyz", studentName = "Ziad Zaza",
                courseTitle = "Mobile Application Development",
                amount = 650, method = "Cash at Center", status = "PENDING", queueNumber = 12
            ),
            instructor = "Dr. Donia Samir",
            studentCode = "STU-ABC123"
        )
    }
}