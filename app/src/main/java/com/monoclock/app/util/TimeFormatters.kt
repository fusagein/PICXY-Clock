package com.monoclock.app.util

import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

object TimeFormatters {

    fun formatStopwatchMain(elapsedMs: Long): String {
        val safe = elapsedMs.coerceAtLeast(0L)
        val totalSeconds = safe / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatStopwatchCentis(elapsedMs: Long): String {
        val safe = elapsedMs.coerceAtLeast(0L)
        val centis = (safe % 1000L) / 10L
        return String.format(Locale.US, ".%02d", centis)
    }

    fun formatStopwatchFull(elapsedMs: Long): String {
        return formatStopwatchMain(elapsedMs) + formatStopwatchCentis(elapsedMs)
    }

    fun formatTimerDisplay(remainingMs: Long): String {
        val safe = remainingMs.coerceAtLeast(0L)
        val totalSeconds = (safe + 999L) / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatZoneOffsetDiff(targetZone: ZoneId, localZone: ZoneId = ZoneId.systemDefault()): String {
        val now = ZonedDateTime.now(localZone)
        val targetNow = now.withZoneSameInstant(targetZone)
        val diffSeconds = targetNow.offset.totalSeconds - now.offset.totalSeconds
        if (diffSeconds == 0) return "Same time"
        val sign = if (diffSeconds > 0) "+" else "-"
        val absMinutes = abs(diffSeconds) / 60
        val h = absMinutes / 60
        val m = absMinutes % 60
        return when {
            h > 0 && m > 0 -> "${sign}${h}h ${m}m"
            h > 0 -> "${sign}${h}h"
            else -> "${sign}${m}m"
        }
    }

    fun computeNextAlarmTriggerMillis(
        hour: Int,
        minute: Int,
        repeatDays: Set<Int>,
        now: ZonedDateTime = ZonedDateTime.now()
    ): Long {
        var candidate = now
            .withHour(hour.coerceIn(0, 23))
            .withMinute(minute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)

        if (repeatDays.isEmpty()) {
            if (!candidate.isAfter(now)) {
                candidate = candidate.plusDays(1)
            }
            return candidate.toInstant().toEpochMilli()
        }

        for (offset in 0..7) {
            val dayCandidate = candidate.plusDays(offset.toLong())
            val isoDay = dayCandidate.dayOfWeek.value
            if (repeatDays.contains(isoDay) && dayCandidate.isAfter(now)) {
                return dayCandidate.toInstant().toEpochMilli()
            }
        }
        return candidate.plusDays(1).toInstant().toEpochMilli()
    }

    fun formatDurationUntil(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffMinutes = ((targetMillis - nowMillis).coerceAtLeast(0L) + 59_999L) / 60_000L
        val days = diffMinutes / (24 * 60)
        val hours = (diffMinutes % (24 * 60)) / 60
        val minutes = diffMinutes % 60
        return when {
            days > 0 -> "${days}d ${hours}h"
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            minutes > 1 -> "${minutes}m"
            else -> "< 1m"
        }
    }

    fun formatRepeatSummary(repeatDays: Set<Int>): String {
        if (repeatDays.isEmpty()) return "Once"
        if (repeatDays.size == 7) return "Every day"
        val weekdays = setOf(1, 2, 3, 4, 5)
        val weekends = setOf(6, 7)
        if (repeatDays == weekdays) return "Weekdays"
        if (repeatDays == weekends) return "Weekends"
        val labels = mapOf(
            DayOfWeek.MONDAY.value to "Mon",
            DayOfWeek.TUESDAY.value to "Tue",
            DayOfWeek.WEDNESDAY.value to "Wed",
            DayOfWeek.THURSDAY.value to "Thu",
            DayOfWeek.FRIDAY.value to "Fri",
            DayOfWeek.SATURDAY.value to "Sat",
            DayOfWeek.SUNDAY.value to "Sun"
        )
        return repeatDays.sorted().mapNotNull { labels[it] }.joinToString(", ")
    }

    fun formatDayDiff(targetZone: ZoneId, localZone: ZoneId = ZoneId.systemDefault()): String {
        val localDate = ZonedDateTime.now(localZone).toLocalDate()
        val targetDate = ZonedDateTime.now(targetZone).toLocalDate()
        val days = ChronoUnit.DAYS.between(localDate, targetDate)
        return when (days) {
            0L -> "Today"
            1L -> "Tomorrow"
            -1L -> "Yesterday"
            else -> targetDate.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
        }
    }
}
