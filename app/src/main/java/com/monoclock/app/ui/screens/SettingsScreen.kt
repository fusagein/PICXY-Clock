package com.monoclock.app.ui.screens

import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.monoclock.app.R
import com.monoclock.app.alarm.AlarmAlertActivity
import com.monoclock.app.alarm.AlarmScheduler
import com.monoclock.app.data.AlertBackgroundPreset
import com.monoclock.app.data.AnimationSpeedOption
import com.monoclock.app.data.AppSettings
import com.monoclock.app.data.ClockWeightOption
import com.monoclock.app.ui.components.AlertBackgroundLayer
import com.monoclock.app.ui.components.MinimalIconButton
import com.monoclock.app.ui.components.MinimalPillButton
import com.monoclock.app.ui.components.MinimalToggle
import com.monoclock.app.ui.components.TablerIcon
import com.monoclock.app.ui.theme.MonoColors
import com.monoclock.app.util.ClockPermissionStatus
import com.monoclock.app.util.PermissionHelper

@Composable
fun SettingsScreen(
    settings: AppSettings,
    permissionStatus: ClockPermissionStatus,
    onUpdateSettings: (AppSettings) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onPickAlarmRingtone: () -> Unit,
    onPickTimerSound: () -> Unit,
    onPickAlarmImage: () -> Unit,
    onPickTimerImage: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MonoColors.PureBlack)
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MinimalIconButton(onClick = onBack, size = 38.dp) { tint ->
                    TablerIcon(R.drawable.ic_tabler_chevron_left, tint = tint, size = 19.dp)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text("SETTINGS", style = MaterialTheme.typography.labelMedium, color = MonoColors.TextSecondary)
                    Text("PICXY Clock Control", style = MaterialTheme.typography.titleLarge, color = MonoColors.PureWhite)
                }
            }
            Text("v1.2.0", style = MaterialTheme.typography.labelSmall, color = MonoColors.TextMuted)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. PERMISSIONS & LOCK-SCREEN RELIABILITY
            item {
                SettingsSectionHeader(
                    iconRes = R.drawable.ic_tabler_shield_check,
                    title = "PERMISSIONS & LOCK-SCREEN ALERTS",
                    badge = if (permissionStatus.allCriticalGranted) "ALL READY" else "${permissionStatus.criticalCount} NEEDED"
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingsCard {
                    PermissionActionRow(
                        iconRes = R.drawable.ic_tabler_bell,
                        title = "Notifications",
                        subtitle = "Required for alarm & timer alerts",
                        granted = permissionStatus.notificationsGranted,
                        onGrant = onRequestNotificationPermission
                    )
                    SettingsDivider()
                    PermissionActionRow(
                        iconRes = R.drawable.ic_tabler_alarm,
                        title = "Exact Alarms",
                        subtitle = "Wake device precisely on the second",
                        granted = permissionStatus.exactAlarmGranted,
                        onGrant = { PermissionHelper.openExactAlarmSettings(context) }
                    )
                    SettingsDivider()
                    PermissionActionRow(
                        iconRes = R.drawable.ic_tabler_lock_open,
                        title = "Full-Screen Lock-Screen Alerts",
                        subtitle = "Open alarm & timer UI while phone is locked",
                        granted = permissionStatus.fullScreenIntentGranted,
                        onGrant = { PermissionHelper.openFullScreenIntentSettings(context) }
                    )
                    SettingsDivider()
                    PermissionActionRow(
                        iconRes = R.drawable.ic_tabler_layers_subtract,
                        title = "Display Over Other Apps",
                        subtitle = "Pop up ringing screen over active apps",
                        granted = permissionStatus.overlayGranted,
                        onGrant = { PermissionHelper.openOverlaySettings(context) }
                    )
                    SettingsDivider()
                    PermissionActionRow(
                        iconRes = R.drawable.ic_tabler_battery_charging,
                        title = "Unrestricted Battery",
                        subtitle = "Prevent system Doze from delaying alarms",
                        granted = permissionStatus.batteryUnrestricted,
                        onGrant = { PermissionHelper.openBatteryOptimizationSettings(context) }
                    )
                    SettingsDivider()
                    PermissionActionRow(
                        iconRes = R.drawable.ic_tabler_bell_ringing,
                        title = "Do Not Disturb Bypass",
                        subtitle = "Optional: allow alarms during strict DND",
                        granted = permissionStatus.dndAccessGranted,
                        onGrant = { PermissionHelper.openDndAccessSettings(context) }
                    )
                }
            }

            // 2. CUSTOM ALERT BACKGROUNDS (ALARM & TIMER)
            item {
                SettingsSectionHeader(
                    iconRes = R.drawable.ic_tabler_photo,
                    title = "CUSTOM ALERT BACKGROUNDS"
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingsCard {
                    AlertBackgroundEditorBlock(
                        title = "Alarm Ringing Screen",
                        iconRes = R.drawable.ic_tabler_alarm,
                        selectedPreset = settings.alarmBackground,
                        customImagePath = settings.alarmCustomImagePath,
                        dimPercent = settings.alarmOverlayDimPercent,
                        onSelectPreset = { onUpdateSettings(settings.copy(alarmBackground = it)) },
                        onPickPhoto = onPickAlarmImage,
                        onDimChange = { onUpdateSettings(settings.copy(alarmOverlayDimPercent = it)) },
                        onPreview = {
                            context.startActivity(
                                Intent(context, AlarmAlertActivity::class.java).apply {
                                    putExtra(AlarmScheduler.EXTRA_IS_TIMER, false)
                                    putExtra(AlarmScheduler.EXTRA_IS_PREVIEW, true)
                                    putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, "Morning Wakeup")
                                }
                            )
                        }
                    )
                    SettingsDivider()
                    AlertBackgroundEditorBlock(
                        title = "Timer Ringing Screen",
                        iconRes = R.drawable.ic_tabler_hourglass,
                        selectedPreset = settings.timerBackground,
                        customImagePath = settings.timerCustomImagePath,
                        dimPercent = settings.timerOverlayDimPercent,
                        onSelectPreset = { onUpdateSettings(settings.copy(timerBackground = it)) },
                        onPickPhoto = onPickTimerImage,
                        onDimChange = { onUpdateSettings(settings.copy(timerOverlayDimPercent = it)) },
                        onPreview = {
                            context.startActivity(
                                Intent(context, AlarmAlertActivity::class.java).apply {
                                    putExtra(AlarmScheduler.EXTRA_IS_TIMER, true)
                                    putExtra(AlarmScheduler.EXTRA_IS_PREVIEW, true)
                                    putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, "Focus Session")
                                }
                            )
                        }
                    )
                }
            }

            // 3. CLOCK & DISPLAY CUSTOMIZATION
            item {
                SettingsSectionHeader(
                    iconRes = R.drawable.ic_tabler_clock,
                    title = "CLOCK & DISPLAY"
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingsCard {
                    SettingsSwitchRow(
                        iconRes = R.drawable.ic_tabler_clock_hour_4,
                        title = "24-Hour Format",
                        subtitle = "Display time as 14:30 instead of 2:30 PM",
                        checked = settings.is24Hour,
                        onCheckedChange = { onUpdateSettings(settings.copy(is24Hour = it)) }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        iconRes = R.drawable.ic_tabler_clock,
                        title = "Analog Dial Default",
                        subtitle = "Swiss-inspired sweeping monochrome clock",
                        checked = settings.isAnalog,
                        onCheckedChange = { onUpdateSettings(settings.copy(isAnalog = it)) }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        iconRes = R.drawable.ic_tabler_eye,
                        title = "Show Seconds",
                        subtitle = "Show live seconds readout & sweep hand",
                        checked = settings.showSeconds,
                        onCheckedChange = { onUpdateSettings(settings.copy(showSeconds = it)) }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        iconRes = R.drawable.ic_tabler_world,
                        title = "Show Date & Timezone",
                        subtitle = "Display weekday, date, and local region",
                        checked = settings.showDateAndZone,
                        onCheckedChange = { onUpdateSettings(settings.copy(showDateAndZone = it)) }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        iconRes = R.drawable.ic_tabler_sun,
                        title = "Keep Screen On",
                        subtitle = "Prevent screen timeout while app is visible",
                        checked = settings.keepScreenOn,
                        onCheckedChange = { onUpdateSettings(settings.copy(keepScreenOn = it)) }
                    )
                    SettingsDivider()
                    SettingsOptionChipsRow(
                        iconRes = R.drawable.ic_tabler_palette,
                        title = "Clock Typography Weight",
                        options = ClockWeightOption.entries.map { it.label },
                        selectedIndex = settings.clockWeight.ordinal,
                        onSelect = { idx ->
                            onUpdateSettings(settings.copy(clockWeight = ClockWeightOption.entries[idx]))
                        }
                    )
                }
            }

            // 4. ANIMATIONS & HAPTICS
            item {
                SettingsSectionHeader(
                    iconRes = R.drawable.ic_tabler_sparkles,
                    title = "ANIMATIONS & HAPTICS"
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingsCard {
                    SettingsSwitchRow(
                        iconRes = R.drawable.ic_tabler_sparkles,
                        title = "Smooth Rolling Digits",
                        subtitle = "Spring vertical transition on digit changes",
                        checked = settings.animateDigits,
                        onCheckedChange = { onUpdateSettings(settings.copy(animateDigits = it)) }
                    )
                    SettingsDivider()
                    SettingsOptionChipsRow(
                        iconRes = R.drawable.ic_tabler_adjustments,
                        title = "Animation Speed",
                        options = AnimationSpeedOption.entries.map { it.label },
                        selectedIndex = settings.animationSpeed.ordinal,
                        onSelect = { idx ->
                            onUpdateSettings(settings.copy(animationSpeed = AnimationSpeedOption.entries[idx]))
                        }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        iconRes = R.drawable.ic_tabler_device_mobile_vibration,
                        title = "Haptic Feedback",
                        subtitle = "Subtle tactile clicks on controls & keypad",
                        checked = settings.hapticFeedback,
                        onCheckedChange = { onUpdateSettings(settings.copy(hapticFeedback = it)) }
                    )
                }
            }

            // 5. ALARMS, SOUND & VIBRATION
            item {
                SettingsSectionHeader(
                    iconRes = R.drawable.ic_tabler_volume,
                    title = "SOUND, SNOOZE & VIBRATION"
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingsCard {
                    SettingsPickerRow(
                        iconRes = R.drawable.ic_tabler_music,
                        title = "Alarm Ringtone",
                        value = settings.alarmRingtoneTitle,
                        onClick = onPickAlarmRingtone
                    )
                    SettingsDivider()
                    SettingsPickerRow(
                        iconRes = R.drawable.ic_tabler_bell_ringing,
                        title = "Timer Sound",
                        value = settings.timerSoundTitle,
                        onClick = onPickTimerSound
                    )
                    SettingsDivider()
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TablerIcon(R.drawable.ic_tabler_volume, tint = MonoColors.TextSecondary, size = 18.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Alert Volume", style = MaterialTheme.typography.titleMedium, color = MonoColors.PureWhite)
                            }
                            Text(
                                text = "${settings.alarmVolumePercent}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                color = MonoColors.PureWhite
                            )
                        }
                        Slider(
                            value = settings.alarmVolumePercent.toFloat(),
                            onValueChange = { onUpdateSettings(settings.copy(alarmVolumePercent = it.toInt())) },
                            valueRange = 10f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = MonoColors.PureWhite,
                                activeTrackColor = MonoColors.PureWhite,
                                inactiveTrackColor = MonoColors.Hairline
                            )
                        )
                    }
                    SettingsDivider()
                    SettingsSwitchRow(
                        iconRes = R.drawable.ic_tabler_sparkles,
                        title = "Gradual Volume Fade-In",
                        subtitle = "Gently ramp sound over 15 seconds",
                        checked = settings.gradualVolume,
                        onCheckedChange = { onUpdateSettings(settings.copy(gradualVolume = it)) }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        iconRes = R.drawable.ic_tabler_device_mobile_vibration,
                        title = "Vibrate on Ring",
                        subtitle = "Pulse vibration during alarms & timers",
                        checked = settings.vibrateOnAlert,
                        onCheckedChange = { onUpdateSettings(settings.copy(vibrateOnAlert = it)) }
                    )
                    SettingsDivider()
                    val snoozeChoices = listOf(5, 10, 15, 20)
                    SettingsOptionChipsRow(
                        iconRes = R.drawable.ic_tabler_zzz,
                        title = "Snooze Duration",
                        options = snoozeChoices.map { "${it}m" },
                        selectedIndex = snoozeChoices.indexOf(settings.snoozeMinutes).coerceAtLeast(0),
                        onSelect = { idx ->
                            onUpdateSettings(settings.copy(snoozeMinutes = snoozeChoices[idx]))
                        }
                    )
                    SettingsDivider()
                    val silenceChoices = listOf(1, 5, 10, 0)
                    SettingsOptionChipsRow(
                        iconRes = R.drawable.ic_tabler_hourglass,
                        title = "Auto-Silence After",
                        options = listOf("1m", "5m", "10m", "Never"),
                        selectedIndex = silenceChoices.indexOf(settings.autoSilenceMinutes).coerceAtLeast(0),
                        onSelect = { idx ->
                            onUpdateSettings(settings.copy(autoSilenceMinutes = silenceChoices[idx]))
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun AlertBackgroundEditorBlock(
    title: String,
    @DrawableRes iconRes: Int,
    selectedPreset: AlertBackgroundPreset,
    customImagePath: String,
    dimPercent: Int,
    onSelectPreset: (AlertBackgroundPreset) -> Unit,
    onPickPhoto: () -> Unit,
    onDimChange: (Int) -> Unit,
    onPreview: () -> Unit
) {
    Column(modifier = Modifier.padding(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TablerIcon(iconRes, tint = MonoColors.PureWhite, size = 18.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = MonoColors.PureWhite)
                    Text(selectedPreset.description, style = MaterialTheme.typography.bodyMedium, color = MonoColors.TextSecondary)
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MonoColors.SurfaceElevated)
                    .border(1.dp, MonoColors.SubtleBorder, CircleShape)
                    .clickable { onPreview() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TablerIcon(R.drawable.ic_tabler_eye, tint = MonoColors.PureWhite, size = 14.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Preview", style = MaterialTheme.typography.labelSmall, color = MonoColors.PureWhite)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Mini live thumbnail preview strip of presets
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(AlertBackgroundPreset.entries) { preset ->
                val isSelected = preset == selectedPreset
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        if (preset == AlertBackgroundPreset.CUSTOM_IMAGE && customImagePath.isBlank()) {
                            onPickPhoto()
                        } else {
                            onSelectPreset(preset)
                        }
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 74.dp, height = 94.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MonoColors.PureWhite else MonoColors.Hairline,
                                shape = RoundedCornerShape(14.dp)
                            )
                    ) {
                        AlertBackgroundLayer(
                            preset = preset,
                            customImagePath = customImagePath,
                            dimPercent = dimPercent
                        )
                        if (preset == AlertBackgroundPreset.CUSTOM_IMAGE && customImagePath.isBlank()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                TablerIcon(R.drawable.ic_tabler_photo, tint = MonoColors.TextSecondary, size = 20.dp)
                            }
                        } else if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(MonoColors.PureWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                TablerIcon(R.drawable.ic_tabler_check, tint = MonoColors.PureBlack, size = 12.dp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MonoColors.PureWhite else MonoColors.TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Gallery Photo Picker Action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MonoColors.SurfaceElevated)
                .border(1.dp, MonoColors.Hairline, RoundedCornerShape(14.dp))
                .clickable { onPickPhoto() }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TablerIcon(R.drawable.ic_tabler_photo, tint = MonoColors.PureWhite, size = 18.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (customImagePath.isBlank()) "Choose Custom Photo from Gallery" else "Change Custom Gallery Photo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MonoColors.PureWhite
                )
            }
            TablerIcon(R.drawable.ic_tabler_chevron_right, tint = MonoColors.TextSecondary, size = 16.dp)
        }

        if (selectedPreset == AlertBackgroundPreset.CUSTOM_IMAGE) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Photo Darkness Overlay", style = MaterialTheme.typography.bodyMedium, color = MonoColors.TextSecondary)
                Text(
                    text = "${dimPercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MonoColors.PureWhite
                )
            }
            Slider(
                value = dimPercent.toFloat(),
                onValueChange = { onDimChange(it.toInt()) },
                valueRange = 0f..90f,
                colors = SliderDefaults.colors(
                    thumbColor = MonoColors.PureWhite,
                    activeTrackColor = MonoColors.PureWhite,
                    inactiveTrackColor = MonoColors.Hairline
                )
            )
        }
    }
}

@Composable
fun PermissionsSetupSheetContent(
    status: ClockPermissionStatus,
    onRequestNotifications: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MonoColors.SurfaceElevated)
                    .border(1.dp, MonoColors.SubtleBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                TablerIcon(R.drawable.ic_tabler_shield_check, tint = MonoColors.PureWhite, size = 20.dp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Reliable Alarm Permissions", style = MaterialTheme.typography.titleLarge, color = MonoColors.PureWhite)
                Text(
                    text = "Allow PICXY Clock to wake & show over lock screen",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MonoColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsCard {
            PermissionActionRow(
                iconRes = R.drawable.ic_tabler_bell,
                title = "Notifications",
                subtitle = "Deliver alarm & timer alerts",
                granted = status.notificationsGranted,
                onGrant = onRequestNotifications
            )
            SettingsDivider()
            PermissionActionRow(
                iconRes = R.drawable.ic_tabler_alarm,
                title = "Exact Alarms",
                subtitle = "Fire precisely on schedule",
                granted = status.exactAlarmGranted,
                onGrant = { PermissionHelper.openExactAlarmSettings(context) }
            )
            SettingsDivider()
            PermissionActionRow(
                iconRes = R.drawable.ic_tabler_lock_open,
                title = "Full-Screen Lock-Screen",
                subtitle = "Pop up ringing UI even when locked",
                granted = status.fullScreenIntentGranted,
                onGrant = { PermissionHelper.openFullScreenIntentSettings(context) }
            )
            SettingsDivider()
            PermissionActionRow(
                iconRes = R.drawable.ic_tabler_layers_subtract,
                title = "Display Over Apps",
                subtitle = "Show alert above any open app",
                granted = status.overlayGranted,
                onGrant = { PermissionHelper.openOverlaySettings(context) }
            )
            SettingsDivider()
            PermissionActionRow(
                iconRes = R.drawable.ic_tabler_battery_charging,
                title = "Ignore Battery Optimization",
                subtitle = "Prevent Doze delays overnight",
                granted = status.batteryUnrestricted,
                onGrant = { PermissionHelper.openBatteryOptimizationSettings(context) }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        MinimalPillButton(
            text = if (status.allCriticalGranted) "All Set — Continue" else "Continue",
            iconRes = R.drawable.ic_tabler_check,
            onClick = onDismiss,
            primary = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SettingsSectionHeader(
    @DrawableRes iconRes: Int,
    title: String,
    badge: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TablerIcon(iconRes, tint = MonoColors.TextSecondary, size = 15.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, color = MonoColors.TextSecondary)
        }
        if (badge != null) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MonoColors.SurfaceElevated)
                    .border(1.dp, MonoColors.Hairline, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(badge, style = MaterialTheme.typography.labelSmall, color = MonoColors.PureWhite)
            }
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MonoColors.SurfaceDark)
            .border(1.dp, MonoColors.Hairline, RoundedCornerShape(22.dp))
    ) {
        content()
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .height(1.dp)
            .background(MonoColors.Hairline)
    )
}

@Composable
private fun SettingsSwitchRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            TablerIcon(iconRes, tint = MonoColors.TextSecondary, size = 18.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MonoColors.PureWhite)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MonoColors.TextSecondary)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        MinimalToggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsPickerRow(
    @DrawableRes iconRes: Int,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            TablerIcon(iconRes, tint = MonoColors.TextSecondary, size = 18.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MonoColors.PureWhite)
                Text(value, style = MaterialTheme.typography.bodyMedium, color = MonoColors.TextSecondary)
            }
        }
        TablerIcon(R.drawable.ic_tabler_chevron_right, tint = MonoColors.TextMuted, size = 18.dp)
    }
}

@Composable
private fun SettingsOptionChipsRow(
    @DrawableRes iconRes: Int,
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TablerIcon(iconRes, tint = MonoColors.TextSecondary, size = 18.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = MonoColors.PureWhite)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (selected) MonoColors.PureWhite else MonoColors.SurfaceElevated)
                        .border(
                            1.dp,
                            if (selected) MonoColors.PureWhite else MonoColors.Hairline,
                            CircleShape
                        )
                        .clickable { onSelect(idx) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MonoColors.PureBlack else MonoColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionActionRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    granted: Boolean,
    onGrant: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !granted) { onGrant() }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            TablerIcon(iconRes, tint = if (granted) MonoColors.PureWhite else MonoColors.TextSecondary, size = 18.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MonoColors.PureWhite)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MonoColors.TextSecondary)
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (granted) MonoColors.SurfaceElevated else MonoColors.PureWhite)
                .border(1.dp, if (granted) MonoColors.Hairline else MonoColors.PureWhite, CircleShape)
                .clickable(enabled = !granted) { onGrant() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TablerIcon(
                    resId = if (granted) R.drawable.ic_tabler_check else R.drawable.ic_tabler_alert_circle,
                    tint = if (granted) MonoColors.TextSecondary else MonoColors.PureBlack,
                    size = 13.dp
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (granted) "Allowed" else "Allow",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (granted) MonoColors.TextSecondary else MonoColors.PureBlack
                )
            }
        }
    }
}
