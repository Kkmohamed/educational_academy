package com.example.academy.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.ui.theme.AcademyTheme
import com.example.academy.ui.theme.Navy
import com.example.academy.ui.theme.Teal
import com.example.academy.ui.theme.TealLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun SplashScreen(
    onFinished: () -> Unit = {},
    previewProgress: Float? = null
) {
    val progress = remember { Animatable(previewProgress ?: 0f) }
    val logoAlpha = remember { Animatable(if (previewProgress != null) 1f else 0f) }
    val logoScale = remember { Animatable(if (previewProgress != null) 1f else 0.3f) }
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        if (previewProgress == null) {
            launch { logoAlpha.animateTo(1f, tween(500)) }
            launch {
                logoScale.animateTo(
                    1f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
                )
            }
            progress.animateTo(1f, tween(durationMillis = 3200, easing = FastOutSlowInEasing))
            delay(300)
            currentOnFinished()
        }
    }

    //  حركات مستمرة
    val infinite = rememberInfiniteTransition(label = "splash")
    val toss by infinite.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "toss"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulse"
    )
    val twinkle by infinite.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "twinkle"
    )
    val density = LocalDensity.current.density

    val p = progress.value
    val message = when {
        p < 0.35f -> "Preparing your learning experience..."
        p < 0.70f -> "Loading your courses..."
        p < 0.95f -> "Almost ready..."
        else -> "Welcome!"
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier.fillMaxSize().background(Navy),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                // --- اللوجو المتحرك ----
                Box(
                    modifier = Modifier.size(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // حلقة بتنبض
                    Box(
                        Modifier
                            .size(110.dp)
                            .graphicsLayer {
                                val s = 1f + 0.8f * pulse
                                scaleX = s
                                scaleY = s
                                alpha = 0.35f * (1f - pulse) * logoAlpha.value
                            }
                            .clip(CircleShape)
                            .background(TealLight)
                    )

                    // نجوم بتلمع
                    val sparkles = listOf(
                        Triple(-78f, -52f, 0.00f),
                        Triple(80f, -60f, 0.25f),
                        Triple(-70f, 58f, 0.50f),
                        Triple(78f, 52f, 0.75f)
                    )
                    sparkles.forEachIndexed { i, (dx, dy, phase) ->
                        Icon(
                            Icons.Filled.Star, null,
                            tint = TealLight,
                            modifier = Modifier
                                .offset(dx.dp, dy.dp)
                                .size(if (i % 2 == 0) 12.dp else 9.dp)
                                .graphicsLayer {
                                    val t = (twinkle + phase) % 1f
                                    val a = abs(sin(PI * t)).toFloat()
                                    alpha = a * logoAlpha.value
                                    val sc = 0.6f + 0.6f * a
                                    scaleX = sc
                                    scaleY = sc
                                    rotationZ = 360f * t
                                }
                        )
                    }

                    // المربع التركواز
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = logoAlpha.value
                                scaleX = logoScale.value
                                scaleY = logoScale.value
                            }
                            .size(100.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Teal)
                    )

                    // القبعة
                    Icon(
                        imageVector = Icons.Filled.School,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(46.dp)
                            .graphicsLayer {
                                val k = if (toss < 0.6f) toss / 0.6f else 0f
                                val lift = sin(PI * k).toFloat()
                                translationY = -34f * density * lift
                                rotationZ = 16f * sin(2 * PI * k).toFloat()
                                val sc = logoScale.value * (1f + 0.18f * lift)
                                scaleX = sc
                                scaleY = sc
                                alpha = logoAlpha.value
                            }
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text("ACADEMY", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("LEARN. GROW. SUCCEED.", color = TealLight, fontSize = 13.sp, maxLines = 1)
                Spacer(Modifier.height(28.dp))

                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF2A4166))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(p.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(3.dp))
                            .background(Brush.horizontalGradient(listOf(Teal, TealLight)))
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "${(p * 100).toInt()}%",
                    color = TealLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))
                Text(message, color = Color(0xFFB8C4D6), fontSize = 12.sp)

                Spacer(Modifier.height(32.dp))
                Text(
                    "Your Learning Journey Starts Here",
                    color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(4.dp))
                Text("A smarter way to learn", color = Color(0xFF8FA0B8), fontSize = 11.sp)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    AcademyTheme { SplashScreen(previewProgress = 0.6f) }
}