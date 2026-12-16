package com.example.educationalcenter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCartCheckout
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.educationalcenter.ui.screens.assessments.AssessmentResultScreen
import com.example.educationalcenter.ui.screens.assessments.AssessmentsListScreen
import com.example.educationalcenter.ui.screens.assessments.QuizTakingScreen
import com.example.educationalcenter.ui.screens.checkout.CheckoutColors
import com.example.educationalcenter.ui.screens.checkout.CheckoutScreen
import com.example.educationalcenter.ui.screens.course_player.CoursePlayerScreen
import com.example.educationalcenter.ui.screens.my_learning.MyLearningScreen
import com.example.educationalcenter.ui.screens.payment_status.PaymentStatusScreen
import com.example.educationalcenter.ui.screens.profile.ProfileDialogsHost
import com.example.educationalcenter.ui.screens.profile.ProfileScreen
import com.example.educationalcenter.ui.state.ScopeRoute
import com.example.educationalcenter.ui.state.rememberAcademyScopeState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val stateHolder = rememberAcademyScopeState(initialRoute = ScopeRoute.CHECKOUT)
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(stateHolder.feedbackMessage) {
                    val message = stateHolder.feedbackMessage
                    if (message != null) {
                        snackbarHostState.showSnackbar(message)
                        stateHolder.clearFeedbackMessage()
                    }
                }

                ProfileDialogsHost(
                    dialogState = stateHolder.activeProfileDialog,
                    profileState = stateHolder.profileState,
                    onDismiss = stateHolder::dismissProfileDialog,
                    onSaveProfile = stateHolder::saveProfileChanges,
                    onChangePassword = stateHolder::changePassword,
                    onConfirmLogout = stateHolder::confirmLogout
                )

                val showBottomBar = stateHolder.currentRoute != ScopeRoute.QUIZ_TAKING

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = CheckoutColors.DarkBackground,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = CheckoutColors.CardSurface
                            ) {
                                val barRoutes = listOf(
                                    ScopeRoute.CHECKOUT,
                                    ScopeRoute.PAYMENT_STATUS,
                                    ScopeRoute.MY_LEARNING,
                                    ScopeRoute.COURSE_PLAYER,
                                    ScopeRoute.ASSESSMENTS,
                                    ScopeRoute.PROFILE
                                )
                                barRoutes.forEach { route ->
                                    val icon = when (route) {
                                        ScopeRoute.CHECKOUT -> Icons.Outlined.ShoppingCartCheckout
                                        ScopeRoute.PAYMENT_STATUS -> Icons.Outlined.ReceiptLong
                                        ScopeRoute.MY_LEARNING -> Icons.Outlined.MenuBook
                                        ScopeRoute.COURSE_PLAYER -> Icons.Outlined.PlayCircle
                                        ScopeRoute.ASSESSMENTS -> Icons.Outlined.FactCheck
                                        ScopeRoute.PROFILE -> Icons.Outlined.Person
                                        else -> Icons.Outlined.FactCheck
                                    }
                                    val isSelected = stateHolder.currentRoute == route ||
                                            (route == ScopeRoute.ASSESSMENTS && stateHolder.currentRoute == ScopeRoute.ASSESSMENT_RESULT)

                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { stateHolder.navigateTo(route) },
                                        icon = { Icon(imageVector = icon, contentDescription = route.label) },
                                        label = { Text(text = route.label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = CheckoutColors.TealAccent,
                                            selectedTextColor = CheckoutColors.TealAccent,
                                            unselectedIconColor = CheckoutColors.TextSecondary,
                                            unselectedTextColor = CheckoutColors.TextSecondary,
                                            indicatorColor = CheckoutColors.TealAccent.copy(alpha = 0.14f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    when (stateHolder.currentRoute) {
                        ScopeRoute.CHECKOUT -> {
                            CheckoutScreen(
                                uiState = stateHolder.checkoutState,
                                onBackClick = { stateHolder.navigateTo(ScopeRoute.MY_LEARNING) },
                                onSelectPaymentMethod = stateHolder::selectPaymentMethod,
                                onConfirmPriceChange = stateHolder::updatePriceConfirmation,
                                onContinueClick = stateHolder::continueToPayment,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        ScopeRoute.PAYMENT_STATUS -> {
                            PaymentStatusScreen(
                                uiState = stateHolder.paymentStatusState,
                                onBackClick = { stateHolder.navigateTo(ScopeRoute.CHECKOUT) },
                                onReferenceChange = stateHolder::onTransferReferenceChange,
                                onSubmitReferenceClick = stateHolder::submitTransferReference,
                                onGoToMyLearningClick = { stateHolder.navigateTo(ScopeRoute.MY_LEARNING) },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        ScopeRoute.MY_LEARNING -> {
                            MyLearningScreen(
                                uiState = stateHolder.learningState,
                                onSearchQueryChange = stateHolder::onLearningSearchChange,
                                onSelectFilter = stateHolder::onLearningFilterChange,
                                onCourseClick = stateHolder::onLearningCourseClick,
                                onViewPaymentStatusClick = stateHolder::openPaymentStatusForCourse,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        ScopeRoute.COURSE_PLAYER -> {
                            CoursePlayerScreen(
                                uiState = stateHolder.coursePlayerState,
                                onBackClick = { stateHolder.navigateTo(ScopeRoute.MY_LEARNING) },
                                onTogglePlayPause = stateHolder::togglePlayerPlayPause,
                                onSelectTab = stateHolder::selectPlayerTab,
                                onLessonClick = stateHolder::onPlayerLessonClick,
                                onPreviousClick = stateHolder::onPlayerPreviousLesson,
                                onNextClick = stateHolder::onPlayerNextLesson,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        ScopeRoute.ASSESSMENTS -> {
                            AssessmentsListScreen(
                                uiState = stateHolder.assessmentsState,
                                onSelectFilter = stateHolder::onAssessmentFilterChange,
                                onStartAssessmentClick = stateHolder::startAssessment,
                                onViewResultClick = stateHolder::openResultForAssessment,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        ScopeRoute.QUIZ_TAKING -> {
                            QuizTakingScreen(
                                uiState = stateHolder.quizTakingState,
                                onBackClick = { stateHolder.navigateTo(ScopeRoute.ASSESSMENTS) },
                                onSelectOption = stateHolder::onSelectQuizOption,
                                onToggleFlagQuestion = stateHolder::onToggleFlagQuizQuestion,
                                onSelectQuestionIndex = stateHolder::onSelectQuizQuestionIndex,
                                onPreviousClick = stateHolder::onQuizPreviousQuestion,
                                onNextClick = stateHolder::onQuizNextQuestion,
                                onSubmitExamClick = stateHolder::submitQuizExam,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        ScopeRoute.ASSESSMENT_RESULT -> {
                            AssessmentResultScreen(
                                uiState = stateHolder.assessmentResultState,
                                onBackToAssessmentsClick = { stateHolder.navigateTo(ScopeRoute.ASSESSMENTS) },
                                onSelectReviewFilter = stateHolder::onResultReviewFilterChange,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        ScopeRoute.PROFILE -> {
                            ProfileScreen(
                                uiState = stateHolder.profileState,
                                onActionClick = stateHolder::onProfileAction,
                                onLogoutClick = stateHolder::openLogoutConfirmation,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}