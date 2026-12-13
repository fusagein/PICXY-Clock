package com.monoclock.app.alarm

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.monoclock.app.R
import com.monoclock.app.data.AlertBackgroundPreset
import com.monoclock.app.data.AppSettings
import com.monoclock.app.data.ClockStorage
import com.monoclock.app.ui.components.AlertBackgroundLayer
import com.monoclock.app.ui.theme.MonoClockTheme
import com.monoclock.app.ui.theme.MonoColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class AlarmAlertActivity : ComponentActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var fadeJob: Job? = null
    private var silenceJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            km.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }

        val storage = ClockStorage(this)
        val settings = storage.loadSettings()

        val alarmId = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_ID, 0)
        val isTimer = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_TIMER, false)
        val isPreview = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_PREVIEW, false)
        val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL)
            ?: if (isTimer) "Timer Complete" else "Alarm"

        if (!isPreview) {
            startAlarmFeedback(settings, isTimer)
            if (settings.autoSilenceMinutes > 0) {
                silenceJob = lifecycleScope.launch {
                    delay(settings.autoSilenceMinutes * 60_000L)
                    stopAlarmFeedback(alarmId)
                    finish()
                }
            }
        }

        setContent {
            MonoClockTheme {
                AlarmRingingScreen(
                    label = label,
                    isTimer = isTimer,
                    isPreview = isPreview,
                    settings = settings,
                    onSecondaryAction = {
                        stopAlarmFeedback(alarmId)
                        if (!isPreview) {
                            if (isTimer) {
                                AlarmScheduler.scheduleTimer(this, 60_000L, "Timer +1m")
                            } else {
                                AlarmScheduler.scheduleSnooze(this, alarmId, label, settings.snoozeMinutes)
                            }
                        }
                        finish()
                    },
                    onDismiss = {
                        stopAlarmFeedback(alarmId)
                        finish()
                    }
                )
            }
        }
    }

    private fun startAlarmFeedback(settings: AppSettings, isTimer: Boolean) {
        val customUriStr = if (isTimer) settings.timerSoundUri else settings.alarmRingtoneUri
        val uri: Uri? = if (customUriStr.isNotBlank()) {
            Uri.parse(customUriStr)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        }

        if (uri != null) {
            try {
                val targetVol = (settings.alarmVolumePercent.coerceIn(10, 100) / 100f)
                val startVol = if (settings.gradualVolume) 0.08f else targetVol

                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(this@AlarmAlertActivity, uri)
                    isLooping = true
                    setVolume(startVol, startVol)
                    prepare()
                    start()
                }
                mediaPlayer = player

                if (settings.gradualVolume) {
                    fadeJob = lifecycleScope.launch {
                        val steps = 30
                        for (i in 1..steps) {
                            delay(500L)
                            val frac = i / steps.toFloat()
                            val v = startVol + (targetVol - startVol) * frac
                            runCatching { player.setVolume(v, v) }
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }

        if (settings.vibrateOnAlert) {
            try {
                vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }
                val pattern = if (isTimer) longArrayOf(0, 350, 250, 350, 600) else longArrayOf(0, 500, 500)
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } catch (_: Exception) {
            }
        }
    }

    private fun stopAlarmFeedback(alarmId: Int) {
        fadeJob?.cancel()
        silenceJob?.cancel()
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        vibrator?.cancel()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(alarmId + 20000)
    }

    override fun onDestroy() {
        fadeJob?.cancel()
        silenceJob?.cancel()
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        vibrator?.cancel()
        super.onDestroy()
    }
}

@Composable
private fun AlarmRingingScreen(
    label: String,
    isTimer: Boolean,
    isPreview: Boolean,
    settings: AppSettings,
    onSecondaryAction: () -> Unit,
    onDismiss: () -> Unit
) {
    var nowText by remember {
        mutableStateOf(
            LocalTime.now().format(
                DateTimeFormatter.ofPattern(if (settings.is24Hour) "HH:mm" else "hh:mm", Locale.US)
            )
        )
    }
    LaunchedEffect(settings.is24Hour) {
        while (true) {
            nowText = LocalTime.now().format(
                DateTimeFormatter.ofPattern(if (settings.is24Hour) "HH:mm" else "hh:mm", Locale.US)
            )
            delay(1000L)
        }
    }

    val bgPreset: AlertBackgroundPreset = if (isTimer) settings.timerBackground else settings.alarmBackground
    val customImgPath: String = if (isTimer) settings.timerCustomImagePath else settings.alarmCustomImagePath
    val dimPercent: Int = if (isTimer) settings.timerOverlayDimPercent else settings.alarmOverlayDimPercent

    Box(modifier = Modifier.fillMaxSize()) {
        AlertBackgroundLayer(
            preset = bgPreset,
            customImagePath = customImgPath,
            dimPercent = dimPercent
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Minimalist Pill Badge
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MonoColors.PureBlack.copy(alpha = 0.55f))
                    .border(1.dp, MonoColors.PureWhite.copy(alpha = 0.16f), CircleShape)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(
                        if (isTimer) R.drawable.ic_tabler_hourglass else R.drawable.ic_tabler_alarm
                    ),
                    contentDescription = null,
                    tint = MonoColors.PureWhite,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isPreview && isTimer -> "TIMER PREVIEW"
                        isPreview -> "ALARM PREVIEW"
                        isTimer -> "TIMER COMPLETE"
                        else -> "ALARM"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MonoColors.PureWhite
                )
            }

            // Center Hero Readout
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isTimer) "00:00" else nowText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 84.sp,
                        lineHeight = 88.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-3.5).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MonoColors.PureWhite
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = label.ifBlank { if (isTimer) "Time's up" else "Alarm" },
                    style = MaterialTheme.typography.titleLarge,
                    color = MonoColors.OffWhite.copy(alpha = 0.85f)
                )
            }

            // Bottom Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedButton(
                    onClick = onSecondaryAction,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MonoColors.PureWhite.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MonoColors.PureBlack.copy(alpha = 0.55f),
                        contentColor = MonoColors.PureWhite
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            if (isTimer) R.drawable.ic_tabler_plus else R.drawable.ic_tabler_zzz
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTimer) "+1 Min" else "Snooze ${settings.snoozeMinutes}m",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MonoColors.PureWhite,
                        contentColor = MonoColors.PureBlack
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_tabler_check),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPreview) "Close" else "Dismiss",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
