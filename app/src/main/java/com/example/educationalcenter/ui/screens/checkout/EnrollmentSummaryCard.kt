package com.example.educationalcenter.ui.screens.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun EnrollmentSummaryCard(
    courseTitle: String,
    instructorName: String,
    courseMeta: String,
    totalAmountEgp: Int,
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
                text = "YOU'RE ENROLLING IN",
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                fontWeight = FontWeight.SemiBold,
                color = CheckoutColors.TealAccent
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = courseTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = CheckoutColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$instructorName • $courseMeta",
                fontSize = 13.sp,
                color = CheckoutColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = CheckoutColors.BorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total to pay",
                    fontSize = 14.sp,
                    color = CheckoutColors.TextSecondary
                )
                Text(
                    text = "EGP $totalAmountEgp",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = CheckoutColors.TextPrimary
                )
            }
        }
    }
}