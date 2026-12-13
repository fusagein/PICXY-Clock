package com.monoclock.app.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

enum class ClockWeightOption(val label: String) {
    LIGHT("Light"),
    REGULAR("Regular"),
    MEDIUM("Medium"),
    SEMIBOLD("SemiBold")
}

enum class AnimationSpeedOption(val label: String, val durationScale: Float) {
    SLOW("Slow", 1.45f),
    NORMAL("Normal", 1.0f),
    SNAPPY("Snappy", 0.65f)
}

enum class AlertBackgroundPreset(val label: String, val description: String) {
    PURE_BLACK("Pure Black", "True OLED #000000 minimalism"),
    PULSE_RINGS("Pulse Rings", "Breathing monochrome concentric rings"),
    MINIMAL_GRID("Dot Matrix", "Subtle Swiss geometric precision grid"),
    RADIAL_GLOW("Radial Glow", "Soft luminous monochrome vignette"),
    ORBITAL_SWEEP("Orbital", "Rotating minimalist dual-arc orbits"),
    CUSTOM_IMAGE("Custom Photo", "Your selected gallery image")
}

data class AppSettings(
    // Clock & Display
    val is24Hour: Boolean = true,
    val isAnalog: Boolean = false,
    val showSeconds: Boolean = true,
    val showDateAndZone: Boolean = true,
    val clockWeight: ClockWeightOption = ClockWeightOption.LIGHT,
    val keepScreenOn: Boolean = false,
    // Animations & Haptics
    val animateDigits: Boolean = true,
    val animationSpeed: AnimationSpeedOption = AnimationSpeedOption.NORMAL,
    val hapticFeedback: Boolean = true,
    // Alarms & Timers
    val snoozeMinutes: Int = 10,
    val autoSilenceMinutes: Int = 10, // 0 = Never
    val gradualVolume: Boolean = true,
    val alarmVolumePercent: Int = 90,
    val vibrateOnAlert: Boolean = true,
    val alarmRingtoneUri: String = "",
    val alarmRingtoneTitle: String = "System Default",
    val timerSoundUri: String = "",
    val timerSoundTitle: String = "System Default",
    // Custom Alert Backgrounds
    val alarmBackground: AlertBackgroundPreset = AlertBackgroundPreset.PULSE_RINGS,
    val alarmCustomImagePath: String = "",
    val alarmOverlayDimPercent: Int = 55,
    val timerBackground: AlertBackgroundPreset = AlertBackgroundPreset.ORBITAL_SWEEP,
    val timerCustomImagePath: String = "",
    val timerOverlayDimPercent: Int = 55,
    // Onboarding
    val permissionsPromptDismissed: Boolean = false
)

data class AlarmItem(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val enabled: Boolean = true,
    val repeatDays: Set<Int> = emptySet()
)

data class WorldCity(
    val city: String,
    val country: String,
    val zoneId: String
)

object WorldCityCatalog {
    val allCities = listOf(
        WorldCity("London", "United Kingdom", "Europe/London"),
        WorldCity("New York", "United States", "America/New_York"),
        WorldCity("Tokyo", "Japan", "Asia/Tokyo"),
        WorldCity("San Francisco", "United States", "America/Los_Angeles"),
        WorldCity("Paris", "France", "Europe/Paris"),
        WorldCity("Berlin", "Germany", "Europe/Berlin"),
        WorldCity("Zurich", "Switzerland", "Europe/Zurich"),
        WorldCity("Dubai", "UAE", "Asia/Dubai"),
        WorldCity("Tehran", "Iran", "Asia/Tehran"),
        WorldCity("Istanbul", "Turkey", "Europe/Istanbul"),
        WorldCity("Singapore", "Singapore", "Asia/Singapore"),
        WorldCity("Seoul", "South Korea", "Asia/Seoul"),
        WorldCity("Sydney", "Australia", "Australia/Sydney"),
        WorldCity("Toronto", "Canada", "America/Toronto"),
        WorldCity("Chicago", "United States", "America/Chicago"),
        WorldCity("Amsterdam", "Netherlands", "Europe/Amsterdam"),
        WorldCity("Stockholm", "Sweden", "Europe/Stockholm"),
        WorldCity("Hong Kong", "China", "Asia/Hong_Kong"),
        WorldCity("Mumbai", "India", "Asia/Kolkata"),
        WorldCity("Bangkok", "Thailand", "Asia/Bangkok"),
        WorldCity("Sao Paulo", "Brazil", "America/Sao_Paulo"),
        WorldCity("Auckland", "New Zealand", "Pacific/Auckland"),
        WorldCity("Cairo", "Egypt", "Africa/Cairo"),
        WorldCity("Riyadh", "Saudi Arabia", "Asia/Riyadh"),
        WorldCity("Madrid", "Spain", "Europe/Madrid"),
        WorldCity("Rome", "Italy", "Europe/Rome"),
        WorldCity("Vienna", "Austria", "Europe/Vienna"),
        WorldCity("Vancouver", "Canada", "America/Vancouver")
    )

    val defaultZones = listOf("Europe/London", "America/New_York", "Asia/Tokyo")
}

class ClockStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences("monoclock_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        return AppSettings(
            is24Hour = prefs.getBoolean("use_24h", true),
            isAnalog = prefs.getBoolean("use_analog", false),
            showSeconds = prefs.getBoolean("show_seconds", true),
            showDateAndZone = prefs.getBoolean("show_date_zone", true),
            clockWeight = runCatching {
                ClockWeightOption.valueOf(prefs.getString("clock_weight", ClockWeightOption.LIGHT.name)!!)
            }.getOrDefault(ClockWeightOption.LIGHT),
            keepScreenOn = prefs.getBoolean("keep_screen_on", false),
            animateDigits = prefs.getBoolean("animate_digits", true),
            animationSpeed = runCatching {
                AnimationSpeedOption.valueOf(prefs.getString("anim_speed", AnimationSpeedOption.NORMAL.name)!!)
            }.getOrDefault(AnimationSpeedOption.NORMAL),
            hapticFeedback = prefs.getBoolean("haptic_feedback", true),
            snoozeMinutes = prefs.getInt("snooze_minutes", 10),
            autoSilenceMinutes = prefs.getInt("auto_silence_minutes", 10),
            gradualVolume = prefs.getBoolean("gradual_volume", true),
            alarmVolumePercent = prefs.getInt("alarm_volume_percent", 90),
            vibrateOnAlert = prefs.getBoolean("vibrate_on_alert", true),
            alarmRingtoneUri = prefs.getString("alarm_ringtone_uri", "") ?: "",
            alarmRingtoneTitle = prefs.getString("alarm_ringtone_title", "System Default") ?: "System Default",
            timerSoundUri = prefs.getString("timer_sound_uri", "") ?: "",
            timerSoundTitle = prefs.getString("timer_sound_title", "System Default") ?: "System Default",
            alarmBackground = runCatching {
                AlertBackgroundPreset.valueOf(prefs.getString("alarm_bg", AlertBackgroundPreset.PULSE_RINGS.name)!!)
            }.getOrDefault(AlertBackgroundPreset.PULSE_RINGS),
            alarmCustomImagePath = prefs.getString("alarm_bg_image", "") ?: "",
            alarmOverlayDimPercent = prefs.getInt("alarm_bg_dim", 55),
            timerBackground = runCatching {
                AlertBackgroundPreset.valueOf(prefs.getString("timer_bg", AlertBackgroundPreset.ORBITAL_SWEEP.name)!!)
            }.getOrDefault(AlertBackgroundPreset.ORBITAL_SWEEP),
            timerCustomImagePath = prefs.getString("timer_bg_image", "") ?: "",
            timerOverlayDimPercent = prefs.getInt("timer_bg_dim", 55),
            permissionsPromptDismissed = prefs.getBoolean("perm_prompt_dismissed", false)
        )
    }

    fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putBoolean("use_24h", s.is24Hour)
            .putBoolean("use_analog", s.isAnalog)
            .putBoolean("show_seconds", s.showSeconds)
            .putBoolean("show_date_zone", s.showDateAndZone)
            .putString("clock_weight", s.clockWeight.name)
            .putBoolean("keep_screen_on", s.keepScreenOn)
            .putBoolean("animate_digits", s.animateDigits)
            .putString("anim_speed", s.animationSpeed.name)
            .putBoolean("haptic_feedback", s.hapticFeedback)
            .putInt("snooze_minutes", s.snoozeMinutes)
            .putInt("auto_silence_minutes", s.autoSilenceMinutes)
            .putBoolean("gradual_volume", s.gradualVolume)
            .putInt("alarm_volume_percent", s.alarmVolumePercent)
            .putBoolean("vibrate_on_alert", s.vibrateOnAlert)
            .putString("alarm_ringtone_uri", s.alarmRingtoneUri)
            .putString("alarm_ringtone_title", s.alarmRingtoneTitle)
            .putString("timer_sound_uri", s.timerSoundUri)
            .putString("timer_sound_title", s.timerSoundTitle)
            .putString("alarm_bg", s.alarmBackground.name)
            .putString("alarm_bg_image", s.alarmCustomImagePath)
            .putInt("alarm_bg_dim", s.alarmOverlayDimPercent)
            .putString("timer_bg", s.timerBackground.name)
            .putString("timer_bg_image", s.timerCustomImagePath)
            .putInt("timer_bg_dim", s.timerOverlayDimPercent)
            .putBoolean("perm_prompt_dismissed", s.permissionsPromptDismissed)
            .apply()
    }

    /**
     * Copies a user-selected gallery image into internal app storage so lock-screen alerts
     * can always read it reliably even across reboots without URI permission expiration.
     */
    fun importBackgroundImage(uri: Uri, targetFileName: String): String? {
        return try {
            val dest = File(context.filesDir, targetFileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            dest.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun loadAlarms(): List<AlarmItem> {
        val raw = prefs.getString("alarms_json", null)
        if (raw.isNullOrBlank()) {
            return listOf(
                AlarmItem(id = 1001, hour = 7, minute = 0, label = "Morning", enabled = false, repeatDays = setOf(1, 2, 3, 4, 5)),
                AlarmItem(id = 1002, hour = 8, minute = 30, label = "Weekend", enabled = false, repeatDays = setOf(6, 7))
            )
        }
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val daysArr = obj.optJSONArray("repeatDays") ?: JSONArray()
                    val days = buildSet {
                        for (j in 0 until daysArr.length()) {
                            add(daysArr.getInt(j))
                        }
                    }
                    add(
                        AlarmItem(
                            id = obj.getInt("id"),
                            hour = obj.getInt("hour"),
                            minute = obj.getInt("minute"),
                            label = obj.optString("label", ""),
                            enabled = obj.optBoolean("enabled", false),
                            repeatDays = days
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAlarms(alarms: List<AlarmItem>) {
        val arr = JSONArray()
        alarms.forEach { alarm ->
            val obj = JSONObject().apply {
                put("id", alarm.id)
                put("hour", alarm.hour)
                put("minute", alarm.minute)
                put("label", alarm.label)
                put("enabled", alarm.enabled)
                put("repeatDays", JSONArray(alarm.repeatDays.sorted()))
            }
            arr.put(obj)
        }
        prefs.edit().putString("alarms_json", arr.toString()).apply()
    }

    fun loadWorldZones(): List<String> {
        val raw = prefs.getString("world_zones_json", null)
        if (raw.isNullOrBlank()) return WorldCityCatalog.defaultZones
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(arr.getString(i))
                }
            }
        } catch (_: Exception) {
            WorldCityCatalog.defaultZones
        }
    }

    fun saveWorldZones(zones: List<String>) {
        val arr = JSONArray(zones)
        prefs.edit().putString("world_zones_json", arr.toString()).apply()
    }
}
