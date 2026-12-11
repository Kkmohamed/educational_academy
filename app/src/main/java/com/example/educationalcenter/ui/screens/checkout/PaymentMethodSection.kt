package com.example.educationalcenter.ui.screens.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.PaymentMethodOption
import com.example.educationalcenter.ui.model.PaymentMethodType

@Composable
internal fun PaymentMethodSection(
    options: List<PaymentMethodOption>,
    selectedMethod: PaymentMethodType,
    onSelectMethod: (PaymentMethodType) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CheckoutColors.CardSurface,
        border = BorderStroke(1.dp, CheckoutColors.BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Choose Payment Method",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = CheckoutColors.TextPrimary
            )
            Text(
                text = "Select one way to pay for your course.",
                fontSize = 13.sp,
                color = CheckoutColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(2.dp))

            options.forEach { option ->
                PaymentMethodRowCard(
                    option = option,
                    selected = option.type == selectedMethod,
                    onClick = { onSelectMethod(option.type) }
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodRowCard(
    option: PaymentMethodOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) CheckoutColors.TealAccent else CheckoutColors.BorderSubtle
    val containerColor = if (selected) {
        CheckoutColors.ElevatedSurface
    } else {
        CheckoutColors.DarkBackground.copy(alpha = 0.45f)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CheckoutColors.TealAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = paymentIconFor(option.type),
                    contentDescription = option.title,
                    tint = CheckoutColors.TealAccent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CheckoutColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = option.subtitle,
                    fontSize = 12.sp,
                    color = CheckoutColors.TextSecondary
                )
            }

            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = CheckoutColors.TealAccent,
                    unselectedColor = CheckoutColors.TextSecondary
                )
            )
        }
    }
}

private fun paymentIconFor(type: PaymentMethodType): ImageVector = when (type) {
    PaymentMethodType.INSTA_PAY -> Icons.Outlined.AccountBalance
    PaymentMethodType.VODAFONE_CASH -> Icons.Outlined.PhoneAndroid
    PaymentMethodType.CASH_AT_CENTER -> Icons.Outlined.Payments
}