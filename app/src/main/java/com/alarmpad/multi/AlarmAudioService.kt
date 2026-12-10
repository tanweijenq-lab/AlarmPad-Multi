package com.alarmpad.multi

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder

class AlarmAudioService : Service() {
    private var ringtone: Ringtone? = null
    private val channelId = "alarmpad_playback_silent"

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(channelId) == null) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "AlarmPad active alarm", NotificationManager.IMPORTANCE_LOW).apply {
                    setSound(null, null)
                    enableVibration(false)
                }
            )
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSound()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val notification: Notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(intent?.getStringExtra("label") ?: "AlarmPad")
            .setContentText("Alarm is ringing")
            .setOngoing(true)
            .build()
        startForeground(901, notification)

        stopSound()
        val tone = intent?.getStringExtra("tone") ?: "Default"
        val uri = if (tone.startsWith("content://") || tone.startsWith("android.resource://")) {
            Uri.parse(tone)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        }
        ringtone = RingtoneManager.getRingtone(applicationContext, uri)?.also { ring ->
            try {
                ring.setAudioAttributes(AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) ring.isLooping = true
            } catch (_: Exception) { }
            ring.play()
        }
        return START_NOT_STICKY
    }

    private fun stopSound() {
        try { ringtone?.stop() } catch (_: Exception) { }
        ringtone = null
    }

    override fun onDestroy() {
        stopSound()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "com.alarmpad.multi.STOP_ALARM_AUDIO"
    }
}
