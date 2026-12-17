package com.example.academyadminapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF0F766E),
                    secondary = Color(0xFF1E293B),
                    background = Color(0xFFF8FAFC),
                    surface = Color.White
                )
            ) {
                AdminWorkspacePages24To30App()
            }
        }
    }
}

private enum class AdminPage(val pageNumber: Int, val shortTitle: String, val fullTitle: String) {
    P24(24, "P24 Cash", "Page 24 • Cash Appointments"),
    P25(25, "P25 Quiz", "Page 25 • Exams & Quiz Builder"),
    P26(26, "P26 Grades", "Page 26 • Assignments & Grading"),
    P27(27, "P27 Results", "Page 27 • Student Results"),
    P28(28, "P28 Reports", "Page 28 • Reports & Revenue"),
    P29(29, "P29 Settings", "Page 29 • Settings & Payment Setup"),
    P30(30, "P30 Security", "Page 30 • Admin Activity & Security")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWorkspacePages24To30App() {
    var currentPage by remember { mutableStateOf(AdminPage.P24) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = currentPage.fullTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Academy Admin Workspace",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                // شريط للتنقل السريع بين صفحات 24 إلى 30
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE2E8F0))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdminPage.entries.forEach { page ->
                        val selected = page == currentPage
                        FilterChip(
                            selected = selected,
                            onClick = {
                                currentPage = page
                                statusMessage = null
                            },
                            label = { Text(page.shortTitle) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            statusMessage?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF15803D))
                        Text(msg, color = Color(0xFF14532D), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            when (currentPage) {
                AdminPage.P24 -> Page24CashAppointments { statusMessage = it }
                AdminPage.P25 -> Page25QuizBuilder { statusMessage = it }
                AdminPage.P26 -> Page26AssignmentsGrading { statusMessage = it }
                AdminPage.P27 -> Page27StudentResults { statusMessage = it }
                AdminPage.P28 -> Page28ReportsRevenue { statusMessage = it }
                AdminPage.P29 -> Page29SettingsPaymentSetup { statusMessage = it }
                AdminPage.P30 -> Page30ActivitySecurity { statusMessage = it }
            }
        }
    }
}

// ==================== PAGE 24: CASH APPOINTMENTS ====================
@Composable
private fun Page24CashAppointments(onAction: (String) -> Unit) {
    var notes by remember { mutableStateOf("") }
    var paymentStatus by remember { mutableStateOf("Not Received") }
    var appointmentStatus by remember { mutableStateOf("Awaiting Confirmation") }

    SectionCard(title = "Cash Appointments (CASH-2041)") {
        InfoRow("Student", "Omar Khaled (STU-2026-1043)")
        InfoRow("Course", "General Chemistry")
        InfoRow("Amount Due", "EGP 500")
        InfoRow("Date & Time", "2026-10-29 • 12:00 PM")
        InfoRow("Appointment Status", appointmentStatus)
        InfoRow("Payment Status", paymentStatus)
    }

    SectionCard(title = "Admin Notes & Actions") {
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Add appointment or payment notes") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    appointmentStatus = "Confirmed"
                    onAction("Appointment CASH-2041 confirmed.")
                },
                modifier = Modifier.weight(1f)
            ) { Text("Confirm") }

            OutlinedButton(
                onClick = {
                    appointmentStatus = "Rescheduled"
                    onAction("Appointment rescheduled.")
                },
                modifier = Modifier.weight(1f)
            ) { Text("Reschedule") }

            OutlinedButton(
                onClick = {
                    appointmentStatus = "Declined"
                    onAction("Appointment declined.")
                },
                modifier = Modifier.weight(1f)
            ) { Text("Decline") }
        }

        Button(
            onClick = {
                paymentStatus = "Received"
                appointmentStatus = "Completed"
                onAction("Cash payment recorded (EGP 500 received).")
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D))
        ) {
            Text("Mark Cash Received")
        }
    }
}

// ==================== PAGE 25: EXAMS & QUIZ BUILDER ====================
@Composable
private fun Page25QuizBuilder(onAction: (String) -> Unit) {
    var quizTitle by remember { mutableStateOf("UI/UX Basics Quiz") }
    var duration by remember { mutableStateOf("20") }
    var passingScore by remember { mutableStateOf("70") }
    var questionText by remember {
        mutableStateOf("Which principle helps make a mobile app easier to use?")
    }
    var selectedOption by remember { mutableStateOf(0) }
    var shuffleQuestions by remember { mutableStateOf(true) }
    var blockScreenshots by remember { mutableStateOf(true) }
    var logAppLeaving by remember { mutableStateOf(true) }

    val options = listOf(
        "A. Clear and consistent navigation",
        "B. Using as many colors as possible",
        "C. Hiding important buttons",
        "D. Making every screen different"
    )

    SectionCard(title = "1 & 2. Quiz Info & Schedule") {
        OutlinedTextField(
            value = quizTitle,
            onValueChange = { quizTitle = it },
            label = { Text("Quiz Title") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it },
                label = { Text("Duration (min)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = passingScore,
                onValueChange = { passingScore = it },
                label = { Text("Passing (%)") },
                modifier = Modifier.weight(1f)
            )
        }
        SwitchRow("Shuffle questions", shuffleQuestions) { shuffleQuestions = it }
    }

    SectionCard(title = "3. Question Builder (Multiple Choice)") {
        OutlinedTextField(
            value = questionText,
            onValueChange = { questionText = it },
            label = { Text("Question 1 Text") },
            modifier = Modifier.fillMaxWidth()
        )
        options.forEachIndexed { index, optionLabel ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedOption = index }
                    .padding(vertical = 2.dp)
            ) {
                RadioButton(
                    selected = selectedOption == index,
                    onClick = { selectedOption = index }
                )
                Text(optionLabel, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text(
            text = "Results Release: After Quiz Closes",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }

    SectionCard(title = "5 & 6. Exam Security & Publish") {
        SwitchRow("Block screenshots & screen recording", blockScreenshots) { blockScreenshots = it }
        SwitchRow("Log app leaving / backgrounding", logAppLeaving) { logAppLeaving = it }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onAction("Saved draft for '$quizTitle'.") },
                modifier = Modifier.weight(1f)
            ) { Text("Save Draft") }

            Button(
                onClick = { onAction("Published '$quizTitle' ($duration min, pass $passingScore%).") },
                modifier = Modifier.weight(1f)
            ) { Text("Publish Quiz") }
        }
    }
}

// ==================== PAGE 26: ASSIGNMENTS & GRADING ====================
@Composable
private fun Page26AssignmentsGrading(onAction: (String) -> Unit) {
    var grade by remember { mutableStateOf("18") }
    var feedback by remember {
        mutableStateOf("Good structure and clear layout. Improve input validation and add error messages.")
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatBox("Assignments", "12", Modifier.weight(1f))
        StatBox("To Review", "8", Modifier.weight(1f))
        StatBox("Graded", "34", Modifier.weight(1f))
    }

    SectionCard(title = "Review Submission • Ziad Zaza (STU-2026-1042)") {
        InfoRow("Task", "Build a Login Screen")
        InfoRow("Submitted", "Nov 1, 2026")
        InfoRow("Attachment", "login_screen_submission.pdf")

        OutlinedTextField(
            value = grade,
            onValueChange = { grade = it },
            label = { Text("Grade (out of 20)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = feedback,
            onValueChange = { feedback = it },
            label = { Text("Instructor Feedback") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onAction("Saved grade $grade/20 for Ziad Zaza.") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Grade & Feedback")
        }
    }
}

// ==================== PAGE 27: STUDENT RESULTS ====================
@Composable
private fun Page27StudentResults(onAction: (String) -> Unit) {
    var publishResult by remember { mutableStateOf(true) }
    var instructorNote by remember {
        mutableStateOf("Good progress. Review the API integration lesson and practice more before the final exam.")
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatBox("Pass Rate", "84%", Modifier.weight(1f))
        StatBox("Avg Score", "82.4%", Modifier.weight(1f))
        StatBox("Overall", "86%", Modifier.weight(1f))
    }

    SectionCard(title = "Student Performance Details") {
        InfoRow("Student", "Ziad Zaza (STU-2026-1042)")
        InfoRow("Course", "Mobile Application Development")
        InfoRow("Assignments / Quiz Avg", "90% / 80%")
        InfoRow("Quiz Score", "80/100 (Passed)")

        OutlinedTextField(
            value = instructorNote,
            onValueChange = { instructorNote = it },
            label = { Text("Instructor Feedback") },
            modifier = Modifier.fillMaxWidth()
        )
        SwitchRow("Publish this result to the student", publishResult) { publishResult = it }
        Button(
            onClick = {
                val pubText = if (publishResult) "Published" else "Saved as draft"
                onAction("Student result $pubText (86%).")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Result & Feedback")
        }
    }
}

// ==================== PAGE 28: REPORTS & REVENUE ====================
@Composable
private fun Page28ReportsRevenue(onAction: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatBox("Confirmed Rev", "EGP 48,650", Modifier.weight(1f))
        StatBox("Pending Pay", "EGP 1,150", Modifier.weight(1f))
        StatBox("Orders", "94", Modifier.weight(1f))
    }

    SectionCard(title = "Revenue by Payment Method") {
        InfoRow("InstaPay", "46% (EGP 22,400)")
        InfoRow("Vodafone Cash", "33% (EGP 16,000)")
        InfoRow("Cash at Center", "21% (EGP 10,250)")
    }

    SectionCard(title = "Recent Payment Transactions & Export") {
        InfoRow("PAY-1042 • Ziad Zaza", "EGP 650 • InstaPay • Pending")
        InfoRow("PAY-1043 • Omar Khaled", "EGP 500 • Vodafone Cash • Confirmed")
        InfoRow("PAY-1038 • Mariam Ahmed", "EGP 550 • Cash • Confirmed")

        Button(
            onClick = { onAction("Revenue Summary report prepared for export.") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Prepare Report Export")
        }
    }
}

// ==================== PAGE 29: SETTINGS & PAYMENT SETUP ====================
@Composable
private fun Page29SettingsPaymentSetup(onAction: (String) -> Unit) {
    var centerName by remember { mutableStateOf("Future Academy") }
    var phone by remember { mutableStateOf("01000000000") }
    var email by remember { mutableStateOf("admin@futureacademy.example") }
    var instaPayEnabled by remember { mutableStateOf(true) }
    var vodafoneCashEnabled by remember { mutableStateOf(true) }
    var cashAtCenterEnabled by remember { mutableStateOf(true) }
    var adminApprovalRequired by remember { mutableStateOf(true) }
    var twoFactorAuth by remember { mutableStateOf(true) }

    SectionCard(title = "Center Profile") {
        OutlinedTextField(
            value = centerName,
            onValueChange = { centerName = it },
            label = { Text("Center Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Contact Phone") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Admin Email") },
            modifier = Modifier.fillMaxWidth()
        )
        InfoRow("Location & Currency", "Damietta, Egypt • EGP")
    }

    SectionCard(title = "Payment Methods & Security") {
        SwitchRow("InstaPay", instaPayEnabled) { instaPayEnabled = it }
        SwitchRow("Vodafone Cash", vodafoneCashEnabled) { vodafoneCashEnabled = it }
        SwitchRow("Cash at Center", cashAtCenterEnabled) { cashAtCenterEnabled = it }
        SwitchRow("Admin Approval Required", adminApprovalRequired) { adminApprovalRequired = it }
        SwitchRow("Two-Factor Authentication (2FA)", twoFactorAuth) { twoFactorAuth = it }

        Button(
            onClick = { onAction("Settings saved for $centerName.") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Settings")
        }
    }
}

// ==================== PAGE 30: ADMIN ACTIVITY & SECURITY ====================
@Composable
private fun Page30ActivitySecurity(onAction: (String) -> Unit) {
    var enforce2FA by remember { mutableStateOf(true) }
    var logPayments by remember { mutableStateOf(true) }
    var logGrades by remember { mutableStateOf(true) }

    val logs = listOf(
        Triple("LOG-5021", "Payment marked as confirmed • PAY-1038", "Today, 10:42 AM"),
        Triple("LOG-5020", "Admin login successful • Center Admin", "Today, 10:18 AM"),
        Triple("LOG-5019", "Quiz settings updated • UI/UX Basics Quiz", "Today, 9:56 AM"),
        Triple("LOG-5018", "Grade updated • STU-2026-1042", "Today, 9:32 AM"),
        Triple("LOG-5017", "Failed login attempt • Unknown account", "Today, 8:47 AM")
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatBox("Activity Events", "128", Modifier.weight(1f))
        StatBox("Security Alerts", "3", Modifier.weight(1f))
        StatBox("Session Timeout", "30 min", Modifier.weight(1f))
    }

    SectionCard(title = "Recent Activity Log") {
        logs.forEach { (id, desc, time) ->
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text("$id • $desc", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(time, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            HorizontalDivider()
        }
    }

    SectionCard(title = "Security & Audit Policies") {
        SwitchRow("Two-Factor Authentication", enforce2FA) { enforce2FA = it }
        SwitchRow("Log Payment Verification", logPayments) { logPayments = it }
        SwitchRow("Log Grade Changes", logGrades) { logGrades = it }

        Button(
            onClick = { onAction("Security & audit policies saved.") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Security Settings")
        }
    }
}

// ==================== REUSABLE UI HELPERS ====================
@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}