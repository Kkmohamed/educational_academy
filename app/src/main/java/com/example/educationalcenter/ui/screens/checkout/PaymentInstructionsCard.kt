package com.example.educationalcenter.ui.screens.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun PaymentInstructionsCard(
    title: String,
    body: String,
    amountEgp: Int,
    isPriceConfirmed: Boolean,
    canContinue: Boolean,
    onConfirmPriceChange: (Boolean) -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CheckoutColors.CardSurface,
        border = BorderStroke(1.dp, CheckoutColors.BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = CheckoutColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = body,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = CheckoutColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "After transferring EGP $amountEgp, submit the payment reference so the admin can verify receipt.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = CheckoutColors.TextPrimary.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onConfirmPriceChange(!isPriceConfirmed) }
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(
                    checked = isPriceConfirmed,
                    onCheckedChange = onConfirmPriceChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = CheckoutColors.TealAccent,
                        uncheckedColor = CheckoutColors.TextSecondary,
                        checkmarkColor = Color.White
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "I confirm the course price and understand that access starts after payment approval.",
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = CheckoutColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onContinueClick,
                enabled = canContinue,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CheckoutColors.TealAccent,
                    contentColor = Color.White,
                    disabledContainerColor = CheckoutColors.ElevatedSurface,
                    disabledContentColor = CheckoutColors.TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Continue to Payment",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = CheckoutColors.TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Payment details are managed securely by the academy.",
                    fontSize = 12.sp,
                    color = CheckoutColors.TextSecondary
                )
            }
        }
    }
}