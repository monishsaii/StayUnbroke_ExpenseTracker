package com.example.expensetracker.ui.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val SPLASH_DURATION_MS = 1600L

/**
 * Boot screen: badge mark + one randomly-picked finance quote, shown for
 * ~1.6s before onFinished() fires and the NavGraph moves to Login/Dashboard.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val quote = remember { FINANCE_QUOTES.random() }
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(targetValue = if (visible) 1f else 0f, animationSpec = tween(400), label = "splashFade")

    LaunchedEffect(Unit) {
        visible = true
        delay(SPLASH_DURATION_MS)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C2A4E)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(32.dp).alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AppMark()

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(20.dp))

            Text(
                text = "StayUnBroke",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium
            )

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(40.dp))

            Text(
                text = "\u201C${quote.first}\u201D",
                color = Color(0xFF80DEEA),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                fontStyle = FontStyle.Italic
            )
            Text(
                text = "\u2014 ${quote.second}",
                color = Color(0xFFB0BEC5),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

/** Simplified Compose re-draw of the launcher mark: badge + ascending bars, flat colors only. */
@Composable
private fun AppMark() {
    Box(
        modifier = Modifier
            .size(96.dp)
            .background(Color(0xFF164A85), RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(56.dp)) {
            val barWidth = size.width * 0.16f
            val gap = size.width * 0.08f
            val barColor = Color(0xFF26C6DA)

            drawRect(
                color = barColor,
                topLeft = androidx.compose.ui.geometry.Offset(0f, size.height * 0.55f),
                size = androidx.compose.ui.geometry.Size(barWidth, size.height * 0.45f)
            )
            drawRect(
                color = barColor,
                topLeft = androidx.compose.ui.geometry.Offset(barWidth + gap, size.height * 0.35f),
                size = androidx.compose.ui.geometry.Size(barWidth, size.height * 0.65f)
            )
            drawRect(
                color = barColor,
                topLeft = androidx.compose.ui.geometry.Offset((barWidth + gap) * 2, size.height * 0.1f),
                size = androidx.compose.ui.geometry.Size(barWidth, size.height * 0.9f)
            )
        }
    }
}
