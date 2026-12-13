package com.monoclock.app.ui.screens

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoclock.app.R
import com.monoclock.app.alarm.AlarmAlertActivity
import com.monoclock.app.alarm.AlarmScheduler
import com.monoclock.app.ui.components.AnimatedDigitText
import com.monoclock.app.ui.components.LocalHapticsEnabled
import com.monoclock.app.ui.components.MinimalIconButton
import com.monoclock.app.ui.components.MinimalPillButton
import com.monoclock.app.ui.components.TablerIcon
import com.monoclock.app.ui.theme.MonoColors
import com.monoclock.app.util.TimeFormatters

@Stable
class TimerState {
    var inputDigits by mutableStateOf("")
    var isActiveSession by mutableStateOf(false)
    var isRunning by mutableStateOf(false)
    var isFinished by mutableStateOf(false)
    var totalDurationMs by mutableLongStateOf(0L)
    var remainingMs by mutableLongStateOf(0L)
    var endRealtimeMs by mutableLongStateOf(0L)

    fun appendDigit(d: String) {
        if (inputDigits.length >= 6) return
        if (inputDigits.isEmpty() && d == "0") return
        inputDigits += d
    }

    fun backspace() {
        if (inputDigits.isNotEmpty()) inputDigits = inputDigits.dropLast(1)
    }

    fun clearInput() {
        inputDigits = ""
    }

    fun parsedInputMs(): Long {
        val padded = inputDigits.padStart(6, '0')
        val h = padded.substring(0, 2).toLong()
        val m = padded.substring(2, 4).toLong()
        val s = padded.substring(4, 6).toLong()
        return ((h * 3600L) + (m * 60L) + s) * 1000L
    }

    fun startFromInput(context: Context) {
        val ms = parsedInputMs()
        if (ms <= 0L) return
        startWithDuration(context, ms)
    }

    fun startWithDuration(context: Context, ms: Long) {
        totalDurationMs = ms
        remainingMs = ms
        endRealtimeMs = SystemClock.elapsedRealtime() + ms
        isActiveSession = true
        isRunning = true
        isFinished = false
        AlarmScheduler.scheduleTimer(context, ms, "Timer Complete")
    }

    fun togglePauseResume(context: Context) {
        if (isFinished) {
            reset(context)
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (isRunning) {
            remainingMs = (endRealtimeMs - now).coerceAtLeast(0L)
            isRunning = false
            AlarmScheduler.cancelTimer(context)
        } else {
            endRealtimeMs = now + remainingMs
            isRunning = true
            AlarmScheduler.scheduleTimer(context, remainingMs, "Timer Complete")
        }
    }

    fun addOneMinute(context: Context) {
        val extra = 60_000L
        totalDurationMs += extra
        remainingMs += extra
        if (isRunning) {
            endRealtimeMs += extra
            AlarmScheduler.scheduleTimer(context, (endRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(1000L), "Timer Complete")
        }
        isFinished = false
    }

    fun reset(context: Context) {
        isRunning = false
        isActiveSession = false
        isFinished = false
        remainingMs = 0L
        totalDurationMs = 0L
        AlarmScheduler.cancelTimer(context)
    }

    fun tickFrame(): Boolean {
        if (!isRunning) return false
        val rem = (endRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        remainingMs = rem
        if (rem <= 0L) {
            isRunning = false
            isFinished = true
            return true
        }
        return false
    }
}

@Composable
fun TimerScreen(
    state: TimerState,
    animateDigits: Boolean,
    hasMissingPermissions: Boolean,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(state.isRunning) {
        while (state.isRunning) {
            withFrameNanos {
                val justFinished = state.tickFrame()
                if (justFinished) {
                    AlarmScheduler.cancelTimer(context)
                    context.startActivity(
                        Intent(context, AlarmAlertActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(AlarmScheduler.EXTRA_ALARM_ID, AlarmScheduler.TIMER_ALARM_ID)
                            putExtra(AlarmScheduler.EXTRA_IS_TIMER, true)
                            putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, "Timer Complete")
                        }
                    )
                }
            }
        }
    }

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
                Text("TIMER", style = MaterialTheme.typography.labelMedium, color = MonoColors.TextSecondary)
                if (state.isActiveSession) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (state.isFinished) "DONE" else if (state.isRunning) "RUNNING" else "PAUSED",
                        style = MaterialTheme.typography.labelSmall,
                        color = MonoColors.PureWhite
                    )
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

        AnimatedContent(
            targetState = state.isActiveSession,
            transitionSpec = {
                (fadeIn(tween(260)) + scaleIn(initialScale = 0.95f, animationSpec = spring(dampingRatio = 0.85f))) togetherWith
                    (fadeOut(tween(180)) + scaleOut(targetScale = 0.97f))
            },
            modifier = Modifier.weight(1f),
            label = "timer_mode"
        ) { active ->
            if (active) {
                TimerRunningContent(state = state, animateDigits = animateDigits)
            } else {
                TimerSetupContent(state = state)
            }
        }
    }
}

@Composable
private fun TimerSetupContent(state: TimerState) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val hapticsOn = LocalHapticsEnabled.current
    val padded = state.inputDigits.padStart(6, '0')
    val hh = padded.substring(0, 2)
    val mm = padded.substring(2, 4)
    val ss = padded.substring(4, 6)
    val hasInput = state.inputDigits.isNotEmpty()

    val presets = listOf(
        "1m" to 60_000L,
        "3m" to 180_000L,
        "5m" to 300_000L,
        "10m" to 600_000L,
        "15m" to 900_000L,
        "30m" to 1_800_000L
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 12.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                TimeUnitDisplay(hh, "h", active = hh != "00")
                Spacer(modifier = Modifier.size(14.dp))
                TimeUnitDisplay(mm, "m", active = mm != "00" || hh != "00")
                Spacer(modifier = Modifier.size(14.dp))
                TimeUnitDisplay(ss, "s", active = hasInput)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                presets.forEach { (label, durationMs) ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MonoColors.SurfaceElevated)
                            .border(1.dp, MonoColors.Hairline, CircleShape)
                            .clickable {
                                if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                state.startWithDuration(context, durationMs)
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall, color = MonoColors.OffWhite)
                    }
                }
            }
        }

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("C", "0", "DEL")
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    row.forEach { key ->
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(if (key == "C" || key == "DEL") MonoColors.SurfaceDark else MonoColors.SurfaceElevated)
                                .border(1.dp, MonoColors.Hairline, CircleShape)
                                .clickable {
                                    if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    when (key) {
                                        "C" -> state.clearInput()
                                        "DEL" -> state.backspace()
                                        else -> state.appendDigit(key)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (key == "DEL") {
                                TablerIcon(R.drawable.ic_tabler_backspace, tint = MonoColors.TextSecondary, size = 22.dp)
                            } else {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Light,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (key == "C") MonoColors.TextSecondary else MonoColors.PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        MinimalPillButton(
            text = "Start Timer",
            iconRes = R.drawable.ic_tabler_player_play,
            onClick = { state.startFromInput(context) },
            primary = true,
            enabled = hasInput,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun TimeUnitDisplay(digits: String, unit: String, active: Boolean) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = digits,
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 46.sp,
                fontWeight = FontWeight.Light,
                fontFeatureSettings = "tnum"
            ),
            color = if (active) MonoColors.PureWhite else MonoColors.TextMuted
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.labelMedium,
            color = MonoColors.TextMuted,
            modifier = Modifier.padding(start = 2.dp, bottom = 10.dp)
        )
    }
}

@Composable
private fun TimerRunningContent(state: TimerState, animateDigits: Boolean) {
    val context = LocalContext.current
    val progress = if (state.totalDurationMs > 0L) {
        (state.remainingMs.toFloat() / state.totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val pulseTransition = rememberInfiniteTransition(label = "timer_done_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "done_pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.size(286.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 3.dp.toPx()
                val pad = 12.dp.toPx()
                val diameter = size.minDimension - pad * 2
                val radius = diameter / 2f
                val cx = size.width / 2f
                val cy = size.height / 2f

                drawCircle(
                    color = MonoColors.Hairline,
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.2.dp.toPx())
                )

                if (state.isFinished) {
                    drawCircle(
                        color = MonoColors.PureWhite.copy(alpha = 0.5f * pulse),
                        radius = radius * pulse,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                } else if (progress > 0f) {
                    drawArc(
                        color = MonoColors.PureWhite,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedDigitText(
                    text = TimeFormatters.formatTimerDisplay(state.remainingMs),
                    animate = animateDigits,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2.0).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MonoColors.PureWhite
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (!state.isFinished) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MonoColors.SurfaceElevated)
                            .border(1.dp, MonoColors.Hairline, CircleShape)
                            .clickable { state.addOneMinute(context) }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TablerIcon(R.drawable.ic_tabler_plus, tint = MonoColors.OffWhite, size = 13.dp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("1m", style = MaterialTheme.typography.labelSmall, color = MonoColors.OffWhite)
                    }
                } else {
                    Text("TIME'S UP", style = MaterialTheme.typography.labelMedium, color = MonoColors.TextSecondary)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MinimalPillButton(
                text = "Cancel",
                iconRes = R.drawable.ic_tabler_x,
                onClick = { state.reset(context) },
                primary = false,
                modifier = Modifier.weight(1f)
            )
            MinimalPillButton(
                text = when {
                    state.isFinished -> "Done"
                    state.isRunning -> "Pause"
                    else -> "Resume"
                },
                iconRes = when {
                    state.isFinished -> R.drawable.ic_tabler_check
                    state.isRunning -> R.drawable.ic_tabler_player_pause
                    else -> R.drawable.ic_tabler_player_play
                },
                onClick = { state.togglePauseResume(context) },
                primary = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
