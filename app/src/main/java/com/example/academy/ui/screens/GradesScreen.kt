package com.example.academy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.Grade
import com.example.academy.ui.theme.*

@Composable
fun GradesScreen(
    grades: List<Grade>,
    onNavigate: (String) -> Unit = {}
) {
    val average = if (grades.isEmpty()) 0
    else grades.map { if (it.max > 0) it.score * 100 / it.max else 0 }.average().toInt()

    Scaffold(
        containerColor = Background,
        bottomBar = { BottomNavBar(selected = "Grades", onNavigate = onNavigate) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { ScreenHeader("Grades", "YOUR RESULTS") }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Overall average", fontSize = 12.sp, color = TextMuted)
                        Text(
                            "${grades.size} recorded results",
                            fontSize = 11.sp, color = TextMuted
                        )
                    }
                    Text("$average%", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Teal)
                }
            }

            if (grades.isEmpty()) {
                item { EmptyNote("No grades have been recorded for you yet.") }
            } else {
                items(grades, key = { it.id }) { g ->
                    val pct = if (g.max > 0) g.score.toFloat() / g.max else 0f
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(g.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                                Text(g.courseTitle, fontSize = 12.sp, color = TextMuted)
                            }
                            Text(
                                "${g.score} / ${g.max}",
                                fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Teal
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { pct.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = Teal,
                            trackColor = Color(0xFFE2E5EC)
                        )
                    }
                }
            }
        }
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GradesPreview() {
    AcademyTheme {
        GradesScreen(
            grades = listOf(
                Grade("1", "s", "Ziad", "Mobile Application Development", "Quiz 1", 18, 20),
                Grade("2", "s", "Ziad", "Physics Essentials", "Midterm", 72, 100)
            )
        )
    }
}