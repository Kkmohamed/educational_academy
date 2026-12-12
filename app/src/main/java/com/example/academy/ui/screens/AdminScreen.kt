package com.example.academy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.Payment
import com.example.academy.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Red = Color(0xFFC62828)

@Composable
fun AdminScreen(
    adminName: String = "Admin",
    payments: List<Payment> = emptyList(),
    onApprove: (Payment) -> Unit = {},
    onReject: (Payment) -> Unit = {},
    onSignOut: () -> Unit = {},
    onNavigate: (String) -> Unit = {}
) {
    var tab by remember { mutableStateOf("PENDING") }
    var query by remember { mutableStateOf("") }
    // (الطلب، true / false
    var confirm by remember { mutableStateOf<Pair<Payment, Boolean>?>(null) }

    val tabs = listOf("PENDING", "APPROVED", "REJECTED")
    val shown = payments
        .filter { it.status == tab }
        .filter {
            query.isBlank() ||
                    it.studentName.contains(query, ignoreCase = true) ||
                    it.courseTitle.contains(query, ignoreCase = true) ||
                    it.reference.contains(query, ignoreCase = true)
        }

    Scaffold(
        containerColor = Background,
        bottomBar = { AdminBottomBar(selected = "Payments", onNavigate = onNavigate) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //  Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Navy)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Admin Panel", color = Color.White,
                                fontWeight = FontWeight.Bold, fontSize = 20.sp
                            )
                            Text(
                                "PAYMENT REQUESTS", color = Color(0xFFB8C4D6), fontSize = 10.sp
                            )
                        }
                        IconButton(onClick = onSignOut) {
                            Icon(Icons.Filled.Logout, "Sign out", tint = Color.White)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Signed in as $adminName", color = Color(0xFFB8C4D6), fontSize = 12.sp)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        tabs.forEach { t ->
                            val count = payments.count { it.status == t }
                            val selected = t == tab
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) Teal else NavyCard)
                                    .clickable { tab = t }
                                    .padding(10.dp)
                            ) {
                                Text(
                                    "$count", color = Color.White,
                                    fontSize = 20.sp, fontWeight = FontWeight.Bold
                                )
                                Text(
                                    when (t) {
                                        "PENDING" -> "Pending"
                                        "APPROVED" -> "Approved"
                                        else -> "Rejected"
                                    },
                                    color = if (selected) Color.White else Color(0xFFB8C4D6),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            //  Search
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Search student, course or reference...", color = TextMuted, fontSize = 14.sp)
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(25.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Teal,
                        unfocusedBorderColor = Color(0xFFE2E5EC),
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White
                    )
                )
            }

            //  List
            if (shown.isEmpty()) {
                item {
                    Text(
                        "No payment requests here.",
                        color = TextMuted, fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                    )
                }
            } else {
                items(shown, key = { it.id }) { p ->
                    PaymentCard(
                        p = p,
                        onApprove = { confirm = p to true },
                        onReject = { confirm = p to false }
                    )
                }
            }
        }
    }

    //  Confirm dialog
    confirm?.let { (p, approve) ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(if (approve) "Approve payment?" else "Reject payment?") },
            text = {
                Text(
                    if (approve)
                        "${p.studentName} will get full access to \"${p.courseTitle}\"."
                    else
                        "${p.studentName} will lose access to \"${p.courseTitle}\" if it was active."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (approve) onApprove(p) else onReject(p)
                    confirm = null
                }) {
                    Text(
                        if (approve) "Approve" else "Reject",
                        color = if (approve) Teal else Red
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = null }) { Text("Cancel", color = TextMuted) }
            }
        )
    }
}
@Composable
private fun PaymentCard(p: Payment, onApprove: () -> Unit, onReject: () -> Unit) {
    val isCash = p.method == "Cash at Center"
    val date = if (p.createdAt > 0)
        SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(p.createdAt))
    else ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                p.studentName.ifBlank { "Unknown student" },
                fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark,
                modifier = Modifier.weight(1f)
            )
            Text(
                "EGP ${p.amount}",
                color = Teal, fontWeight = FontWeight.Bold, fontSize = 15.sp
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(p.courseTitle, fontSize = 13.sp, color = TextDark)
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AdminTag(p.method)
            if (isCash && p.queueNumber > 0) AdminTag("Queue #${p.queueNumber}")
        }
        Spacer(Modifier.height(8.dp))

        if (!isCash) {
            Text(
                if (p.reference.isBlank()) "No reference submitted yet"
                else "Reference: ${p.reference}",
                fontSize = 12.sp,
                color = if (p.reference.isBlank()) TextMuted else TextDark,
                fontWeight = if (p.reference.isBlank()) FontWeight.Normal else FontWeight.SemiBold
            )
        }
        if (date.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(date, fontSize = 11.sp, color = TextMuted)
        }

        Spacer(Modifier.height(12.dp))
        when (p.status) {
            "PENDING" -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(21.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) { Text("Approve", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(21.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Red)
                ) { Text("Reject", color = Red, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
            }
            "APPROVED" -> OutlinedButton(
                onClick = onReject,
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(21.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Red)
            ) { Text("Revoke access", color = Red, fontSize = 13.sp) }
            else -> Button(
                onClick = onApprove,
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(21.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal)
            ) { Text("Approve instead", fontSize = 13.sp) }
        }
    }
}

@Composable
fun AdminTag(text: String) {
    Text(
        text,
        fontSize = 11.sp,
        color = Navy,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFEEF0FB))
            .border(1.dp, Color(0xFFE2E5EC), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

//  مشتركة بين شاشات الأدمن
@Composable
fun AdminBottomBar(selected: String, onNavigate: (String) -> Unit) {
    val items = listOf(
        "Payments" to Icons.Filled.Receipt,
        "Courses" to Icons.Filled.MenuBook,
        "Grades" to Icons.Filled.BarChart
    )
    NavigationBar(containerColor = Color.White) {
        items.forEach { (label, icon) ->
            NavigationBarItem(
                selected = label == selected,
                onClick = { onNavigate(label) },
                icon = { Icon(icon, null) },
                label = { Text(label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Teal,
                    selectedTextColor = Teal,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                )
            )
        }
    }
}

@Composable
fun AdminHeader(title: String, subtitle: String, onSignOut: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Navy)
            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(subtitle, color = Color(0xFFB8C4D6), fontSize = 10.sp)
        }
        IconButton(onClick = onSignOut) {
            Icon(Icons.Filled.Logout, "Sign out", tint = Color.White)
        }
    }
}

@Composable
fun AdminField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    keyboard: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        label = { Text(label, fontSize = 12.sp) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal,
            unfocusedBorderColor = Color(0xFFE2E5EC),
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White
        )
    )
}

@Composable
fun AdminChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text,
        fontSize = 12.sp,
        color = if (selected) Color.White else TextDark,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Navy else Color.White)
            .border(1.dp, Color(0xFFE2E5EC), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AdminPreview() {
    AcademyTheme {
        AdminScreen(
            adminName = "Admin",
            payments = listOf(
                Payment(
                    id = "1", studentName = "Ziad Zaza",
                    courseTitle = "Mobile Application Development", amount = 650,
                    method = "InstaPay", status = "PENDING", reference = "TX-99812",
                    createdAt = System.currentTimeMillis()
                ),
                Payment(
                    id = "2", studentName = "Sara Ali",
                    courseTitle = "Physics Essentials", amount = 650,
                    method = "Cash at Center", status = "PENDING", queueNumber = 7,
                    createdAt = System.currentTimeMillis()
                )
            )
        )
    }
}