package com.example.educationalcenter.ui.screens.admin


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.PaymentStatus
import com.example.educationalcenter.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AdminViewModel,
    onNavigateToPayments: () -> Unit,
    onNavigateToCourses: () -> Unit,
    onNavigateToStudents: () -> Unit,
    onNavigateToCash: () -> Unit
) {
    val pendingPayments = viewModel.paymentRequests.filter { it.status == PaymentStatus.PENDING }

    Scaffold(
        containerColor = AdminColors.Background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AdminColors.Background),
                title = {
                    Column {
                        Text("ADMIN CONTROL CENTER", fontSize = 11.sp, color = AdminColors.Accent, fontWeight = FontWeight.Bold)
                        Text("Welcome back, Admin", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AdminColors.TextPrimary)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Total Revenue card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AdminColors.Surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("TOTAL REVENUE", color = AdminColors.TextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "EGP ${String.format("%,.0f", viewModel.totalRevenue)}",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatMiniItem("Total Students", "${viewModel.totalStudents}")
                            StatMiniItem("Active Courses", "${viewModel.activeCoursesCount}")
                            StatMiniItem("Pending", "${pendingPayments.size}")
                        }
                    }
                }
            }

            // 2. Quick Actions
            item {
                Text("Quick Actions", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AdminColors.TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        title = "Verify Payments",
                        subtitle = "${pendingPayments.size} awaiting",
                        icon = Icons.Default.Payment,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToPayments
                    )
                    QuickActionCard(
                        title = "Manage Courses",
                        subtitle = "Create & edit",
                        icon = Icons.Default.MenuBook,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToCourses
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        title = "Manage Students",
                        subtitle = "Accounts & access",
                        icon = Icons.Default.People,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToStudents
                    )
                    QuickActionCard(
                        title = "Create Exam",
                        subtitle = "Quizzes & tests",
                        icon = Icons.Default.Quiz,
                        modifier = Modifier.weight(1f),
                        onClick = { /* Navigate to Exams */ }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        title = "Cash Appointments",
                        subtitle = "In-center payments",
                        icon = Icons.Default.EventAvailable,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToCash
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            // 3. Needs Action
            if (pendingPayments.isNotEmpty()) {
                item {
                    val urgentPayment = pendingPayments.first()
                    Text("Needs Action", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AdminColors.TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = AdminColors.Warning.copy(alpha = 0.12f)),
                        border = BorderStroke(1.dp, AdminColors.Warning.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Pending Payment Review", color = AdminColors.Warning, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(urgentPayment.requestId, color = AdminColors.TextSecondary, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(urgentPayment.studentName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AdminColors.TextPrimary)
                            Text("Course: ${urgentPayment.courseTitle}", fontSize = 14.sp, color = AdminColors.TextSecondary)
                            Text("ID: ${urgentPayment.studentId}", fontSize = 12.sp, color = AdminColors.TextSecondary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "EGP ${urgentPayment.amountEgp.toInt()} • ${urgentPayment.paymentMethod}",
                                    fontWeight = FontWeight.Bold,
                                    color = AdminColors.TextPrimary
                                )
                                Button(
                                    onClick = onNavigateToPayments,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AdminColors.Warning,
                                        contentColor = Color.Black
                                    )
                                ) {
                                    Text("Review Payment")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatMiniItem(label: String, value: String) {
    Column {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = AdminColors.TextSecondary, fontSize = 12.sp)
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AdminColors.Surface),
        border = BorderStroke(1.dp, AdminColors.Border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = title, tint = AdminColors.Accent)
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AdminColors.TextPrimary)
            Text(subtitle, color = AdminColors.TextSecondary, fontSize = 12.sp)
        }
    }
}
