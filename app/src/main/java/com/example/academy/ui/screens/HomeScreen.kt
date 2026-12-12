package com.example.academy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.Course
import com.example.academy.data.Payment
import com.example.academy.data.sampleCourses
import com.example.academy.ui.theme.*

@Composable
fun HomeScreen(
    studentName: String = "",
    courses: List<Course> = sampleCourses,
    payments: List<Payment> = emptyList(),
    onCourseClick: (Int) -> Unit = {},
    onPaymentClick: (String) -> Unit = {},
    onNavigate: (String) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf("All") }
    val filters = listOf("Mathematics", "Languages", "Technology", "Science", "All")

    val filtered = courses.filter {
        (selected == "All" || it.category == selected) &&
                (query.isBlank() ||
                        it.title.contains(query, ignoreCase = true) ||
                        it.instructor.contains(query, ignoreCase = true))
    }

    // كل كورس يظهر مرة واحدة: الأحدث. وبنخفي المرفوض لو فيه طلب تاني لنفس الكورس.
    val myCourses = payments
        .groupBy { it.courseId }
        .map { (_, list) ->
            list.firstOrNull { it.status == "APPROVED" }
                ?: list.firstOrNull { it.status == "PENDING" }
                ?: list.first()
        }

    val pendingCount = myCourses.count { it.status == "PENDING" }
    val activeCount = myCourses.count { it.status == "APPROVED" }

    Scaffold(
        containerColor = Background,
        bottomBar = { BottomNavBar(selected = "Home", onNavigate = onNavigate) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { HomeHeader(studentName, pendingCount, activeCount) }

            item { SectionTitle("My Courses", "${myCourses.size} courses") }

            if (myCourses.isEmpty()) {
                item {
                    Text(
                        "You haven't enrolled in any course yet. Pick one from Explore Courses below.",
                        fontSize = 12.sp, color = TextMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(14.dp)
                    )
                }
            } else {
                items(myCourses, key = { it.id }) { p ->
                    val course = courses.find { it.id == p.courseId }
                    val meta = course?.let {
                        if (it.pdfs > 0) "${it.lessons} Lessons · ${it.pdfs} PDFs"
                        else "${it.lessons} Lessons"
                    } ?: ""
                    MyCourseCard(
                        title = p.courseTitle,
                        instructor = course?.instructor ?: "",
                        meta = meta,
                        icon = course?.icon ?: Icons.Filled.MenuBook,
                        status = p.status,
                        onClick = { onPaymentClick(p.id) }
                    )
                }
            }

            item { SectionTitle("Explore Courses", "${courses.size} courses") }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Search courses or instructors...", color = TextMuted, fontSize = 14.sp)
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

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    filters.forEach { f ->
                        val isSel = f == selected
                        Text(
                            f,
                            fontSize = 12.sp,
                            color = if (isSel) Color.White else TextDark,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSel) Navy else Color.White)
                                .border(1.dp, Color(0xFFE2E5EC), RoundedCornerShape(20.dp))
                                .clickable { selected = f }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            items(filtered) { course ->
                ExploreCourseCard(course) { onCourseClick(course.id) }
            }

            item { SecureAccessNote() }
        }
    }
}

@Composable
private fun HomeHeader(name: String, pending: Int, active: Int) {
    val initials = name.split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Navy)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFCFF5EE)),
                contentAlignment = Alignment.Center
            ) {
                Text(initials, color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Filled.NotificationsNone, null,
                tint = Color.White, modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("ACADEMY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("STUDENT PORTAL", color = Color(0xFFB8C4D6), fontSize = 9.sp)
            }
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Teal),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.School, null,
                    tint = Color.White, modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Welcome back,", color = Color(0xFFB8C4D6), fontSize = 13.sp)
        Text(
            "$name   ",
            color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold
        )
        Text(
            "Ready to continue learning today?",
            color = Color(0xFFB8C4D6), fontSize = 11.sp
        )

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatBox("Completed", "0", Icons.Filled.CheckCircleOutline, TealLight, Modifier.weight(1f))
            StatBox("Pending Payment", "$pending", Icons.Filled.Schedule, Color(0xFFF5B942), Modifier.weight(1f))
            StatBox("My Courses", "$active", Icons.Filled.MenuBook, TealLight, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatBox(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NavyCard)
            .padding(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
            Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Text(label, color = Color(0xFFB8C4D6), fontSize = 10.sp)
    }
}

@Composable
private fun SectionTitle(title: String, side: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(side, color = Teal, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(title, color = TextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MyCourseCard(
    title: String,
    instructor: String,
    meta: String,
    icon: ImageVector,
    status: String,
    onClick: () -> Unit
) {
    val active = status == "APPROVED"
    val rejected = status == "REJECTED"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
            if (instructor.isNotBlank()) Text(instructor, fontSize = 12.sp, color = TextMuted)
            if (meta.isNotBlank()) Text(meta, fontSize = 11.sp, color = TextMuted)
            Spacer(Modifier.height(6.dp))
            when {
                active -> Text(
                    "Course Active",
                    color = Teal, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                )
                rejected -> Text(
                    "Payment Rejected",
                    color = Color(0xFFC62828),
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFDE7E7))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                else -> {
                    Text(
                        "Pending Confirmation",
                        color = Color(0xFFC2410C),
                        fontSize = 10.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(PendingBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Lessons unlock after payment approval.",
                        fontSize = 10.sp, color = TextMuted
                    )
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    when {
                        active -> Color(0xFFD9F5F1)
                        rejected -> Color(0xFFFDE7E7)
                        else -> Color(0xFFFFF0D6)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, null,
                tint = when {
                    active -> Teal
                    rejected -> Color(0xFFC62828)
                    else -> Color(0xFFB7791F)
                }
            )
        }
    }
}

@Composable
private fun ExploreCourseCard(course: Course, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(course.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
            Text(course.instructor, fontSize = 12.sp, color = TextMuted)
            val meta = if (course.pdfs > 0) "${course.lessons} Lessons · ${course.pdfs} PDFs"
            else "${course.lessons} Lessons"
            Text(meta, fontSize = 11.sp, color = TextMuted)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111111)),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp)
            ) { Text("View Course", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
        }
        Column(horizontalAlignment = Alignment.End) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEEF0FB)),
                contentAlignment = Alignment.Center
            ) { Icon(course.icon, null, tint = Color(0xFF5B6B9A)) }
            Spacer(Modifier.height(16.dp))
            Text(
                "EGP ${course.price}",
                color = Teal, fontWeight = FontWeight.Bold, fontSize = 17.sp
            )
        }
    }
}

@Composable
private fun SecureAccessNote() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.VerifiedUser, null, tint = Teal, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                "Secure Course Access",
                fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark
            )
            Text(
                "Only approved and activated courses can be opened. " +
                        "Payment requests remain locked until the admin confirms receipt.",
                fontSize = 11.sp, color = TextMuted
            )
        }
    }
}

@Composable
fun BottomNavBar(selected: String, onNavigate: (String) -> Unit = {}) {
    val items = listOf(
        "Profile" to Icons.Filled.Person,
        "Grades" to Icons.Filled.BarChart,
        "My Learning" to Icons.Filled.MenuBook,
        "Home" to Icons.Filled.Home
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomePreview() {
    AcademyTheme {
        HomeScreen(
            studentName = "Ziad Zaza",
            payments = listOf(
                Payment(
                    id = "1", courseId = 1, courseTitle = "Mobile Application Development",
                    status = "APPROVED"
                ),
                Payment(
                    id = "2", courseId = 2, courseTitle = "Physics Essentials",
                    status = "PENDING"
                )
            )
        )
    }
}
