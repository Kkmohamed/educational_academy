package com.example.educationalcenter.ui.screens.admin

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.educationalcenter.ui.screens.checkout.CheckoutColors

/**
 * Admin colors. The main ones come straight from the team's CheckoutColors,
 * so if the team changes their palette the admin screens follow automatically.
 */
object AdminColors {
    val Background = CheckoutColors.DarkBackground
    val Surface = CheckoutColors.CardSurface
    val Accent = CheckoutColors.TealAccent
    val TextSecondary = CheckoutColors.TextSecondary
    val TextPrimary = Color.White

    // Text/icon color that stays readable on top of the accent color
    val OnAccent: Color = if (Accent.luminance() > 0.5f) Color.Black else Color.White

    val Border = Color.White.copy(alpha = 0.10f)
    val Field = Color.White.copy(alpha = 0.06f)

    val Danger = Color(0xFFEF5350)
    val Warning = Color(0xFFFFB74D)
    val Success = Color(0xFF66BB6A)
}

@Composable
fun AdminTheme(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = AdminColors.Accent,
            onPrimary = AdminColors.OnAccent,
            background = AdminColors.Background,
            onBackground = AdminColors.TextPrimary,
            surface = AdminColors.Surface,
            onSurface = AdminColors.TextPrimary,
            surfaceVariant = AdminColors.Surface,
            onSurfaceVariant = AdminColors.TextSecondary,
            secondaryContainer = AdminColors.Accent.copy(alpha = 0.22f),
            onSecondaryContainer = AdminColors.TextPrimary,
            outline = AdminColors.TextSecondary.copy(alpha = 0.6f),
            outlineVariant = AdminColors.Border,
            error = AdminColors.Danger
        )
    ) {
        // Surface also sets the default text color to white for everything inside
        Surface(
            modifier = modifier,
            color = AdminColors.Background,
            contentColor = AdminColors.TextPrimary,
            content = content
        )
    }
}
