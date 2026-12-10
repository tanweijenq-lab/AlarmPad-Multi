
package com.alarmpad.multi

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.media.RingtoneManager
import android.media.Ringtone
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.google.firebase.firestore.ListenerRegistration
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Calendar
import kotlinx.coroutines.delay
import java.util.UUID

private val languageNames = mapOf(
    "zh" to "简体中文",
    "en" to "English",
    "ms" to "Bahasa Melayu",
    "vi" to "Tiếng Việt"
)

private val translations = mapOf(
    "zh" to mapOf(
        "manager" to "AlarmPad 主机",
        "client" to "AlarmPad 子机",
        "control" to "主机控制中心",
        "clientAlarm" to "子机闹钟",
        "managerDesc" to "管理已配对子机及其闹钟",
        "clientDesc" to "子机可以自行设置本机闹钟",
        "pairCode" to "主机配对码",
        "connect" to "连接",
        "disconnect" to "断开/重置",
        "syncPending" to "Firebase 配对及远程同步功能尚待接入",
        "localAlarms" to "本机闹钟",
        "empty" to "目前没有闹钟，按右下角 + 新增。",
        "edit" to "编辑",
        "delete" to "删除",
        "oneTime" to "一次性",
        "weekly" to "每周重复：",
        "message" to "留言",
        "tone" to "铃声",
        "settings" to "语言设置",
        "language" to "选择语言",
        "alarmSettings" to "设置闹钟",
        "alarmName" to "闹钟名称",
        "selectTime" to "选择时间",
        "alarmMessage" to "闹钟留言",
        "repeatDays" to "重复星期（不选为一次性）",
        "save" to "保存",
        "cancel" to "取消",
        "sunday" to "星期日",
        "monday" to "星期一",
        "tuesday" to "星期二",
        "wednesday" to "星期三",
        "thursday" to "星期四",
        "friday" to "星期五",
        "saturday" to "星期六",
        "defaultTone" to "标准",
        "alarmTone" to "闹钟",
        "brightTone" to "明亮",
        "gentleTone" to "柔和",
        "daily" to "每天", "weekdays" to "工作日", "weekend" to "周末", "once" to "一次",
        "snooze" to "稍后提醒", "snoozeMinutes" to "稍后提醒分钟数", "preview" to "试听铃声", "stopPreview" to "停止试听"
    ),
    "en" to mapOf(
        "manager" to "AlarmPad Manager",
        "client" to "AlarmPad Client",
        "control" to "Manager Control Center",
        "clientAlarm" to "Client Alarms",
        "managerDesc" to "Manage paired clients and their alarms",
        "clientDesc" to "Create and manage your own alarms",
        "pairCode" to "Manager pairing code",
        "connect" to "Connect",
        "disconnect" to "Disconnect / Reset",
        "syncPending" to "Firebase pairing and remote sync are coming later",
        "localAlarms" to "Local Alarms",
        "empty" to "No alarms yet. Tap + to add one.",
        "edit" to "Edit",
        "delete" to "Delete",
        "oneTime" to "One-time",
        "weekly" to "Repeat weekly: ",
        "message" to "Message",
        "tone" to "Ringtone",
        "settings" to "Language Settings",
        "language" to "Choose Language",
        "alarmSettings" to "Alarm Settings",
        "alarmName" to "Alarm Name",
        "selectTime" to "Select Time",
        "alarmMessage" to "Alarm Message",
        "repeatDays" to "Repeat days (none = one-time)",
        "save" to "Save",
        "cancel" to "Cancel",
        "sunday" to "Sunday",
        "monday" to "Monday",
        "tuesday" to "Tuesday",
        "wednesday" to "Wednesday",
        "thursday" to "Thursday",
        "friday" to "Friday",
        "saturday" to "Saturday",
        "defaultTone" to "Default",
        "alarmTone" to "Alarm",
        "brightTone" to "Bright",
        "gentleTone" to "Gentle",
        "daily" to "Daily", "weekdays" to "Weekdays", "weekend" to "Weekend", "once" to "Once",
        "snooze" to "Snooze", "snoozeMinutes" to "Snooze duration", "preview" to "Preview ringtone", "stopPreview" to "Stop preview"
    ),
    "ms" to mapOf(
        "manager" to "AlarmPad Pengurus",
        "client" to "AlarmPad Pengguna",
        "control" to "Pusat Kawalan Pengurus",
        "clientAlarm" to "Penggera Pengguna",
        "managerDesc" to "Urus pengguna yang dipasangkan dan penggera mereka",
        "clientDesc" to "Tetapkan dan urus penggera sendiri",
        "pairCode" to "Kod pasangan pengurus",
        "connect" to "Sambung",
        "disconnect" to "Putuskan / Tetapkan Semula",
        "syncPending" to "Fungsi pasangan dan penyegerakan Firebase akan ditambah kemudian",
        "localAlarms" to "Penggera Tempatan",
        "empty" to "Belum ada penggera. Tekan + untuk menambah.",
        "edit" to "Edit",
        "delete" to "Padam",
        "oneTime" to "Sekali sahaja",
        "weekly" to "Ulangan mingguan: ",
        "message" to "Mesej",
        "tone" to "Nada dering",
        "settings" to "Tetapan Bahasa",
        "language" to "Pilih Bahasa",
        "alarmSettings" to "Tetapan Penggera",
        "alarmName" to "Nama Penggera",
        "selectTime" to "Pilih Masa",
        "alarmMessage" to "Mesej Penggera",
        "repeatDays" to "Hari ulangan (kosong = sekali sahaja)",
        "save" to "Simpan",
        "cancel" to "Batal",
        "sunday" to "Ahad",
        "monday" to "Isnin",
        "tuesday" to "Selasa",
        "wednesday" to "Rabu",
        "thursday" to "Khamis",
        "friday" to "Jumaat",
        "saturday" to "Sabtu",
        "defaultTone" to "Biasa",
        "alarmTone" to "Penggera",
        "brightTone" to "Ceria",
        "gentleTone" to "Lembut",
        "daily" to "Setiap hari", "weekdays" to "Hari bekerja", "weekend" to "Hujung minggu", "once" to "Sekali",
        "snooze" to "Tunda", "snoozeMinutes" to "Tempoh tunda", "preview" to "Dengar nada", "stopPreview" to "Henti pratonton"
    ),
    "vi" to mapOf(
        "manager" to "AlarmPad Quản lý",
        "client" to "AlarmPad Thiết bị phụ",
        "control" to "Trung tâm điều khiển",
        "clientAlarm" to "Báo thức thiết bị phụ",
        "managerDesc" to "Quản lý thiết bị đã ghép nối và báo thức",
        "clientDesc" to "Tự tạo và quản lý báo thức của bạn",
        "pairCode" to "Mã ghép nối thiết bị chính",
        "connect" to "Kết nối",
        "disconnect" to "Ngắt kết nối / Đặt lại",
        "syncPending" to "Chức năng ghép nối và đồng bộ Firebase sẽ được bổ sung sau",
        "localAlarms" to "Báo thức trên thiết bị",
        "empty" to "Chưa có báo thức. Nhấn + để thêm.",
        "edit" to "Sửa",
        "delete" to "Xóa",
        "oneTime" to "Một lần",
        "weekly" to "Lặp lại hàng tuần: ",
        "message" to "Tin nhắn",
        "tone" to "Nhạc chuông",
        "settings" to "Cài đặt ngôn ngữ",
        "language" to "Chọn ngôn ngữ",
        "alarmSettings" to "Cài đặt báo thức",
        "alarmName" to "Tên báo thức",
        "selectTime" to "Chọn giờ",
        "alarmMessage" to "Tin nhắn báo thức",
        "repeatDays" to "Ngày lặp lại (không chọn = một lần)",
        "save" to "Lưu",
        "cancel" to "Hủy",
        "sunday" to "Chủ Nhật",
        "monday" to "Thứ Hai",
        "tuesday" to "Thứ Ba",
        "wednesday" to "Thứ Tư",
        "thursday" to "Thứ Năm",
        "friday" to "Thứ Sáu",
        "saturday" to "Thứ Bảy",
        "defaultTone" to "Mặc định",
        "alarmTone" to "Báo thức",
        "brightTone" to "Tươi sáng",
        "gentleTone" to "Nhẹ nhàng",
        "daily" to "Hằng ngày", "weekdays" to "Ngày trong tuần", "weekend" to "Cuối tuần", "once" to "Một lần",
        "snooze" to "Báo lại", "snoozeMinutes" to "Thời gian báo lại", "preview" to "Nghe thử", "stopPreview" to "Dừng nghe thử"
    )
)

private fun tr(key: String, language: String): String {
    return translations[language]?.get(key)
        ?: translations["zh"]?.get(key)
        ?: key
}

private fun dayName(day: Int, language: String): String {
    val key = when (day) {
        1 -> "sunday"
        2 -> "monday"
        3 -> "tuesday"
        4 -> "wednesday"
        5 -> "thursday"
        6 -> "friday"
        7 -> "saturday"
        else -> return "?"
    }
    return tr(key, language)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AlarmPadScreen(this)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmPadScreen(activity: Activity) {
    val preferences = remember {
        activity.getSharedPreferences("alarmpad_settings", Activity.MODE_PRIVATE)
    }

    var language by remember {
        mutableStateOf(
            preferences.getString("language", "zh") ?: "zh"
        )
    }

    var alarms by remember {
        mutableStateOf(AlarmStore.load(activity).toList())
    }

    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<AlarmItem?>(null) }
    var linkCode by remember { mutableStateOf("") }
    var familyId by remember { mutableStateOf(preferences.getString("familyId", "") ?: "") }
    var currentUid by remember { mutableStateOf(preferences.getString("deviceUid", "") ?: "") }
    var cloudStatus by remember { mutableStateOf("Firebase pairing status") }
    var generatedCode by remember { mutableStateOf(preferences.getString("pairCode", "") ?: "") }
    var members by remember { mutableStateOf<List<AlarmCloud.DeviceMember>>(emptyList()) }
    var languageExpanded by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var clockNow by remember { mutableStateOf(Calendar.getInstance()) }

    LaunchedEffect(Unit) {
        while (true) {
            clockNow = Calendar.getInstance()
            delay(1000)
        }
    }

    val isManager = BuildConfig.APP_ROLE == "manager"
    val visibleAlarms = if (isManager) alarms else alarms.filter { it.ownerDevice == currentUid || it.ownerDevice == "This phone" }

    fun persist(list: List<AlarmItem>) {
        alarms = list
        AlarmStore.save(activity, list)
        val uid = currentUid.ifBlank { AlarmCloud.currentUid() ?: "" }
        if (familyId.isNotBlank()) list.filter { isManager || it.ownerDevice == uid }.forEach { AlarmCloud.saveAlarm(familyId, it) }
        list.forEach { alarm ->
            val mine = (familyId.isBlank() && (isManager || alarm.ownerDevice == uid || alarm.ownerDevice == "This phone")) || (isManager && (alarm.ownerDevice == uid || alarm.ownerDevice == "This phone")) || (!isManager && uid != null && alarm.ownerDevice == uid)
            if (mine && alarm.enabled) AlarmScheduler.schedule(activity, alarm) else AlarmScheduler.cancel(activity, alarm.id)
        }
    }

    DisposableEffect(Unit) {
        AlarmCloud.ensureAuth { uid, error ->
            activity.runOnUiThread {
                if (uid != null) {
                    currentUid = uid
                    preferences.edit().putString("deviceUid", uid).apply()
                } else cloudStatus = error ?: "Authentication pending"
            }
        }
        onDispose { }
    }

    DisposableEffect(familyId) {
        var memberRegistration: ListenerRegistration? = null
        if (familyId.isNotBlank() && isManager) {
            memberRegistration = AlarmCloud.listenMembers(familyId, { found -> activity.runOnUiThread { members = found } }, { error -> activity.runOnUiThread { cloudStatus = error } })
        }
        var registration: ListenerRegistration? = null
        if (familyId.isNotBlank()) {
            registration = AlarmCloud.listen(familyId, { cloudItems ->
                activity.runOnUiThread {
                    alarms = cloudItems
                    AlarmStore.save(activity, cloudItems)
                    val uid = AlarmCloud.currentUid()
                    cloudItems.forEach { alarm ->
                        val mine = (isManager && (alarm.ownerDevice == uid || alarm.ownerDevice == "This phone")) || (!isManager && uid != null && alarm.ownerDevice == uid)
                        if (mine && alarm.enabled) AlarmScheduler.schedule(activity, alarm) else AlarmScheduler.cancel(activity, alarm.id)
                    }
                    cloudStatus = "Live sync • ${cloudItems.size} alarms"
                }
            }, { error -> activity.runOnUiThread { cloudStatus = error } })
        }
        onDispose { registration?.remove(); memberRegistration?.remove() }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF6FA8FF),
        secondary = androidx.compose.ui.graphics.Color(0xFF8CC8FF),
        background = androidx.compose.ui.graphics.Color(0xFF071426),
        surface = androidx.compose.ui.graphics.Color(0xFF10243B),
        onPrimary = androidx.compose.ui.graphics.Color(0xFF061225),
        onBackground = androidx.compose.ui.graphics.Color(0xFFEAF2FF),
        onSurface = androidx.compose.ui.graphics.Color(0xFFEAF2FF)
    )) {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color(0xFF071426),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFF0B1D34),
                        titleContentColor = androidx.compose.ui.graphics.Color.White
                    ),
                    title = {
                        Text(
                            tr(
                                if (isManager) "manager" else "client",
                                language
                            )
                        )
                    },
                    actions = {
                        TextButton(onClick = { showSettings = true }) {
                            Text("⚙", style = MaterialTheme.typography.titleLarge, color = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        editing = null
                        showEditor = true
                    },
                    containerColor = androidx.compose.ui.graphics.Color(0xFF75B7FF),
                    contentColor = androidx.compose.ui.graphics.Color(0xFF071426)
                ) {
                    Text("+", style = MaterialTheme.typography.headlineMedium)
                }
            }
        ) { paddingValues ->

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFF132F50)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(30.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFF31577F)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Text(if (isManager) "MANAGER • CONTROL" else "VIEWER • PERSONAL ALARM", style = MaterialTheme.typography.labelMedium, color = androidx.compose.ui.graphics.Color(0xFF9FC8FF))
                                Text("● LIVE", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color(0xFF72E0B0))
                            }
                            Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    "%02d:%02d".format(
                                        (clockNow.get(Calendar.HOUR_OF_DAY) % 12).let { if (it == 0) 12 else it },
                                        clockNow.get(Calendar.MINUTE)
                                    ),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = androidx.compose.ui.graphics.Color.White
                                )
                                Text(if (clockNow.get(Calendar.HOUR_OF_DAY) < 12) "AM" else "PM", style = MaterialTheme.typography.titleLarge, color = androidx.compose.ui.graphics.Color(0xFF8CC8FF), modifier = Modifier.padding(bottom = 8.dp))
                            }
                            Text(
                                "%02d/%02d/%04d".format(clockNow.get(Calendar.DAY_OF_MONTH), clockNow.get(Calendar.MONTH) + 1, clockNow.get(Calendar.YEAR)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = androidx.compose.ui.graphics.Color(0xFFB7CBE4)
                            )
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFF10243B)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                tr(
                                    if (isManager) "control" else "clientAlarm",
                                    language
                                ),
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text(
                                tr(
                                    if (isManager) "managerDesc" else "clientDesc",
                                    language
                                )
                            )


                        }
                    }
                }

                item {
                    Text(
                        tr("localAlarms", language),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (visibleAlarms.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                tr("empty", language),
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                }

                items(
                    items = visibleAlarms,
                    key = { it.id }
                ) { alarm ->
                    val canManageAlarm = isManager || alarm.ownerDevice == currentUid || alarm.ownerDevice == "This phone"

                    Card(
                        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFF102A45)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFF24496F)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        alarm.timeText(),
                                        style = MaterialTheme.typography.headlineMedium
                                    )

                                    Text(
                                        alarm.label,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        if (alarm.days.isEmpty()) {
                                            tr("oneTime", language)
                                        } else {
                                            tr("weekly", language) +
                                                alarm.days.sorted().joinToString {
                                                    dayName(it, language)
                                                }
                                        }
                                    )

                                    if (alarm.message.isNotBlank()) {
                                        Text(
                                            "${tr("message", language)}: ${alarm.message}"
                                        )
                                    }

                                    Text(
                                        "${tr("tone", language)}: ${
                                            toneName(alarm.tone, language)
                                        }"
                                    )
                                }

                                Switch(
                                    checked = alarm.enabled,
                                    onCheckedChange = { enabled ->
                                        if (canManageAlarm) {
                                            persist(
                                                alarms.map {
                                                    if (it.id == alarm.id) it.copy(enabled = enabled) else it
                                                }
                                            )
                                        }
                                    },
                                    enabled = canManageAlarm
                                )
                            }

                            if (canManageAlarm) {
                                Row {
                                    TextButton(
                                        onClick = {
                                            editing = alarm
                                            showEditor = true
                                        }
                                    ) {
                                        Text(tr("edit", language))
                                    }

                                    TextButton(
                                        onClick = {
                                            persist(alarms.filterNot { it.id == alarm.id })
                                            if (familyId.isNotBlank()) AlarmCloud.deleteAlarm(familyId, alarm.id)
                                        }
                                    ) {
                                        Text(tr("delete", language))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }


        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                title = { Text(if (isManager) "Manager 设置" else "Viewer 设置") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                Text(
                    tr("settings", language),
                    style = MaterialTheme.typography.titleMedium
                )

                ExposedDropdownMenuBox(
                    expanded = languageExpanded,
                    onExpandedChange = {
                        languageExpanded = it
                    }
                ) {
                    OutlinedTextField(
                        value = languageNames[language] ?: "简体中文",
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text(tr("language", language))
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = languageExpanded
                            )
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = languageExpanded,
                        onDismissRequest = {
                            languageExpanded = false
                        }
                    ) {
                        languageNames.forEach { (code, name) ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = {
                                    language = code
                                    preferences.edit()
                                        .putString("language", code)
                                        .apply()
                                    languageExpanded = false
                                }
                            )
                        }
                    }
                }

                                if (!isManager) {
                    OutlinedTextField(value = linkCode, onValueChange = { linkCode = it.uppercase() },
                        label = { Text(tr("pairCode", language)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        if (isManager) {
                            cloudStatus = "Creating family..."
                            AlarmCloud.createManager { result, err ->
                                activity.runOnUiThread {
                                    if (result != null) {
                                        val parts = result.split("|")
                                        familyId = parts[0]; generatedCode = parts[1]
                                        preferences.edit().putString("familyId", familyId).putString("pairCode", generatedCode).apply()
                                        cloudStatus = "Family created. Share code with Client."
                                    } else cloudStatus = err ?: "Create failed"
                                }
                            }
                        } else {
                            cloudStatus = "Joining..."
                            AlarmCloud.joinClient(linkCode) { result, err ->
                                activity.runOnUiThread {
                                    if (result != null) {
                                        familyId = result; preferences.edit().putString("familyId", result).apply()
                                        cloudStatus = "Connected"
                                    } else cloudStatus = err ?: "Join failed"
                                }
                            }
                        }
                    }, enabled = isManager || linkCode.isNotBlank()) {
                        Text(if (isManager) "Generate pairing code" else tr("connect", language))
                    }
                    OutlinedButton(onClick = {
                        if (isManager && familyId.isNotBlank()) {
                            members.filter { it.role == "client" && it.active }.forEach { device ->
                                AlarmCloud.setMemberActive(familyId, device.uid, false) { }
                            }
                            AlarmCloud.renewPairCode(familyId) { code, err ->
                                activity.runOnUiThread {
                                    if (code != null) {
                                        generatedCode = code
                                        preferences.edit().putString("pairCode", code).apply()
                                        cloudStatus = "All Viewer devices disconnected. New code generated."
                                    } else cloudStatus = err ?: "Reset failed"
                                }
                            }
                        } else {
                            if (familyId.isNotBlank()) AlarmCloud.disconnect(familyId) { err ->
                                activity.runOnUiThread { cloudStatus = err ?: "Disconnected" }
                            }
                            familyId = ""; linkCode = ""
                            preferences.edit().remove("familyId").apply()
                        }
                    }) { Text(if (isManager) "Disconnect all / Reset code" else tr("disconnect", language)) }
                }
                if (isManager && generatedCode.isNotBlank()) {
                    Text("PAIRING CODE", style = MaterialTheme.typography.labelMedium)
                    Text(generatedCode, style = MaterialTheme.typography.headlineLarge)
                }
                if (isManager && familyId.isNotBlank()) {
                    OutlinedButton(onClick = {
                        AlarmCloud.renewPairCode(familyId) { code, err ->
                            activity.runOnUiThread {
                                if (code != null) { generatedCode = code; preferences.edit().putString("pairCode", code).apply(); cloudStatus = "Pairing code renewed" }
                                else cloudStatus = err ?: "Renew failed"
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Regenerate pairing code") }
                    Text("Paired devices (${members.count { it.role == "client" }})", style = MaterialTheme.typography.titleMedium)
                    members.filter { it.role == "client" }.forEach { device ->
                        Card(colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFF10243B)), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(device.name, style = MaterialTheme.typography.titleSmall)
                                    Text(if (device.active) "Pairing enabled" else "Pairing disabled", style = MaterialTheme.typography.bodySmall)
                                    Text(device.uid.take(10), style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(onClick = {
                                    AlarmCloud.setMemberActive(familyId, device.uid, !device.active) { err ->
                                        activity.runOnUiThread { cloudStatus = err ?: if (device.active) "Client disconnected" else "Client reactivated" }
                                    }
                                }) { Text(if (device.active) "Disconnect" else "Reconnect") }
                            }
                        }
                    }
                }
                Text(cloudStatus, style = MaterialTheme.typography.bodySmall)
                if (familyId.isNotBlank()) Text("Family ID: ${familyId.take(8)}…", style = MaterialTheme.typography.labelSmall)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSettings = false }) { Text(tr("cancel", language)) }
                }
            )
        }

        if (showEditor) {
            AlarmEditor(
                activity = activity,
                initial = editing,
                language = language,
                isManager = isManager,
                memberTargets = members.filter { it.role == "client" && it.active },
                onDismiss = {
                    showEditor = false
                },
                onSave = { item ->
                    val owned = item.copy(ownerDevice = if (isManager) item.ownerDevice else (currentUid.ifBlank { AlarmCloud.currentUid() ?: item.ownerDevice }), source = if (isManager) "MANAGER" else "CLIENT")
                    val finalList = if (editing == null) alarms + owned else alarms.map { if (it.id == owned.id) owned else it }
                    persist(finalList)
                    showEditor = false
                }
            )
        }
    }
}

private fun toneName(tone: String, language: String): String {
    val key = when (tone) {
        "Default" -> "defaultTone"
        "Alarm" -> "alarmTone"
        "Bright" -> "brightTone"
        "Gentle" -> "gentleTone"
        else -> return if (tone.startsWith("content://") || tone.startsWith("android.resource://")) "Custom ringtone" else tone
    }
    return tr(key, language)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmEditor(
    activity: Activity,
    initial: AlarmItem?,
    language: String,
    isManager: Boolean,
    memberTargets: List<AlarmCloud.DeviceMember>,
    onDismiss: () -> Unit,
    onSave: (AlarmItem) -> Unit
) {
    var label by remember {
        mutableStateOf(initial?.label ?: "Alarm")
    }

    var hour by remember {
        mutableIntStateOf(initial?.hour ?: 7)
    }

    var minute by remember {
        mutableIntStateOf(initial?.minute ?: 0)
    }

    var message by remember {
        mutableStateOf(initial?.message ?: "")
    }

    var days by remember {
        mutableStateOf(initial?.days ?: emptySet())
    }

    var tone by remember {
        mutableStateOf(initial?.tone ?: "Default")
    }
    var snoozeMinutes by remember { mutableIntStateOf(initial?.snoozeMinutes ?: 5) }
    var previewRingtone by remember { mutableStateOf<Ringtone?>(null) }
    var ownerDevice by remember { mutableStateOf(initial?.ownerDevice ?: if (isManager) "This phone" else (AlarmCloud.currentUid() ?: "This phone")) }
    var ownerExpanded by remember { mutableStateOf(false) }

    var toneExpanded by remember {
        mutableStateOf(false)
    }

    val ringtonePicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val picked = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (picked != null) tone = picked.toString()
        }
    }

    DisposableEffect(Unit) { onDispose { previewRingtone?.stop() } }

    val weekdayNames = (1..7).map {
        dayName(it, language)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(tr("alarmSettings", language))
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = {
                        Text(tr("alarmName", language))
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        TimePickerDialog(
                            activity,
                            { _, selectedHour, selectedMinute ->
                                hour = selectedHour
                                minute = selectedMinute
                            },
                            hour,
                            minute,
                            false
                        ).show()
                    }
                ) {
                    Text(
                        "%02d:%02d %s".format(
                            if (hour % 12 == 0) 12 else hour % 12,
                            minute,
                            if (hour < 12) "AM" else "PM"
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = hour < 12,
                        onClick = { hour = hour % 12 },
                        label = { Text("AM") }
                    )
                    FilterChip(
                        selected = hour >= 12,
                        onClick = { hour = (hour % 12) + 12 },
                        label = { Text("PM") }
                    )
                }

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = {
                        Text(tr("alarmMessage", language))
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(tr("repeatDays", language))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { days = (1..7).toSet() }) { Text(tr("daily", language)) }
                    TextButton(onClick = { days = (2..6).toSet() }) { Text(tr("weekdays", language)) }
                    TextButton(onClick = { days = setOf(1, 7) }) { Text(tr("weekend", language)) }
                    TextButton(onClick = { days = emptySet() }) { Text(tr("once", language)) }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..7).forEach { day ->
                        FilterChip(
                            selected = day in days,
                            onClick = {
                                days = if (day in days) {
                                    days - day
                                } else {
                                    days + day
                                }
                            },
                            label = {
                                Text(weekdayNames[day - 1])
                            }
                        )
                    }
                }

                Text(tr("snoozeMinutes", language), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(5, 10, 15, 20, 30).forEach { minutes ->
                        FilterChip(selected = snoozeMinutes == minutes, onClick = { snoozeMinutes = minutes }, label = { Text("$minutes min") })
                    }
                }

                if (isManager) {
                    ExposedDropdownMenuBox(expanded = ownerExpanded, onExpandedChange = { ownerExpanded = it }) {
                        OutlinedTextField(value = if (ownerDevice == "This phone") "Manager / This phone" else memberTargets.firstOrNull { it.uid == ownerDevice }?.name ?: ownerDevice.take(10),
                            onValueChange = {}, readOnly = true, label = { Text("Alarm target device") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ownerExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth())
                        ExposedDropdownMenu(expanded = ownerExpanded, onDismissRequest = { ownerExpanded = false }) {
                            DropdownMenuItem(text = { Text("Manager / This phone") }, onClick = { ownerDevice = "This phone"; ownerExpanded = false })
                            memberTargets.forEach { target ->
                                DropdownMenuItem(text = { Text(target.name + " • " + target.uid.take(8)) }, onClick = { ownerDevice = target.uid; ownerExpanded = false })
                            }
                        }
                    }
                }

                OutlinedButton(onClick = {
                    val pick = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Choose alarm sound")
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                        if (tone.startsWith("content://") || tone.startsWith("android.resource://")) {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(tone))
                        }
                    }
                    ringtonePicker.launch(pick)
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (tone.startsWith("content://") || tone.startsWith("android.resource://")) "Custom ringtone selected" else "Choose ringtone from phone")
                }

                OutlinedButton(onClick = {
                    val uri = if (tone.startsWith("content://") || tone.startsWith("android.resource://")) Uri.parse(tone) else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    val current = previewRingtone
                    if (current?.isPlaying == true) {
                        current.stop()
                    } else {
                        previewRingtone = RingtoneManager.getRingtone(activity, uri)
                        previewRingtone?.play()
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (previewRingtone?.isPlaying == true) tr("stopPreview", language) else tr("preview", language))
                }

                ExposedDropdownMenuBox(
                    expanded = toneExpanded,
                    onExpandedChange = {
                        toneExpanded = it
                    }
                ) {
                    OutlinedTextField(
                        value = toneName(tone, language),
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text(tr("tone", language))
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = toneExpanded
                            )
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = toneExpanded,
                        onDismissRequest = {
                            toneExpanded = false
                        }
                    ) {
                        listOf(
                            "Default",
                            "Alarm",
                            "Bright",
                            "Gentle"
                        ).forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(toneName(option, language))
                                },
                                onClick = {
                                    tone = option
                                    toneExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AlarmItem(
                            initial?.id ?: UUID.randomUUID().toString(),
                            label,
                            hour,
                            minute,
                            days,
                            true,
                            message,
                            tone,
                            ownerDevice,
                            if (isManager) "MANAGER" else "CLIENT",
                            snoozeMinutes
                        )
                    )
                }
            ) {
                Text(tr("save", language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("cancel", language))
            }
        }
    )
}
