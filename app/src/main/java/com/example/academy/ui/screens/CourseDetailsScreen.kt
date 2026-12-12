package com.example.academy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.ui.theme.*
import androidx.compose.foundation.clickable
@Composable
fun CourseDetailsScreen(
    title: String = "Mobile Application Development",
    instructor: String = "Dr. Donia Samir",
    price: Int = 650,
    lessons: Int = 24,
    pdfs: Int = 8,
    onBack: () -> Unit = {},
    onEnroll: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf("Overview") }
    val tabs = listOf("Requirements", "Curriculum", "Overview")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Navy)
                .padding(14.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.BookmarkBorder, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Text("COURSE DETAILS", color = Color(0xFFB8C4D6), fontSize = 11.sp)
                Icon(
                    Icons.Filled.ArrowForward, null, tint = Color.White,
                    modifier = Modifier.size(20.dp).clickable { onBack() }
                )
            }
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyCard)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.PhoneAndroid, null, tint = TealLight)
                Spacer(Modifier.height(6.dp))
                Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Text("Learn to build modern mobile applications from scratch.", color = Color(0xFFB8C4D6), fontSize = 11.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFCFF5EE)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Person, null, tint = Teal, modifier = Modifier.size(20.dp)) }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(instructor, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Course Instructor", color = Color(0xFFB8C4D6), fontSize = 10.sp)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("EGP $price", color = TealLight, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("Course Price", color = Color(0xFFB8C4D6), fontSize = 10.sp)
                }
            }
        }

        // Stats
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoBox("Quizzes", "Assessments", Icons.Filled.Assignment, Modifier.weight(1f), isText = true)
            InfoBox("$pdfs", "PDFs", Icons.Filled.Description, Modifier.weight(1f))
            InfoBox("$lessons", "Lessons", Icons.Filled.PlayCircle, Modifier.weight(1f))
        }

        // Tabs + content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                tabs.forEach { t ->
                    val sel = t == selectedTab
                    Text(
                        t,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) Navy else Color(0xFFF1F3FA))
                            .clickable { selectedTab = t }
                            .padding(vertical = 9.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        color = if (sel) Color.White else TextDark
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            when (selectedTab) {
                "Overview" -> OverviewContent()
                "Curriculum" -> SimpleText("Curriculum will appear here.")
                else -> SimpleText("Requirements will appear here.")
            }
        }

        // Secure access + enroll
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(14.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text("Secure Course Access", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                    Text(
                        "Videos, PDFs and assessments unlock only after the admin confirms your payment.",
                        fontSize = 11.sp, color = TextMuted, textAlign = TextAlign.End
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.VerifiedUser, null, tint = Teal, modifier = Modifier.size(20.dp))
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color(0xFFE2E5EC))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onEnroll,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111111))
                ) { Text("Enroll & Purchase", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                Column(horizontalAlignment = Alignment.End) {
                    Text("One-time course price", fontSize = 10.sp, color = TextMuted)
                    Text("EGP $price", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }
        }
    }
}

@Composable
private fun InfoBox(value: String, label: String, icon: ImageVector, modifier: Modifier, isText: Boolean = false) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = Teal, modifier = Modifier.size(16.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = if (isText) 15.sp else 18.sp, color = TextDark)
        Text(label, fontSize = 10.sp, color = TextMuted)
    }
}

@Composable
private fun OverviewContent() {
    val points = listOf(
        "Mobile app development fundamentals",
        "UI/UX design principles",
        "Building screens and navigation",
        "Working with APIs and databases",
        "Testing and completing a final project"
    )
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
        Text("About This Course", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
        Spacer(Modifier.height(6.dp))
        Text(
            "Learn how to plan, design and develop mobile applications through practical lessons and projects. Explore user-friendly interfaces, app navigation, APIs, databases and testing.",
            fontSize = 12.sp, color = TextMuted, textAlign = TextAlign.End
        )
        Spacer(Modifier.height(12.dp))
        Text("What You'll Learn", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
        Spacer(Modifier.height(6.dp))
        points.forEach {
            Row(
                Modifier.padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(it, fontSize = 12.sp, color = TextMuted)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Filled.CheckCircleOutline, null, tint = Teal, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun SimpleText(text: String) {
    Text(text, fontSize = 12.sp, color = TextMuted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CourseDetailsPreview() {
    AcademyTheme { CourseDetailsScreen() }
}
