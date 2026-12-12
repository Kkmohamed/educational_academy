package com.example.educationalcenter.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CashNavy = AdminColors.Surface
private val CashBg = AdminColors.Background
private val CashGreen = AdminColors.Accent

enum class AppointmentStatus(val label: String, val color: Color) {
    AWAITING("Awaiting Confirmation", AdminColors.Danger),
    CONFIRMED("Confirmed", AdminColors.Success),
    COMPLETED("Completed", AdminColors.Success)
}

data class CashAppointment(
    val id: String,
    val studentName: String,
    val studentId: String,
    val course: String,
    val amount: Int,
    val date: String,
    val time: String,
    val cashReceived: Boolean,
    val status: AppointmentStatus
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashAppointmentsScreen(onBack: () -> Unit = {}) {
    val appointments = remember {
        mutableStateListOf(
            CashAppointment("CASH-2041", "Omar Khaled", "STU-2026-1043", "General Chemistry", 500, "2026-10-29", "12:00 PM", false, AppointmentStatus.AWAITING),
            CashAppointment("CASH-2042", "Mariam Ahmed", "STU-2026-1044", "Biology Fundamentals", 550, "2026-10-29", "02:00 PM", false, AppointmentStatus.CONFIRMED),
            CashAppointment("CASH-2043", "Ziad Zaza", "STU-2026-1042", "Mobile Application Development", 650, "2026-10-30", "11:00 AM", true, AppointmentStatus.CONFIRMED),
            CashAppointment("CASH-2044", "Nour Hassan", "STU-2026-1046", "Physics Essentials", 650, "2026-10-28", "01:00 PM", true, AppointmentStatus.COMPLETED)
        )
    }
    var filter by remember { mutableStateOf<AppointmentStatus?>(null) }
    var filterOpen by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf(appointments.first().id) }

    val visible = appointments.filter { filter == null || it.status == filter }
    val selected = appointments.firstOrNull { it.id == selectedId }

    fun update(a: CashAppointment) {
        val i = appointments.indexOfFirst { it.id == a.id }
        if (i != -1) appointments[i] = a
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(CashBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Column(Modifier.fillMaxWidth().background(CashNavy, RoundedCornerShape(20.dp)).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                Column(Modifier.weight(1f)) {
                    Text("Cash Appointments", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Manage in-center payment visits.", color = Color.White.copy(0.7f), fontSize = 12.sp)
                }
                Icon(Icons.Default.EventAvailable, null, tint = Color.White)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeaderStat("Cash Received", appointments.count { it.cashReceived }, CashGreen, Modifier.weight(1f))
                HeaderStat("Awaiting Confirmation", appointments.count { it.status == AppointmentStatus.AWAITING }, AdminColors.Warning, Modifier.weight(1f))
            }
        }

        // Appointment Requests
        CashCard("Appointment Requests") {
            ExposedDropdownMenuBox(expanded = filterOpen, onExpandedChange = { filterOpen = it }) {
                OutlinedTextField(
                    value = filter?.label ?: "All Appointments", onValueChange = {}, readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(filterOpen) },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = filterOpen, onDismissRequest = { filterOpen = false }) {
                    DropdownMenuItem(text = { Text("All Appointments") }, onClick = { filter = null; filterOpen = false })
                    AppointmentStatus.entries.forEach { s ->
                        DropdownMenuItem(text = { Text(s.label) }, onClick = { filter = s; filterOpen = false })
                    }
                }
            }
            if (visible.isEmpty()) Text("No appointments found.", color = AdminColors.TextSecondary, fontSize = 13.sp)
            visible.forEach { a ->
                AppointmentRow(a, a.id == selectedId) { selectedId = a.id }
            }
        }

        // Appointment Details
        selected?.let { a ->
            var notes by remember(a.id) { mutableStateOf("") }
            CashCard("Appointment Details") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tag(a.id, AdminColors.TextSecondary)
                }
                Column(
                    Modifier.fillMaxWidth().background(AdminColors.Background, RoundedCornerShape(12.dp)).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DetailRow("Student", a.studentName)
                    DetailRow("Student ID", a.studentId)
                    HorizontalDivider()
                    DetailRow("Course", a.course)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Amount Due", fontSize = 12.sp, color = AdminColors.TextSecondary)
                        Text("EGP ${a.amount}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CashGreen)
                    }
                    DetailRow("Appointment Date", a.date)
                    DetailRow("Time", a.time)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Payment", fontSize = 12.sp, color = AdminColors.TextSecondary)
                        if (a.cashReceived) Tag("Received", AdminColors.Success) else Tag("Not Received", AdminColors.Danger)
                    }
                }

                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text("Admin Notes") },
                    placeholder = { Text("Add appointment or payment notes") },
                    minLines = 2, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { update(a.copy(cashReceived = true)) },
                    enabled = !a.cashReceived,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminColors.Accent, contentColor = AdminColors.OnAccent)
                ) { Text("Mark Cash Received") }

                OutlinedButton(
                    onClick = { update(a.copy(status = AppointmentStatus.CONFIRMED)) },
                    enabled = a.status == AppointmentStatus.AWAITING,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Confirm Appointment") }

                // TODO: when completed, also grant the student access to the course
                OutlinedButton(
                    onClick = { update(a.copy(status = AppointmentStatus.COMPLETED)) },
                    enabled = a.cashReceived && a.status == AppointmentStatus.CONFIRMED,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    border = BorderStroke(1.dp, CashGreen)
                ) { Text("Complete & Activate Course", color = CashGreen) }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun HeaderStat(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Column(modifier.background(AdminColors.Field, RoundedCornerShape(12.dp)).padding(12.dp)) {
        Text(label, fontSize = 11.sp, color = AdminColors.TextSecondary)
        Text("$value", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun AppointmentRow(a: CashAppointment, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AdminColors.Surface),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) CashGreen else AdminColors.Border)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Text("EGP ${a.amount}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(a.studentName, fontWeight = FontWeight.Bold)
                Text(a.studentId, fontSize = 11.sp, color = AdminColors.TextSecondary)
                Text(a.course, fontSize = 12.sp, color = AdminColors.TextSecondary)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tag(if (a.cashReceived) "Received" else "Not Received", if (a.cashReceived) AdminColors.Success else AdminColors.TextSecondary)
                    Tag(a.status.label, a.status.color)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${a.date} · ${a.time}", fontSize = 11.sp, color = AdminColors.TextSecondary)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.CalendarToday, null, Modifier.size(12.dp), tint = AdminColors.TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = AdminColors.TextSecondary)
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun Tag(text: String, color: Color) {
    Text(
        text, color = color, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun CashCard(title: String, content: @Composable ColumnScope.() -> Unit) {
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
