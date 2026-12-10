package com.alarmpad.multi

data class AlarmItem(
    val id: String,
    val label: String,
    val hour: Int,
    val minute: Int,
    val days: Set<Int>, // Calendar: Sunday=1 ... Saturday=7; empty means one-time
    val enabled: Boolean = true,
    val message: String = "",
    val tone: String = "Default",
    val ownerDevice: String = "This phone",
    val source: String = "LOCAL",
    val snoozeMinutes: Int = 5
) {
    fun timeText(): String = "%02d:%02d %s".format(if (hour % 12 == 0) 12 else hour % 12, minute, if (hour < 12) "AM" else "PM")
}
