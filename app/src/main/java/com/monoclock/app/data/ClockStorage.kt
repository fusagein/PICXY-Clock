package com.monoclock.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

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

class ClockStorage(context: Context) {
    private val prefs = context.getSharedPreferences("monoclock_prefs", Context.MODE_PRIVATE)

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

    fun is24Hour(): Boolean = prefs.getBoolean("use_24h", true)

    fun set24Hour(value: Boolean) {
        prefs.edit().putBoolean("use_24h", value).apply()
    }

    fun isAnalogPreferred(): Boolean = prefs.getBoolean("use_analog", false)

    fun setAnalogPreferred(value: Boolean) {
        prefs.edit().putBoolean("use_analog", value).apply()
    }
}
