package com.example.academy.ui.screens.Payment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.ui.theme.*

private data class PayOption(
    val name: String,
    val desc: String,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val detailsTitle: String
)

@Composable
fun CheckoutScreen(
    title: String = "Mobile Application Development",
    instructor: String = "Dr. Donia Samir",
    lessons: Int = 24,
    pdfs: Int = 8,
    price: Int = 650,
    onBack: () -> Unit = {},
    onContinue: (String) -> Unit = {}
) {
    val options = listOf(
        PayOption("InstaPay", "Transfer using the academy's configured details",
            Icons.Filled.AccountBalance, Color(0xFFD9F5F1), Teal, "Pay with InstaPay"),
        PayOption("Vodafone Cash", "Pay through the configured wallet details",
            Icons.Filled.PhoneAndroid, Color(0xFFFFE1E6), Color(0xFFD6336C), "Pay with Vodafone Cash"),
        PayOption("Cash at Center", "Book a visit and pay in person",
            Icons.Filled.AccountBalanceWallet, Color(0xFFFFF0D6), Color(0xFFB7791F), "Pay at the Center")
    )
    var selected by remember { mutableStateOf(0) }
    var confirmed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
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
                Icon(Icons.Filled.VerifiedUser, null, tint = TealLight, modifier = Modifier.size(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Checkout", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("SECURE ENROLLMENT", color = Color(0xFFB8C4D6), fontSize = 10.sp)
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
                    .padding(14.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text("YOU'RE ENROLLING IN", color = Color(0xFFB8C4D6), fontSize = 10.sp)
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("$instructor · $lessons Lessons · $pdfs PDFs", color = Color(0xFFB8C4D6), fontSize = 11.sp)
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = Color(0xFF2E4A70))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("EGP $price", color = TealLight, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    Text("Total to pay", color = Color(0xFFB8C4D6), fontSize = 13.sp)
                }
            }
        }

        // Payment methods
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(14.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text("Choose Payment Method", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
            Text("Select one way to pay for your course.", fontSize = 11.sp, color = TextMuted)
            Spacer(Modifier.height(10.dp))

            options.forEachIndexed { index, opt ->
                val isSel = index == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSel) Color(0xFFEAF8F5) else Color.White)
                        .border(
                            if (isSel) BorderStroke(1.5.dp, Teal) else BorderStroke(1.dp, Color(0xFFE2E5EC)),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { selected = index }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (isSel) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        null,
                        tint = if (isSel) Teal else Color(0xFF9AA3B5)
                    )
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(opt.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                        Text(opt.desc, fontSize = 10.sp, color = TextMuted)
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(opt.iconBg),
                        contentAlignment = Alignment.Center
                    ) { Icon(opt.icon, null, tint = opt.iconTint, modifier = Modifier.size(20.dp)) }
                }
            }

            // Instructions
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8F7FC))
                    .padding(12.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(options[selected].detailsTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                Spacer(Modifier.height(4.dp))
                Text(
                    "The academy's verified payment address and transfer instructions will appear here once configured by the admin.",
                    fontSize = 11.sp, color = TextMuted, textAlign = TextAlign.End
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "After transferring EGP $price, submit the payment reference so the admin can verify receipt.",
                        fontSize = 11.sp, color = TextMuted, textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.Info, null, tint = Teal, modifier = Modifier.size(14.dp))
                }
            }

            // Confirm checkbox
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    "I confirm the course price and understand that access starts after payment approval.",
                    fontSize = 12.sp, color = TextDark, textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
                Checkbox(
                    checked = confirmed,
                    onCheckedChange = { confirmed = it },
                    colors = CheckboxDefaults.colors(checkedColor = Teal)
                )
            }

            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { onContinue(options[selected].name) },
                enabled = confirmed,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF111111),
                    disabledContainerColor = Color(0xFFF0F1F4),
                    disabledContentColor = TextMuted
                )
            ) { Text("Continue to Payment", fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }

            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Payment details are managed securely by the academy.", fontSize = 10.sp, color = TextMuted)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.Lock, null, tint = TextMuted, modifier = Modifier.size(12.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CheckoutPreview() {
    AcademyTheme { CheckoutScreen() }
}
