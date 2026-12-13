package com.monoclock.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoclock.app.R
import com.monoclock.app.data.AppSettings
import com.monoclock.app.data.ClockWeightOption
import com.monoclock.app.data.WorldCityCatalog
import com.monoclock.app.ui.components.AnimatedDigitText
import com.monoclock.app.ui.components.MinimalIconButton
import com.monoclock.app.ui.components.TablerIcon
import com.monoclock.app.ui.theme.InterFontFamily
import com.monoclock.app.ui.theme.MonoColors
import com.monoclock.app.util.TimeFormatters
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClockScreen(
    settings: AppSettings,
    hasMissingPermissions: Boolean,
    onToggle24Hour: () -> Unit,
    onToggleAnalog: () -> Unit,
    onOpenSettings: () -> Unit,
    worldZones: List<String>,
    onAddWorldZone: (String) -> Unit,
    onRemoveWorldZone: (String) -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showCitySheet by remember { mutableStateOf(false) }

    LaunchedEffect(settings.isAnalog, settings.showSeconds) {
        if (settings.isAnalog && settings.showSeconds) {
            while (true) {
                withFrameNanos { nowMillis = System.currentTimeMillis() }
            }
        } else {
            while (true) {
                nowMillis = System.currentTimeMillis()
                delay(250L)
            }
        }
    }

    val localZone = remember { ZoneId.systemDefault() }
    val zonedNow = remember(nowMillis) {
        ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), localZone)
    }

    val heroWeight = when (settings.clockWeight) {
        ClockWeightOption.LIGHT -> FontWeight.Light
        ClockWeightOption.REGULAR -> FontWeight.Normal
        ClockWeightOption.MEDIUM -> FontWeight.Medium
        ClockWeightOption.SEMIBOLD -> FontWeight.SemiBold
    }

    val timePattern = if (settings.is24Hour) "HH:mm" else "hh:mm"
    val mainTime = remember(zonedNow.minute, zonedNow.hour, settings.is24Hour) {
        zonedNow.format(DateTimeFormatter.ofPattern(timePattern, Locale.US))
    }
    val secondsText = remember(zonedNow.second) {
        String.format(Locale.US, "%02d", zonedNow.second)
    }
    val amPmText = remember(zonedNow.hour) {
        zonedNow.format(DateTimeFormatter.ofPattern("a", Locale.US)).uppercase(Locale.US)
    }
    val dateText = remember(zonedNow.dayOfYear) {
        zonedNow.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.US)).uppercase(Locale.US)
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
                .padding(top = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("CLOCK", style = MaterialTheme.typography.labelMedium, color = MonoColors.TextSecondary)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MonoColors.SurfaceElevated)
                        .border(1.dp, MonoColors.Hairline, CircleShape)
                        .clickable { onToggle24Hour() }
                        .padding(horizontal = 13.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = if (settings.is24Hour) "24H" else "12H",
                        style = MaterialTheme.typography.labelSmall,
                        color = MonoColors.PureWhite
                    )
                }

                MinimalIconButton(
                    onClick = onToggleAnalog,
                    filled = settings.isAnalog,
                    size = 36.dp
                ) { tint ->
                    TablerIcon(R.drawable.ic_tabler_clock_hour_4, tint = tint, size = 18.dp)
                }

                MinimalIconButton(
                    onClick = onOpenSettings,
                    size = 36.dp,
                    showBadgeDot = hasMissingPermissions
                ) { tint ->
                    TablerIcon(R.drawable.ic_tabler_settings, tint = tint, size = 18.dp)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(266.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = settings.isAnalog,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(
                        initialScale = 0.94f,
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                    )) togetherWith (fadeOut(tween(180)) + scaleOut(targetScale = 0.96f))
                },
                label = "clock_mode_switch"
            ) { analogMode ->
                if (analogMode) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MinimalAnalogClock(
                            zonedNow = zonedNow,
                            millisOfSecond = (nowMillis % 1000L).toInt(),
                            showSeconds = settings.showSeconds,
                            modifier = Modifier.size(210.dp)
                        )
                        if (settings.showDateAndZone) {
                            Spacer(modifier = Modifier.height(14.dp))
                            val readout = if (settings.showSeconds) "$mainTime:$secondsText" else mainTime
                            Text(
                                text = "$dateText  ·  $readout",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = MonoColors.TextSecondary
                            )
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            AnimatedDigitText(
                                text = mainTime,
                                animate = settings.animateDigits,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 78.sp,
                                    lineHeight = 82.sp,
                                    letterSpacing = (-3.2).sp,
                                    fontWeight = heroWeight,
                                    fontFamily = InterFontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MonoColors.PureWhite
                            )
                            if (settings.showSeconds || !settings.is24Hour) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(
                                    modifier = Modifier.padding(bottom = 12.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    if (!settings.is24Hour) {
                                        Text(
                                            text = amPmText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MonoColors.TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                    if (settings.showSeconds) {
                                        AnimatedDigitText(
                                            text = secondsText,
                                            animate = settings.animateDigits,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Light,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = MonoColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                        if (settings.showDateAndZone) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MonoColors.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = localZone.id.substringAfter('/').replace('_', ' '),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MonoColors.TextMuted
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TablerIcon(R.drawable.ic_tabler_world, tint = MonoColors.TextSecondary, size = 15.dp)
                Spacer(modifier = Modifier.width(7.dp))
                Text("WORLD CLOCK", style = MaterialTheme.typography.labelMedium, color = MonoColors.TextSecondary)
            }
            MinimalIconButton(onClick = { showCitySheet = true }, size = 34.dp) { tint ->
                TablerIcon(R.drawable.ic_tabler_plus, tint = tint, size = 16.dp)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(worldZones, key = { it }) { zoneStr ->
                val cityInfo = WorldCityCatalog.allCities.find { it.zoneId == zoneStr }
                val cityTitle = cityInfo?.city ?: zoneStr.substringAfter('/').replace('_', ' ')
                val zoneId = remember(zoneStr) {
                    try {
                        ZoneId.of(zoneStr)
                    } catch (_: Exception) {
                        localZone
                    }
                }
                val cityNow = zonedNow.withZoneSameInstant(zoneId)
                val formatted = cityNow.format(
                    DateTimeFormatter.ofPattern(if (settings.is24Hour) "HH:mm" else "h:mm a", Locale.US)
                )
                val offsetText = remember(zoneStr, zonedNow.hour) {
                    "${TimeFormatters.formatDayDiff(zoneId, localZone)} · ${TimeFormatters.formatZoneOffsetDiff(zoneId, localZone)}"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MonoColors.SurfaceDark)
                        .border(1.dp, MonoColors.Hairline, RoundedCornerShape(20.dp))
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cityTitle, style = MaterialTheme.typography.titleMedium, color = MonoColors.PureWhite)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(offsetText, style = MaterialTheme.typography.bodyMedium, color = MonoColors.TextSecondary)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatted,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Light,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MonoColors.PureWhite
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { onRemoveWorldZone(zoneStr) },
                            contentAlignment = Alignment.Center
                        ) {
                            TablerIcon(R.drawable.ic_tabler_x, tint = MonoColors.TextMuted, size = 15.dp)
                        }
                    }
                }
            }
        }
    }

    if (showCitySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var query by remember { mutableStateOf("") }
        val available = remember(query, worldZones) {
            WorldCityCatalog.allCities.filter {
                !worldZones.contains(it.zoneId) &&
                    (query.isBlank() ||
                        it.city.contains(query, ignoreCase = true) ||
                        it.country.contains(query, ignoreCase = true))
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showCitySheet = false },
            sheetState = sheetState,
            containerColor = MonoColors.SurfaceDark,
            contentColor = MonoColors.PureWhite,
            scrimColor = MonoColors.PureBlack.copy(alpha = 0.72f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text("Add City", style = MaterialTheme.typography.titleLarge, color = MonoColors.PureWhite)
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search city or country", color = MonoColors.TextMuted) },
                    leadingIcon = {
                        TablerIcon(R.drawable.ic_tabler_search, tint = MonoColors.TextSecondary, size = 18.dp)
                    },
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
                Spacer(modifier = Modifier.height(14.dp))
                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(available, key = { it.zoneId }) { item ->
                        val cityTime = ZonedDateTime.now(ZoneId.of(item.zoneId))
                            .format(DateTimeFormatter.ofPattern(if (settings.is24Hour) "HH:mm" else "h:mm a", Locale.US))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MonoColors.SurfaceElevated)
                                .clickable {
                                    onAddWorldZone(item.zoneId)
                                    showCitySheet = false
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.city, style = MaterialTheme.typography.titleMedium, color = MonoColors.PureWhite)
                                Text(item.country, style = MaterialTheme.typography.bodyMedium, color = MonoColors.TextSecondary)
                            }
                            Text(
                                text = cityTime,
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = MonoColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalAnalogClock(
    zonedNow: ZonedDateTime,
    millisOfSecond: Int,
    showSeconds: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f - 4.dp.toPx()

        drawCircle(
            color = MonoColors.Hairline,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )

        for (i in 0 until 60) {
            val angle = (i * 6.0 - 90.0) * PI / 180.0
            val isHour = i % 5 == 0
            val isQuarter = i % 15 == 0
            val inner = when {
                isQuarter -> radius * 0.80f
                isHour -> radius * 0.85f
                else -> radius * 0.91f
            }
            val outer = radius * 0.96f
            drawLine(
                color = when {
                    isQuarter -> MonoColors.PureWhite
                    isHour -> MonoColors.PureWhite.copy(alpha = 0.7f)
                    else -> MonoColors.TextMuted.copy(alpha = 0.5f)
                },
                start = Offset(cx + (inner * cos(angle)).toFloat(), cy + (inner * sin(angle)).toFloat()),
                end = Offset(cx + (outer * cos(angle)).toFloat(), cy + (outer * sin(angle)).toFloat()),
                strokeWidth = if (isQuarter) 2.dp.toPx() else if (isHour) 1.4.dp.toPx() else 0.9.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        val smoothSeconds = zonedNow.second + millisOfSecond / 1000f
        val smoothMinutes = zonedNow.minute + smoothSeconds / 60f
        val smoothHours = (zonedNow.hour % 12) + smoothMinutes / 60f

        val hourAngle = (smoothHours * 30.0 - 90.0) * PI / 180.0
        drawLine(
            color = MonoColors.PureWhite,
            start = Offset(cx, cy),
            end = Offset(cx + (radius * 0.48f * cos(hourAngle)).toFloat(), cy + (radius * 0.48f * sin(hourAngle)).toFloat()),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        val minuteAngle = (smoothMinutes * 6.0 - 90.0) * PI / 180.0
        drawLine(
            color = MonoColors.PureWhite,
            start = Offset(cx, cy),
            end = Offset(cx + (radius * 0.70f * cos(minuteAngle)).toFloat(), cy + (radius * 0.70f * sin(minuteAngle)).toFloat()),
            strokeWidth = 2.0.dp.toPx(),
            cap = StrokeCap.Round
        )

        if (showSeconds) {
            val secondAngle = (smoothSeconds * 6.0 - 90.0) * PI / 180.0
            drawLine(
                color = MonoColors.OffWhite.copy(alpha = 0.85f),
                start = Offset(cx - (radius * 0.16f * cos(secondAngle)).toFloat(), cy - (radius * 0.16f * sin(secondAngle)).toFloat()),
                end = Offset(cx + (radius * 0.80f * cos(secondAngle)).toFloat(), cy + (radius * 0.80f * sin(secondAngle)).toFloat()),
                strokeWidth = 1.1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        drawCircle(color = MonoColors.PureWhite, radius = 4.dp.toPx(), center = Offset(cx, cy))
        drawCircle(color = MonoColors.PureBlack, radius = 1.6.dp.toPx(), center = Offset(cx, cy))
    }
}
