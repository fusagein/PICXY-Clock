package com.monoclock.app.ui.components

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.monoclock.app.R
import com.monoclock.app.ui.theme.MonoColors

val LocalHapticsEnabled = compositionLocalOf { true }
val LocalAnimScale = compositionLocalOf { 1.0f }

enum class NavTab(val label: String, @DrawableRes val iconRes: Int) {
    CLOCK("Clock", R.drawable.ic_tabler_clock),
    ALARM("Alarm", R.drawable.ic_tabler_alarm),
    STOPWATCH("Stopwatch", R.drawable.ic_tabler_stopwatch),
    TIMER("Timer", R.drawable.ic_tabler_hourglass)
}

@Composable
fun TablerIcon(
    @DrawableRes resId: Int,
    tint: Color = MonoColors.PureWhite,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Icon(
        painter = painterResource(resId),
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(size)
    )
}

@Composable
fun AnimatedDigitText(
    text: String,
    style: TextStyle,
    color: Color = MonoColors.PureWhite,
    animate: Boolean = true,
    modifier: Modifier = Modifier
) {
    val scale = LocalAnimScale.current
    if (!animate) {
        Text(text = text, style = style, color = color, modifier = modifier)
        return
    }
    val inMs = (150 * scale).toInt().coerceIn(70, 320)
    val outMs = (120 * scale).toInt().coerceIn(60, 260)
    val stiff = (500f / scale).coerceIn(220f, 900f)

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        text.forEachIndexed { index, char ->
            if (char.isDigit()) {
                AnimatedContent(
                    targetState = char,
                    transitionSpec = {
                        (slideInVertically(
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = stiff),
                            initialOffsetY = { it / 2 }
                        ) + fadeIn(tween(inMs))) togetherWith
                            (slideOutVertically(
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = stiff),
                                targetOffsetY = { -it / 2 }
                            ) + fadeOut(tween(outMs))) using SizeTransform(clip = false)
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
    val hapticsOn = LocalHapticsEnabled.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) MonoColors.PureWhite else MonoColors.SurfaceElevated,
        animationSpec = tween(200),
        label = "toggle_track"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) MonoColors.PureBlack else MonoColors.TextSecondary,
        animationSpec = tween(200),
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
                if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
    @DrawableRes iconRes: Int? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val hapticsOn = LocalHapticsEnabled.current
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

    Row(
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
                if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconRes != null) {
            TablerIcon(resId = iconRes, tint = fg, size = 18.dp)
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

@Composable
fun MinimalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    filled: Boolean = false,
    showBadgeDot: Boolean = false,
    content: @Composable (Color) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val hapticsOn = LocalHapticsEnabled.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.7f),
        label = "icon_btn_scale"
    )

    Box(modifier = modifier.scale(scale)) {
        Box(
            modifier = Modifier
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
                    if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            content(if (filled) MonoColors.PureBlack else MonoColors.PureWhite)
        }
        if (showBadgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(MonoColors.PureWhite)
                    .border(1.5.dp, MonoColors.PureBlack, CircleShape)
            )
        }
    }
}

@Composable
fun MinimalBottomBar(
    selectedTab: NavTab,
    onSelect: (NavTab) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val hapticsOn = LocalHapticsEnabled.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp) },
                effects = {
                    vibrancy()
                    blur(6f.dp.toPx())
                    lens(14f.dp.toPx(), 28f.dp.toPx())
                },
                onDrawSurface = { drawRect(MonoColors.PureBlack.copy(alpha = 0.55f)) }
            )
    ) {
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
                                if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
                        TablerIcon(resId = tab.iconRes, tint = contentColor, size = 19.dp)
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
fun ProvideMonoPreferences(
    hapticsEnabled: Boolean,
    animScale: Float,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalHapticsEnabled provides hapticsEnabled,
        LocalAnimScale provides animScale,
        content = content
    )
}
