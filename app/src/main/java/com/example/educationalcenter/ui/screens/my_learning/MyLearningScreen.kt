package com.example.educationalcenter.ui.screens.my_learning

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.educationalcenter.ui.model.LearningCourseItem
import com.example.educationalcenter.ui.model.LearningFilterTab
import com.example.educationalcenter.ui.model.MyLearningUiState

@Composable
fun MyLearningScreen(
    uiState: MyLearningUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (LearningFilterTab) -> Unit,
    onCourseClick: (LearningCourseItem) -> Unit,
    onViewPaymentStatusClick: (LearningCourseItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleCourses = uiState.filteredCourses

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MyLearningColors.DarkBackground),
        containerColor = MyLearningColors.DarkBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = uiState.headerTitle,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MyLearningColors.TealAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.screenTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MyLearningColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.subtitle,
                        fontSize = 13.sp,
                        color = MyLearningColors.TextSecondary
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryMetricCard(
                        value = uiState.activeCoursesCount.toString(),
                        label = "Active Courses",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        value = uiState.continueLearningCount.toString(),
                        label = "Continue Learning",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MyLearningColors.CardSurface,
                    border = BorderStroke(1.dp, MyLearningColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Your Courses",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MyLearningColors.TextPrimary
                        )

                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = "Search your courses",
                                    color = MyLearningColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = "Search",
                                    tint = MyLearningColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Clear,
                                            contentDescription = "Clear search",
                                            tint = MyLearningColors.TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MyLearningColors.TealAccent,
                                unfocusedBorderColor = MyLearningColors.BorderSubtle,
                                focusedTextColor = MyLearningColors.TextPrimary,
                                unfocusedTextColor = MyLearningColors.TextPrimary,
                                cursorColor = MyLearningColors.TealAccent,
                                focusedContainerColor = MyLearningColors.ElevatedSurface,
                                unfocusedContainerColor = MyLearningColors.DarkBackground.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LearningFilterTab.entries.forEach { tab ->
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
                                        selectedContainerColor = MyLearningColors.TealAccent.copy(alpha = 0.2f),
                                        selectedLabelColor = MyLearningColors.TealAccent,
                                        containerColor = MyLearningColors.ElevatedSurface,
                                        labelColor = MyLearningColors.TextSecondary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = MyLearningColors.BorderSubtle,
                                        selectedBorderColor = MyLearningColors.TealAccent
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (visibleCourses.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MyLearningColors.CardSurface,
                        border = BorderStroke(1.dp, MyLearningColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No matching courses found.",
                            fontSize = 13.sp,
                            color = MyLearningColors.TextSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(
                    items = visibleCourses,
                    key = { it.id }
                ) { course ->
                    LearningCourseCard(
                        course = course,
                        onCourseClick = onCourseClick,
                        onViewPaymentStatusClick = onViewPaymentStatusClick
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SummaryMetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MyLearningColors.CardSurface,
        border = BorderStroke(1.dp, MyLearningColors.BorderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MyLearningColors.TealAccent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 12.5.sp,
                color = MyLearningColors.TextSecondary
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A1424)
@Composable
private fun MyLearningScreenPreview() {
    var state by remember { mutableStateOf(MyLearningUiState()) }
    MaterialTheme {
        MyLearningScreen(
            uiState = state,
            onSearchQueryChange = { state = state.copy(searchQuery = it) },
            onSelectFilter = { state = state.copy(selectedFilter = it) },
            onCourseClick = {},
            onViewPaymentStatusClick = {}
        )
    }
}