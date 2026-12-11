package com.example.educationalcenter.ui.model

enum class LearningCourseStatus {
    ACTIVE,
    PENDING_CONFIRMATION
}

enum class LearningFilterTab(val label: String) {
    ALL("All Courses"),
    ACTIVE("Active"),
    PENDING("Pending")
}

data class LearningCourseItem(
    val id: String,
    val title: String,
    val instructorName: String,
    val lessonsCount: Int,
    val pdfsCount: Int,
    val status: LearningCourseStatus,
    val progressPercent: Int? = null,
    val completedLessons: Int? = null,
    val lockedNotice: String? = null
)

data class MyLearningUiState(
    val headerTitle: String = "MY LEARNING",
    val screenTitle: String = "My Learning",
    val subtitle: String = "Track your progress and pick up where you left off.",
    val searchQuery: String = "",
    val selectedFilter: LearningFilterTab = LearningFilterTab.ALL,
    val courses: List<LearningCourseItem> = listOf(
        LearningCourseItem(
            id = "bio_101",
            title = "Biology Fundamentals",
            instructorName = "Dr. Ahmed Hassan",
            lessonsCount = 18,
            pdfsCount = 0,
            status = LearningCourseStatus.ACTIVE,
            progressPercent = 65,
            completedLessons = 12
        ),
        LearningCourseItem(
            id = "mob_201",
            title = "Mobile Application Development",
            instructorName = "Dr. Donia Samir",
            lessonsCount = 24,
            pdfsCount = 8,
            status = LearningCourseStatus.PENDING_CONFIRMATION,
            lockedNotice = "Your lessons and materials will unlock after payment is confirmed by the admin."
        ),
        LearningCourseItem(
            id = "chem_102",
            title = "General Chemistry",
            instructorName = "Dr. Sara Mohamed",
            lessonsCount = 12,
            pdfsCount = 4,
            status = LearningCourseStatus.PENDING_CONFIRMATION,
            lockedNotice = "Your lessons and materials will unlock after payment is confirmed by the admin."
        )
    )
) {
    val activeCoursesCount: Int
        get() = courses.count { it.status == LearningCourseStatus.ACTIVE }

    val continueLearningCount: Int
        get() = courses.count {
            it.status == LearningCourseStatus.ACTIVE && (it.progressPercent ?: 0) < 100
        }

    val filteredCourses: List<LearningCourseItem>
        get() = courses.filter { course ->
            val matchesFilter = when (selectedFilter) {
                LearningFilterTab.ALL -> true
                LearningFilterTab.ACTIVE -> course.status == LearningCourseStatus.ACTIVE
                LearningFilterTab.PENDING -> course.status == LearningCourseStatus.PENDING_CONFIRMATION
            }
            val matchesQuery = searchQuery.isBlank() ||
                    course.title.contains(searchQuery.trim(), ignoreCase = true) ||
                    course.instructorName.contains(searchQuery.trim(), ignoreCase = true)
            matchesFilter && matchesQuery
        }
}