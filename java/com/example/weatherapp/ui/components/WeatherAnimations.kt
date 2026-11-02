package com.example.weatherapp.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun WeatherBackground(conditionId: Int, modifier: Modifier = Modifier) {
    val colors = when (conditionId) {
        in 200..232 -> listOf(Color(0xFF1a1a2e), Color(0xFF16213e))
        in 300..531 -> listOf(Color(0xFF2c3e50), Color(0xFF3498db))
        in 600..622 -> listOf(Color(0xFF8e9eab), Color(0xFFeef2f3))
        in 701..781 -> listOf(Color(0xFF606c88), Color(0xFF3f4c6b))
        800 -> listOf(Color(0xFF2193b0), Color(0xFF6dd5ed))
        in 801..804 -> listOf(Color(0xFF757f9a), Color(0xFFd7dde8))
        else -> listOf(Color(0xFF2193b0), Color(0xFF6dd5ed))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors))
    )
}

@Composable
fun WeatherParticles(conditionId: Int, modifier: Modifier = Modifier) {
    when (conditionId) {
        in 200..531 -> RainEffect(modifier)
        in 600..622 -> SnowEffect(modifier)
        800 -> SunGlow(modifier)
    }
}

@Composable
private fun RainEffect(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "rain")
    val offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainDrop"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val rng = Random(42)
        repeat(80) {
            val x = rng.nextFloat() * size.width
            val baseY = rng.nextFloat() * size.height
            val y = (baseY + offset * size.height) % size.height
            val len = 12f + rng.nextFloat() * 18f

            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(x, y),
                end = Offset(x - 1.5f, y + len),
                strokeWidth = 1.5f
            )
        }
    }
}

@Composable
private fun SnowEffect(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "snow")
    val offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowfall"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val rng = Random(77)
        repeat(50) {
            val x = rng.nextFloat() * size.width
            val baseY = rng.nextFloat() * size.height
            val y = (baseY + offset * size.height) % size.height
            val radius = 2f + rng.nextFloat() * 3.5f
            val wobble = sin(offset * 2 * Math.PI.toFloat() + rng.nextFloat() * 6f) * 15f

            drawCircle(
                color = Color.White.copy(alpha = 0.5f),
                radius = radius,
                center = Offset(x + wobble, y)
            )
        }
    }
}

@Composable
private fun SunGlow(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "sun")
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunPulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.8f, size.height * 0.08f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x55FFD700),
                    Color(0x20FFD700),
                    Color.Transparent
                ),
                center = center,
                radius = 220f * pulse
            ),
            center = center,
            radius = 220f * pulse
        )
    }
}
