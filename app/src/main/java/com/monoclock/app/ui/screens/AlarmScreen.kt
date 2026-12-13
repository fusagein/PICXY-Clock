package com.monoclock.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoclock.app.R
import com.monoclock.app.data.AlarmItem
import com.monoclock.app.ui.components.MinimalIconButton
import com.monoclock.app.ui.components.MinimalPillButton
import com.monoclock.app.ui.components.MinimalToggle
import com.monoclock.app.ui.components.TablerIcon
import com.monoclock.app.ui.theme.MonoColors
import com.monoclock.app.util.TimeFormatters
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen(
    alarms: List<AlarmItem>,
    is24Hour: Boolean,
    hasMissingPermissions: Boolean,
    onOpenSettings: () -> Unit,
    onToggleAlarm: (AlarmItem, Boolean) -> Unit,
    onSaveAlarm: (AlarmItem) -> Unit,
    onDeleteAlarm: (Int) -> Unit
) {
    var editingAlarm by remember { mutableStateOf<AlarmItem?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val nextTriggerText = remember(alarms) {
        val nextMillis = alarms
            .filter { it.enabled }
            .minOfOrNull {
                TimeFormatters.computeNextAlarmTriggerMillis(it.hour, it.minute, it.repeatDays)
            }
        if (nextMillis == null) "No active alarms"
        else "Next alarm in ${TimeFormatters.formatDurationUntil(nextMillis)}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MonoColors.PureBlack)
            .padding(horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("ALARM", style = MaterialTheme.typography.labelMedium, color = MonoColors.TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(nextTriggerText, style = MaterialTheme.typography.headlineMedium, color = MonoColors.PureWhite)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                MinimalIconButton(
                    onClick = onOpenSettings,
                    size = 40.dp,
                    showBadgeDot = hasMissingPermissions
                ) { tint ->
                    TablerIcon(R.drawable.ic_tabler_settings, tint = tint, size = 18.dp)
                }

                MinimalIconButton(
                    onClick = {
                        editingAlarm = null
                        showEditor = true
                    },
                    filled = true,
                    size = 40.dp
                ) { tint ->
                    TablerIcon(R.drawable.ic_tabler_plus, tint = tint, size = 19.dp)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (alarms.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TablerIcon(R.drawable.ic_tabler_alarm, tint = MonoColors.TextMuted, size = 34.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Silence", style = MaterialTheme.typography.titleLarge, color = MonoColors.TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Tap + to schedule a minimalist alarm", style = MaterialTheme.typography.bodyMedium, color = MonoColors.TextMuted)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(alarms.sortedBy { it.hour * 60 + it.minute }, key = { it.id }) { alarm ->
                    AlarmCard(
                        alarm = alarm,
                        is24Hour = is24Hour,
                        onClick = {
                            editingAlarm = alarm
                            showEditor = true
                        },
                        onToggle = { enabled -> onToggleAlarm(alarm, enabled) },
                        onDelete = { onDeleteAlarm(alarm.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    if (showEditor) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showEditor = false },
            sheetState = sheetState,
            containerColor = MonoColors.SurfaceDark,
            contentColor = MonoColors.PureWhite,
            scrimColor = MonoColors.PureBlack.copy(alpha = 0.72f)
        ) {
            AlarmEditorSheet(
                existing = editingAlarm,
                onDismiss = { showEditor = false },
                onSave = { saved ->
                    onSaveAlarm(saved)
                    showEditor = false
                }
            )
        }
    }
}

@Composable
private fun AlarmCard(
    alarm: AlarmItem,
    is24Hour: Boolean,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeColor by animateColorAsState(
        targetValue = if (alarm.enabled) MonoColors.PureWhite else MonoColors.TextMuted,
        animationSpec = tween(220),
        label = "alarm_time_color"
    )
    val borderColor by animateColorAsState(
        targetValue = if (alarm.enabled) MonoColors.SubtleBorder else MonoColors.Hairline,
        animationSpec = tween(220),
        label = "alarm_border"
    )

    val formattedTime = remember(alarm.hour, alarm.minute, is24Hour) {
        if (is24Hour) {
            String.format(Locale.US, "%02d:%02d", alarm.hour, alarm.minute)
        } else {
            val h12 = when {
                alarm.hour == 0 -> 12
                alarm.hour > 12 -> alarm.hour - 12
                else -> alarm.hour
            }
            String.format(Locale.US, "%d:%02d", h12, alarm.minute)
        }
    }
    val period = if (alarm.hour < 12) "AM" else "PM"
    val subtitle = buildString {
        if (alarm.label.isNotBlank()) {
            append(alarm.label)
            append(" · ")
        }
        append(TimeFormatters.formatRepeatSummary(alarm.repeatDays))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MonoColors.SurfaceDark)
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Light,
                        fontFeatureSettings = "tnum"
                    ),
                    color = timeColor
                )
                if (!is24Hour) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = period,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (alarm.enabled) MonoColors.TextSecondary else MonoColors.TextMuted,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (alarm.enabled) MonoColors.TextSecondary else MonoColors.TextMuted
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MinimalToggle(checked = alarm.enabled, onCheckedChange = onToggle)
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable { onDelete() },
                contentAlignment = Alignment.Center
            ) {
                TablerIcon(R.drawable.ic_tabler_trash, tint = MonoColors.TextMuted, size = 16.dp)
            }
        }
    }
}

@Composable
private fun AlarmEditorSheet(
    existing: AlarmItem?,
    onDismiss: () -> Unit,
    onSave: (AlarmItem) -> Unit
) {
    var hour by remember { mutableIntStateOf(existing?.hour ?: 7) }
    var minute by remember { mutableIntStateOf(existing?.minute ?: 0) }
    var label by remember { mutableStateOf(existing?.label ?: "") }
    var repeatDays by remember { mutableStateOf(existing?.repeatDays ?: emptySet()) }

    val dayLabels = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = if (existing == null) "New Alarm" else "Edit Alarm",
            style = MaterialTheme.typography.titleLarge,
            color = MonoColors.PureWhite
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeStepperColumn(
                value = String.format(Locale.US, "%02d", hour),
                caption = "HOUR",
                onIncrement = { hour = (hour + 1) % 24 },
                onDecrement = { hour = (hour + 23) % 24 }
            )
            Text(
                text = ":",
                style = MaterialTheme.typography.displayMedium,
                color = MonoColors.TextSecondary,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
            )
            TimeStepperColumn(
                value = String.format(Locale.US, "%02d", minute),
                caption = "MIN",
                onIncrement = { minute = (minute + 1) % 60 },
                onDecrement = { minute = (minute + 59) % 60 }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("REPEAT", style = MaterialTheme.typography.labelSmall, color = MonoColors.TextSecondary)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dayLabels.forEach { (isoDay, letter) ->
                val selected = repeatDays.contains(isoDay)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (selected) MonoColors.PureWhite else MonoColors.SurfaceElevated)
                        .border(1.dp, if (selected) MonoColors.PureWhite else MonoColors.Hairline, CircleShape)
                        .clickable {
                            repeatDays = if (selected) repeatDays - isoDay else repeatDays + isoDay
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MonoColors.PureBlack else MonoColors.TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = label,
            onValueChange = { if (it.length <= 28) label = it },
            placeholder = { Text("Label (optional)", color = MonoColors.TextMuted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MonoColors.PureWhite,
                unfocusedBorderColor = MonoColors.Hairline,
                focusedTextColor = MonoColors.PureWhite,
                unfocusedTextColor = MonoColors.PureWhite,
                cursorColor = MonoColors.PureWhite
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MinimalPillButton(
                text = "Cancel",
                iconRes = R.drawable.ic_tabler_x,
                onClick = onDismiss,
                primary = false,
                modifier = Modifier.weight(1f)
            )
            MinimalPillButton(
                text = "Save",
                iconRes = R.drawable.ic_tabler_check,
                onClick = {
                    onSave(
                        AlarmItem(
                            id = existing?.id ?: ((System.currentTimeMillis() % 100000).toInt() + 2000),
                            hour = hour,
                            minute = minute,
                            label = label.trim(),
                            enabled = true,
                            repeatDays = repeatDays
                        )
                    )
                },
                primary = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TimeStepperColumn(
    value: String,
    caption: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = 76.dp, height = 38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MonoColors.SurfaceElevated)
                .border(1.dp, MonoColors.Hairline, RoundedCornerShape(12.dp))
                .clickable { onIncrement() },
            contentAlignment = Alignment.Center
        ) {
            TablerIcon(R.drawable.ic_tabler_plus, tint = MonoColors.PureWhite, size = 18.dp)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(value, style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"), color = MonoColors.PureWhite)
        Text(caption, style = MaterialTheme.typography.labelSmall, color = MonoColors.TextMuted)
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(width = 76.dp, height = 38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MonoColors.SurfaceElevated)
                .border(1.dp, MonoColors.Hairline, RoundedCornerShape(12.dp))
                .clickable { onDecrement() },
            contentAlignment = Alignment.Center
        ) {
            TablerIcon(R.drawable.ic_tabler_minus, tint = MonoColors.PureWhite, size = 18.dp)
        }
    }
}
