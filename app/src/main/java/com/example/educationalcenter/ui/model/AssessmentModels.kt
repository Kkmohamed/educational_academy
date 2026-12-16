package com.example.educationalcenter.ui.model

enum class AssessmentStatus {
    AVAILABLE,
    UPCOMING,
    COMPLETED
}

enum class AssessmentFilterTab(val label: String) {
    ALL("All"),
    AVAILABLE("Available"),
    UPCOMING("Upcoming"),
    COMPLETED("Completed")
}

data class AssessmentListItem(
    val id: String,
    val title: String,
    val courseTitle: String,
    val scheduleText: String,
    val durationMinutes: Int,
    val questionsCount: Int,
    val status: AssessmentStatus,
    val availabilityNote: String? = null,
    val passingScorePercent: Int = 70
)

data class QuizQuestionItem(
    val id: String,
    val number: Int,
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val selectedOptionIndex: Int? = null,
    val isFlaggedForReview: Boolean = false
)

enum class ResultReviewFilter(val label: String) {
    ALL_QUESTIONS("All Questions"),
    INCORRECT_ONLY("Incorrect Only")
}

data class AssessmentResultUiState(
    val quizTitle: String = "Weekly Quiz",
    val courseTitle: String = "Mobile Application Development",
    val statusBadge: String = "Needs Improvement",
    val scoreText: String = "3/5 Correct",
    val scorePercent: Int = 60,
    val passingScorePercent: Int = 70,
    val correctCount: Int = 3,
    val incorrectCount: Int = 2,
    val samplePreviewNote: String = "Sample result for this preview",
    val selectedReviewFilter: ResultReviewFilter = ResultReviewFilter.ALL_QUESTIONS,
    val reviewedQuestions: List<QuizQuestionItem> = emptyList(),
    val instructorName: String = "Dr. Donia Samir",
    val instructorFeedback: String = "Review UI terminology and practice more layout questions before your next assessment.",
    val releasePolicyNotice: String = "The Admin can choose to show scores and correct answers immediately, after the quiz closes, or after manual grading. The student only sees the information released for that assessment."
) {
    val visibleReviewedQuestions: List<QuizQuestionItem>
        get() = when (selectedReviewFilter) {
            ResultReviewFilter.ALL_QUESTIONS -> reviewedQuestions
            ResultReviewFilter.INCORRECT_ONLY -> reviewedQuestions.filter {
                it.selectedOptionIndex != it.correctOptionIndex
            }
        }
}

data class AssessmentsUiState(
    val screenTitle: String = "Quizzes & Exams",
    val subtitle: String = "Test your knowledge and track your progress.",
    val readyToStartCount: Int = 2,
    val resultsAvailableCount: Int = 3,
    val selectedFilter: AssessmentFilterTab = AssessmentFilterTab.ALL,
    val assessments: List<AssessmentListItem> = listOf(
        AssessmentListItem(
            id = "quiz_ui_1",
            title = "Weekly Quiz: UI Fundamentals",
            courseTitle = "Mobile Application Development",
            scheduleText = "Oct 29, 2026 - 10:00 AM",
            durationMinutes = 20,
            questionsCount = 10,
            status = AssessmentStatus.AVAILABLE,
            availabilityNote = "You can begin while the assessment window is open."
        ),
        AssessmentListItem(
            id = "exam_prog_1",
            title = "Programming Fundamentals Exam",
            courseTitle = "Mobile Application Development",
            scheduleText = "Nov 1, 2026 - 11:00 AM",
            durationMinutes = 45,
            questionsCount = 25,
            status = AssessmentStatus.UPCOMING
        ),
        AssessmentListItem(
            id = "quiz_chem_3",
            title = "Chemistry Chapter 3 Quiz",
            courseTitle = "General Chemistry",
            scheduleText = "Oct 25, 2026",
            durationMinutes = 15,
            questionsCount = 10,
            status = AssessmentStatus.COMPLETED
        ),
        AssessmentListItem(
            id = "quiz_intro_1",
            title = "Introduction Quiz",
            courseTitle = "Mobile Application Development",
            scheduleText = "Oct 20, 2026",
            durationMinutes = 10,
            questionsCount = 5,
            status = AssessmentStatus.COMPLETED
        ),
        AssessmentListItem(
            id = "exam_phys_mid",
            title = "Physics Midterm",
            courseTitle = "Physics Essentials",
            scheduleText = "Nov 3, 2026 - 9:00 AM",
            durationMinutes = 60,
            questionsCount = 30,
            status = AssessmentStatus.UPCOMING
        )
    )
) {
    val filteredAssessments: List<AssessmentListItem>
        get() = when (selectedFilter) {
            AssessmentFilterTab.ALL -> assessments
            AssessmentFilterTab.AVAILABLE -> assessments.filter { it.status == AssessmentStatus.AVAILABLE }
            AssessmentFilterTab.UPCOMING -> assessments.filter { it.status == AssessmentStatus.UPCOMING }
            AssessmentFilterTab.COMPLETED -> assessments.filter { it.status == AssessmentStatus.COMPLETED }
        }
}

data class QuizTakingUiState(
    val assessmentId: String = "quiz_ui_1",
    val statusBadge: String = "In Progress",
    val quizTitle: String = "Weekly Quiz",
    val courseTitle: String = "Mobile Application Development",
    val remainingTimeText: String = "20:00",
    val currentQuestionIndex: Int = 0,
    val questions: List<QuizQuestionItem> = defaultSampleQuizQuestions()
) {
    val currentQuestion: QuizQuestionItem
        get() = questions[currentQuestionIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))]

    val answeredCount: Int
        get() = questions.count { it.selectedOptionIndex != null }

    val flaggedCount: Int
        get() = questions.count { it.isFlaggedForReview }

    val hasPrevious: Boolean
        get() = currentQuestionIndex > 0

    val hasNext: Boolean
        get() = currentQuestionIndex < questions.lastIndex
}

fun defaultSampleQuizQuestions(): List<QuizQuestionItem> = listOf(
    QuizQuestionItem(
        id = "q1",
        number = 1,
        questionText = "Which component is commonly used to arrange elements vertically in a mobile app layout?",
        options = listOf("Row", "Column", "Stack", "Grid"),
        correctOptionIndex = 1,
        explanation = "A Column layout places its children vertically."
    ),
    QuizQuestionItem(
        id = "q2",
        number = 2,
        questionText = "What does UI stand for?",
        options = listOf("User Integration", "User Interface", "Unified Input", "Universal Index"),
        correctOptionIndex = 1,
        explanation = "UI stands for User Interface, which defines how users interact visually with the app."
    ),
    QuizQuestionItem(
        id = "q3",
        number = 3,
        questionText = "What helps make an app easier to use?",
        options = listOf(
            "Hiding important actions",
            "Clear and consistent navigation",
            "Using random fonts on every screen",
            "Removing feedback messages"
        ),
        correctOptionIndex = 1,
        explanation = "Consistent navigation and clear hierarchy reduce user confusion."
    ),
    QuizQuestionItem(
        id = "q4",
        number = 4,
        questionText = "What is an API commonly used for?",
        options = listOf(
            "Cooling the device battery",
            "Exchanging data between the app and a server",
            "Changing screen brightness",
            "Compressing local images only"
        ),
        correctOptionIndex = 1,
        explanation = "APIs allow mobile apps to communicate with backend services and databases."
    ),
    QuizQuestionItem(
        id = "q5",
        number = 5,
        questionText = "Why test an app before release?",
        options = listOf(
            "To increase APK file size",
            "To catch bugs and verify user flows",
            "To disable offline mode",
            "To remove UI animations"
        ),
        correctOptionIndex = 1,
        explanation = "Testing catches crashes, layout issues, and logic bugs before users encounter them."
    )
)