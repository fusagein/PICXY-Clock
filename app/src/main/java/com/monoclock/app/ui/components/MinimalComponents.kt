package com.monoclock.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.monoclock.app.ui.theme.MonoColors
import kotlin.math.cos
import kotlin.math.sin

enum class NavTab(val label: String) {
    CLOCK("Clock"),
    ALARM("Alarm"),
    STOPWATCH("Stopwatch"),
    TIMER("Timer")
}

@Composable
fun AnimatedDigitText(
    text: String,
    style: TextStyle,
    color: Color = MonoColors.PureWhite,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        text.forEachIndexed { index, char ->
            if (char.isDigit()) {
                AnimatedContent(
                    targetState = char,
                    transitionSpec = {
                        (slideInVertically(
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f),
                            initialOffsetY = { it / 2 }
                        ) + fadeIn(tween(150))) togetherWith
                            (slideOutVertically(
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f),
                                targetOffsetY = { -it / 2 }
                            ) + fadeOut(tween(120))) using SizeTransform(clip = false)
                    },
                    label = "digit_$index"
                ) { targetChar ->
                    Text(text = targetChar.toString(), style = style, color = color)
                }
            } else {
                Text(text = char.toString(), style = style, color = color)
            }
        }
    }
}

@Composable
fun MinimalToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) MonoColors.PureWhite else MonoColors.SurfaceElevated,
        animationSpec = tween(220),
        label = "toggle_track"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) MonoColors.PureBlack else MonoColors.TextSecondary,
        animationSpec = tween(220),
        label = "toggle_thumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "toggle_offset"
    )

    Box(
        modifier = modifier
            .size(width = 48.dp, height = 28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(
                width = 1.dp,
                color = if (checked) MonoColors.PureWhite else MonoColors.SubtleBorder,
                shape = CircleShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@Composable
fun MinimalPillButton(
    text: String,
    onClick: () -> Unit,
    primary: Boolean = true,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.75f),
        label = "pill_scale"
    )
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> MonoColors.SurfaceDark
            primary -> MonoColors.PureWhite
            else -> MonoColors.SurfaceElevated
        },
        animationSpec = tween(180),
        label = "pill_bg"
    )
    val fg by animateColorAsState(
        targetValue = when {
            !enabled -> MonoColors.TextMuted
            primary -> MonoColors.PureBlack
            else -> MonoColors.PureWhite
        },
        animationSpec = tween(180),
        label = "pill_fg"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .height(54.dp)
            .clip(CircleShape)
            .background(bg)
            .border(
                width = 1.dp,
                color = if (primary && enabled) MonoColors.PureWhite else MonoColors.Hairline,
                shape = CircleShape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

@Composable
fun MinimalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    filled: Boolean = false,
    content: @Composable (Color) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.7f),
        label = "icon_btn_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(CircleShape)
            .background(if (filled) MonoColors.PureWhite else MonoColors.SurfaceElevated)
            .border(
                width = 1.dp,
                color = if (filled) MonoColors.PureWhite else MonoColors.Hairline,
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        content(if (filled) MonoColors.PureBlack else MonoColors.PureWhite)
    }
}

@Composable
fun MinimalBottomBar(
    selectedTab: NavTab,
    onSelect: (NavTab) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MonoColors.PureBlack)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MonoColors.Hairline)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) MonoColors.PureWhite else MonoColors.TextMuted,
                    animationSpec = tween(200),
                    label = "nav_color"
                )
                val pillAlpha by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = spring(stiffness = 450f, dampingRatio = 0.8f),
                    label = "nav_pill"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(tab)
                            }
                        }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 30.dp)
                            .clip(CircleShape)
                            .background(MonoColors.PureWhite.copy(alpha = 0.12f * pillAlpha)),
                        contentAlignment = Alignment.Center
                    ) {
                        TabGlyph(tab = tab, color = contentColor, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor
                    )
                }
            }
        }
    }
}

@Composable
fun TabGlyph(tab: NavTab, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.42f

        when (tab) {
            NavTab.CLOCK -> {
                drawCircle(color = color, radius = r, center = Offset(cx, cy), style = stroke)
                drawLine(color, Offset(cx, cy), Offset(cx, cy - r * 0.56f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color, Offset(cx, cy), Offset(cx + r * 0.42f, cy + r * 0.18f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            NavTab.ALARM -> {
                drawCircle(color = color, radius = r * 0.85f, center = Offset(cx, cy + r * 0.08f), style = stroke)
                drawLine(color, Offset(cx, cy + r * 0.08f), Offset(cx, cy - r * 0.36f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color, Offset(cx, cy + r * 0.08f), Offset(cx + r * 0.34f, cy + r * 0.25f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color, Offset(cx - r * 0.92f, cy - r * 0.55f), Offset(cx - r * 0.45f, cy - r * 0.95f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color, Offset(cx + r * 0.92f, cy - r * 0.55f), Offset(cx + r * 0.45f, cy - r * 0.95f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            NavTab.STOPWATCH -> {
                drawCircle(color = color, radius = r * 0.85f, center = Offset(cx, cy + r * 0.12f), style = stroke)
                drawLine(color, Offset(cx - r * 0.28f, cy - r * 0.95f), Offset(cx + r * 0.28f, cy - r * 0.95f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color, Offset(cx, cy + r * 0.12f), Offset(cx + r * 0.38f, cy - r * 0.26f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            NavTab.TIMER -> {
                val topY = cy - r * 0.88f
                val botY = cy + r * 0.88f
                val halfW = r * 0.68f
                drawLine(color, Offset(cx - halfW, topY), Offset(cx + halfW, topY), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color, Offset(cx - halfW, botY), Offset(cx + halfW, botY), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color, Offset(cx - halfW * 0.85f, topY), Offset(cx + halfW * 0.85f, botY), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color, Offset(cx + halfW * 0.85f, topY), Offset(cx - halfW * 0.85f, botY), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
fun PlusGlyph(color: Color, modifier: Modifier = Modifier.size(16.dp)) {
    Canvas(modifier = modifier) {
        val stroke = 1.8.dp.toPx()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val half = size.minDimension * 0.36f
        drawLine(color, Offset(cx - half, cy), Offset(cx + half, cy), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(cx, cy - half), Offset(cx, cy + half), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun CloseGlyph(color: Color, modifier: Modifier = Modifier.size(14.dp)) {
    Canvas(modifier = modifier) {
        val stroke = 1.6.dp.toPx()
        val pad = size.minDimension * 0.22f
        drawLine(color, Offset(pad, pad), Offset(size.width - pad, size.height - pad), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(size.width - pad, pad), Offset(pad, size.height - pad), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun AnalogDialGlyph(color: Color, modifier: Modifier = Modifier.size(16.dp)) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.42f
        drawCircle(color = color, radius = r, center = Offset(cx, cy), style = stroke)
        for (i in 0 until 4) {
            val angle = Math.toRadians(i * 90.0)
            val x1 = cx + (r * 0.68f * cos(angle)).toFloat()
            val y1 = cy + (r * 0.68f * sin(angle)).toFloat()
            val x2 = cx + (r * 0.95f * cos(angle)).toFloat()
            val y2 = cy + (r * 0.95f * sin(angle)).toFloat()
            drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = 1.3.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}
