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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import com.example.educationalcenter.ui.model.ActivationProgressStep
import com.example.educationalcenter.ui.model.ActivationStepStatus

@Composable
internal fun ActivationProgressCard(
    steps: List<ActivationProgressStep>,
    lockedTitle: String,
    lockedBody: String,
    onGoToMyLearningClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PaymentStatusColors.CardSurface,
        border = BorderStroke(1.dp, PaymentStatusColors.BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Activation Progress",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PaymentStatusColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                steps.forEach { step ->
                    StepRow(step = step)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = PaymentStatusColors.BorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PaymentStatusColors.ElevatedSurface,
                border = BorderStroke(1.dp, PaymentStatusColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = PaymentStatusColors.AmberPending,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(top = 1.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lockedTitle,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PaymentStatusColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = lockedBody,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = PaymentStatusColors.TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onGoToMyLearningClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PaymentStatusColors.TealAccent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Go to My Learning",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun StepRow(step: ActivationProgressStep) {
    val (icon, tint, bgTint, titleColor) = when (step.status) {
        ActivationStepStatus.COMPLETED -> Quadruple(
            Icons.Outlined.CheckCircle,
            PaymentStatusColors.TealAccent,
            PaymentStatusColors.TealAccent.copy(alpha = 0.14f),
            PaymentStatusColors.TextPrimary
        )
        ActivationStepStatus.CURRENT -> Quadruple(
            Icons.Outlined.RadioButtonChecked,
            PaymentStatusColors.AmberPending,
            PaymentStatusColors.AmberPending.copy(alpha = 0.14f),
            PaymentStatusColors.TextPrimary
        )
        ActivationStepStatus.LOCKED -> Quadruple(
            Icons.Outlined.Lock,
            PaymentStatusColors.TextSecondary,
            PaymentStatusColors.ElevatedSurface,
            PaymentStatusColors.TextSecondary
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(bgTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = step.description,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = PaymentStatusColors.TextSecondary
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)