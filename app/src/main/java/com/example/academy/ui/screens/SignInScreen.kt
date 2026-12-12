package com.example.academy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.AppRepository
import com.example.academy.ui.components.ScreenScaffold
import com.example.academy.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(
    onSignInClick: () -> Unit = {},
    onSignUpClick: () -> Unit = {},
    onForgotClick: () -> Unit = {}
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    ScreenScaffold(backgroundColor = Navy, verticalArrangement = Arrangement.Center) {
        // -- Brand --
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TealLight),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.School, null, tint = Color.White) }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("ACADEMY", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("YOUR LEARNING PLATFORM", color = Color(0xFFB8C4D6), fontSize = 10.sp)
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Welcome Back", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Sign in to continue your learning journey",
            color = Color(0xFFD0D8E4),
            fontSize = 14.sp
        )
        Spacer(Modifier.height(20.dp))

        // Form card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(16.dp)
        ) {
            Text("Username", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
            Spacer(Modifier.height(6.dp))
            AppTextField(
                value = username,
                onValueChange = { username = it.replace(" ", "") },
                placeholder = "Enter your username",
                leadingIcon = { Icon(Icons.Filled.Person, null, tint = TextMuted) }
            )

            Spacer(Modifier.height(14.dp))
            Text("Password", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
            Spacer(Modifier.height(6.dp))
            AppTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Enter your password",
                visualTransformation = if (showPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
                leadingIcon = { Icon(Icons.Filled.Lock, null, tint = TextMuted) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            null,
                            tint = TextMuted
                        )
                    }
                }
            )

            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                Spacer(Modifier.weight(1f))
                Text(
                    "Forgot Password",
                    color = Teal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onForgotClick() }
                )
            }

            error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Color(0xFFC62828), fontSize = 12.sp)
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    error = null
                    loading = true
                    scope.launch {
                        AppRepository.signIn(username, password).fold(
                            onSuccess = { loading = false; onSignInClick() },
                            onFailure = {
                                loading = false
                                val m = it.message.orEmpty()
                                error = if (
                                    m.contains("credential", true) ||
                                    m.contains("password", true) ||
                                    m.contains("no user", true)
                                ) "Wrong username or password."
                                else m.ifBlank { "Could not sign in." }
                            }
                        )
                    }
                },
                enabled = username.isNotBlank() && password.isNotBlank() && !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Teal,
                    disabledContainerColor = Color(0xFFF0F1F4),
                    disabledContentColor = TextMuted
                )
            ) {
                if (loading) CircularProgressIndicator(
                    Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                else Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "NEW TO ACADEMY",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = TextMuted,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSignUpClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                border = BorderStroke(1.5.dp, Teal)
            ) {
                Text(
                    "Create Student Account",
                    color = Teal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Secure access • Role-based permissions",
            color = Color(0xFFB8C4D6),
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center

        )
    }
}
/**
 * حقل الإدخال الموحد (بيستخدمه Sign In وSign Up وForgot Password والدفع).
 * leadingIcon على الشمال، وtrailingIcon على اليمين.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = TextMuted, fontSize = 14.sp) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        visualTransformation = visualTransformation,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal,
            unfocusedBorderColor = Color(0xFFE2E5EC),
            focusedTextColor = TextDark,
            unfocusedTextColor = TextDark
        )
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignInPreview() {
    AcademyTheme { SignInScreen() }
}