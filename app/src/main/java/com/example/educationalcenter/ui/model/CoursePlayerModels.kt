package com.example.educationalcenter.ui.model

enum class LessonAccessStatus {
    CURRENT_PLAYING,
    UNLOCKED_RESUME,
    LOCKED
}

data class CourseLessonItem(
    val id: String,
    val number: Int,
    val title: String,
    val durationText: String,
    val accessStatus: LessonAccessStatus
)

data class CoursePlayerUiState(
    val courseId: String = "mob_201",
    val headerTitle: String = "COURSE PLAYER",
    val courseTitle: String = "MOBILE APPLICATION DEVELOPMENT",
    val statusBadgeText: String = "Course Active",
    val lessonProgressLabel: String = "LESSON 1 OF 24",
    val currentLessonTitle: String = "Building Your First App Screen",
    val instructorName: String = "Instructor: Dr. Donia Samir",
    val currentTimestamp: String = "00:00",
    val totalDuration: String = "18:42",
    val progressFraction: Float = 0.05f,
    val isPlaying: Boolean = false,
    val selectedTabIndex: Int = 0, // 0 = Lessons, 1 = PDFs
    val lessons: List<CourseLessonItem> = listOf(
        CourseLessonItem(
            id = "les_1",
            number = 1,
            title = "Building Your First App Screen",
            durationText = "18:42",
            accessStatus = LessonAccessStatus.CURRENT_PLAYING
        ),
        CourseLessonItem(
            id = "les_2",
            number = 2,
            title = "UI/UX Design Fundamentals",
            durationText = "22:15",
            accessStatus = LessonAccessStatus.LOCKED
        ),
        CourseLessonItem(
            id = "les_3",
            number = 3,
            title = "Screen Navigation & Layouts",
            durationText = "16:30",
            accessStatus = LessonAccessStatus.LOCKED
        ),
        CourseLessonItem(
            id = "les_4",
            number = 4,
            title = "Connecting APIs and Databases",
            durationText = "25:10",
            accessStatus = LessonAccessStatus.LOCKED
        )
    ),
    val pdfMaterials: List<String> = listOf(
        "Week 01 - Mobile App Screens & Layouts.pdf",
        "Week 02 - UI/UX Design Checklist.pdf",
        "Week 03 - Navigation & State Guide.pdf"
    ),
    val protectionTitle: String = "Protected Learning Content",
    val protectionNotice: String = "The app can restrict access, use secure video delivery and limit downloads. No app can guarantee that content will never be copied, for example with an external camera."
) {
    val currentIndexInList: Int
        get() = lessons.indexOfFirst { it.id == currentLessonId() }.coerceAtLeast(0)

    fun currentLessonId(): String =
        lessons.firstOrNull { it.accessStatus == LessonAccessStatus.CURRENT_PLAYING }?.id
            ?: lessons.firstOrNull()?.id.orEmpty()

    val hasPreviousLesson: Boolean
        get() = currentIndexInList > 0

    val hasNextLesson: Boolean
        get() = currentIndexInList < lessons.lastIndex
}