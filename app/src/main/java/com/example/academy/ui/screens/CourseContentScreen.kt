package com.example.academy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import com.example.academy.data.Lesson
import com.example.academy.data.sampleCourses
import com.example.academy.ui.theme.*

@Composable
fun CourseContentScreen(
    course: Course,
    lessons: List<Lesson>,
    onBack: () -> Unit = {},
    onOpenLesson: (Lesson) -> Unit = {}
) {
    ListScreen(
        header = { ScreenHeader(course.title, course.instructor.uppercase(), onBack) }
    ) {
        if (lessons.isEmpty()) {
            item { EmptyNote("No lessons have been added to this course yet.") }
        } else {
            items(lessons, key = { it.id }) { l ->
                val isPdf = l.type == "PDF"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .clickable { onOpenLesson(l) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(l.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                        Text(
                            if (isPdf) "PDF · tap to read" else "Video · tap to watch",
                            fontSize = 11.sp, color = TextMuted
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isPdf) Color(0xFFFDE7E7) else Color(0xFFD9F5F1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isPdf) Icons.Filled.PictureAsPdf else Icons.Filled.PlayCircle,
                            null,
                            tint = if (isPdf) Color(0xFFC62828) else Teal
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CourseContentPreview() {
    AcademyTheme {
        CourseContentScreen(
            course = sampleCourses.first(),
            lessons = listOf(
                Lesson("1", "Introduction", 1, "VIDEO", ""),
                Lesson("2", "Course slides", 2, "PDF", "")
            )
        )
    }
}