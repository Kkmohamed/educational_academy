package com.example.academy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.ui.theme.*
import androidx.compose.foundation.clickable

@Composable
fun ForgotPasswordScreen(onBackToSignIn: () -> Unit = {}) {
    var phone by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
                .background(Navy)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TealLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.School, null, tint = Color.White)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("ACADEMY", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("ACCOUNT RECOVERY", color = Color(0xFFB8C4D6), fontSize = 10.sp)
                }
            }

            Spacer(Modifier.height(32.dp))

            // Phone icon in circle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(NavyCard),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PhoneAndroid, null,
                    tint = TealLight,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "Forgot Password",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Enter your registered phone number to recover your account",
                color = Color(0xFFD0D8E4),
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            // White card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Text("Registered Phone Number", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                Spacer(Modifier.height(6.dp))
                AppTextField(phone, { phone = it }, "01XXXXXXXXX")
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { },
                    enabled = phone.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Teal,
                        disabledContainerColor = Color(0xFFF0F1F4),
                        disabledContentColor = TextMuted
                    )
                ) {
                    Text("Send Verification Code", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = Color(0xFFE2E5EC))
                Spacer(Modifier.height(14.dp))

                Text(
                    "Back to Sign In",
                    color = Teal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.fillMaxWidth().clickable { onBackToSignIn() },
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ForgotPasswordPreview() {
    AcademyTheme { ForgotPasswordScreen() }
}