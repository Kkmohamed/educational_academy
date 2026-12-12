package com.example.academy.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.google.firebase.firestore.Exclude

enum class PaymentStatus { PENDING, APPROVED, REJECTED }

val courseCategories = listOf("Mathematics", "Languages", "Technology", "Science")

fun iconFor(category: String): ImageVector = when (category) {
    "Mathematics" -> Icons.Filled.Calculate
    "Languages" -> Icons.Filled.Translate
    "Science" -> Icons.Filled.Science
    else -> Icons.Filled.PhoneAndroid
}

data class Student(
    val id: String = "",
    val fullName: String = "",
    val username: String = "",
    val phone: String = "",
    val role: String = "student"
) {
    @get:Exclude
    val isAdmin: Boolean get() = role.equals("admin", ignoreCase = true)
}

/** الكورس زي ما الشاشات بتستخدمه (فيه أيقونة). */
data class Course(
    val id: Int,
    val title: String,
    val instructor: String,
    val lessons: Int,
    val pdfs: Int,
    val price: Int,
    val category: String,
    val icon: ImageVector
)

/** الكورس زي ما بيتخزن في Firestore (من غير أيقونة). */
data class CourseDoc(
    val id: Int = 0,
    val title: String = "",
    val instructor: String = "",
    val lessons: Int = 0,
    val pdfs: Int = 0,
    val price: Int = 0,
    val category: String = "Technology"
) {
    fun toCourse() = Course(id, title, instructor, lessons, pdfs, price, category, iconFor(category))
}

/** درس: فيديو (رابط يوتيوب أو mp4) أو PDF. */
data class Lesson(
    val id: String = "",
    val title: String = "",
    val order: Int = 0,
    val type: String = "VIDEO",
    val url: String = ""
)

data class Grade(
    val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val courseTitle: String = "",
    val title: String = "",
    val score: Int = 0,
    val max: Int = 100,
    val createdAt: Long = 0L
)

data class Payment(
    val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val courseId: Int = 0,
    val courseTitle: String = "",
    val amount: Int = 0,
    val method: String = "",
    val status: String = "PENDING",
    val reference: String = "",
    val queueNumber: Int = 0,
    val createdAt: Long = 0L
)

// Fake Values
data class PayInfo(
    val instapayHandle: String = "academy@instapay",
    val instapayName: String = "Academy Education",
    val vodafoneNumber: String = "01012345678",
    val centerAddress: String = "12 Tahrir St, Downtown, Cairo",
    val centerHours: String = "Sat - Thu, 10:00 AM - 6:00 PM"
)

val sampleCourses = listOf(
    Course(1, "Mobile Application Development", "Dr. Donia Samir", 24, 8, 650, "Technology", Icons.Filled.PhoneAndroid),
    Course(2, "Physics Essentials", "Dr. Mohamed Ali", 16, 0, 650, "Science", Icons.Filled.Science),
    Course(3, "English Language Skills", "Dr. Mariam Adel", 20, 0, 450, "Languages", Icons.Filled.Translate),
    Course(4, "Advanced Mathematics", "Dr. Youssef Samir", 22, 0, 700, "Mathematics", Icons.Filled.Calculate)
)