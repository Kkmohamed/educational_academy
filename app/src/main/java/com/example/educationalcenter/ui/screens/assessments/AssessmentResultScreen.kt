package com.example.educationalcenter.ui.screens.assessments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.AssessmentResultUiState
import com.example.educationalcenter.ui.model.QuizQuestionItem
import com.example.educationalcenter.ui.model.ResultReviewFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentResultScreen(
    uiState: AssessmentResultUiState,
    onBackToAssessmentsClick: () -> Unit,
    onSelectReviewFilter: (ResultReviewFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val passed = uiState.scorePercent >= uiState.passingScorePercent
    val statusColor = if (passed) AssessmentsColors.TealAccent else AssessmentsColors.AmberAccent

    androidx.compose.material3.Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(AssessmentsColors.DarkBackground),
        containerColor = AssessmentsColors.DarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AssessmentsColors.DarkBackground,
                    navigationIconContentColor = AssessmentsColors.TextPrimary,
                    titleContentColor = AssessmentsColors.TextPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onBackToAssessmentsClick) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "ASSESSMENT RESULT",
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AssessmentsColors.TealAccent
                        )
                        Text(
                            text = uiState.quizTitle,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = AssessmentsColors.TextPrimary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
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
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.courseTitle,
                                fontSize = 13.sp,
                                color = AssessmentsColors.TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .background(statusColor.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = uiState.statusBadge,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = statusColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ScoreBox(
                                title = "SCORE",
                                value = "${uiState.scorePercent}%",
                                subtitle = uiState.scoreText,
                                accent = statusColor,
                                modifier = Modifier.weight(1f)
                            )
                            ScoreBox(
                                title = "CORRECT ANSWERS",
                                value = uiState.correctCount.toString(),
                                subtitle = "Passing: ${uiState.passingScorePercent}%",
                                accent = AssessmentsColors.TealAccent,
                                modifier = Modifier.weight(1f)
                            )
                            ScoreBox(
                                title = "INCORRECT ANSWERS",
                                value = uiState.incorrectCount.toString(),
                                subtitle = "Needs review",
                                accent = AssessmentsColors.DangerRed,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = uiState.samplePreviewNote,
                            fontSize = 11.5.sp,
                            color = AssessmentsColors.TextSecondary
                        )
                    }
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
                            text = "Answer Review",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AssessmentsColors.TextPrimary
                        )
                        Text(
                            text = "Review each question, your answer, and the correct answer.",
                            fontSize = 12.5.sp,
                            color = AssessmentsColors.TextSecondary
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultReviewFilter.entries.forEach { filter ->
                                val selected = filter == uiState.selectedReviewFilter
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectReviewFilter(filter) },
                                    label = {
                                        Text(
                                            text = filter.label,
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

            items(items = uiState.visibleReviewedQuestions, key = { it.id }) { qItem ->
                ReviewedQuestionCard(item = qItem)
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AssessmentsColors.CardSurface,
                    border = BorderStroke(1.dp, AssessmentsColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Instructor Feedback",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = AssessmentsColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = uiState.instructorName,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AssessmentsColors.TealAccent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = uiState.instructorFeedback,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = AssessmentsColors.TextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = AssessmentsColors.BorderSubtle, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = AssessmentsColors.TextSecondary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.releasePolicyNotice,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = AssessmentsColors.TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onBackToAssessmentsClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AssessmentsColors.TealAccent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text(
                                text = "Back to Quizzes & Exams",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ScoreBox(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = AssessmentsColors.ElevatedSurface,
        border = BorderStroke(1.dp, AssessmentsColors.BorderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = AssessmentsColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = AssessmentsColors.TextSecondary
            )
        }
    }
}

@Composable
private fun ReviewedQuestionCard(item: QuizQuestionItem) {
    val isCorrect = item.selectedOptionIndex == item.correctOptionIndex
    val yourAnswerText = item.selectedOptionIndex?.let { idx ->
        item.options.getOrElse(idx) { "Not Answered" }
    } ?: "Not Answered"
    val correctAnswerText = item.options.getOrElse(item.correctOptionIndex) { "" }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AssessmentsColors.CardSurface,
        border = BorderStroke(1.dp, AssessmentsColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isCorrect) {
                        Icons.Outlined.CheckCircle
                    } else {
                        Icons.Outlined.ErrorOutline
                    },
                    contentDescription = null,
                    tint = if (isCorrect) AssessmentsColors.TealAccent else AssessmentsColors.DangerRed,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Question ${item.number}",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = AssessmentsColors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.questionText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = AssessmentsColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "YOUR ANSWER: $yourAnswerText",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = if (isCorrect) AssessmentsColors.TealAccent else AssessmentsColors.DangerRed
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "CORRECT ANSWER: $correctAnswerText",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = AssessmentsColors.TealAccent
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Explanation: ${item.explanation}",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = AssessmentsColors.TextSecondary
            )
        }
    }
}