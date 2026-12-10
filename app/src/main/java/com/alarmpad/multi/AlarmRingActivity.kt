package com.alarmpad.multi

import android.app.Activity
import android.media.RingtoneManager
import android.net.Uri
import android.media.Ringtone
import android.os.Bundle
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.graphics.Color
import android.view.Gravity

class AlarmRingActivity : Activity() {
    private var ringtone: Ringtone? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        val tone = intent.getStringExtra("tone") ?: "Default"
        val selectedUri = if (tone.startsWith("content://") || tone.startsWith("android.resource://")) Uri.parse(tone)
            else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        ringtone = RingtoneManager.getRingtone(this, selectedUri)?.also { it.play() }
        val language = intent.getStringExtra("language") ?: "zh"
        val stopText = when (language) { "en" -> "Stop alarm"; "ms" -> "Hentikan penggera"; "vi" -> "Tắt báo thức"; else -> "关闭闹钟" }
        val snoozeText = when (language) { "en" -> "Snooze 5 minutes"; "ms" -> "Tunda 5 minit"; "vi" -> "Báo lại sau 5 phút"; else -> "贪睡 5 分钟" }
        val title = intent.getStringExtra("label") ?: "Alarm"
        val message = intent.getStringExtra("message") ?: ""
        val layout = LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER
            setPadding(32,32,32,32); setBackgroundColor(Color.rgb(18,30,48))
        }
        layout.addView(TextView(this).apply {
            text=title; textSize=32f; setTextColor(Color.WHITE); gravity=Gravity.CENTER
        })
        layout.addView(TextView(this).apply {
            text=message; textSize=22f; setTextColor(Color.rgb(180,220,255))
            gravity=Gravity.CENTER; setPadding(0,30,0,50)
        })
        layout.addView(Button(this).apply { text=stopText; setOnClickListener { ringtone?.stop(); finish() } })
        layout.addView(Button(this).apply { text=snoozeText; setOnClickListener {
            ringtone?.stop()
            val snooze = AlarmItem(System.currentTimeMillis().toString(),title,java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.MINUTE,5)
            }.get(java.util.Calendar.HOUR_OF_DAY),java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.MINUTE,5)
            }.get(java.util.Calendar.MINUTE), emptySet(),true,message,intent.getStringExtra("tone") ?: "Default",intent.getStringExtra("ownerDevice") ?: "This phone",intent.getStringExtra("source") ?: "LOCAL")
            AlarmStore.save(this@AlarmRingActivity,AlarmStore.load(this@AlarmRingActivity).apply { add(snooze) })
            AlarmScheduler.schedule(this@AlarmRingActivity,snooze)
            finish()
        } })
        setContentView(layout)
    }
    override fun onDestroy() { ringtone?.stop(); super.onDestroy() }
}
