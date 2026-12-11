package com.example.educationalcenter.ui.screens.payment_status

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.PaymentStatusUiState

@Composable
internal fun PaymentSummaryAndReferenceCard(
    uiState: PaymentStatusUiState,
    onReferenceChange: (String) -> Unit,
    onSubmitReferenceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PaymentStatusColors.CardSurface,
        border = BorderStroke(1.dp, PaymentStatusColors.BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            color = PaymentStatusColors.AmberPending.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = PaymentStatusColors.AmberPending,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = uiState.statusBadgeText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PaymentStatusColors.AmberPending
                        )
                    }
                }

                Text(
                    text = "EGP ${uiState.amountEgp}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = PaymentStatusColors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = uiState.statusDescription,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = PaymentStatusColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Request ID: ${uiState.requestId}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = PaymentStatusColors.TealAccent
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = PaymentStatusColors.BorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Order Details",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PaymentStatusColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            DetailRow(label = "Course", value = uiState.courseTitle)
            DetailRow(label = "Instructor", value = uiState.instructorName)
            DetailRow(label = "Student", value = uiState.studentName)
            DetailRow(label = "Student ID", value = uiState.studentId)
            DetailRow(label = "Payment Method", value = uiState.paymentMethod)
            DetailRow(label = "Amount", value = "EGP ${uiState.amountEgp}")

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = PaymentStatusColors.BorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Transfer Reference",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PaymentStatusColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "If you've completed the transfer, enter its reference number so the admin can review it.",
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = PaymentStatusColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.transferReference,
                onValueChange = onReferenceChange,
                singleLine = true,
                isError = uiState.referenceError != null,
                placeholder = {
                    Text(
                        text = "Enter transfer reference",
                        color = PaymentStatusColors.TextSecondary,
                        fontSize = 13.sp
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PaymentStatusColors.TealAccent,
                    unfocusedBorderColor = PaymentStatusColors.BorderSubtle,
                    focusedTextColor = PaymentStatusColors.TextPrimary,
                    unfocusedTextColor = PaymentStatusColors.TextPrimary,
                    cursorColor = PaymentStatusColors.TealAccent,
                    focusedContainerColor = PaymentStatusColors.ElevatedSurface,
                    unfocusedContainerColor = PaymentStatusColors.DarkBackground.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.referenceError != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.referenceError,
                    fontSize = 12.sp,
                    color = Color(0xFFEF4444)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSubmitReferenceClick,
                enabled = uiState.transferReference.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PaymentStatusColors.TealAccent,
                    contentColor = Color.White,
                    disabledContainerColor = PaymentStatusColors.ElevatedSurface,
                    disabledContentColor = PaymentStatusColors.TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(
                    text = if (uiState.isReferenceSubmitted) {
                        "Reference Submitted"
                    } else {
                        "Submit Reference for Review"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Submitting a reference does not automatically confirm payment.",
                fontSize = 12.sp,
                color = PaymentStatusColors.TextSecondary
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = PaymentStatusColors.TextSecondary,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = PaymentStatusColors.TextPrimary,
            modifier = Modifier.weight(0.58f)
        )
    }
}