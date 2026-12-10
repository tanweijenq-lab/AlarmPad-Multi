package com.alarmpad.multi

import android.content.BroadcastReceiver
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra("alarmId") ?: System.currentTimeMillis().toString()
        val label = intent.getStringExtra("label") ?: "Alarm"
        val message = intent.getStringExtra("message") ?: ""

        val ring = Intent(context, AlarmRingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtras(intent)
            putExtra("language", context.getSharedPreferences("alarmpad_settings", Context.MODE_PRIVATE).getString("language", "zh"))
        }

        // Start a foreground media-playback service so sound continues even if Android
        // refuses to launch the full-screen Activity from the background.
        try {
            val audio = Intent(context, AlarmAudioService::class.java).apply {
                putExtra("tone", intent.getStringExtra("tone"))
                putExtra("label", label)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(audio)
            else context.startService(audio)
        } catch (_: Exception) { }

        val requestCode = id.hashCode()
        val fullScreenPi = PendingIntent.getActivity(
            context, requestCode, ring,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = "alarmpad_alarms_v2"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm.getNotificationChannel(channelId) == null) {
            nm.createNotificationChannel(NotificationChannel(channelId, "AlarmPad alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(null, null) // Sound is played by AlarmAudioService using USAGE_ALARM.
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 250, 500)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            })
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(label)
            .setContentText(if (message.isBlank()) "Alarm is ringing" else message)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(fullScreenPi)
            .setFullScreenIntent(fullScreenPi, true)
            .build()
        try { NotificationManagerCompat.from(context).notify(requestCode, notification) } catch (_: SecurityException) { }

        // Re-arm repeating alarms after each occurrence; one-shot alarms are removed from local list.
        val all = AlarmStore.load(context)
        val a = all.firstOrNull { it.id == id } ?: return
        if (a.days.isNotEmpty()) AlarmScheduler.schedule(context, a)
        else {
            AlarmScheduler.cancel(context, id)
            AlarmStore.save(context, all.filterNot { it.id == id })
            val familyId = context.getSharedPreferences("alarmpad_settings", Context.MODE_PRIVATE).getString("familyId", "") ?: ""
            if (familyId.isNotBlank()) AlarmCloud.deleteAlarm(familyId, id)
        }
    }
}
