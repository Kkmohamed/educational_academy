package com.example.educationalcenter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.educationalcenter.ui.screens.checkout.CheckoutColors
import com.example.educationalcenter.ui.screens.checkout.CheckoutScreen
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
                                    selected = stateHolder.currentRoute == route,
                                    onClick = { stateHolder.navigateTo(route) },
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