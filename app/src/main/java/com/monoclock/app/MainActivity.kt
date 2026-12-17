package com.monoclock.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.monoclock.app.alarm.AlarmScheduler
import com.monoclock.app.data.AlertBackgroundPreset
import com.monoclock.app.data.ClockStorage
import com.monoclock.app.ui.components.MinimalBottomBar
import com.monoclock.app.ui.components.NavTab
import com.monoclock.app.ui.components.ProvideMonoPreferences
import com.monoclock.app.ui.screens.AlarmScreen
import com.monoclock.app.ui.screens.ClockScreen
import com.monoclock.app.ui.screens.PermissionsSetupSheetContent
import com.monoclock.app.ui.screens.SettingsScreen
import com.monoclock.app.ui.screens.StopwatchScreen
import com.monoclock.app.ui.screens.StopwatchState
import com.monoclock.app.ui.screens.TimerScreen
import com.monoclock.app.ui.screens.TimerState
import com.monoclock.app.ui.theme.MonoClockTheme
import com.monoclock.app.ui.theme.MonoColors
import com.monoclock.app.util.PermissionHelper

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        AlarmScheduler.ensureNotificationChannel(this)

        setContent {
            MonoClockTheme {
                MonoClockApp(activity = this)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonoClockApp(activity: ComponentActivity) {
    val context = LocalContext.current
    val storage = remember { ClockStorage(context) }

    var settings by remember { mutableStateOf(storage.loadSettings()) }
    var selectedTab by remember { mutableStateOf(NavTab.CLOCK) }
    var showSettings by remember { mutableStateOf(false) }
    var worldZones by remember { mutableStateOf(storage.loadWorldZones()) }
    var alarms by remember { mutableStateOf(storage.loadAlarms()) }
    var permStatus by remember { mutableStateOf(PermissionHelper.checkStatus(context)) }
    var showPermissionsSheet by remember {
        mutableStateOf(!permStatus.allCriticalGranted && !settings.permissionsPromptDismissed)
    }

    val stopwatchState = remember { StopwatchState() }
    val timerState = remember { TimerState() }

    fun updateSettings(updated: com.monoclock.app.data.AppSettings) {
        settings = updated
        storage.saveSettings(updated)
    }

    // Keep Screen On live sync
    DisposableEffect(settings.keepScreenOn) {
        if (settings.keepScreenOn) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Refresh permissions every time user returns from Android System Settings
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permStatus = PermissionHelper.checkStatus(context)
    }

    // Runtime notification permission launcher
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        permStatus = PermissionHelper.checkStatus(context)
    }

    fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            PermissionHelper.openNotificationSettings(context)
        }
    }

    // Native Ringtone Pickers
    val alarmRingtoneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                res.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                res.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (uri != null) {
                val title = runCatching { RingtoneManager.getRingtone(context, uri)?.getTitle(context) }.getOrNull() ?: "Custom Sound"
                updateSettings(settings.copy(alarmRingtoneUri = uri.toString(), alarmRingtoneTitle = title))
            } else {
                updateSettings(settings.copy(alarmRingtoneUri = "", alarmRingtoneTitle = "System Default"))
            }
        }
    }

    val timerSoundLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                res.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                res.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (uri != null) {
                val title = runCatching { RingtoneManager.getRingtone(context, uri)?.getTitle(context) }.getOrNull() ?: "Custom Sound"
                updateSettings(settings.copy(timerSoundUri = uri.toString(), timerSoundTitle = title))
            } else {
                updateSettings(settings.copy(timerSoundUri = "", timerSoundTitle = "System Default"))
            }
        }
    }

    // Native Gallery Image Pickers for Custom Alert Backgrounds
    val alarmImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val savedPath = storage.importBackgroundImage(uri, "alert_bg_alarm.img")
            if (savedPath != null) {
                updateSettings(
                    settings.copy(
                        alarmBackground = AlertBackgroundPreset.CUSTOM_IMAGE,
                        alarmCustomImagePath = savedPath
                    )
                )
            }
        }
    }

    val timerImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val savedPath = storage.importBackgroundImage(uri, "alert_bg_timer.img")
            if (savedPath != null) {
                updateSettings(
                    settings.copy(
                        timerBackground = AlertBackgroundPreset.CUSTOM_IMAGE,
                        timerCustomImagePath = savedPath
                    )
                )
            }
        }
    }

    BackHandler(enabled = showSettings) {
        showSettings = false
    }

    ProvideMonoPreferences(
        hapticsEnabled = settings.hapticFeedback,
        animScale = settings.animationSpeed.durationScale
    ) {
        AnimatedContent(
            targetState = showSettings,
            transitionSpec = {
                val dur = (220 * settings.animationSpeed.durationScale).toInt().coerceIn(110, 380)
                if (targetState) {
                    (slideInHorizontally(tween(dur)) { it / 5 } + fadeIn(tween(dur))) togetherWith
                        (slideOutHorizontally(tween(dur)) { -it / 6 } + fadeOut(tween(dur)))
                } else {
                    (slideInHorizontally(tween(dur)) { -it / 6 } + fadeIn(tween(dur))) togetherWith
                        (slideOutHorizontally(tween(dur)) { it / 5 } + fadeOut(tween(dur)))
                }
            },
            label = "root_settings_switch"
        ) { inSettings ->
            if (inSettings) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MonoColors.PureBlack)
                        .statusBarsPadding()
                ) {
                    SettingsScreen(
                        settings = settings,
                        permissionStatus = permStatus,
                        onUpdateSettings = { updateSettings(it) },
                        onRequestNotificationPermission = { requestNotifications() },
                        onPickAlarmRingtone = {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Alarm Ringtone")
                                if (settings.alarmRingtoneUri.isNotBlank()) {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(settings.alarmRingtoneUri))
                                }
                            }
                            alarmRingtoneLauncher.launch(intent)
                        },
                        onPickTimerSound = {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Timer Sound")
                                if (settings.timerSoundUri.isNotBlank()) {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(settings.timerSoundUri))
                                }
                            }
                            timerSoundLauncher.launch(intent)
                        },
                        onPickAlarmImage = { alarmImageLauncher.launch(arrayOf("image/*")) },
                        onPickTimerImage = { timerImageLauncher.launch(arrayOf("image/*")) },
                        onBack = { showSettings = false }
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    val glassBackdrop = rememberLayerBackdrop {
                        drawRect(MonoColors.PureBlack)
                        drawContent()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(glassBackdrop)
                            .background(MonoColors.PureBlack)
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(bottom = 64.dp)
                    ) {
                        val dur = (220 * settings.animationSpeed.durationScale).toInt().coerceIn(100, 360)
                        val missingPerms = !permStatus.allCriticalGranted

                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val forward = targetState.ordinal > initialState.ordinal
                                val offset = if (forward) 36 else -36
                                (slideInHorizontally(tween(dur)) { offset } + fadeIn(tween(dur))) togetherWith
                                    (slideOutHorizontally(tween((dur * 0.78f).toInt())) { -offset } + fadeOut(tween((dur * 0.7f).toInt())))
                            },
                            label = "main_tab_transition"
                        ) { tab ->
                            when (tab) {
                                NavTab.CLOCK -> ClockScreen(
                                    settings = settings,
                                    hasMissingPermissions = missingPerms,
                                    onToggle24Hour = { updateSettings(settings.copy(is24Hour = !settings.is24Hour)) },
                                    onToggleAnalog = { updateSettings(settings.copy(isAnalog = !settings.isAnalog)) },
                                    onOpenSettings = { showSettings = true },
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
                                    is24Hour = settings.is24Hour,
                                    hasMissingPermissions = missingPerms,
                                    onOpenSettings = { showSettings = true },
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

                                NavTab.STOPWATCH -> StopwatchScreen(
                                    state = stopwatchState,
                                    hasMissingPermissions = missingPerms,
                                    onOpenSettings = { showSettings = true }
                                )

                                NavTab.TIMER -> TimerScreen(
                                    state = timerState,
                                    animateDigits = settings.animateDigits,
                                    hasMissingPermissions = missingPerms,
                                    onOpenSettings = { showSettings = true }
                                )
                            }
                        }
                    }
                    MinimalBottomBar(
                        selectedTab = selectedTab,
                        onSelect = { selectedTab = it },
                        backdrop = glassBackdrop,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        if (showPermissionsSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = {
                    showPermissionsSheet = false
                    updateSettings(settings.copy(permissionsPromptDismissed = true))
                },
                sheetState = sheetState,
                containerColor = MonoColors.SurfaceDark,
                contentColor = MonoColors.PureWhite,
                scrimColor = MonoColors.PureBlack.copy(alpha = 0.78f)
            ) {
                PermissionsSetupSheetContent(
                    status = permStatus,
                    onRequestNotifications = { requestNotifications() },
                    onDismiss = {
                        showPermissionsSheet = false
                        updateSettings(settings.copy(permissionsPromptDismissed = true))
                    }
                )
            }
        }
    }
}
