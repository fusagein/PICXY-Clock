package com.monoclock.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.monoclock.app.alarm.AlarmScheduler
import com.monoclock.app.data.ClockStorage
import com.monoclock.app.ui.components.MinimalBottomBar
import com.monoclock.app.ui.components.NavTab
import com.monoclock.app.ui.screens.AlarmScreen
import com.monoclock.app.ui.screens.ClockScreen
import com.monoclock.app.ui.screens.StopwatchScreen
import com.monoclock.app.ui.screens.StopwatchState
import com.monoclock.app.ui.screens.TimerScreen
import com.monoclock.app.ui.screens.TimerState
import com.monoclock.app.ui.theme.MonoClockTheme
import com.monoclock.app.ui.theme.MonoColors

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        AlarmScheduler.ensureNotificationChannel(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            MonoClockTheme {
                MonoClockApp()
            }
        }
    }
}

@Composable
private fun MonoClockApp() {
    val context = LocalContext.current
    val storage = remember { ClockStorage(context) }

    var selectedTab by remember { mutableStateOf(NavTab.CLOCK) }
    var is24Hour by remember { mutableStateOf(storage.is24Hour()) }
    var isAnalog by remember { mutableStateOf(storage.isAnalogPreferred()) }
    var worldZones by remember { mutableStateOf(storage.loadWorldZones()) }
    var alarms by remember { mutableStateOf(storage.loadAlarms()) }

    val stopwatchState = remember { StopwatchState() }
    val timerState = remember { TimerState() }

    Scaffold(
        containerColor = MonoColors.PureBlack,
        bottomBar = {
            MinimalBottomBar(
                selectedTab = selectedTab,
                onSelect = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MonoColors.PureBlack)
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    val offset = if (forward) 36 else -36
                    (slideInHorizontally(tween(220)) { offset } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(170)) { -offset } + fadeOut(tween(150)))
                },
                label = "main_tab_transition"
            ) { tab ->
                when (tab) {
                    NavTab.CLOCK -> ClockScreen(
                        is24Hour = is24Hour,
                        onToggle24Hour = {
                            is24Hour = !is24Hour
                            storage.set24Hour(is24Hour)
                        },
                        isAnalog = isAnalog,
                        onToggleAnalog = {
                            isAnalog = !isAnalog
                            storage.setAnalogPreferred(isAnalog)
                        },
                        worldZones = worldZones,
                        onAddWorldZone = { zone ->
                            if (!worldZones.contains(zone)) {
                                worldZones = worldZones + zone
                                storage.saveWorldZones(worldZones)
                            }
                        },
                        onRemoveWorldZone = { zone ->
                            worldZones = worldZones - zone
                            storage.saveWorldZones(worldZones)
                        }
                    )

                    NavTab.ALARM -> AlarmScreen(
                        alarms = alarms,
                        is24Hour = is24Hour,
                        onToggleAlarm = { alarm, enabled ->
                            val updatedItem = alarm.copy(enabled = enabled)
                            alarms = alarms.map { if (it.id == alarm.id) updatedItem else it }
                            storage.saveAlarms(alarms)
                            if (enabled) AlarmScheduler.schedule(context, updatedItem)
                            else AlarmScheduler.cancel(context, alarm.id)
                        },
                        onSaveAlarm = { saved ->
                            val exists = alarms.any { it.id == saved.id }
                            alarms = if (exists) alarms.map { if (it.id == saved.id) saved else it } else alarms + saved
                            storage.saveAlarms(alarms)
                            AlarmScheduler.schedule(context, saved)
                        },
                        onDeleteAlarm = { id ->
                            alarms = alarms.filterNot { it.id == id }
                            storage.saveAlarms(alarms)
                            AlarmScheduler.cancel(context, id)
                        }
                    )

                    NavTab.STOPWATCH -> StopwatchScreen(state = stopwatchState)

                    NavTab.TIMER -> TimerScreen(state = timerState)
                }
            }
        }
    }
}
