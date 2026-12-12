package com.example.educationalcenter.ui.screens.admin


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Navy = AdminColors.Surface

enum class CourseStatus(val label: String, val color: Color) {
    PUBLISHED("Published", AdminColors.Success),
    DRAFT("Draft", AdminColors.Warning),
    ARCHIVED("Archived", AdminColors.TextSecondary)
}

data class Course(
    val id: String,
    val title: String,
    val instructor: String,
    val lessons: Int,
    val enrolled: Int,
    val price: Int,
    val status: CourseStatus
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCoursesScreen(
    onBack: () -> Unit = {},
    onOpenContent: (Course) -> Unit = {},   // navigate to lessons screen
    onOpenForm: (Course?) -> Unit = {}      // ✅ تعديل: التعليق اتنقل لسطره، والباراميتر ده بيفتح الشاشة الكاملة
) {
    val courses = remember {
        mutableStateListOf(
            Course("1", "Mobile Application Development", "Dr. Donia Samir", 24, 86, 650, CourseStatus.PUBLISHED),
            Course("2", "Biology Fundamentals", "Dr. Ahmed Hassan", 18, 62, 550, CourseStatus.PUBLISHED),
            Course("3", "General Chemistry", "Dr. Sara Mohamed", 12, 47, 500, CourseStatus.PUBLISHED),
            Course("4", "Physics Essentials", "Dr. Mohamed Ali", 16, 31, 480, CourseStatus.DRAFT)
        )
    }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<CourseStatus?>(null) }
    // ✅ تعديل: اتمسح  var showForm  و  var editing  (مش محتاجينهم بعد كده)
    var toDelete by remember { mutableStateOf<Course?>(null) }

    val visible = courses.filter {
        (it.title.contains(query, true) || it.instructor.contains(query, true)) &&
                (filter == null || it.status == filter)
    }

    fun update(c: Course) {
        val i = courses.indexOfFirst { it.id == c.id }
        if (i == -1) courses.add(0, c) else courses[i] = c
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Courses") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Navy, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Text("Manage Courses", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Create, update and organize your courses.", color = Color.White.copy(0.7f), fontSize = 12.sp)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatBox("${courses.count { it.status == CourseStatus.DRAFT }}", "Drafts", Modifier.weight(1f))
                        StatBox("${courses.count { it.status == CourseStatus.PUBLISHED }}", "Published", Modifier.weight(1f))
                        StatBox("${courses.size}", "Total Courses", Modifier.weight(1f))
                    }
                }
            }
            item {
                Button(
                    onClick = { onOpenForm(null) },   // ✅ تعديل: كان  editing = null; showForm = true
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Accent, contentColor = AdminColors.OnAccent)
                ) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Create New Course")
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search by course or instructor") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp)
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(filter == null, { filter = null }, { Text("All") })
                    CourseStatus.entries.forEach { s ->
                        FilterChip(filter == s, { filter = s }, { Text(s.label) })
                    }
                }
            }
            item { Text("${visible.size} courses found", color = AdminColors.TextSecondary, fontSize = 13.sp) }

            if (visible.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No courses match your search.")
                    }
                }
            }

            items(visible, key = { it.id }) { course ->
                CourseCard(
                    course = course,
                    onContent = { onOpenContent(course) },
                    onEdit = { onOpenForm(course) },   // ✅ تعديل: كان  editing = course; showForm = true
                    onToggle = { on ->
                        update(course.copy(status = if (on) CourseStatus.PUBLISHED else CourseStatus.DRAFT))
                    },
                    onArchive = { update(course.copy(status = CourseStatus.ARCHIVED)) },
                    onDelete = { toDelete = course }
                )
            }
        }
    }

    // ✅ تعديل: اتمسح بلوك  if (showForm) { CourseFormSheet(...) }  من هنا

    toDelete?.let { c ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete course?") },
            text = { Text("\"${c.title}\" will be removed permanently.") },
            confirmButton = {
                TextButton(onClick = { courses.removeAll { it.id == c.id }; toDelete = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Color.White.copy(0.1f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(0.7f), fontSize = 11.sp)
    }
}

@Composable
fun StatusBadge(text: String, color: Color) {
    Text(
        text,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun CourseCard(
    course: Course,
    onContent: () -> Unit,
    onEdit: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = AdminColors.Surface)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(course.status.label, course.status.color)
                Spacer(Modifier.weight(1f))
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, null) }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text("Archive") }, onClick = { menu = false; onArchive() })
                        DropdownMenuItem(text = { Text("Delete") }, onClick = { menu = false; onDelete() })
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).background(AdminColors.Accent.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Outlined.MenuBook, null, tint = AdminColors.Accent) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(course.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(course.instructor, color = AdminColors.TextSecondary, fontSize = 12.sp)
                    Text("${course.lessons} lessons · ${course.enrolled} enrolled", color = AdminColors.TextSecondary, fontSize = 11.sp)
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onContent, colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Accent, contentColor = AdminColors.OnAccent)) {
                    Text("Content")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = onEdit) { Text("Edit") }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text("COURSE PRICE", fontSize = 10.sp, color = AdminColors.TextSecondary)
                    Text("EGP ${course.price}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = course.status == CourseStatus.PUBLISHED,
                    onCheckedChange = onToggle,
                    enabled = course.status != CourseStatus.ARCHIVED
                )
                Spacer(Modifier.width(8.dp))
                Text(if (course.status == CourseStatus.PUBLISHED) "Published" else "Hidden", fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text("Course visibility", fontSize = 12.sp, color = AdminColors.TextSecondary)
            }
        }
    }
}

// ✅ تعديل: اتمسحت دالة  CourseFormSheet  بالكامل من آخر الملف (الشاشة الكاملة CreateEditCourseScreen حلّت مكانها)
