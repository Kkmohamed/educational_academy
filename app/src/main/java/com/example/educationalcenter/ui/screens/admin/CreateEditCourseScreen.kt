package com.example.educationalcenter.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FormNavy = AdminColors.Surface
private val FormBg = AdminColors.Background

enum class EnrollmentStatus(val label: String) {
    AVAILABLE_NOW("Available Now"),
    SCHEDULED("Scheduled Opening"),
    CLOSED("Closed to New Enrollments")
}

enum class ReleasePolicy(val label: String) {
    ALL_AT_ONCE("Release all lessons at once after activation"),
    SCHEDULED("Release lessons according to a schedule")
}

data class CourseFormData(
    val name: String = "",
    val instructor: String = "",
    val description: String = "",
    val category: String = "Technology",
    val price: String = "",
    val pdfCount: String = "0",
    val lessonCount: String = "0",
    val enrollment: EnrollmentStatus = EnrollmentStatus.AVAILABLE_NOW,
    val releasePolicy: ReleasePolicy = ReleasePolicy.ALL_AT_ONCE,
    val published: Boolean = false
)

private val categories = listOf("Technology", "Science", "Math", "Languages", "Business", "Other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditCourseScreen(
    initial: CourseFormData = CourseFormData(),   // مرّر بيانات الكورس لو Edit
    onBack: () -> Unit = {},
    onUploadContent: () -> Unit = {},             // يفتح شاشة رفع الدروس والـ PDF
    onSave: (CourseFormData) -> Unit = {}
) {
    var form by remember { mutableStateOf(initial) }
    var submitted by remember { mutableStateOf(false) }
    var categoryOpen by remember { mutableStateOf(false) }

    val nameErr = submitted && form.name.isBlank()
    val instructorErr = submitted && form.instructor.isBlank()
    val descErr = submitted && form.description.isBlank()
    val priceErr = submitted && form.price.isBlank()

    Column(
        Modifier
            .fillMaxSize()
            .background(FormBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            Modifier
                .fillMaxWidth()
                .background(FormNavy, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
            }
            Column {
                Text("Create / Edit Course", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Set up course details and student access.", color = Color.White.copy(0.7f), fontSize = 12.sp)
            }
        }

        // Basic Information
        SectionCard("Basic Information") {
            OutlinedTextField(
                value = form.name, onValueChange = { form = form.copy(name = it) },
                label = { Text("Course Name *") }, isError = nameErr,
                singleLine = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.instructor, onValueChange = { form = form.copy(instructor = it) },
                label = { Text("Instructor Name *") }, isError = instructorErr,
                singleLine = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.description, onValueChange = { form = form.copy(description = it) },
                label = { Text("Course Description *") }, isError = descErr,
                minLines = 3, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()
            )
            ExposedDropdownMenuBox(expanded = categoryOpen, onExpandedChange = { categoryOpen = it }) {
                OutlinedTextField(
                    value = form.category, onValueChange = {}, readOnly = true,
                    label = { Text("Course Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryOpen) },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = categoryOpen, onDismissRequest = { categoryOpen = false }) {
                    categories.forEach { c ->
                        DropdownMenuItem(text = { Text(c) }, onClick = {
                            form = form.copy(category = c); categoryOpen = false
                        })
                    }
                }
            }
        }

        // Pricing & Content
        SectionCard("Pricing & Content") {
            OutlinedTextField(
                value = form.price,
                onValueChange = { form = form.copy(price = it.filter(Char::isDigit)) },
                label = { Text("Course Price (EGP) *") }, isError = priceErr,
                supportingText = { Text("The student must have a verified payment before paid content is unlocked.", fontSize = 11.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.pdfCount,
                    onValueChange = { form = form.copy(pdfCount = it.filter(Char::isDigit)) },
                    label = { Text("PDF Materials") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = form.lessonCount,
                    onValueChange = { form = form.copy(lessonCount = it.filter(Char::isDigit)) },
                    label = { Text("Number of Lessons") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.weight(1f)
                )
            }
            // Upload card
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(AdminColors.Accent.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                    .clickable { onUploadContent() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.CloudUpload, null, tint = AdminColors.Accent)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Upload Lessons & PDFs", fontWeight = FontWeight.Bold, color = AdminColors.Accent)
                    Text("Manage videos, documents and lesson order", fontSize = 11.sp, color = AdminColors.TextSecondary)
                }
            }
        }

        // Enrollment & Availability
        SectionCard("Enrollment & Availability") {
            Text("Enrollment Status", fontSize = 12.sp, color = AdminColors.TextSecondary)
            EnrollmentStatus.entries.forEach { s ->
                RadioRow(s.label, form.enrollment == s) { form = form.copy(enrollment = s) }
            }
            HorizontalDivider(Modifier.padding(vertical = 6.dp))
            Text("Lesson Release Policy", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            ReleasePolicy.entries.forEach { p ->
                RadioRow(p.label, form.releasePolicy == p) { form = form.copy(releasePolicy = p) }
            }
            Text(
                "The course can be published while individual lessons remain locked until their release date.",
                fontSize = 11.sp, color = AdminColors.TextSecondary
            )
        }

        // Publishing
        SectionCard("Publishing") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = form.published, onCheckedChange = { form = form.copy(published = it) })
                Spacer(Modifier.width(10.dp))
                Text("Publish this course after saving", modifier = Modifier.weight(1f))
            }
            Text(
                "When unpublished, the course is not shown in the catalog. Existing enrollment and payment records must be retained.",
                fontSize = 11.sp, color = AdminColors.TextSecondary
            )

            // Course Preview
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(AdminColors.Field, RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Text("COURSE PREVIEW", fontSize = 10.sp, color = AdminColors.TextSecondary)
                Spacer(Modifier.height(6.dp))
                Text(form.name.ifBlank { "Course name" }, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(form.instructor.ifBlank { "Instructor" }, fontSize = 12.sp, color = AdminColors.TextSecondary)
                Text(
                    "${form.lessonCount.ifBlank { "0" }} lessons · EGP ${form.price.ifBlank { "0" }}",
                    fontSize = 12.sp, color = AdminColors.TextSecondary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (form.published) "Published" else "Draft",
                    fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    color = if (form.published) AdminColors.Success else AdminColors.Warning
                )
            }
        }

        // Save
        Button(
            onClick = {
                submitted = true
                if (form.name.isNotBlank() && form.instructor.isNotBlank() &&
                    form.description.isNotBlank() && form.price.isNotBlank()
                ) onSave(form)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Accent, contentColor = AdminColors.OnAccent)
        ) { Text("Save Course") }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            border = BorderStroke(1.dp, AdminColors.Border)
        ) { Text("Cancel") }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AdminColors.Surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onSelect() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Text(label, fontSize = 14.sp)
    }
}
