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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.CourseDoc
import com.example.academy.data.Lesson
import com.example.academy.data.courseCategories
import com.example.academy.ui.theme.*

private val Red = Color(0xFFC62828)


//  الكورسات (أدمن)
@Composable
fun AdminCoursesScreen(
    courses: List<CourseDoc> = emptyList(),
    onSave: (CourseDoc) -> Unit = {},
    onManage: (Int) -> Unit = {},
    onDelete: (Int) -> Unit = {},
    onImportSamples: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    var showForm by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var instructor by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(courseCategories.last()) }
    var toDelete by remember { mutableStateOf<CourseDoc?>(null) }

    val canSave = title.isNotBlank() && instructor.isNotBlank() && (price.toIntOrNull() ?: 0) > 0

    Scaffold(
        containerColor = Background,
        bottomBar = { AdminBottomBar(selected = "Courses", onNavigate = onNavigate) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { AdminHeader("Courses", "MANAGE COURSES & LESSONS", onSignOut) }

            item {
                Button(
                    onClick = { showForm = !showForm },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(23.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) {
                    Icon(
                        if (showForm) Icons.Filled.Close else Icons.Filled.Add,
                        null, modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (showForm) "Close form" else "Add new course", fontWeight = FontWeight.SemiBold)
                }
            }

            if (showForm) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminField(title, { title = it }, "Course title")
                        AdminField(instructor, { instructor = it }, "Instructor name")
                        AdminField(price, { price = it.filter { c -> c.isDigit() } }, "Price (EGP)", KeyboardType.Number)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            courseCategories.forEach { c ->
                                AdminChip(c, c == category) { category = c }
                            }
                        }
                        Button(
                            onClick = {
                                onSave(
                                    CourseDoc(
                                        id = (System.currentTimeMillis() / 1000).toInt(),
                                        title = title.trim(),
                                        instructor = instructor.trim(),
                                        lessons = 0,
                                        pdfs = 0,
                                        price = price.toInt(),
                                        category = category
                                    )
                                )
                                title = ""; instructor = ""; price = ""
                                showForm = false
                            },
                            enabled = canSave,
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(23.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Navy)
                        ) { Text("Save course", fontWeight = FontWeight.SemiBold) }
                    }
                }
            }

            if (courses.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "There are no courses in the database yet. Students currently see " +
                                    "4 built-in sample courses. Import them to start adding lessons, " +
                                    "or add your own course above.",
                            fontSize = 12.sp, color = TextMuted
                        )
                        OutlinedButton(
                            onClick = onImportSamples,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Teal)
                        ) { Text("Import sample courses", color = Teal) }
                    }
                }
            } else {
                items(courses, key = { it.id }) { c ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(c.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                                Text(c.instructor, fontSize = 12.sp, color = TextMuted)
                                Text(
                                    "${c.lessons} videos · ${c.pdfs} PDFs · ${c.category}",
                                    fontSize = 11.sp, color = TextMuted
                                )
                            }
                            Text(
                                "EGP ${c.price}",
                                color = Teal, fontWeight = FontWeight.Bold, fontSize = 15.sp
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onManage(c.id) },
                                modifier = Modifier.weight(1f).height(40.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Teal)
                            ) { Text("Manage lessons", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                            OutlinedButton(
                                onClick = { toDelete = c },
                                modifier = Modifier.height(40.dp),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, Red)
                            ) { Icon(Icons.Filled.Delete, "Delete", tint = Red, modifier = Modifier.size(18.dp)) }
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { c ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete course?") },
            text = { Text("\"${c.title}\" and all of its lessons will be removed.") },
            confirmButton = {
                TextButton(onClick = { onDelete(c.id); toDelete = null }) {
                    Text("Delete", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Cancel", color = TextMuted) }
            }
        )
    }
}

// إدارة دروس كورس واحد (أدمن)
@Composable
fun AdminLessonsScreen(
    courseTitle: String,
    lessons: List<Lesson>,
    onAdd: (title: String, type: String, url: String) -> Unit = { _, _, _ -> },
    onDelete: (Lesson) -> Unit = {},
    onBack: () -> Unit = {}
) {
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("VIDEO") }
    var url by remember { mutableStateOf("") }
    var toDelete by remember { mutableStateOf<Lesson?>(null) }

    val canAdd = title.isNotBlank() && url.trim().startsWith("http")

    ListScreen(
        header = { ScreenHeader(courseTitle, "MANAGE LESSONS", onBack) }
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Add a lesson", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminChip("Video", type == "VIDEO") { type = "VIDEO" }
                    AdminChip("PDF", type == "PDF") { type = "PDF" }
                }
                AdminField(title, { title = it }, "Lesson title")
                AdminField(
                    url, { url = it },
                    if (type == "VIDEO") "YouTube link (or direct .mp4 link)" else "PDF link (Google Drive or direct)",
                    KeyboardType.Uri
                )
                Text(
                    if (type == "VIDEO")
                        "Upload the video to YouTube as Unlisted, allow embedding, then paste the link. " +
                                "It plays inside the app."
                    else
                        "Upload the PDF to Google Drive, set sharing to \"Anyone with the link\", " +
                                "then paste the link. It opens inside the app.",
                    fontSize = 11.sp, color = TextMuted
                )
                Button(
                    onClick = {
                        onAdd(title.trim(), type, url.trim())
                        title = ""; url = ""
                    },
                    enabled = canAdd,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(23.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) { Text("Add lesson", fontWeight = FontWeight.SemiBold) }
            }
        }

        if (lessons.isEmpty()) {
            item { EmptyNote("No lessons yet. Add the first one above.") }
        } else {
            items(lessons, key = { it.id }) { l ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (l.type == "PDF") Icons.Filled.PictureAsPdf else Icons.Filled.PlayCircle,
                        null,
                        tint = if (l.type == "PDF") Red else Teal
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${l.order}. ${l.title}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextDark)
                        Text(l.url, fontSize = 10.sp, color = TextMuted, maxLines = 1)
                    }
                    IconButton(onClick = { toDelete = l }) {
                        Icon(Icons.Filled.Delete, "Delete", tint = Red)
                    }
                }
            }
        }
    }

    toDelete?.let { l ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete lesson?") },
            text = { Text("\"${l.title}\" will be removed from the course.") },
            confirmButton = {
                TextButton(onClick = { onDelete(l); toDelete = null }) { Text("Delete", color = Red) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Cancel", color = TextMuted) }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AdminCoursesPreview() {
    AcademyTheme {
        AdminCoursesScreen(
            courses = listOf(
                CourseDoc(1, "Mobile Application Development", "Dr. Donia Samir", 5, 2, 650, "Technology")
            )
        )
    }
}