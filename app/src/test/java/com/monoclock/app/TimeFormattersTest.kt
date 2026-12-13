package com.monoclock.app

import com.monoclock.app.util.TimeFormatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class TimeFormattersTest {

    @Test
    fun stopwatchFormatting_isAccurate() {
        assertEquals("00:00", TimeFormatters.formatStopwatchMain(0L))
        assertEquals(".00", TimeFormatters.formatStopwatchCentis(0L))
        assertEquals("01:05.42", TimeFormatters.formatStopwatchFull(65_429L))
        assertEquals("1:01:01.09", TimeFormatters.formatStopwatchFull(3_661_090L))
    }

    @Test
    fun timerFormatting_roundsUpRemainingSeconds() {
        assertEquals("00:00", TimeFormatters.formatTimerDisplay(0L))
        assertEquals("00:01", TimeFormatters.formatTimerDisplay(100L))
        assertEquals("05:00", TimeFormatters.formatTimerDisplay(300_000L))
        assertEquals("01:00:00", TimeFormatters.formatTimerDisplay(3_600_000L))
    }

    @Test
    fun repeatSummary_formatsHumanReadableEnglish() {
        assertEquals("Once", TimeFormatters.formatRepeatSummary(emptySet()))
        assertEquals("Every day", TimeFormatters.formatRepeatSummary(setOf(1, 2, 3, 4, 5, 6, 7)))
        assertEquals("Weekdays", TimeFormatters.formatRepeatSummary(setOf(1, 2, 3, 4, 5)))
        assertEquals("Weekends", TimeFormatters.formatRepeatSummary(setOf(6, 7)))
        assertEquals("Mon, Wed, Fri", TimeFormatters.formatRepeatSummary(setOf(1, 3, 5)))
    }

    @Test
    fun nextAlarmTrigger_alwaysInFuture() {
        val now = ZonedDateTime.of(2026, 12, 13, 14, 30, 0, 0, ZoneId.of("UTC"))
        val next = TimeFormatters.computeNextAlarmTriggerMillis(14, 0, emptySet(), now)
        assertTrue(next > now.toInstant().toEpochMilli())
    }
}
