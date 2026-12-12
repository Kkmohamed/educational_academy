package com.example.educationalcenter.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LessonNavy = AdminColors.Surface
private val LessonBg = AdminColors.Background
private val LessonGreen = AdminColors.Accent

enum class LessonType { VIDEO, PDF }
enum class LessonStatus(val label: String, val color: Color) {
    PUBLISHED("Published", AdminColors.Success),
    SCHEDULED("Scheduled", AdminColors.Warning),
    DRAFT("Draft", AdminColors.TextSecondary)
}

data class LessonItem(
    val id: Int,
    val title: String,
    val type: LessonType,
    val meta: String,
    val status: LessonStatus
)

@Composable
fun LessonsPdfManagerScreen(
    onBack: () -> Unit = {},
    onNext: () -> Unit = {}          // "Next: Manage Students"
) {
    val courses = listOf("Mobile Application Development", "Biology Fundamentals", "General Chemistry", "Physics Essentials")
    val accessOptions = listOf("After Course Activation", "Free Preview", "Scheduled Release")

    var course by remember { mutableStateOf(courses[0]) }
    val items = remember {
        mutableStateListOf(
            LessonItem(1, "Introduction to Mobile Development", LessonType.VIDEO, "Video · 12:40", LessonStatus.PUBLISHED),
            LessonItem(2, "UI/UX Design Fundamentals", LessonType.VIDEO, "Video · 18:25", LessonStatus.PUBLISHED),
            LessonItem(3, "Building Your First App Screen", LessonType.VIDEO, "Video · 22:10", LessonStatus.SCHEDULED),
            LessonItem(4, "Mobile Development Notes.pdf", LessonType.PDF, "PDF · PDF document", LessonStatus.PUBLISHED)
        )
    }
    var nextId by remember { mutableIntStateOf(5) }

    var type by remember { mutableStateOf(LessonType.VIDEO) }
    var title by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("") }
    var access by remember { mutableStateOf(accessOptions[0]) }
    var titleError by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<LessonItem?>(null) }

    fun move(i: Int, delta: Int) {
        val j = i + delta
        if (j in items.indices) {
            val tmp = items[i]; items[i] = items[j]; items[j] = tmp
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(LessonBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Column(
            Modifier.fillMaxWidth().background(LessonNavy, RoundedCornerShape(20.dp)).padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                Column(Modifier.weight(1f)) {
                    Text("Lessons & PDF Manager", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Upload, organize and schedule course content.", color = Color.White.copy(0.7f), fontSize = 12.sp)
                }
                Icon(Icons.Default.FolderOpen, null, tint = Color.White)
            }
            Spacer(Modifier.height(10.dp))
            LessonDropdown("Selected Course", course, courses, { course = it }, white = true)
            Text(
                "24 lessons · 8 PDF materials planned",
                color = Color.White.copy(0.7f), fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp)
            )
        }

        // Stats
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MiniStat(Icons.Default.Schedule, items.count { it.status == LessonStatus.SCHEDULED }, "Scheduled", Modifier.weight(1f))
            MiniStat(Icons.Default.Description, items.count { it.type == LessonType.PDF }, "PDF files", Modifier.weight(1f))
            MiniStat(Icons.Default.Videocam, items.count { it.type == LessonType.VIDEO }, "Video lessons", Modifier.weight(1f))
        }

        // Add New Content
        LessonCard("Add New Content") {
            Text("Content Type", fontSize = 12.sp, color = AdminColors.TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LessonRadio("Video Lesson", type == LessonType.VIDEO) { type = LessonType.VIDEO }
                LessonRadio("PDF Material", type == LessonType.PDF) { type = LessonType.PDF }
            }
            OutlinedTextField(
                value = title, onValueChange = { title = it; titleError = false },
                label = { Text("Lesson Title") }, isError = titleError,
                singleLine = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()
            )

            // Dashed upload area
            val dashColor = LessonGreen.copy(alpha = 0.5f)
            Column(
                Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawRoundRect(
                            color = dashColor,
                            cornerRadius = CornerRadius(16.dp.toPx()),
                            style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
                        )
                    }
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.CloudUpload, null, tint = LessonGreen)
                Text(if (type == LessonType.VIDEO) "Upload Video File" else "Upload PDF File", fontWeight = FontWeight.Bold)
                Text(
                    if (type == LessonType.VIDEO) "MP4 recommended · Video stored in protected platform storage"
                    else "PDF only · Document stored in protected platform storage",
                    fontSize = 11.sp, color = AdminColors.TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = fileName, onValueChange = { fileName = it },
                    placeholder = { Text("Enter uploaded filename (mockup)", fontSize = 12.sp) },
                    singleLine = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()
                )
                // TODO: replace with a real file picker (ActivityResultContracts.GetContent)
            }

            HorizontalDivider()
            Text("Access & Release Settings", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            LessonDropdown("Who Can Access This Content?", access, accessOptions, { access = it })
            Text(
                "Paid course content remains locked until an administrator confirms payment and activates enrollment.",
                fontSize = 11.sp, color = AdminColors.TextSecondary
            )
            Button(
                onClick = {
                    if (title.isBlank()) { titleError = true; return@Button }
                    items.add(
                        LessonItem(
                            id = nextId++,
                            title = title.trim(),
                            type = type,
                            meta = if (type == LessonType.VIDEO) "Video" else "PDF · PDF document",
                            status = if (access == "Scheduled Release") LessonStatus.SCHEDULED else LessonStatus.PUBLISHED
                        )
                    )
                    title = ""; fileName = ""
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Accent, contentColor = AdminColors.OnAccent)
            ) { Text("Add Content to List") }
        }

        // Course Content list
        LessonCard("Course Content") {
            Text("${items.size} items", fontSize = 11.sp, color = AdminColors.TextSecondary)
            Text("Use the arrows to reorder lessons. Changes here are local to the prototype.", fontSize = 11.sp, color = AdminColors.TextSecondary)
            items.forEachIndexed { index, item ->
                LessonRow(
                    index = index, item = item, isFirst = index == 0, isLast = index == items.lastIndex,
                    onUp = { move(index, -1) },
                    onDown = { move(index, 1) },
                    onTogglePublish = {
                        items[index] = item.copy(
                            status = if (item.status == LessonStatus.PUBLISHED) LessonStatus.DRAFT else LessonStatus.PUBLISHED
                        )
                    },
                    onRemove = { items.removeAt(index) },
                    onEdit = { editing = item }
                )
            }
        }

        // Content Protection
        Column(
            Modifier.fillMaxWidth().background(AdminColors.Accent.copy(alpha = 0.12f), RoundedCornerShape(14.dp)).padding(14.dp)
        ) {
            Text("Content Protection", fontWeight = FontWeight.Bold, color = AdminColors.Accent, fontSize = 13.sp)
            Text(
                "Videos and PDFs should be delivered through authenticated access checks. Android screenshot restrictions can help protect video playback, but no system can guarantee that content cannot be copied or recorded externally.",
                fontSize = 11.sp, color = AdminColors.TextSecondary
            )
        }

        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Accent, contentColor = AdminColors.OnAccent)
        ) {
            Text("Next: Manage Students")
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(18.dp))
        }
        Spacer(Modifier.height(24.dp))
    }

    // Edit dialog
    editing?.let { current ->
        var newTitle by remember(current.id) { mutableStateOf(current.title) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Edit title") },
            text = { OutlinedTextField(newTitle, { newTitle = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    val i = items.indexOfFirst { it.id == current.id }
                    if (i != -1 && newTitle.isNotBlank()) items[i] = items[i].copy(title = newTitle.trim())
                    editing = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun LessonRow(
    index: Int, item: LessonItem, isFirst: Boolean, isLast: Boolean,
    onUp: () -> Unit, onDown: () -> Unit, onTogglePublish: () -> Unit,
    onRemove: () -> Unit, onEdit: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, AdminColors.Border, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column {
                IconButton(onClick = onUp, enabled = !isFirst, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.KeyboardArrowUp, "Move up")
                }
                IconButton(onClick = onDown, enabled = !isLast, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.KeyboardArrowDown, "Move down")
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("${index + 1}. ${item.title}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(item.meta, fontSize = 11.sp, color = AdminColors.TextSecondary)
                Pill(item.status.label, item.status.color)
            }
            Box(
                Modifier.size(34.dp).background(AdminColors.Accent.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (item.type == LessonType.VIDEO) Icons.Default.PlayArrow else Icons.Default.Description,
                    null, tint = LessonGreen, modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onTogglePublish,
                colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Accent, contentColor = AdminColors.OnAccent),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
            ) { Text(if (item.status == LessonStatus.PUBLISHED) "Unpublish" else "Publish", fontSize = 12.sp) }
            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = onRemove,
                border = BorderStroke(1.dp, AdminColors.Danger),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) { Text("Remove", color = AdminColors.Danger, fontSize = 12.sp) }
            Spacer(Modifier.width(6.dp))
            OutlinedButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                Text("Edit", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MiniStat(icon: ImageVector, value: Int, label: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = AdminColors.Surface)) {
        Column(Modifier.padding(12.dp)) {
            Icon(icon, null, tint = LessonGreen, modifier = Modifier.size(18.dp))
            Text("$value", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 11.sp, color = AdminColors.TextSecondary)
        }
    }
}

@Composable
private fun LessonCard(title: String, content: @Composable ColumnScope.() -> Unit) {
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
private fun LessonRadio(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.clickable { onClick() }, verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label, fontSize = 14.sp)
    }
}

@Composable
private fun Pill(text: String, color: Color) {
    Text(
        text, color = color, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .padding(top = 4.dp)
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LessonDropdown(
    label: String, value: String, options: List<String>,
    onSelect: (String) -> Unit, white: Boolean = false
) {
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = open, onExpandedChange = { open = it }) {
        OutlinedTextField(
            value = value, onValueChange = {}, readOnly = true, label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(open) },
            shape = RoundedCornerShape(24.dp),
            colors = if (white) OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AdminColors.Field, unfocusedContainerColor = AdminColors.Field
            ) else OutlinedTextFieldDefaults.colors(),
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { o ->
                DropdownMenuItem(text = { Text(o) }, onClick = { onSelect(o); open = false })
            }
        }
    }
}