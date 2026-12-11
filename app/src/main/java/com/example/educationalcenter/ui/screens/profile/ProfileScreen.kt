package com.example.educationalcenter.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educationalcenter.ui.model.ProfileActionType
import com.example.educationalcenter.ui.model.ProfileUiState

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onActionClick: (ProfileActionType) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(ProfileColors.DarkBackground),
        containerColor = ProfileColors.DarkBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = uiState.headerTitle,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ProfileColors.TealAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.screenTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfileColors.TextPrimary
                    )
                }
            }

            item {
                ProfileIdentityCard(
                    initials = uiState.initials,
                    fullName = uiState.fullName,
                    usernameHandle = uiState.usernameHandle,
                    studentId = uiState.studentId,
                    accountRoleLabel = uiState.accountRoleLabel,
                    exampleNotice = uiState.exampleNotice,
                    onEditProfileClick = { onActionClick(ProfileActionType.EDIT_PROFILE) }
                )
            }

            item {
                ProfileMenuListCard(
                    items = uiState.menuItems,
                    onItemClick = onActionClick
                )
            }

            item {
                ProfileSecurityAndLogoutSection(
                    securityTitle = uiState.securityTitle,
                    securityDescription = uiState.securityDescription,
                    onLogoutClick = onLogoutClick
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
private fun ProfileScreenPreview() {
    val state = remember { ProfileUiState() }
    MaterialTheme {
        ProfileScreen(
            uiState = state,
            onActionClick = {},
            onLogoutClick = {}
        )
    }
}