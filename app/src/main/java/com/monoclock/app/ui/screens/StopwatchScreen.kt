package com.monoclock.app.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoclock.app.R
import com.monoclock.app.ui.components.MinimalIconButton
import com.monoclock.app.ui.components.MinimalPillButton
import com.monoclock.app.ui.components.TablerIcon
import com.monoclock.app.ui.theme.MonoColors
import com.monoclock.app.util.TimeFormatters
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class LapRecord(
    val number: Int,
    val splitMs: Long,
    val totalMs: Long
)

@Stable
class StopwatchState {
    var isRunning by mutableStateOf(false)
    var accumulatedMs by mutableLongStateOf(0L)
    var startRealtimeMs by mutableLongStateOf(0L)
    var displayElapsedMs by mutableLongStateOf(0L)
    val laps = mutableStateListOf<LapRecord>()

    fun toggleStartPause() {
        val now = SystemClock.elapsedRealtime()
        if (isRunning) {
            accumulatedMs += (now - startRealtimeMs)
            displayElapsedMs = accumulatedMs
            isRunning = false
        } else {
            startRealtimeMs = now
            isRunning = true
        }
    }

    fun recordLap() {
        val total = currentElapsed()
        val prevTotal = laps.firstOrNull()?.totalMs ?: 0L
        val split = (total - prevTotal).coerceAtLeast(0L)
        laps.add(0, LapRecord(number = laps.size + 1, splitMs = split, totalMs = total))
    }

    fun reset() {
        isRunning = false
        accumulatedMs = 0L
        startRealtimeMs = 0L
        displayElapsedMs = 0L
        laps.clear()
    }

    fun currentElapsed(): Long {
        return if (isRunning) {
            accumulatedMs + (SystemClock.elapsedRealtime() - startRealtimeMs)
        } else {
            accumulatedMs
        }
    }

    fun syncFrame() {
        if (isRunning) {
            displayElapsedMs = currentElapsed()
        }
    }
}

@Composable
fun StopwatchScreen(
    state: StopwatchState,
    hasMissingPermissions: Boolean,
    onOpenSettings: () -> Unit
) {
    LaunchedEffect(state.isRunning) {
        while (state.isRunning) {
            withFrameNanos { state.syncFrame() }
        }
    }

    val elapsed = state.displayElapsedMs
    val mainText = TimeFormatters.formatStopwatchMain(elapsed)
    val centisText = TimeFormatters.formatStopwatchCentis(elapsed)
    val sweepFraction = ((elapsed % 60_000L) / 60_000f)

    val fastestLapNumber = if (state.laps.size >= 2) state.laps.minByOrNull { it.splitMs }?.number else null
    val slowestLapNumber = if (state.laps.size >= 2) state.laps.maxByOrNull { it.splitMs }?.number else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MonoColors.PureBlack)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("STOPWATCH", style = MaterialTheme.typography.labelMedium, color = MonoColors.TextSecondary)
                if (state.laps.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("${state.laps.size} LAPS", style = MaterialTheme.typography.labelSmall, color = MonoColors.TextMuted)
                }
            }

            MinimalIconButton(
                onClick = onOpenSettings,
                size = 36.dp,
                showBadgeDot = hasMissingPermissions
            ) { tint ->
                TablerIcon(R.drawable.ic_tabler_settings, tint = tint, size = 18.dp)
            }
        }

        Box(modifier = Modifier.size(256.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 2.2.dp.toPx()
                val pad = 10.dp.toPx()
                val diameter = size.minDimension - pad * 2
                val radius = diameter / 2f
                val cx = size.width / 2f
                val cy = size.height / 2f

                drawCircle(
                    color = MonoColors.Hairline,
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )

                for (i in 0 until 60) {
                    val angle = (i * 6.0 - 90.0) * PI / 180.0
                    val isMajor = i % 5 == 0
                    val inner = radius - if (isMajor) 10.dp.toPx() else 5.dp.toPx()
                    val outer = radius - 2.dp.toPx()
                    drawLine(
                        color = if (isMajor) MonoColors.SubtleBorder else MonoColors.Hairline,
                        start = Offset(cx + (inner * cos(angle)).toFloat(), cy + (inner * sin(angle)).toFloat()),
                        end = Offset(cx + (outer * cos(angle)).toFloat(), cy + (outer * sin(angle)).toFloat()),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val sweepDeg = sweepFraction * 360f
                if (sweepDeg > 0.2f) {
                    drawArc(
                        color = MonoColors.PureWhite,
                        startAngle = -90f,
                        sweepAngle = sweepDeg,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }

                val headAngle = (sweepDeg - 90.0) * PI / 180.0
                val dotCenter = Offset(
                    cx + (radius * cos(headAngle)).toFloat(),
                    cy + (radius * sin(headAngle)).toFloat()
                )
                drawCircle(color = MonoColors.PureWhite.copy(alpha = 0.24f), radius = 8.dp.toPx(), center = dotCenter)
                drawCircle(color = MonoColors.PureWhite, radius = 3.5.dp.toPx(), center = dotCenter)
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = mainText,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 50.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2.0).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MonoColors.PureWhite
                )
                Text(
                    text = centisText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Light,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MonoColors.TextSecondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.isRunning) {
                MinimalPillButton(
                    text = "Lap",
                    iconRes = R.drawable.ic_tabler_flag,
                    onClick = { state.recordLap() },
                    primary = false,
                    modifier = Modifier.weight(1f)
                )
                MinimalPillButton(
                    text = "Pause",
                    iconRes = R.drawable.ic_tabler_player_pause,
                    onClick = { state.toggleStartPause() },
                    primary = true,
                    modifier = Modifier.weight(1f)
                )
            } else if (elapsed > 0L) {
                MinimalPillButton(
                    text = "Reset",
                    iconRes = R.drawable.ic_tabler_rotate_clockwise,
                    onClick = { state.reset() },
                    primary = false,
                    modifier = Modifier.weight(1f)
                )
                MinimalPillButton(
                    text = "Resume",
                    iconRes = R.drawable.ic_tabler_player_play,
                    onClick = { state.toggleStartPause() },
                    primary = true,
                    modifier = Modifier.weight(1f)
                )
            } else {
                MinimalPillButton(
                    text = "Start",
                    iconRes = R.drawable.ic_tabler_player_play,
                    onClick = { state.toggleStartPause() },
                    primary = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(state.laps, key = { it.number }) { lap ->
                val badge = when (lap.number) {
                    fastestLapNumber -> "FAST"
                    slowestLapNumber -> "SLOW"
                    else -> null
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MonoColors.SurfaceDark)
                        .border(1.dp, MonoColors.Hairline, RoundedCornerShape(16.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = String.format(Locale.US, "%02d", lap.number),
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = MonoColors.TextSecondary
                        )
                        if (badge != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (badge == "FAST") MonoColors.PureWhite else MonoColors.SurfaceElevated)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (badge == "FAST") MonoColors.PureBlack else MonoColors.TextSecondary
                                )
                            }
                        }
                    }

                    Text(
                        text = "+${TimeFormatters.formatStopwatchFull(lap.splitMs)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MonoColors.TextSecondary
                    )

                    Text(
                        text = TimeFormatters.formatStopwatchFull(lap.totalMs),
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        color = MonoColors.PureWhite
                    )
                }
            }
        }
    }
}
