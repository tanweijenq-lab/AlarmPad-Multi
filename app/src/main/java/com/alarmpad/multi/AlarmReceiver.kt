package com.alarmpad.multi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra("alarmId") ?: System.currentTimeMillis().toString()
        val label = intent.getStringExtra("label") ?: "Alarm"
        val message = intent.getStringExtra("message") ?: ""
        val days = intent.getIntArrayExtra("days")?.toSet() ?: emptySet()

        val ring = Intent(context, AlarmRingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("label",label); putExtra("message",message); putExtra("tone",intent.getStringExtra("tone")); putExtra("ownerDevice",intent.getStringExtra("ownerDevice")); putExtra("source",intent.getStringExtra("source")); putExtra("snoozeMinutes",intent.getIntExtra("snoozeMinutes",5)); putExtra("language",context.getSharedPreferences("alarmpad_settings", Context.MODE_PRIVATE).getString("language", "zh"))
        }
        try { context.startActivity(ring) } catch (_: Exception) { }

        val channel = "alarmpad_alarms"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(channel)==null) {
            nm.createNotificationChannel(NotificationChannel(channel,"AlarmPad alarms",NotificationManager.IMPORTANCE_HIGH))
        }
        val n = NotificationCompat.Builder(context,channel)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(label)
            .setContentText(if(message.isBlank()) "Alarm is ringing" else message)
            .setPriority(NotificationCompat.PRIORITY_MAX).setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true).build()
        try { NotificationManagerCompat.from(context).notify(id.hashCode(),n) } catch (_: SecurityException) {}

        // Re-arm repeating alarms after each occurrence; one-shot alarms are removed from local list.
        val all = AlarmStore.load(context)
        val a = all.firstOrNull { it.id == id } ?: return
        if (a.days.isNotEmpty()) AlarmScheduler.schedule(context,a)
        else {
            AlarmScheduler.cancel(context,id)
            AlarmStore.save(context,all.filterNot { it.id==id })
            val familyId = context.getSharedPreferences("alarmpad_settings", Context.MODE_PRIVATE).getString("familyId", "") ?: ""
            if (familyId.isNotBlank()) AlarmCloud.deleteAlarm(familyId, id)
        }
    }
}
