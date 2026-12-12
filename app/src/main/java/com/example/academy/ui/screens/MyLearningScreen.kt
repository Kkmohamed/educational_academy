package com.example.academy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.academy.data.Course
import com.example.academy.data.sampleCourses
import com.example.academy.ui.theme.*

@Composable
fun MyLearningScreen(
    courses: List<Course>,
    onOpen: (Int) -> Unit = {},
    onNavigate: (String) -> Unit = {}
) {
    Scaffold(
        containerColor = Background,
        bottomBar = { BottomNavBar(selected = "My Learning", onNavigate = onNavigate) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { ScreenHeader("My Learning", "YOUR ACTIVE COURSES") }

            if (courses.isEmpty()) {
                item {
                    EmptyNote(
                        "No active courses yet. Enroll in a course and your lessons " +
                                "will appear here once the admin approves your payment."
                    )
                }
            } else {
                items(courses, key = { it.id }) { c ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .clickable { onOpen(c.id) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(c.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                            Text(c.instructor, fontSize = 12.sp, color = TextMuted)
                            val meta = if (c.pdfs > 0) "${c.lessons} Lessons · ${c.pdfs} PDFs"
                            else "${c.lessons} Lessons"
                            Text(meta, fontSize = 11.sp, color = TextMuted)
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { onOpen(c.id) },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Teal),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Open", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MyLearningPreview() {
    AcademyTheme { MyLearningScreen(courses = sampleCourses.take(2)) }
}