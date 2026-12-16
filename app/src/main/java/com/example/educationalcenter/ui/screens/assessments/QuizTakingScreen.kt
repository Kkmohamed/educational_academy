package com.example.educationalcenter.ui.screens.assessments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.QuizTakingUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizTakingScreen(
    uiState: QuizTakingUiState,
    onBackClick: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onToggleFlagQuestion: () -> Unit,
    onSelectQuestionIndex: (Int) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onSubmitExamClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = uiState.currentQuestion
    val optionLetters = listOf("A", "B", "C", "D")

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
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = uiState.quizTitle,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = AssessmentsColors.TextPrimary
                        )
                        Text(
                            text = uiState.courseTitle,
                            fontSize = 11.5.sp,
                            color = AssessmentsColors.TextSecondary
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    AssessmentsColors.TealAccent.copy(alpha = 0.14f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = uiState.statusBadge,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AssessmentsColors.TealAccent
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    AssessmentsColors.ElevatedSurface,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "QUESTION ${question.number}/${uiState.questions.size}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AssessmentsColors.TextPrimary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                AssessmentsColors.AmberAccent.copy(alpha = 0.14f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = AssessmentsColors.AmberAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = uiState.remainingTimeText,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AssessmentsColors.AmberAccent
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
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question ${question.number}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AssessmentsColors.TealAccent
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onToggleFlagQuestion)
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Flag,
                                    contentDescription = "Mark for review",
                                    tint = if (question.isFlaggedForReview) {
                                        AssessmentsColors.AmberAccent
                                    } else {
                                        AssessmentsColors.TextSecondary
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Mark for review",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (question.isFlaggedForReview) {
                                        AssessmentsColors.AmberAccent
                                    } else {
                                        AssessmentsColors.TextSecondary
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = question.questionText,
                            fontSize = 15.5.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AssessmentsColors.TextPrimary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            question.options.forEachIndexed { index, optionText ->
                                val isSelected = question.selectedOptionIndex == index
                                val letter = optionLetters.getOrElse(index) { "${index + 1}" }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) {
                                        AssessmentsColors.ElevatedSurface
                                    } else {
                                        AssessmentsColors.DarkBackground.copy(alpha = 0.45f)
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) {
                                            AssessmentsColors.TealAccent
                                        } else {
                                            AssessmentsColors.BorderSubtle
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectOption(index) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onSelectOption(index) },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = AssessmentsColors.TealAccent,
                                                unselectedColor = AssessmentsColors.TextSecondary
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = optionText,
                                            fontSize = 14.sp,
                                            color = AssessmentsColors.TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) {
                                                        AssessmentsColors.TealAccent.copy(alpha = 0.2f)
                                                    } else {
                                                        AssessmentsColors.ElevatedSurface
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = letter,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) {
                                                    AssessmentsColors.TealAccent
                                                } else {
                                                    AssessmentsColors.TextSecondary
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPreviousClick,
                        enabled = uiState.hasPrevious,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AssessmentsColors.BorderSubtle),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Previous",
                            color = AssessmentsColors.TextPrimary,
                            fontSize = 13.sp
                        )
                    }

                    if (uiState.hasNext) {
                        Button(
                            onClick = onNextClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AssessmentsColors.TealAccent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Next Question",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Button(
                            onClick = onSubmitExamClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AssessmentsColors.TealAccent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Submit Exam",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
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
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question Navigator",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AssessmentsColors.TextPrimary
                            )
                            Text(
                                text = "${uiState.answeredCount} of ${uiState.questions.size} answered",
                                fontSize = 12.sp,
                                color = AssessmentsColors.TealAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Select a question to review your answer.",
                            fontSize = 12.sp,
                            color = AssessmentsColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(uiState.questions) { idx, qItem ->
                                val isCurrent = idx == uiState.currentQuestionIndex
                                val isAnswered = qItem.selectedOptionIndex != null

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isCurrent -> AssessmentsColors.TealAccent
                                        isAnswered -> AssessmentsColors.TealAccent.copy(alpha = 0.16f)
                                        else -> AssessmentsColors.ElevatedSurface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCurrent) AssessmentsColors.TealAccent else AssessmentsColors.BorderSubtle
                                    ),
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectQuestionIndex(idx) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${qItem.number}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrent) Color.White else AssessmentsColors.TextPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onSubmitExamClick,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AssessmentsColors.TealAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Submit Exam",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AssessmentsColors.TealAccent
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