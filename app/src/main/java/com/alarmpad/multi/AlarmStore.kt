package com.alarmpad.multi

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object AlarmStore {
    private const val PREF = "alarmpad_local"
    private const val KEY = "alarms"

    fun load(context: Context): MutableList<AlarmItem> {
        val raw = context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val result = mutableListOf<AlarmItem>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val days = mutableSetOf<Int>()
            val d = o.optJSONArray("days") ?: JSONArray()
            for (j in 0 until d.length()) days.add(d.optInt(j))
            result += AlarmItem(
                id=o.optString("id"), label=o.optString("label","Alarm"),
                hour=o.optInt("hour",7), minute=o.optInt("minute",0), days=days,
                enabled=o.optBoolean("enabled",true), message=o.optString("message",""),
                tone=o.optString("tone","Default"), ownerDevice=o.optString("ownerDevice","This phone"),
                source=o.optString("source","LOCAL"), snoozeMinutes=o.optInt("snoozeMinutes",5)
            )
        }
        return result
    }

    fun save(context: Context, alarms: List<AlarmItem>) {
        val arr = JSONArray()
        alarms.forEach { a ->
            val days = JSONArray()
            a.days.sorted().forEach(days::put)
            arr.put(JSONObject().apply {
                put("id",a.id); put("label",a.label); put("hour",a.hour); put("minute",a.minute)
                put("days",days); put("enabled",a.enabled); put("message",a.message); put("tone",a.tone)
                put("ownerDevice",a.ownerDevice); put("source",a.source); put("snoozeMinutes",a.snoozeMinutes)
            })
        }
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY,arr.toString()).apply()
    }
}
