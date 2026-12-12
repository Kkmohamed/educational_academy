package com.example.educationalcenter.ui.screens.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class StudentStatus(val label: String, val color: Color) {
    ACTIVE("Active", AdminColors.Success),
    PENDING_PAYMENT("Pending Payment", AdminColors.Warning),
    NO_ENROLLMENT("No Enrollment", AdminColors.Danger),
    SUSPENDED("Suspended", AdminColors.Danger)
}

data class Student(
    val id: String,
    val name: String,
    val username: String,
    val verified: Boolean,
    val courses: Int,
    val status: StudentStatus
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageStudentsScreen(
    onBack: () -> Unit = {},
    onOpenCourses: (Student) -> Unit = {} // navigate to student's enrollments
) {
    val students = remember {
        mutableStateListOf(
            Student("STU-2026-1042", "Ziad Zaza", "@ziadzaza", true, 2, StudentStatus.ACTIVE),
            Student("STU-2026-1043", "Omar Khaled", "@omark", false, 1, StudentStatus.PENDING_PAYMENT),
            Student("STU-2026-1044", "Mariam Ahmed", "@mariam.a", true, 3, StudentStatus.ACTIVE),
            Student("STU-2026-1045", "Youssef Ali", "@youssef.a", false, 0, StudentStatus.NO_ENROLLMENT),
            Student("STU-2026-1046", "Nour Hassan", "@nour.h", true, 1, StudentStatus.SUSPENDED)
        )
    }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<StudentStatus?>(null) }
    var filterMenu by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Student?>(null) }

    val visible = students.filter {
        (it.name.contains(query, true) || it.username.contains(query, true) || it.id.contains(query, true)) &&
                (filter == null || it.status == filter)
    }

    fun replace(s: Student) {
        val i = students.indexOfFirst { it.id == s.id }
        if (i != -1) students[i] = s
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Students") },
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
                    Text("Manage Students", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Student accounts, enrollments and access control.", color = Color.White.copy(0.7f), fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))
                    Column(
                        Modifier.fillMaxWidth().background(AdminColors.Field, RoundedCornerShape(14.dp)).padding(14.dp)
                    ) {
                        Text("Registered Students", color = AdminColors.TextSecondary, fontSize = 12.sp)
                        Text("${students.size}", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${students.count { it.status == StudentStatus.ACTIVE }} active accounts",
                            color = AdminColors.Accent, fontSize = 11.sp
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard(
                        Icons.Default.AccessTime, AdminColors.Warning,
                        "${students.count { it.status == StudentStatus.PENDING_PAYMENT }}",
                        "Pending Payments", Modifier.weight(1f)
                    )
                    SummaryCard(
                        Icons.Default.Person, AdminColors.Accent,
                        "${students.count { it.status == StudentStatus.ACTIVE }}",
                        "Active Students", Modifier.weight(1f)
                    )
                }
            }
            item { Text("Student Directory", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search name, username or student ID") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp)
                )
            }
            item {
                Box {
                    OutlinedButton(
                        onClick = { filterMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(filter?.label ?: "All Students", modifier = Modifier.weight(1f))
                        Icon(Icons.Default.KeyboardArrowDown, null)
                    }
                    DropdownMenu(expanded = filterMenu, onDismissRequest = { filterMenu = false }) {
                        DropdownMenuItem(text = { Text("All Students") }, onClick = { filter = null; filterMenu = false })
                        StudentStatus.entries.forEach { s ->
                            DropdownMenuItem(text = { Text(s.label) }, onClick = { filter = s; filterMenu = false })
                        }
                    }
                }
            }
            item { Text("${visible.size} student(s) found", color = AdminColors.TextSecondary, fontSize = 13.sp) }

            if (visible.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No students found.")
                    }
                }
            }

            items(visible, key = { it.id }) { s ->
                StudentCard(
                    student = s,
                    onCourses = { onOpenCourses(s) },
                    onToggleSuspend = {
                        val next = if (s.status == StudentStatus.SUSPENDED) {
                            if (s.courses > 0) StudentStatus.ACTIVE else StudentStatus.NO_ENROLLMENT
                        } else StudentStatus.SUSPENDED
                        replace(s.copy(status = next))
                    },
                    onDelete = { toDelete = s }
                )
            }
        }
    }

    toDelete?.let { s ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete student?") },
            text = { Text("${s.name}'s account will be removed.") },
            confirmButton = {
                TextButton(onClick = { students.removeAll { it.id == s.id }; toDelete = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SummaryCard(icon: ImageVector, tint: Color, value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = AdminColors.Surface)) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = tint)
            Spacer(Modifier.height(6.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 11.sp, color = AdminColors.TextSecondary)
        }
    }
}

@Composable
private fun StudentCard(
    student: Student,
    onCourses: () -> Unit,
    onToggleSuspend: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val suspended = student.status == StudentStatus.SUSPENDED

    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = AdminColors.Surface)) {
        Column(Modifier.clickable { expanded = !expanded }.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).background(AdminColors.Accent.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Person, null, tint = AdminColors.Accent) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(student.name, fontWeight = FontWeight.Bold)
                    Text("${student.id} · ${student.username}", fontSize = 11.sp, color = AdminColors.TextSecondary)
                }
                Icon(if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusBadge(
                    if (student.verified) "Verified" else if (student.status == StudentStatus.NO_ENROLLMENT) "Unpaid" else "Pending",
                    if (student.verified) AdminColors.Success else AdminColors.TextSecondary
                )
                StatusBadge("${student.courses} course(s)", AdminColors.TextSecondary)
                StatusBadge(student.status.label, student.status.color)
            }

            AnimatedVisibility(expanded) {
                Column {
                    HorizontalDivider(Modifier.padding(vertical = 12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = onCourses, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.MenuBook, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Courses")
                        }
                        Button(
                            onClick = onToggleSuspend,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (suspended) AdminColors.Success else AdminColors.Warning
                            )
                        ) {
                            Icon(if (suspended) Icons.Default.LockOpen else Icons.Default.Block, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (suspended) "Activate" else "Suspend")
                        }
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, "Delete", tint = AdminColors.Danger)
                        }
                    }
                }
            }
        }
    }
}
