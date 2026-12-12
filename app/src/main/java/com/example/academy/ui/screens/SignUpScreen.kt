package com.example.academy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.data.AppRepository
import com.example.academy.ui.components.ScreenScaffold
import com.example.academy.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SignUpScreen(
    onBackToSignIn: () -> Unit = {},
    onCreated: () -> Unit = {}
) {
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val canCreate = fullName.isNotBlank() && username.isNotBlank() &&
            phone.isNotBlank() && password.length >= 6 &&
            password == confirm && agreed && !loading

    ScreenScaffold(backgroundColor = Navy) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(TealLight),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.School, null, tint = Color.White) }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("ACADEMY", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("STUDENT REGISTRATION", color = Color(0xFFB8C4D6), fontSize = 10.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Create Your Account", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Join us and start learning today", color = Color(0xFFD0D8E4), fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(16.dp)
        ) {
            FieldLabel("Full Name")
            AppTextField(fullName, { fullName = it }, "Enter your full name")

            Spacer(Modifier.height(12.dp))
            FieldLabel("Username")
            AppTextField(username, { username = it.replace(" ", "") }, "Choose a username")

            Spacer(Modifier.height(12.dp))
            FieldLabel("Phone Number")
            AppTextField(phone, { phone = it }, "01XXXXXXXXX")

            Spacer(Modifier.height(12.dp))
            FieldLabel("Email Address (Optional)")
            AppTextField(email, { email = it }, "you@example.com")

            Spacer(Modifier.height(12.dp))
            FieldLabel("Password")
            AppTextField(
                password, { password = it }, "Create a strong password",
                visualTransformation = PasswordVisualTransformation()
            )

            Spacer(Modifier.height(12.dp))
            FieldLabel("Confirm Password")
            AppTextField(
                confirm, { confirm = it }, "Re-enter your password",
                visualTransformation = PasswordVisualTransformation()
            )
if (password.isNotEmpty() && password.length < 6) {
    Spacer(Modifier.height(6.dp))
    Text("Password must be at least 6 characters.", color = Color(0xFFC62828), fontSize = 11.sp)
}
if (confirm.isNotEmpty() && password != confirm) {
    Spacer(Modifier.height(6.dp))
    Text("Passwords do not match.", color = Color(0xFFC62828), fontSize = 11.sp)
}

Spacer(Modifier.height(12.dp))
Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Checkbox(
        checked = agreed,
        onCheckedChange = { agreed = it },
        colors = CheckboxDefaults.colors(checkedColor = Teal)
    )
    Text("I agree to the Terms of Service and Privacy Policy.", fontSize = 13.sp, color = TextDark)
}

error?.let {
    Spacer(Modifier.height(6.dp))
    Text(it, color = Color(0xFFC62828), fontSize = 12.sp)
}

Spacer(Modifier.height(8.dp))
Button(
onClick = {
    error = null
    loading = true
    scope.launch {
        AppRepository.signUp(fullName, username, phone, password).fold(
            onSuccess = { loading = false; onCreated() },
            onFailure = {
                loading = false
                error = it.message ?: "Could not create the account."
            }
        )
    }
},
enabled = canCreate,
modifier = Modifier.fillMaxWidth().height(50.dp),
shape = RoundedCornerShape(25.dp),
colors = ButtonDefaults.buttonColors(
containerColor = Teal,
disabledContainerColor = Color(0xFFF0F1F4),
disabledContentColor = TextMuted
)
) {
    if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
    else Text("Create Account", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
}

Spacer(Modifier.height(12.dp))
Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
    Text(
        "Sign In", color = Teal, fontWeight = FontWeight.Bold, fontSize = 13.sp,
        modifier = Modifier.clickable { onBackToSignIn() }
    )
    Spacer(Modifier.width(4.dp))
    Text("Already have an account?", color = TextMuted, fontSize = 13.sp)
}
}
}
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
    Spacer(Modifier.height(6.dp))
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignUpPreview() {
    AcademyTheme { SignUpScreen() }
}