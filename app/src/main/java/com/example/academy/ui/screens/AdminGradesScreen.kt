package com.example.academy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.Course
import com.example.academy.data.Grade
import com.example.academy.data.Student
import com.example.academy.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AdminGradesScreen(
    courses: List<Course>,
    grades: List<Grade>,
    findStudent: suspend (String) -> Student?,
    onSave: (Grade) -> Unit,
    onDelete: (Grade) -> Unit,
    onNavigate: (String) -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf("") }
    var found by remember { mutableStateOf<Student?>(null) }
    var searched by remember { mutableStateOf(false) }
    var courseTitle by remember { mutableStateOf("") }
    var gradeTitle by remember { mutableStateOf("") }
    var score by remember { mutableStateOf("") }
    var max by remember { mutableStateOf("100") }

    val canSave = found != null && courseTitle.isNotBlank() && gradeTitle.isNotBlank() &&
            score.toIntOrNull() != null && (max.toIntOrNull() ?: 0) > 0

    Scaffold(
        containerColor = Background,
        bottomBar = { AdminBottomBar(selected = "Grades", onNavigate = onNavigate) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { AdminHeader("Grades", "RECORD STUDENT RESULTS", onSignOut) }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Add a grade", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AdminField(
                            username,
                            { username = it.replace(" ", ""); found = null; searched = false },
                            "Student username",
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    found = findStudent(username)
                                    searched = true
                                }
                            },
                            enabled = username.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Navy)
                        ) { Text("Find") }
                    }
                    if (searched) {
                        Text(
                            found?.let { "Student: ${it.fullName}" } ?: "No student with this username.",
                            fontSize = 12.sp,
                            color = if (found != null) Teal else Color(0xFFC62828),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text("Course", fontSize = 12.sp, color = TextMuted)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        courses.forEach { c ->
                            AdminChip(c.title, c.title == courseTitle) { courseTitle = c.title }
                        }
                    }

                    AdminField(gradeTitle, { gradeTitle = it }, "Title (e.g. Quiz 1, Midterm)")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminField(
                            score, { score = it.filter { c -> c.isDigit() } }, "Score",
                            KeyboardType.Number, Modifier.weight(1f)
                        )
                        AdminField(
                            max, { max = it.filter { c -> c.isDigit() } }, "Out of",
                            KeyboardType.Number, Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            val s = found ?: return@Button
                            onSave(
                                Grade(
                                    studentId = s.id,
                                    studentName = s.fullName,
                                    courseTitle = courseTitle,
                                    title = gradeTitle.trim(),
                                    score = score.toInt(),
                                    max = max.toInt()
                                )
                            )
                            gradeTitle = ""; score = ""
                        },
                        enabled = canSave,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(23.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal)
                    ) { Text("Save grade", fontWeight = FontWeight.SemiBold) }
                }
            }

            item {
                Text("Recent grades", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
            }

            if (grades.isEmpty()) {
                item { EmptyNote("No grades recorded yet.") }
            } else {
                items(grades, key = { it.id }) { g ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(g.studentName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                            Text("${g.courseTitle} · ${g.title}", fontSize = 11.sp, color = TextMuted)
                        }
                        Text(
                            "${g.score}/${g.max}",
                            color = Teal, fontWeight = FontWeight.Bold, fontSize = 15.sp
                        )
                        IconButton(onClick = { onDelete(g) }) {
                            Icon(Icons.Filled.Delete, "Delete", tint = Color(0xFFC62828))
                        }
                    }
                }
            }
        }
    }
}