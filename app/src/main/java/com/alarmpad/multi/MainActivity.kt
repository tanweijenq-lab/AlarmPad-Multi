package com.alarmpad.multi

import android.app.Activity
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Calendar
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AlarmPadScreen(this) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmPadScreen(activity: Activity) {
    var alarms by remember { mutableStateOf(AlarmStore.load(activity).toList()) }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<AlarmItem?>(null) }
    var linkCode by remember { mutableStateOf("") }
    val isManager = BuildConfig.APP_ROLE == "manager"

    fun persist(list: List<AlarmItem>) {
        alarms=list
        AlarmStore.save(activity,list)
        list.forEach { AlarmScheduler.schedule(activity,it) }
    }

    MaterialTheme {
        Scaffold(topBar={ TopAppBar(title={ Text(if(isManager) "AlarmPad Manager" else "AlarmPad Client") }) },
            floatingActionButton={ FloatingActionButton(onClick={ editing=null; showEditor=true }) { Text("+") } }) { pad ->
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(if(isManager) "主机控制中心" else "子机闹钟", style=MaterialTheme.typography.titleLarge)
                            Text(if(isManager) "管理已配对子机；查看、编辑子机闹钟（Firebase 配对模块待接入）" else "子机可自主设置本地闹钟；连接主机后同步远程设置")
                            OutlinedTextField(value=linkCode,onValueChange={linkCode=it},label={Text("配对码（界面占位）")},modifier=Modifier.fillMaxWidth())
                            Row { Button(onClick={}) { Text("连接") }; Spacer(Modifier.width(8.dp)); OutlinedButton(onClick={linkCode=""}) { Text("断开/重置") } }
                        }
                    }
                }
                item { Text("本机闹钟", style=MaterialTheme.typography.titleMedium) }
                items(alarms,key={it.id}) { alarm ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(alarm.timeText(),style=MaterialTheme.typography.headlineMedium)
                                    Text(alarm.label)
                                    Text(if(alarm.days.isEmpty()) "一次性" else "每周重复："+alarm.days.sorted().joinToString { dayName(it) })
                                    if(alarm.message.isNotBlank()) Text("留言：${alarm.message}")
                                }
                                Switch(checked=alarm.enabled,onCheckedChange={ enabled ->
                                    persist(alarms.map { if(it.id==alarm.id) it.copy(enabled=enabled) else it })
                                })
                            }
                            Row {
                                TextButton(onClick={editing=alarm;showEditor=true}) { Text("编辑") }
                                TextButton(onClick={persist(alarms.filterNot{it.id==alarm.id});AlarmScheduler.cancel(activity,alarm.id)}) { Text("删除") }
                            }
                        }
                    }
                }
            }
        }
        if(showEditor) {
            AlarmEditor(initial=editing,onDismiss={showEditor=false},onSave={ item ->
                val updated=if(editing==null) alarms+item else alarms.map{if(it.id==item.id)item else it}
                persist(updated); showEditor=false
            })
        }
    }
}

@Composable
fun AlarmEditor(initial: AlarmItem?, onDismiss:()->Unit, onSave:(AlarmItem)->Unit) {
    var label by remember { mutableStateOf(initial?.label ?: "Alarm") }
    var hour by remember { mutableIntStateOf(initial?.hour ?: 7) }
    var minute by remember { mutableIntStateOf(initial?.minute ?: 0) }
    var message by remember { mutableStateOf(initial?.message ?: "") }
    var days by remember { mutableStateOf(initial?.days ?: emptySet()) }
    var tone by remember { mutableStateOf(initial?.tone ?: "Default") }
    val weekdayNames=listOf("日","一","二","三","四","五","六")
    AlertDialog(onDismissRequest=onDismiss,title={Text("设置闹钟")},text={
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(label,onValueChange={label=it},label={Text("名称")})
            Button(onClick={
                val c=Calendar.getInstance()
                TimePickerDialog(null,{_,h,m->hour=h;minute=m},hour,minute,true).show()
            }) { Text("时间 %02d:%02d".format(hour,minute)) }
            OutlinedTextField(message,onValueChange={message=it},label={Text("留言")})
            Text("重复星期（不选为一次性）")
            Row(horizontalArrangement=Arrangement.spacedBy(2.dp)) {
                (1..7).forEach { d ->
                    FilterChip(selected=d in days,onClick={days=if(d in days) days-d else days+d},label={Text(weekdayNames[d-1])})
                }
            }
            var toneExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded=toneExpanded,onExpandedChange={toneExpanded=it}) {
                OutlinedTextField(tone,{tone=it},readOnly=true,label={Text("铃声")},modifier=Modifier.menuAnchor())
                ExposedDropdownMenu(expanded=toneExpanded,onDismissRequest={toneExpanded=false}) {
                    listOf("Default","Alarm","Bright","Gentle").forEach { DropdownMenuItem(text={Text(it)},onClick={tone=it;toneExpanded=false}) }
                }
            }
        }
    },confirmButton={Button(onClick={onSave(AlarmItem(initial?.id ?: UUID.randomUUID().toString(),label,hour,minute,days,true,message,tone))}){Text("保存")} },
        dismissButton={TextButton(onClick=onDismiss){Text("取消")}})
}

fun dayName(d:Int)=when(d){1->"星期日";2->"星期一";3->"星期二";4->"星期三";5->"星期四";6->"星期五";7->"星期六";else->"?"}
