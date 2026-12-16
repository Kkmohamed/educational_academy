package com.example.educationalcenter.ui.screens.course_player
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.CourseLessonItem
import com.example.educationalcenter.ui.model.LessonAccessStatus

@Composable
internal fun CourseLessonsAndProtectionCard(
    selectedTabIndex: Int,
    lessons: List<CourseLessonItem>,
    pdfMaterials: List<String>,
    hasPrevious: Boolean,
    hasNext: Boolean,
    protectionTitle: String,
    protectionNotice: String,
    onSelectTab: (Int) -> Unit,
    onLessonClick: (CourseLessonItem) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CoursePlayerColors.CardSurface,
            border = BorderStroke(1.dp, CoursePlayerColors.BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Course Materials",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoursePlayerColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                val tabs = listOf("Lessons", "PDFs")
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = CoursePlayerColors.ElevatedSurface,
                    contentColor = CoursePlayerColors.TealAccent,
                    indicator = { tabPositions ->
                        if (selectedTabIndex < tabPositions.size) {
                            SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                color = CoursePlayerColors.TealAccent
                            )
                        }
                    },
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { onSelectTab(index) },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selectedTabIndex == index) {
                                        CoursePlayerColors.TealAccent
                                    } else {
                                        CoursePlayerColors.TextSecondary
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedTabIndex == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        lessons.forEach { lesson ->
                            LessonRowCard(
                                lesson = lesson,
                                onClick = { onLessonClick(lesson) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = CoursePlayerColors.BorderSubtle, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Lesson Navigation",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CoursePlayerColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPreviousClick,
                            enabled = hasPrevious,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CoursePlayerColors.BorderSubtle),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = CoursePlayerColors.TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Previous",
                                color = CoursePlayerColors.TextPrimary,
                                fontSize = 13.sp
                            )
                        }

                        OutlinedButton(
                            onClick = onNextClick,
                            enabled = hasNext,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CoursePlayerColors.TealAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Next Lesson",
                                color = CoursePlayerColors.TealAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = CoursePlayerColors.TealAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        pdfMaterials.forEach { pdfName ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CoursePlayerColors.ElevatedSurface,
                                border = BorderStroke(1.dp, CoursePlayerColors.BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Description,
                                        contentDescription = null,
                                        tint = CoursePlayerColors.TealAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = pdfName,
                                        fontSize = 13.sp,
                                        color = CoursePlayerColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CoursePlayerColors.CardSurface,
            border = BorderStroke(1.dp, CoursePlayerColors.BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CoursePlayerColors.ElevatedSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Security,
                        contentDescription = null,
                        tint = CoursePlayerColors.TealAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = protectionTitle,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoursePlayerColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = protectionNotice,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = CoursePlayerColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonRowCard(
    lesson: CourseLessonItem,
    onClick: () -> Unit
) {
    val isCurrent = lesson.accessStatus == LessonAccessStatus.CURRENT_PLAYING
    val isLocked = lesson.accessStatus == LessonAccessStatus.LOCKED

    val borderColor = if (isCurrent) CoursePlayerColors.TealAccent else CoursePlayerColors.BorderSubtle
    val bgColor = if (isCurrent) CoursePlayerColors.ElevatedSurface else CoursePlayerColors.DarkBackground.copy(alpha = 0.45f)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, borderColor),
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
            Icon(
                imageVector = if (isLocked) Icons.Outlined.Lock else Icons.Outlined.PlayCircle,
                contentDescription = null,
                tint = if (isLocked) CoursePlayerColors.AmberLocked else CoursePlayerColors.TealAccent,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isLocked) CoursePlayerColors.TextSecondary else CoursePlayerColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = lesson.durationText,
                    fontSize = 11.5.sp,
                    color = CoursePlayerColors.TextSecondary
                )
            }

            val badgeText = when (lesson.accessStatus) {
                LessonAccessStatus.CURRENT_PLAYING -> "Playing"
                LessonAccessStatus.UNLOCKED_RESUME -> "Resume lesson"
                LessonAccessStatus.LOCKED -> "Locked"
            }
            val badgeColor = when (lesson.accessStatus) {
                LessonAccessStatus.CURRENT_PLAYING -> CoursePlayerColors.TealAccent
                LessonAccessStatus.UNLOCKED_RESUME -> CoursePlayerColors.TealAccent
                LessonAccessStatus.LOCKED -> CoursePlayerColors.AmberLocked
            }

            Box(
                modifier = Modifier
                    .background(badgeColor.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = badgeColor
                )
            }
        }
    }
}