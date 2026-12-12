package com.example.educationalcenter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler                      // ✅ جديد
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels                               // ✅ جديد
import androidx.compose.foundation.layout.consumeWindowInsets     // ✅ جديد
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings // ✅ جديد
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.runtime.Composable                       // ✅ جديد
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue                          // ✅ جديد
import androidx.compose.runtime.mutableStateListOf                // ✅ جديد
import androidx.compose.runtime.mutableStateOf                    // ✅ جديد
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue                          // ✅ جديد
import androidx.compose.ui.Modifier
import com.example.educationalcenter.ui.screens.admin.AdminTheme                     // ✅ جديد
import com.example.educationalcenter.ui.screens.admin.CashAppointmentsScreen         // ✅ جديد
import com.example.educationalcenter.ui.screens.admin.CreateEditCourseScreen         // ✅ جديد
import com.example.educationalcenter.ui.screens.admin.DashboardScreen                // ✅ جديد
import com.example.educationalcenter.ui.screens.admin.LessonsPdfManagerScreen        // ✅ جديد
import com.example.educationalcenter.ui.screens.admin.ManageCoursesScreen            // ✅ جديد
import com.example.educationalcenter.ui.screens.admin.ManageStudentsScreen           // ✅ جديد
import com.example.educationalcenter.ui.screens.admin.PaymentVerificationScreen      // ✅ جديد
import com.example.educationalcenter.ui.screens.checkout.CheckoutColors
import com.example.educationalcenter.ui.screens.checkout.CheckoutScreen
import com.example.educationalcenter.ui.screens.my_learning.MyLearningScreen
import com.example.educationalcenter.ui.screens.payment_status.PaymentStatusScreen
import com.example.educationalcenter.ui.screens.profile.ProfileDialogsHost
import com.example.educationalcenter.ui.screens.profile.ProfileScreen
import com.example.educationalcenter.ui.state.ScopeRoute
import com.example.educationalcenter.ui.state.rememberAcademyScopeState
import com.example.educationalcenter.ui.viewmodel.AdminViewModel                    // ✅ جديد

class MainActivity : ComponentActivity() {

    private val adminViewModel: AdminViewModel by viewModels()    // ✅ جديد

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val stateHolder = rememberAcademyScopeState(initialRoute = ScopeRoute.CHECKOUT)
                val snackbarHostState = remember { SnackbarHostState() }
                var adminMode by remember { mutableStateOf(false) }                 // ✅ جديد
                val adminStack = remember { mutableStateListOf("dashboard") }       // ✅ جديد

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

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = CheckoutColors.DarkBackground,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = CheckoutColors.CardSurface
                        ) {
                            ScopeRoute.entries.forEach { route ->
                                val icon = when (route) {
                                    ScopeRoute.CHECKOUT -> Icons.Outlined.ShoppingCartCheckout
                                    ScopeRoute.PAYMENT_STATUS -> Icons.Outlined.ReceiptLong
                                    ScopeRoute.MY_LEARNING -> Icons.Outlined.MenuBook
                                    ScopeRoute.PROFILE -> Icons.Outlined.Person
                                }
                                NavigationBarItem(
                                    selected = !adminMode && stateHolder.currentRoute == route,   // ✅ تعديل: !adminMode
                                    onClick = {
                                        adminMode = false                                         // ✅ جديد
                                        stateHolder.navigateTo(route)
                                    },
                                    icon = { Icon(imageVector = icon, contentDescription = route.label) },
                                    label = { Text(text = route.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CheckoutColors.TealAccent,
                                        selectedTextColor = CheckoutColors.TealAccent,
                                        unselectedIconColor = CheckoutColors.TextSecondary,
                                        unselectedTextColor = CheckoutColors.TextSecondary,
                                        indicatorColor = CheckoutColors.TealAccent.copy(alpha = 0.14f)
                                    )
                                )
                            }

                            // ✅ جديد: تاب Admin بنفس شكل باقي التابات (مؤقت لحد ما التيم يحدد دخول الأدمن)
                            NavigationBarItem(
                                selected = adminMode,
                                onClick = {
                                    if (adminMode) {
                                        // دوسة تانية على التاب بترجعك للداشبورد
                                        while (adminStack.size > 1) adminStack.removeAt(adminStack.lastIndex)
                                    } else {
                                        adminMode = true
                                    }
                                },
                                icon = { Icon(imageVector = Icons.Outlined.AdminPanelSettings, contentDescription = "Admin") },
                                label = { Text(text = "Admin") },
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
                ) { innerPadding ->
                    if (adminMode) {
                        // ✅ جديد: قسم الأدمن جوا نفس الـ Scaffold، فالشريط اللي تحت بيفضل ظاهر
                        AdminHost(
                            viewModel = adminViewModel,
                            stack = adminStack,
                            onExitAdmin = { adminMode = false },
                            modifier = Modifier
                                .padding(innerPadding)
                                .consumeWindowInsets(innerPadding)
                        )
                    } else {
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
}

// ✅ جديد: تنقل شاشات الأدمن (من غير ما نلمس نظام التيم)
@Composable
private fun AdminHost(
    viewModel: AdminViewModel,
    stack: MutableList<String>,
    onExitAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    fun go(route: String) {
        stack.add(route)
    }

    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex) else onExitAdmin()
    }

    BackHandler { back() }

    AdminTheme(modifier = modifier) {
        when (stack.last()) {
            "dashboard" -> DashboardScreen(
                viewModel = viewModel,
                onNavigateToPayments = { go("payments") },
                onNavigateToCourses = { go("courses") },
                onNavigateToStudents = { go("students") },
                onNavigateToCash = { go("cash") }
            )

            "payments" -> PaymentVerificationScreen(
                viewModel = viewModel,
                onBack = { back() }
            )

            "courses" -> ManageCoursesScreen(
                onBack = { back() },
                onOpenContent = { go("lessons") },
                onOpenForm = { go("course_form") }
            )

            "students" -> ManageStudentsScreen(
                onBack = { back() }
            )

            "course_form" -> CreateEditCourseScreen(
                onBack = { back() },
                onUploadContent = { go("lessons") },
                onSave = { back() }
            )

            "lessons" -> LessonsPdfManagerScreen(
                onBack = { back() },
                onNext = { go("students") }
            )

            "cash" -> CashAppointmentsScreen(
                onBack = { back() }
            )
        }
    }
}
