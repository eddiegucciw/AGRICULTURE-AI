package com.agricultureai.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.agricultureai.app.R
import com.agricultureai.app.ui.theme.Forest
import com.agricultureai.app.ui.theme.Gold
import com.agricultureai.app.ui.theme.NeonGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val HEALTH_URL =
    "https://agriculture-ai-api.onrender.com/health"

private val healthClient = OkHttpClient.Builder()
    .connectTimeout(12, TimeUnit.SECONDS)
    .readTimeout(12, TimeUnit.SECONDS)
    .callTimeout(15, TimeUnit.SECONDS)
    .build()

private suspend fun isBackendHealthy(): Boolean =
    withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(HEALTH_URL)
            .get()
            .build()

        try {
            healthClient.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (_: IOException) {
            false
        }
    }

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 0.88f,
            animationSpec = tween(durationMillis = 1500)
        )

        var backendReady = false

        while (!backendReady) {
            backendReady = isBackendHealthy()

            if (!backendReady) {
                delay(2500)
            }
        }

        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 500)
        )

        delay(120)
        onFinished()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Forest)
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.agriculture_ai_splash
            ),
            contentDescription = "AGRICULTURE AI loading screen",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.79f)
                .padding(bottom = maxHeight * 0.207f)
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Transparent)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val barWidth = size.width * progress.value

                if (barWidth > 0f) {
                    drawRoundRect(
                        color = NeonGreen,
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(size.height / 2f)
                    )

                    drawRoundRect(
                        color = Gold.copy(alpha = 0.75f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(size.height / 2f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
        }
    }
}
