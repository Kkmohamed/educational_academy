package com.example.educationalcenter.ui.screens.course_player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.CourseLessonItem
import com.example.educationalcenter.ui.model.CoursePlayerUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursePlayerScreen(
    uiState: CoursePlayerUiState,
    onBackClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onLessonClick: (CourseLessonItem) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(CoursePlayerColors.DarkBackground),
        containerColor = CoursePlayerColors.DarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CoursePlayerColors.DarkBackground,
                    navigationIconContentColor = CoursePlayerColors.TextPrimary,
                    titleContentColor = CoursePlayerColors.TextPrimary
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
                            text = uiState.headerTitle,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CoursePlayerColors.TealAccent
                        )
                        Text(
                            text = uiState.courseTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoursePlayerColors.TextPrimary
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
                VideoPlayerCard(
                    courseTitle = uiState.courseTitle,
                    statusBadgeText = uiState.statusBadgeText,
                    lessonProgressLabel = uiState.lessonProgressLabel,
                    currentLessonTitle = uiState.currentLessonTitle,
                    instructorName = uiState.instructorName,
                    currentTimestamp = uiState.currentTimestamp,
                    totalDuration = uiState.totalDuration,
                    progressFraction = uiState.progressFraction,
                    isPlaying = uiState.isPlaying,
                    onTogglePlayPause = onTogglePlayPause
                )
            }

            item {
                CourseLessonsAndProtectionCard(
                    selectedTabIndex = uiState.selectedTabIndex,
                    lessons = uiState.lessons,
                    pdfMaterials = uiState.pdfMaterials,
                    hasPrevious = uiState.hasPreviousLesson,
                    hasNext = uiState.hasNextLesson,
                    protectionTitle = uiState.protectionTitle,
                    protectionNotice = uiState.protectionNotice,
                    onSelectTab = onSelectTab,
                    onLessonClick = onLessonClick,
                    onPreviousClick = onPreviousClick,
                    onNextClick = onNextClick
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A1424)
@Composable
private fun CoursePlayerScreenPreview() {
    var state by remember { mutableStateOf(CoursePlayerUiState()) }
    MaterialTheme {
        CoursePlayerScreen(
            uiState = state,
            onBackClick = {},
            onTogglePlayPause = { state = state.copy(isPlaying = !state.isPlaying) },
            onSelectTab = { state = state.copy(selectedTabIndex = it) },
            onLessonClick = {},
            onPreviousClick = {},
            onNextClick = {}
        )
    }
}