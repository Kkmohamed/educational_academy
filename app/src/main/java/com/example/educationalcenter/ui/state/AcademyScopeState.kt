package com.example.educationalcenter.ui.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.educationalcenter.ui.model.ActivationProgressStep
import com.example.educationalcenter.ui.model.ActivationStepStatus
import com.example.educationalcenter.ui.model.AssessmentFilterTab
import com.example.educationalcenter.ui.model.AssessmentListItem
import com.example.educationalcenter.ui.model.AssessmentResultUiState
import com.example.educationalcenter.ui.model.AssessmentStatus
import com.example.educationalcenter.ui.model.AssessmentsUiState
import com.example.educationalcenter.ui.model.CheckoutUiState
import com.example.educationalcenter.ui.model.CourseLessonItem
import com.example.educationalcenter.ui.model.CoursePlayerUiState
import com.example.educationalcenter.ui.model.LearningCourseItem
import com.example.educationalcenter.ui.model.LearningCourseStatus
import com.example.educationalcenter.ui.model.LearningFilterTab
import com.example.educationalcenter.ui.model.LessonAccessStatus
import com.example.educationalcenter.ui.model.MyLearningUiState
import com.example.educationalcenter.ui.model.PaymentMethodType
import com.example.educationalcenter.ui.model.PaymentStatusUiState
import com.example.educationalcenter.ui.model.ProfileActionType
import com.example.educationalcenter.ui.model.ProfileUiState
import com.example.educationalcenter.ui.model.QuizTakingUiState
import com.example.educationalcenter.ui.model.ResultReviewFilter
import com.example.educationalcenter.ui.model.defaultSampleQuizQuestions

enum class ScopeRoute(val label: String) {
    CHECKOUT("Checkout"),
    PAYMENT_STATUS("Status"),
    MY_LEARNING("My Learning"),
    COURSE_PLAYER("Player"),
    ASSESSMENTS("Quizzes"),
    QUIZ_TAKING("Taking Quiz"),
    ASSESSMENT_RESULT("Result"),
    PROFILE("Profile")
}

sealed interface ProfileDialogState {
    data object None : ProfileDialogState
    data object EditProfile : ProfileDialogState
    data object ChangePassword : ProfileDialogState
    data object NotificationsInfo : ProfileDialogState
    data object HelpSupport : ProfileDialogState
    data object ConfirmLogout : ProfileDialogState
}

class AcademyScopeStateHolder(
    initialRoute: ScopeRoute = ScopeRoute.CHECKOUT
) {
    var currentRoute by mutableStateOf(initialRoute)
        private set

    var checkoutState by mutableStateOf(
        CheckoutUiState(
            courseId = "mob_201",
            courseTitle = "Mobile Application Development",
            instructorName = "Dr. Donia Samir",
            courseMeta = "24 Lessons. 8 PDFs",
            lessonsCount = 24,
            pdfsCount = 8,
            totalAmountEgp = 650,
            isPriceConfirmed = true
        )
    )
        private set

    var paymentStatusState by mutableStateOf(PaymentStatusUiState())
        private set

    var learningState by mutableStateOf(MyLearningUiState())
        private set

    var coursePlayerState by mutableStateOf(CoursePlayerUiState())
        private set

    var assessmentsState by mutableStateOf(AssessmentsUiState())
        private set

    var quizTakingState by mutableStateOf(QuizTakingUiState())
        private set

    var assessmentResultState by mutableStateOf(
        AssessmentResultUiState(
            reviewedQuestions = defaultSampleQuizQuestions().mapIndexed { idx, q ->
                val sampleAnswer = if (idx < 3) q.correctOptionIndex else (q.correctOptionIndex + 1) % q.options.size
                q.copy(selectedOptionIndex = sampleAnswer)
            }
        )
    )
        private set

    var profileState by mutableStateOf(ProfileUiState())
        private set

    var activeProfileDialog by mutableStateOf<ProfileDialogState>(ProfileDialogState.None)
        private set

    var feedbackMessage by mutableStateOf<String?>(null)
        private set

    fun clearFeedbackMessage() {
        feedbackMessage = null
    }

    fun navigateTo(route: ScopeRoute) {
        currentRoute = route
    }

    // --- Checkout Logic (Page 9) ---
    fun selectPaymentMethod(method: PaymentMethodType) {
        checkoutState = checkoutState.copy(selectedMethod = method)
    }

    fun updatePriceConfirmation(confirmed: Boolean) {
        checkoutState = checkoutState.copy(isPriceConfirmed = confirmed)
    }

    fun continueToPayment() {
        if (!checkoutState.canContinue) {
            feedbackMessage = "Please confirm the course price before continuing."
            return
        }

        val methodTitle = checkoutState.selectedMethodTitle
        val updatedSteps = listOf(
            ActivationProgressStep(
                title = "Payment Request Created",
                description = "Your order via $methodTitle is recorded.",
                status = ActivationStepStatus.COMPLETED
            ),
            ActivationProgressStep(
                title = "Admin Verification",
                description = "Waiting for confirmation of actual payment receipt.",
                status = ActivationStepStatus.CURRENT
            ),
            ActivationProgressStep(
                title = "Course Activated",
                description = "Your lessons and PDFs unlock after approval.",
                status = ActivationStepStatus.LOCKED
            )
        )

        paymentStatusState = paymentStatusState.copy(
            courseId = checkoutState.courseId,
            courseTitle = checkoutState.courseTitle,
            instructorName = checkoutState.instructorName,
            studentName = profileState.fullName,
            studentId = profileState.studentId,
            amountEgp = checkoutState.totalAmountEgp,
            paymentMethod = methodTitle,
            statusBadgeText = "Pending Confirmation",
            statusDescription = "Your payment request is waiting for the academy admin to verify receipt.",
            transferReference = "",
            isReferenceSubmitted = false,
            referenceError = null,
            activationSteps = updatedSteps
        )

        ensureCourseInMyLearningAsPending(
            courseId = checkoutState.courseId,
            title = checkoutState.courseTitle,
            instructorName = checkoutState.instructorName,
            lessonsCount = checkoutState.lessonsCount,
            pdfsCount = checkoutState.pdfsCount
        )

        currentRoute = ScopeRoute.PAYMENT_STATUS
    }

    // --- Payment Status Logic (Pages 10 - 11) ---
    fun onTransferReferenceChange(value: String) {
        paymentStatusState = paymentStatusState.copy(
            transferReference = value,
            isReferenceSubmitted = false,
            referenceError = null
        )
    }

    fun submitTransferReference() {
        val cleanedRef = paymentStatusState.transferReference.trim()
        if (cleanedRef.length < 4) {
            paymentStatusState = paymentStatusState.copy(
                referenceError = "Enter a valid transfer reference (at least 4 characters)."
            )
            return
        }

        paymentStatusState = paymentStatusState.copy(
            transferReference = cleanedRef,
            isReferenceSubmitted = true,
            referenceError = null
        )
        feedbackMessage = "Reference $cleanedRef submitted for admin review."
    }

    // --- My Learning Logic (Page 12) ---
    fun onLearningSearchChange(query: String) {
        learningState = learningState.copy(searchQuery = query)
    }

    fun onLearningFilterChange(tab: LearningFilterTab) {
        learningState = learningState.copy(selectedFilter = tab)
    }

    fun onLearningCourseClick(course: LearningCourseItem) {
        when (course.status) {
            LearningCourseStatus.ACTIVE -> openCoursePlayerForCourse(course)
            LearningCourseStatus.PENDING_CONFIRMATION ->
                feedbackMessage = "${course.title} is locked until payment approval."
        }
    }

    fun openPaymentStatusForCourse(course: LearningCourseItem) {
        paymentStatusState = paymentStatusState.copy(
            courseId = course.id,
            courseTitle = course.title,
            instructorName = course.instructorName,
            studentName = profileState.fullName,
            studentId = profileState.studentId
        )
        currentRoute = ScopeRoute.PAYMENT_STATUS
    }

    private fun ensureCourseInMyLearningAsPending(
        courseId: String,
        title: String,
        instructorName: String,
        lessonsCount: Int,
        pdfsCount: Int
    ) {
        val existingIndex = learningState.courses.indexOfFirst { it.id == courseId }
        val updatedCourses = if (existingIndex >= 0) {
            learningState.courses.mapIndexed { index, item ->
                if (index == existingIndex && item.status != LearningCourseStatus.ACTIVE) {
                    item.copy(
                        status = LearningCourseStatus.PENDING_CONFIRMATION,
                        lockedNotice = "Your lessons and materials will unlock after payment is confirmed by the admin."
                    )
                } else {
                    item
                }
            }
        } else {
            listOf(
                LearningCourseItem(
                    id = courseId,
                    title = title,
                    instructorName = instructorName,
                    lessonsCount = lessonsCount,
                    pdfsCount = pdfsCount,
                    status = LearningCourseStatus.PENDING_CONFIRMATION,
                    lockedNotice = "Your lessons and materials will unlock after payment is confirmed by the admin."
                )
            ) + learningState.courses
        }

        learningState = learningState.copy(courses = updatedCourses)
    }

    // --- Course Player Logic (Pages 16 - 17) ---
    fun openCoursePlayerForCourse(course: LearningCourseItem) {
        if (course.status != LearningCourseStatus.ACTIVE) {
            feedbackMessage = "${course.title} is locked until payment approval."
            return
        }
        coursePlayerState = coursePlayerState.copy(
            courseId = course.id,
            courseTitle = course.title.uppercase(),
            instructorName = "Instructor: ${course.instructorName}",
            statusBadgeText = "Course Active"
        )
        currentRoute = ScopeRoute.COURSE_PLAYER
    }

    fun togglePlayerPlayPause() {
        coursePlayerState = coursePlayerState.copy(isPlaying = !coursePlayerState.isPlaying)
    }

    fun selectPlayerTab(tabIndex: Int) {
        coursePlayerState = coursePlayerState.copy(selectedTabIndex = tabIndex)
    }

    fun onPlayerLessonClick(lesson: CourseLessonItem) {
        if (lesson.accessStatus == LessonAccessStatus.LOCKED) {
            feedbackMessage = "Lesson ${lesson.number} (${lesson.title}) is currently locked."
            return
        }
        val updatedLessons = coursePlayerState.lessons.map { item ->
            when {
                item.id == lesson.id -> item.copy(accessStatus = LessonAccessStatus.CURRENT_PLAYING)
                item.accessStatus == LessonAccessStatus.CURRENT_PLAYING ->
                    item.copy(accessStatus = LessonAccessStatus.UNLOCKED_RESUME)
                else -> item
            }
        }
        coursePlayerState = coursePlayerState.copy(
            lessons = updatedLessons,
            currentLessonTitle = lesson.title,
            totalDuration = lesson.durationText,
            lessonProgressLabel = "LESSON ${lesson.number} OF ${coursePlayerState.lessons.size * 6}"
        )
    }

    fun onPlayerPreviousLesson() {
        val currentIdx = coursePlayerState.currentIndexInList
        if (currentIdx > 0) {
            onPlayerLessonClick(coursePlayerState.lessons[currentIdx - 1])
        }
    }

    fun onPlayerNextLesson() {
        val currentIdx = coursePlayerState.currentIndexInList
        if (currentIdx < coursePlayerState.lessons.lastIndex) {
            val nextLesson = coursePlayerState.lessons[currentIdx + 1]
            if (nextLesson.accessStatus == LessonAccessStatus.LOCKED) {
                feedbackMessage = "Next lesson is locked."
            } else {
                onPlayerLessonClick(nextLesson)
            }
        }
    }

    // --- Assessments Logic (Pages 18 - 21) ---
    fun onAssessmentFilterChange(tab: AssessmentFilterTab) {
        assessmentsState = assessmentsState.copy(selectedFilter = tab)
    }

    fun startAssessment(item: AssessmentListItem) {
        if (item.status != AssessmentStatus.AVAILABLE) {
            feedbackMessage = "${item.title} is ${item.status.name.lowercase()}."
            return
        }
        val formattedMinutes = item.durationMinutes.toString().padStart(2, '0')
        quizTakingState = QuizTakingUiState(
            assessmentId = item.id,
            statusBadge = "In Progress",
            quizTitle = item.title,
            courseTitle = item.courseTitle,
            remainingTimeText = "$formattedMinutes:00",
            currentQuestionIndex = 0,
            questions = defaultSampleQuizQuestions()
        )
        currentRoute = ScopeRoute.QUIZ_TAKING
    }

    fun onSelectQuizOption(optionIndex: Int) {
        val updated = quizTakingState.questions.mapIndexed { idx, q ->
            if (idx == quizTakingState.currentQuestionIndex) {
                q.copy(selectedOptionIndex = optionIndex)
            } else {
                q
            }
        }
        quizTakingState = quizTakingState.copy(questions = updated)
    }

    fun onToggleFlagQuizQuestion() {
        val updated = quizTakingState.questions.mapIndexed { idx, q ->
            if (idx == quizTakingState.currentQuestionIndex) {
                q.copy(isFlaggedForReview = !q.isFlaggedForReview)
            } else {
                q
            }
        }
        quizTakingState = quizTakingState.copy(questions = updated)
    }

    fun onSelectQuizQuestionIndex(index: Int) {
        if (index in quizTakingState.questions.indices) {
            quizTakingState = quizTakingState.copy(currentQuestionIndex = index)
        }
    }

    fun onQuizPreviousQuestion() {
        if (quizTakingState.hasPrevious) {
            quizTakingState = quizTakingState.copy(
                currentQuestionIndex = quizTakingState.currentQuestionIndex - 1
            )
        }
    }

    fun onQuizNextQuestion() {
        if (quizTakingState.hasNext) {
            quizTakingState = quizTakingState.copy(
                currentQuestionIndex = quizTakingState.currentQuestionIndex + 1
            )
        }
    }

    fun submitQuizExam() {
        val questions = quizTakingState.questions
        val total = questions.size.coerceAtLeast(1)
        val correct = questions.count { it.selectedOptionIndex == it.correctOptionIndex }
        val incorrect = total - correct
        val percent = (correct * 100) / total
        val passingScore = 70
        val badge = if (percent >= passingScore) "Passed" else "Needs Improvement"

        assessmentResultState = assessmentResultState.copy(
            quizTitle = quizTakingState.quizTitle,
            courseTitle = quizTakingState.courseTitle,
            statusBadge = badge,
            scoreText = "$correct/$total Correct",
            scorePercent = percent,
            passingScorePercent = passingScore,
            correctCount = correct,
            incorrectCount = incorrect,
            samplePreviewNote = "Submitted attempt result",
            selectedReviewFilter = ResultReviewFilter.ALL_QUESTIONS,
            reviewedQuestions = questions
        )

        val updatedAssessments = assessmentsState.assessments.map { item ->
            if (item.id == quizTakingState.assessmentId) {
                item.copy(status = AssessmentStatus.COMPLETED)
            } else {
                item
            }
        }
        assessmentsState = assessmentsState.copy(
            assessments = updatedAssessments,
            readyToStartCount = updatedAssessments.count { it.status == AssessmentStatus.AVAILABLE }.coerceAtLeast(0),
            resultsAvailableCount = updatedAssessments.count { it.status == AssessmentStatus.COMPLETED }
        )

        currentRoute = ScopeRoute.ASSESSMENT_RESULT
    }

    fun onResultReviewFilterChange(filter: ResultReviewFilter) {
        assessmentResultState = assessmentResultState.copy(selectedReviewFilter = filter)
    }

    fun openResultForAssessment(item: AssessmentListItem) {
        if (assessmentResultState.reviewedQuestions.isEmpty()) {
            assessmentResultState = assessmentResultState.copy(
                quizTitle = item.title,
                courseTitle = item.courseTitle,
                reviewedQuestions = defaultSampleQuizQuestions()
            )
        } else {
            assessmentResultState = assessmentResultState.copy(
                quizTitle = item.title,
                courseTitle = item.courseTitle
            )
        }
        currentRoute = ScopeRoute.ASSESSMENT_RESULT
    }

    // --- Profile & Settings Logic (Pages 13 - 15) ---
    fun onProfileAction(action: ProfileActionType) {
        activeProfileDialog = when (action) {
            ProfileActionType.EDIT_PROFILE -> ProfileDialogState.EditProfile
            ProfileActionType.CHANGE_PASSWORD -> ProfileDialogState.ChangePassword
            ProfileActionType.NOTIFICATIONS -> ProfileDialogState.NotificationsInfo
            ProfileActionType.PAYMENT_HISTORY -> {
                currentRoute = ScopeRoute.PAYMENT_STATUS
                ProfileDialogState.None
            }
            ProfileActionType.HELP_SUPPORT -> ProfileDialogState.HelpSupport
        }
    }

    fun dismissProfileDialog() {
        activeProfileDialog = ProfileDialogState.None
    }

    fun saveProfileChanges(newFullName: String, newUsername: String) {
        val cleanName = newFullName.trim()
        val cleanUser = newUsername.trim().removeSuffix("@").trim()
        if (cleanName.isBlank() || cleanUser.isBlank()) {
            feedbackMessage = "Name and username cannot be empty."
            return
        }

        val initials = cleanName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "ST" }

        profileState = profileState.copy(
            fullName = cleanName,
            usernameHandle = "$cleanUser @",
            initials = initials
        )
        paymentStatusState = paymentStatusState.copy(studentName = cleanName)
        activeProfileDialog = ProfileDialogState.None
        feedbackMessage = "Profile updated."
    }

    fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String) {
        if (currentPassword.isBlank() || newPassword.length < 6) {
            feedbackMessage = "New password must be at least 6 characters."
            return
        }
        if (newPassword != confirmPassword) {
            feedbackMessage = "Password confirmation does not match."
            return
        }

        activeProfileDialog = ProfileDialogState.None
        feedbackMessage = "Password updated securely."
    }

    fun openLogoutConfirmation() {
        activeProfileDialog = ProfileDialogState.ConfirmLogout
    }

    fun confirmLogout() {
        activeProfileDialog = ProfileDialogState.None
        checkoutState = checkoutState.copy(isPriceConfirmed = false)
        currentRoute = ScopeRoute.CHECKOUT
        feedbackMessage = "You have been signed out."
    }
}

@Composable
fun rememberAcademyScopeState(
    initialRoute: ScopeRoute = ScopeRoute.CHECKOUT
): AcademyScopeStateHolder {
    return remember { AcademyScopeStateHolder(initialRoute = initialRoute) }
}