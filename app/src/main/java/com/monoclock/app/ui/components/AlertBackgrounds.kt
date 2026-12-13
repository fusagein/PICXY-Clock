package com.monoclock.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.monoclock.app.data.AlertBackgroundPreset
import com.monoclock.app.ui.theme.MonoColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun AlertBackgroundLayer(
    preset: AlertBackgroundPreset,
    customImagePath: String,
    dimPercent: Int,
    modifier: Modifier = Modifier
) {
    var loadedBitmap by remember(customImagePath, preset) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(customImagePath, preset) {
        loadedBitmap = if (preset == AlertBackgroundPreset.CUSTOM_IMAGE && customImagePath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                decodeSampledBitmap(customImagePath, reqWidth = 1080, reqHeight = 1920)
            }
        } else {
            null
        }
    }

    val effectivePreset = if (preset == AlertBackgroundPreset.CUSTOM_IMAGE && loadedBitmap == null) {
        AlertBackgroundPreset.PULSE_RINGS
    } else {
        preset
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MonoColors.PureBlack)
    ) {
        when (effectivePreset) {
            AlertBackgroundPreset.PURE_BLACK -> {
                // Pure OLED #000000 canvas
            }

            AlertBackgroundPreset.PULSE_RINGS -> {
                PulseRingsBackground()
            }

            AlertBackgroundPreset.MINIMAL_GRID -> {
                MinimalGridBackground()
            }

            AlertBackgroundPreset.RADIAL_GLOW -> {
                RadialGlowBackground()
            }

            AlertBackgroundPreset.ORBITAL_SWEEP -> {
                OrbitalSweepBackground()
            }

            AlertBackgroundPreset.CUSTOM_IMAGE -> {
                val bmp = loadedBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    val alpha = (dimPercent.coerceIn(0, 90) / 100f)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MonoColors.PureBlack.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

@Composable
private fun PulseRingsBackground() {
    val transition = rememberInfiniteTransition(label = "bg_pulse")
    val p1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_1"
    )
    val p2 by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_2"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.45f
        val maxR = size.maxDimension * 0.55f

        listOf(p1, p2 % 1f).forEach { phase ->
            val r = maxR * (0.18f + phase * 0.82f)
            val alpha = (1f - phase).coerceIn(0f, 1f) * 0.28f
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
    }
}

@Composable
private fun MinimalGridBackground() {
    val transition = rememberInfiniteTransition(label = "bg_grid")
    val scan by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "grid_scan"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 28.dp.toPx()
        val scanY = size.height * scan
        var y = step / 2f
        while (y < size.height) {
            val dist = kotlin.math.abs(y - scanY)
            val boost = (1f - (dist / (size.height * 0.22f)).coerceIn(0f, 1f)) * 0.28f
            var x = step / 2f
            while (x < size.width) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f + boost),
                    radius = 1.2.dp.toPx(),
                    center = Offset(x, y)
                )
                x += step
            }
            y += step
        }
    }
}

@Composable
private fun RadialGlowBackground() {
    val transition = rememberInfiniteTransition(label = "bg_glow")
    val breathe by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_breathe"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.44f)
        val radius = size.minDimension * 0.85f * breathe
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.22f * breathe),
                    Color.White.copy(alpha = 0.06f),
                    Color.Black
                ),
                center = center,
                radius = radius
            )
        )
    }
}

@Composable
private fun OrbitalSweepBackground() {
    val transition = rememberInfiniteTransition(label = "bg_orbit")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6500, easing = LinearEasing), RepeatMode.Restart),
        label = "orbit_rot"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.45f
        val rOuter = size.minDimension * 0.43f
        val rInner = size.minDimension * 0.31f

        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = rOuter,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        drawArc(
            color = Color.White.copy(alpha = 0.45f),
            startAngle = angle,
            sweepAngle = 84f,
            useCenter = false,
            topLeft = Offset(cx - rOuter, cy - rOuter),
            size = Size(rOuter * 2f, rOuter * 2f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.06f),
            radius = rInner,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        drawArc(
            color = Color.White.copy(alpha = 0.30f),
            startAngle = -angle * 1.3f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = Offset(cx - rInner, cy - rInner),
            size = Size(rInner * 2f, rInner * 2f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

private fun decodeSampledBitmap(path: String, reqWidth: Int, reqHeight: Int): ImageBitmap? {
    return try {
        val file = File(path)
        if (!file.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var inSampleSize = 1
        val halfH = bounds.outHeight / 2
        val halfW = bounds.outWidth / 2
        while (halfH / inSampleSize >= reqHeight && halfW / inSampleSize >= reqWidth) {
            inSampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        BitmapFactory.decodeFile(path, opts)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}
