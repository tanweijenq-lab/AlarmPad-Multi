package com.alarmpad.multi

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object AlarmScheduler {
    fun schedule(context: Context, alarm: AlarmItem) {
        cancel(context, alarm.id)
        if (!alarm.enabled) return
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val next = nextOccurrence(alarm)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarmId", alarm.id)
            putExtra("label", alarm.label)
            putExtra("message", alarm.message)
            putExtra("tone", alarm.tone)
            putExtra("ownerDevice", alarm.ownerDevice)
            putExtra("source", alarm.source)
            putExtra("hour", alarm.hour)
            putExtra("minute", alarm.minute)
            putExtra("snoozeMinutes", alarm.snoozeMinutes)
            putExtra("days", alarm.days.toIntArray())
        }
        val pi = PendingIntent.getBroadcast(context, alarm.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        try {
            manager.setAlarmClock(AlarmManager.AlarmClockInfo(next.timeInMillis, null), pi)
        } catch (_: SecurityException) {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
        }
    }

    fun cancel(context: Context, id: String) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(context, id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi)
    }

    fun rescheduleAll(context: Context) {
        val prefs = context.getSharedPreferences("alarmpad_settings", Context.MODE_PRIVATE)
        val familyId = prefs.getString("familyId", "") ?: ""
        val uid = prefs.getString("deviceUid", "") ?: ""
        val all = AlarmStore.load(context)
        all.forEach { alarm ->
            val mine = familyId.isBlank() ||
                (BuildConfig.APP_ROLE == "manager" && (alarm.ownerDevice == uid || alarm.ownerDevice == "This phone")) ||
                (BuildConfig.APP_ROLE == "client" && uid.isNotBlank() && alarm.ownerDevice == uid)
            if (mine && alarm.enabled) schedule(context, alarm) else cancel(context, alarm.id)
        }
    }

    private fun nextOccurrence(a: AlarmItem): Calendar {
        val now = Calendar.getInstance()
        val candidate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, a.hour); set(Calendar.MINUTE, a.minute)
            set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0)
        }
        if (a.days.isEmpty()) {
            if (!candidate.after(now)) candidate.add(Calendar.DAY_OF_YEAR,1)
            return candidate
        }
        for (offset in 0..7) {
            val c = (candidate.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR,offset) }
            if (c.get(Calendar.DAY_OF_WEEK) in a.days && c.after(now)) return c
        }
        candidate.add(Calendar.DAY_OF_YEAR,1)
        while (candidate.get(Calendar.DAY_OF_WEEK) !in a.days) candidate.add(Calendar.DAY_OF_YEAR,1)
        return candidate
    }
}
