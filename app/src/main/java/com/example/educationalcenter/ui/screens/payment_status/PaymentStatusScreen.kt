package com.example.educationalcenter.ui.screens.payment_status

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.PaymentStatusUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentStatusScreen(
    uiState: PaymentStatusUiState,
    onBackClick: () -> Unit,
    onReferenceChange: (String) -> Unit,
    onSubmitReferenceClick: () -> Unit,
    onGoToMyLearningClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(PaymentStatusColors.DarkBackground),
        containerColor = PaymentStatusColors.DarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PaymentStatusColors.DarkBackground,
                    navigationIconContentColor = PaymentStatusColors.TextPrimary,
                    titleContentColor = PaymentStatusColors.TextPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Payment Status",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaymentStatusColors.TextPrimary
                        )
                        Text(
                            text = "PAYMENT TRACKING",
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PaymentStatusColors.TextSecondary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PaymentSummaryAndReferenceCard(
                    uiState = uiState,
                    onReferenceChange = onReferenceChange,
                    onSubmitReferenceClick = onSubmitReferenceClick
                )
            }

            item {
                ActivationProgressCard(
                    steps = uiState.activationSteps,
                    lockedTitle = uiState.lockedCourseNoticeTitle,
                    lockedBody = uiState.lockedCourseNoticeBody,
                    onGoToMyLearningClick = onGoToMyLearningClick
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A1424)
@Composable
private fun PaymentStatusScreenPreview() {
    var state by remember { mutableStateOf(PaymentStatusUiState()) }
    MaterialTheme {
        PaymentStatusScreen(
            uiState = state,
            onBackClick = {},
            onReferenceChange = { state = state.copy(transferReference = it, isReferenceSubmitted = false) },
            onSubmitReferenceClick = { state = state.copy(isReferenceSubmitted = true) },
            onGoToMyLearningClick = {}
        )
    }
}