package com.example.educationalcenter.ui.screens.my_learning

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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.LearningCourseItem
import com.example.educationalcenter.ui.model.LearningCourseStatus

@Composable
internal fun LearningCourseCard(
    course: LearningCourseItem,
    onCourseClick: (LearningCourseItem) -> Unit,
    onViewPaymentStatusClick: (LearningCourseItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = course.status == LearningCourseStatus.ACTIVE
    val metaText = if (course.pdfsCount > 0) {
        "${course.lessonsCount} Lessons • ${course.pdfsCount} PDFs"
    } else {
        "${course.lessonsCount} Lessons"
    }

    Surface(
        onClick = { onCourseClick(course) },
        shape = RoundedCornerShape(16.dp),
        color = MyLearningColors.CardSurface,
        border = BorderStroke(1.dp, MyLearningColors.BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MyLearningColors.TealAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = MyLearningColors.TealAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = course.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MyLearningColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = course.instructorName,
                            fontSize = 13.sp,
                            color = MyLearningColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = metaText,
                            fontSize = 12.sp,
                            color = MyLearningColors.TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                StatusPill(isActive = isActive)
            }

            if (isActive && course.progressPercent != null) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MyLearningColors.BorderSubtle, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Course Progress",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MyLearningColors.TextSecondary
                    )
                    Text(
                        text = "${course.progressPercent}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MyLearningColors.TealAccent
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { course.progressPercent / 100f },
                    color = MyLearningColors.TealAccent,
                    trackColor = MyLearningColors.ElevatedSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp))
                )

                if (course.completedLessons != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${course.completedLessons} of ${course.lessonsCount} lessons",
                        fontSize = 12.sp,
                        color = MyLearningColors.TextSecondary
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MyLearningColors.BorderSubtle, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = MyLearningColors.AmberPending,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Course Locked",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MyLearningColors.TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = course.lockedNotice
                        ?: "Your lessons and materials will unlock after payment is confirmed by the admin.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MyLearningColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { onViewPaymentStatusClick(course) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MyLearningColors.TealAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "View Payment Status",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MyLearningColors.TealAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(isActive: Boolean) {
    val text = if (isActive) "Active" else "Pending Confirmation"
    val tint = if (isActive) MyLearningColors.TealAccent else MyLearningColors.AmberPending
    val icon = if (isActive) Icons.Outlined.MenuBook else Icons.Outlined.Schedule

    Box(
        modifier = Modifier
            .background(
                color = tint.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = tint
            )
        }
    }
}