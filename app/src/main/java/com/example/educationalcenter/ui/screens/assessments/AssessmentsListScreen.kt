package com.example.educationalcenter.ui.screens.assessments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import com.example.educationalcenter.ui.model.AssessmentFilterTab
import com.example.educationalcenter.ui.model.AssessmentListItem
import com.example.educationalcenter.ui.model.AssessmentStatus
import com.example.educationalcenter.ui.model.AssessmentsUiState

@Composable
fun AssessmentsListScreen(
    uiState: AssessmentsUiState,
    onSelectFilter: (AssessmentFilterTab) -> Unit,
    onStartAssessmentClick: (AssessmentListItem) -> Unit,
    onViewResultClick: (AssessmentListItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleItems = uiState.filteredAssessments

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AssessmentsColors.DarkBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "ASSESSMENTS",
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AssessmentsColors.TealAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.screenTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = AssessmentsColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.subtitle,
                    fontSize = 13.sp,
                    color = AssessmentsColors.TextSecondary
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AssessmentMetricCard(
                    value = uiState.readyToStartCount.toString(),
                    subtitle = "Ready to start",
                    badgeText = "Available",
                    accentColor = AssessmentsColors.TealAccent,
                    modifier = Modifier.weight(1f)
                )
                AssessmentMetricCard(
                    value = uiState.resultsAvailableCount.toString(),
                    subtitle = "Results available",
                    badgeText = "Completed",
                    accentColor = AssessmentsColors.AmberAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AssessmentsColors.CardSurface,
                border = BorderStroke(1.dp, AssessmentsColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "My Assessments",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AssessmentsColors.TextPrimary
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssessmentFilterTab.entries.forEach { tab ->
                            val selected = tab == uiState.selectedFilter
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectFilter(tab) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AssessmentsColors.TealAccent.copy(alpha = 0.2f),
                                    selectedLabelColor = AssessmentsColors.TealAccent,
                                    containerColor = AssessmentsColors.ElevatedSurface,
                                    labelColor = AssessmentsColors.TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = AssessmentsColors.BorderSubtle,
                                    selectedBorderColor = AssessmentsColors.TealAccent
                                )
                            )
                        }
                    }
                }
            }
        }

        items(items = visibleItems, key = { it.id }) { item ->
            AssessmentCard(
                item = item,
                onStartClick = { onStartAssessmentClick(item) },
                onViewResultClick = { onViewResultClick(item) }
            )
        }

        item {
            ExamRulesCard()
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AssessmentMetricCard(
    value: String,
    subtitle: String,
    badgeText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AssessmentsColors.CardSurface,
        border = BorderStroke(1.dp, AssessmentsColors.BorderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Box(
                    modifier = Modifier
                        .background(accentColor.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = AssessmentsColors.TextSecondary
            )
        }
    }
}

@Composable
private fun AssessmentCard(
    item: AssessmentListItem,
    onStartClick: () -> Unit,
    onViewResultClick: () -> Unit
) {
    val (statusLabel, statusColor) = when (item.status) {
        AssessmentStatus.AVAILABLE -> "Available" to AssessmentsColors.TealAccent
        AssessmentStatus.UPCOMING -> "Upcoming" to AssessmentsColors.AmberAccent
        AssessmentStatus.COMPLETED -> "Completed" to AssessmentsColors.TextSecondary
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AssessmentsColors.CardSurface,
        border = BorderStroke(1.dp, AssessmentsColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AssessmentsColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.courseTitle,
                        fontSize = 13.sp,
                        color = AssessmentsColors.TealAccent
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = AssessmentsColors.TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = item.scheduleText,
                    fontSize = 12.sp,
                    color = AssessmentsColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Timer,
                    contentDescription = null,
                    tint = AssessmentsColors.TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${item.durationMinutes} minutes • ${item.questionsCount} questions",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = AssessmentsColors.TextPrimary
                )
            }

            if (item.availabilityNote != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.availabilityNote,
                    fontSize = 12.sp,
                    color = AssessmentsColors.TextSecondary
                )
            }

            if (item.status == AssessmentStatus.AVAILABLE) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onStartClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AssessmentsColors.TealAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Start Quiz",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else if (item.status == AssessmentStatus.COMPLETED) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onViewResultClick,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AssessmentsColors.TealAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FactCheck,
                        contentDescription = null,
                        tint = AssessmentsColors.TealAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "View Result",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AssessmentsColors.TealAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamRulesCard() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AssessmentsColors.CardSurface,
        border = BorderStroke(1.dp, AssessmentsColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AssessmentsColors.ElevatedSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = AssessmentsColors.TealAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Exam Rules",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AssessmentsColors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            RuleBullet(
                title = "Timed Assessments",
                body = "Each exam has a time limit and an allowed attempt count set by the Admin."
            )
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = AssessmentsColors.BorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))
            RuleBullet(
                title = "Exam Security",
                body = "Supported Android devices can block screenshots. The app can log when you leave the exam, but cannot guarantee that every exit or external recording method is prevented."
            )
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = AssessmentsColors.BorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.AssignmentTurnedIn,
                    contentDescription = null,
                    tint = AssessmentsColors.TealAccent,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Answer Review",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AssessmentsColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "After submission, your score and correct answers appear according to the release settings chosen by your instructor.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = AssessmentsColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleBullet(
    title: String,
    body: String
) {
    Column {
        Text(
            text = title,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = AssessmentsColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = body,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = AssessmentsColors.TextSecondary
        )
    }
}