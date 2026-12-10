package com.alarmpad.multi

import android.app.Activity
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.graphics.Color
import android.content.res.ColorStateList
import android.view.Gravity
import java.util.Calendar

class AlarmRingActivity : Activity() {
    private var ringtone: Ringtone? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        val tone = intent.getStringExtra("tone") ?: "Default"
        val selectedUri = if (tone.startsWith("content://") || tone.startsWith("android.resource://")) {
            Uri.parse(tone)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        }
        ringtone = RingtoneManager.getRingtone(this, selectedUri)?.also { it.play() }

        val language = intent.getStringExtra("language") ?: "zh"
        val snoozeMinutes = intent.getIntExtra("snoozeMinutes", 5).coerceIn(1, 60)
        val title = intent.getStringExtra("label") ?: "Alarm"
        val message = intent.getStringExtra("message") ?: ""
        val time = Calendar.getInstance().let { "%02d:%02d".format(it.get(Calendar.HOUR_OF_DAY), it.get(Calendar.MINUTE)) }

        val snoozeLabel = when (language) {
            "en" -> "Snooze $snoozeMinutes minutes"
            "ms" -> "Tunda $snoozeMinutes minit"
            "vi" -> "Báo lại sau $snoozeMinutes phút"
            else -> "稍后提醒 $snoozeMinutes 分钟"
        }
        val stopLabel = when (language) {
            "en" -> "STOP ALARM"
            "ms" -> "HENTIKAN PENGGERA"
            "vi" -> "TẮT BÁO THỨC"
            else -> "关闭闹钟"
        }
        val ringingLabel = when (language) {
            "en" -> "ALARM IS RINGING"
            "ms" -> "PENGGERA SEDANG BERBUNYI"
            "vi" -> "BÁO THỨC ĐANG KÊU"
            else -> "闹钟正在响铃"
        }

        val navy = Color.rgb(7, 20, 38)
        val card = Color.rgb(17, 39, 65)
        val blue = Color.rgb(45, 112, 220)
        val red = Color.rgb(173, 53, 65)
        val white = Color.WHITE
        val muted = Color.rgb(177, 199, 226)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 48, 36, 48)
            setBackgroundColor(navy)
        }
        layout.addView(TextView(this).apply {
            text = ringingLabel
            textSize = 14f
            letterSpacing = 0.12f
            setTextColor(muted)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, -2))

        layout.addView(TextView(this).apply {
            text = time
            textSize = 64f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 8)
        }, LinearLayout.LayoutParams(-1, -2))

        layout.addView(TextView(this).apply {
            text = title
            textSize = 24f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 12)
        }, LinearLayout.LayoutParams(-1, -2))

        if (message.isNotBlank()) {
            layout.addView(TextView(this).apply {
                text = message
                textSize = 16f
                setTextColor(muted)
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, 28)
            }, LinearLayout.LayoutParams(-1, -2))
        }

        layout.addView(Button(this).apply {
            text = snoozeLabel
            textSize = 17f
            isAllCaps = false
            setTextColor(white)
            backgroundTintList = ColorStateList.valueOf(blue)
            setOnClickListener {
                ringtone?.stop()
                val next = Calendar.getInstance().apply { add(Calendar.MINUTE, snoozeMinutes) }
                val snoozeAlarm = AlarmItem(
                    id = "snooze-${System.currentTimeMillis()}",
                    label = title,
                    hour = next.get(Calendar.HOUR_OF_DAY),
                    minute = next.get(Calendar.MINUTE),
                    days = emptySet(),
                    enabled = true,
                    message = message,
                    tone = tone,
                    ownerDevice = intent.getStringExtra("ownerDevice") ?: "This phone",
                    source = intent.getStringExtra("source") ?: "LOCAL",
                    snoozeMinutes = snoozeMinutes
                )
                val saved = AlarmStore.load(this@AlarmRingActivity)
                saved.add(snoozeAlarm)
                AlarmStore.save(this@AlarmRingActivity, saved)
                AlarmScheduler.schedule(this@AlarmRingActivity, snoozeAlarm)
                finish()
            }
        }, LinearLayout.LayoutParams(-1, 60).apply { bottomMargin = 16 })

        layout.addView(Button(this).apply {
            text = stopLabel
            textSize = 17f
            isAllCaps = false
            setTextColor(white)
            backgroundTintList = ColorStateList.valueOf(red)
            setOnClickListener {
                ringtone?.stop()
                finish()
            }
        }, LinearLayout.LayoutParams(-1, 60))

        setContentView(layout)
    }

    override fun onDestroy() {
        ringtone?.stop()
        super.onDestroy()
    }
}
