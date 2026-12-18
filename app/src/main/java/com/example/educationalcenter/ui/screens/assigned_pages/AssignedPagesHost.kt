package com.example.educationalcenter.ui.screens.assigned_pages

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.screens.checkout.CheckoutColors

private enum class AssignedPage(val title: String) {
    STUDENT_ASSIGNMENTS("Assignments"), STUDENT_GRADES("Grades & Feedback"),
    NOTIFICATIONS("Notifications & Support"), ADMIN_ASSIGNMENTS("Assignments & Grading"),
    ADMIN_RESULTS("Student Results")
}

private data class AssignmentRow(val id: Int, val title: String, val course: String, val due: String, val status: String)
private data class GradeRow(val course: String, val task: String, val score: String, val feedback: String)
private data class NoticeRow(val title: String, val detail: String, var read: Boolean)
private data class StudentRow(val name: String, val course: String, val grade: String, val missing: Int)

@Composable
fun AssignedPagesHost(modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf(AssignedPage.STUDENT_ASSIGNMENTS) }
    var adminMode by remember { mutableStateOf(false) }
    var assignments by remember {
        mutableStateOf(listOf(
            AssignmentRow(1, "Kotlin UI Assignment", "Mobile Development", "22 Dec 2026", "Pending"),
            AssignmentRow(2, "Database Design", "Database Systems", "25 Dec 2026", "Submitted"),
            AssignmentRow(3, "OOP Practical Task", "Programming II", "29 Dec 2026", "Late")
        ))
    }
    var grades by remember { mutableStateOf(listOf(
        GradeRow("Mobile Development", "Compose Layout Task", "18 / 20", "Great structure and clean UI."),
        GradeRow("Database Systems", "ERD Assignment", "16 / 20", "Review relationship cardinality."),
        GradeRow("Programming II", "Midterm", "42 / 50", "Good work. Check edge cases.")
    )) }
    var notices by remember { mutableStateOf(listOf(
        NoticeRow("New assignment", "Kotlin UI Assignment is available. Due 22 Dec.", false),
        NoticeRow("Grade published", "Your ERD Assignment grade is now available.", false),
        NoticeRow("Payment update", "Your course payment is awaiting verification.", true)
    )) }
    var students by remember { mutableStateOf(listOf(
        StudentRow("Mariam Ahmed", "Mobile Development", "91%", 0),
        StudentRow("Omar Ali", "Database Systems", "84%", 1),
        StudentRow("Nour Hassan", "Programming II", "76%", 2)
    )) }
    var feedback by remember { mutableStateOf(" ") }
    var ticketSubject by remember { mutableStateOf("") }
    var ticketDescription by remember { mutableStateOf("") }
    var newAssignmentTitle by remember { mutableStateOf("") }
    var selectedFile by remember { mutableStateOf("") }
    var gradeInput by remember { mutableStateOf("") }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedFile = uri?.lastPathSegment ?: if (uri != null) "Selected file" else selectedFile
    }

    Column(modifier.fillMaxSize().background(CheckoutColors.DarkBackground).padding(16.dp)) {
        Text("ACADEMY", color = CheckoutColors.TealAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("Academic Workspace", color = MaterialTheme.colorScheme.onBackground, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilterChip(selected = !adminMode, onClick = { adminMode = false; selected = AssignedPage.STUDENT_ASSIGNMENTS }, label = { Text("Student") })
            Spacer(Modifier.width(8.dp))
            FilterChip(selected = adminMode, onClick = { adminMode = true; selected = AssignedPage.ADMIN_ASSIGNMENTS }, label = { Text("Admin") })
            Spacer(Modifier.weight(1f))
            Text("DEMO DATA", color = CheckoutColors.TextSecondary, fontSize = 10.sp)
        }
        Spacer(Modifier.height(10.dp))
        val pageOptions = if (adminMode) listOf(AssignedPage.ADMIN_ASSIGNMENTS, AssignedPage.ADMIN_RESULTS)
            else listOf(AssignedPage.STUDENT_ASSIGNMENTS, AssignedPage.STUDENT_GRADES, AssignedPage.NOTIFICATIONS)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            pageOptions.forEach { page ->
                FilterChip(selected = selected == page, onClick = { selected = page }, label = { Text(page.title, fontSize = 10.sp) })
            }
        }
        Spacer(Modifier.height(12.dp))
        when (selected) {
            AssignedPage.STUDENT_ASSIGNMENTS -> StudentAssignments(assignments, selectedFile, { filePicker.launch("*/*") }, { selectedFile = it }, { feedback = it })
            AssignedPage.STUDENT_GRADES -> StudentGrades(grades)
            AssignedPage.NOTIFICATIONS -> NotificationsSupport(notices, { index -> notices = notices.mapIndexed { i, n -> if (i == index) n.copy(read = true) else n } }, { notices = notices.map { it.copy(read = true) } }, ticketSubject, { ticketSubject = it }, ticketDescription, { ticketDescription = it }, { if (ticketSubject.isNotBlank() && ticketDescription.isNotBlank()) { feedback = "Support request saved in this demo session."; ticketSubject = ""; ticketDescription = "" } else feedback = "Enter a subject and description." })
            AssignedPage.ADMIN_ASSIGNMENTS -> AdminAssignments(assignments, newAssignmentTitle, { newAssignmentTitle = it }, { title -> if (title.isNotBlank()) { assignments = assignments + AssignmentRow((assignments.maxOfOrNull { it.id } ?: 0) + 1, title, "General Course", "Set deadline", "Open"); newAssignmentTitle = ""; feedback = "Assignment added to demo data." } }, gradeInput, { gradeInput = it }, { feedback = "Grade and feedback saved in demo state." })
            AssignedPage.ADMIN_RESULTS -> AdminResults(students, { feedback = "CSV export is not connected in this demo build." })
        }
        if (feedback.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(feedback, color = CheckoutColors.TealAccent, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text("Demo only: data is held in memory and resets when the app process restarts. No shared backend is connected.", color = CheckoutColors.TextSecondary, fontSize = 10.sp)
    }
}

@Composable
private fun StudentAssignments(items: List<AssignmentRow>, file: String, onPick: () -> Unit, onFile: (String) -> Unit, onSubmit: (String) -> Unit) {
    var comment by remember { mutableStateOf("") }
    SectionTitle("My Assignments", "Track deadlines and submit your work")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxHeight(0.82f)) {
        items(items) { item ->
            Surface(color = CheckoutColors.CardSurface, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(item.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(item.course, color = CheckoutColors.TextSecondary, fontSize = 12.sp)
                    Text("Due: ${item.due}  •  ${item.status}", color = CheckoutColors.TealAccent, fontSize = 12.sp)
                }
            }
        }
        item {
            Surface(color = CheckoutColors.CardSurface, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("Submit assignment", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = onPick) { Text("Choose PDF / DOC / DOCX / Image") }
                    Text(if (file.isBlank()) "No file selected" else "Selected: $file", color = CheckoutColors.TextSecondary, fontSize = 11.sp)
                    OutlinedTextField(value = comment, onValueChange = { comment = it }, label = { Text("Comment (optional)") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { onSubmit(if (file.isBlank()) "Choose a file before submitting." else "Submission recorded in demo state (file: $file).") }, modifier = Modifier.fillMaxWidth()) { Text("Submit") }
                }
            }
        }
    }
}

@Composable
private fun StudentGrades(items: List<GradeRow>) {
    SectionTitle("Grades & Feedback", "Your personal academic results")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items) { row -> Surface(color = CheckoutColors.CardSurface, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Text(row.course, color = CheckoutColors.TealAccent, fontSize = 12.sp)
                Text(row.task, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(row.score, color = MaterialTheme.colorScheme.onSurface, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(row.feedback, color = CheckoutColors.TextSecondary, fontSize = 12.sp)
            }
        } }
    }
}

@Composable
private fun NotificationsSupport(notices: List<NoticeRow>, markOne: (Int) -> Unit, markAll: () -> Unit, subject: String, onSubject: (String) -> Unit, description: String, onDescription: (String) -> Unit, send: () -> Unit) {
    SectionTitle("Notifications & Support", "Stay updated and contact the academy")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Notifications", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f)); TextButton(onClick = markAll) { Text("Mark all read") }
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxHeight(0.82f)) {
        items(notices.size) { i ->
            val n = notices[i]
            Surface(color = CheckoutColors.CardSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable { markOne(i) }) {
                Column(Modifier.padding(12.dp)) {
                    Text((if (n.read) "✓ " else "● ") + n.title, color = if (n.read) CheckoutColors.TextSecondary else CheckoutColors.TealAccent, fontWeight = FontWeight.Bold)
                    Text(n.detail, color = CheckoutColors.TextSecondary, fontSize = 12.sp)
                }
            }
        }
        item {
            Surface(color = CheckoutColors.CardSurface, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("Create support ticket", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    OutlinedTextField(subject, onSubject, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, onDescription, label = { Text("Describe your issue") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                    Button(onClick = send, modifier = Modifier.fillMaxWidth()) { Text("Send request") }
                }
            }
        }
    }
}

@Composable
private fun AdminAssignments(items: List<AssignmentRow>, title: String, onTitle: (String) -> Unit, add: (String) -> Unit, grade: String, onGrade: (String) -> Unit, saveGrade: () -> Unit) {
    SectionTitle("Assignments & Grading", "Create tasks and review student work")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxHeight(0.82f)) {
        item {
            Surface(color = CheckoutColors.CardSurface, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("Create assignment", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    OutlinedTextField(title, onTitle, label = { Text("Assignment title") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { add(title) }, modifier = Modifier.fillMaxWidth()) { Text("Add assignment") }
                }
            }
        }
        items(items) { row -> Surface(color = CheckoutColors.CardSurface, shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(12.dp)) {
                Text(row.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("${row.course} • ${row.status} • Due ${row.due}", color = CheckoutColors.TextSecondary, fontSize = 11.sp)
                Text("Sample submission: student_submission.pdf", color = CheckoutColors.TextSecondary, fontSize = 11.sp)
                OutlinedTextField(grade, onGrade, label = { Text("Grade / feedback") }, modifier = Modifier.fillMaxWidth())
                TextButton(onClick = saveGrade) { Text("Save grade & feedback") }
            }
        } }
    }
}

@Composable
private fun AdminResults(students: List<StudentRow>, export: () -> Unit) {
    var query by remember { mutableStateOf("") }
    SectionTitle("Student Results", "Review performance and missing submissions")
    OutlinedTextField(query, onValueChange = { query = it }, label = { Text("Search students") }, modifier = Modifier.fillMaxWidth())
    Button(onClick = export, modifier = Modifier.fillMaxWidth()) { Text("Export CSV (demo placeholder)") }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(students.filter { it.name.contains(query, true) || it.course.contains(query, true) }) { s ->
            Surface(color = CheckoutColors.CardSurface, shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(s.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(s.course, color = CheckoutColors.TextSecondary, fontSize = 12.sp)
                    Text("Average: ${s.grade}   •   Missing submissions: ${s.missing}", color = CheckoutColors.TealAccent, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Text(title, color = MaterialTheme.colorScheme.onBackground, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    Text(subtitle, color = CheckoutColors.TextSecondary, fontSize = 12.sp)
    Spacer(Modifier.height(10.dp))
}
