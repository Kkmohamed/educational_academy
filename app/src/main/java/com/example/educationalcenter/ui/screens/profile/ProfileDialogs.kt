package com.example.educationalcenter.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.educationalcenter.ui.model.ProfileUiState
import com.example.educationalcenter.ui.state.ProfileDialogState

@Composable
internal fun ProfileDialogsHost(
    dialogState: ProfileDialogState,
    profileState: ProfileUiState,
    onDismiss: () -> Unit,
    onSaveProfile: (fullName: String, username: String) -> Unit,
    onChangePassword: (current: String, next: String, confirm: String) -> Unit,
    onConfirmLogout: () -> Unit
) {
    when (dialogState) {
        ProfileDialogState.None -> Unit

        ProfileDialogState.EditProfile -> {
            var nameInput by remember(profileState.fullName) { mutableStateOf(profileState.fullName) }
            var userInput by remember(profileState.usernameHandle) {
                mutableStateOf(profileState.usernameHandle.removeSuffix("@").trim())
            }

            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ProfileColors.CardSurface,
                titleContentColor = ProfileColors.TextPrimary,
                textContentColor = ProfileColors.TextSecondary,
                title = { Text("Edit Personal Information") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            singleLine = true,
                            label = { Text("Full Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = userInput,
                            onValueChange = { userInput = it },
                            singleLine = true,
                            label = { Text("Username") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { onSaveProfile(nameInput, userInput) }) {
                        Text("Save", color = ProfileColors.TealAccent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = ProfileColors.TextSecondary)
                    }
                }
            )
        }

        ProfileDialogState.ChangePassword -> {
            var currentPass by remember { mutableStateOf("") }
            var newPass by remember { mutableStateOf("") }
            var confirmPass by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ProfileColors.CardSurface,
                titleContentColor = ProfileColors.TextPrimary,
                textContentColor = ProfileColors.TextSecondary,
                title = { Text("Change Password") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = currentPass,
                            onValueChange = { currentPass = it },
                            singleLine = true,
                            label = { Text("Current Password") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newPass,
                            onValueChange = { newPass = it },
                            singleLine = true,
                            label = { Text("New Password") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = confirmPass,
                            onValueChange = { confirmPass = it },
                            singleLine = true,
                            label = { Text("Confirm New Password") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { onChangePassword(currentPass, newPass, confirmPass) }
                    ) {
                        Text("Update", color = ProfileColors.TealAccent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = ProfileColors.TextSecondary)
                    }
                }
            )
        }

        ProfileDialogState.NotificationsInfo -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ProfileColors.CardSurface,
                titleContentColor = ProfileColors.TextPrimary,
                textContentColor = ProfileColors.TextSecondary,
                title = { Text("Notifications") },
                text = {
                    Text("You receive updates about payment verification, course activation, and exams.")
                },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text("OK", color = ProfileColors.TealAccent)
                    }
                }
            )
        }

        ProfileDialogState.HelpSupport -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ProfileColors.CardSurface,
                titleContentColor = ProfileColors.TextPrimary,
                textContentColor = ProfileColors.TextSecondary,
                title = { Text("Help & Support") },
                text = {
                    Text("For payment verification or account recovery assistance, contact the academy administration.")
                },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = ProfileColors.TealAccent)
                    }
                }
            )
        }

        ProfileDialogState.ConfirmLogout -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ProfileColors.CardSurface,
                titleContentColor = ProfileColors.TextPrimary,
                textContentColor = ProfileColors.TextSecondary,
                title = { Text("Log Out") },
                text = {
                    Text("Are you sure you want to log out of your student session?")
                },
                confirmButton = {
                    TextButton(onClick = onConfirmLogout) {
                        Text("Log Out", color = ProfileColors.DangerRed)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = ProfileColors.TextSecondary)
                    }
                }
            )
        }
    }
}