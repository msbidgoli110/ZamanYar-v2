package ir.forsat.app.ui.alarms

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ir.forsat.app.alarm.AlarmSoundPlayer
import ir.forsat.app.data.AlarmEntity
import ir.forsat.app.ui.theme.ForsatPalette
import ir.forsat.app.util.toPersian
import ir.forsat.app.util.toPersianDigits

enum class AlarmFilter(val label: String) {
    ALL("همه"), STANDALONE("مستقل"), TASKS("تسک‌ها")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmsScreen(viewModel: AlarmViewModel) {
    val alarms by viewModel.allAlarms.collectAsState()
    var filter by remember { mutableStateOf(AlarmFilter.ALL) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showIntervalDialog by remember { mutableStateOf(false) }

    val filteredAlarms = remember(alarms, filter) {
        when (filter) {
            AlarmFilter.ALL -> alarms
            AlarmFilter.STANDALONE -> alarms.filter { it.linkedTaskId == null }
            AlarmFilter.TASKS -> alarms.filter { it.linkedTaskId != null }
        }
    }

    val grouped = remember(filteredAlarms) {
        filteredAlarms.groupBy { it.groupName }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("آلارم‌ها", style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showIntervalDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Outlined.Repeat, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("بازه‌ای", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Outlined.Add, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("جدید", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            AlarmFilter.entries.forEachIndexed { idx, item ->
                SegmentedButton(
                    selected = filter == item,
                    onClick = { filter = item },
                    shape = SegmentedButtonDefaults.itemShape(idx, AlarmFilter.entries.size)
                ) {
                    Text(item.label, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filteredAlarms.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "هنوز آلارمی ثبت نشده است",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                grouped.forEach { (groupName, groupAlarms) ->
                    val allGroupEnabled = groupAlarms.any { it.isEnabled }
                    item(key = "header_$groupName") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$groupName (${groupAlarms.size.toPersian()})",
                                style = MaterialTheme.typography.labelMedium,
                                color = ForsatPalette.TealPrimary
                            )
                            Switch(
                                checked = allGroupEnabled,
                                onCheckedChange = { viewModel.toggleGroup(groupName, it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = ForsatPalette.MintFresh)
                            )
                        }
                    }

                    items(groupAlarms, key = { it.id }) { alarm ->
                        CompactAlarmRow(
                            alarm = alarm,
                            onToggle = { viewModel.toggleAlarm(alarm) },
                            onDelete = { viewModel.deleteAlarm(alarm) }
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = ForsatPalette.MintTint.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.GraphicEq, null, tint = ForsatPalette.TealPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "صدای پیش‌فرض: دینگ کوتاه و ملایم (۱.۲ ثانیه) با توقف خودکار",
                    style = MaterialTheme.typography.labelMedium,
                    color = ForsatPalette.DeepTeal
                )
            }
        }
    }

    if (showAddDialog) {
        AddAlarmDialog(
            onDismiss = { showAddDialog = false },
            onSave = { h, m, label, group, oneShot, uri, vol, vib ->
                viewModel.addAlarm(h, m, label, group, oneShot, uri, vol, vib)
                showAddDialog = false
            }
        )
    }

    if (showIntervalDialog) {
        IntervalAlarmDialog(
            onDismiss = { showIntervalDialog = false },
            onCreate = { startH, endH, stepMin, group, vol ->
                viewModel.addIntervalAlarms(startH, endH, stepMin, group, vol)
                showIntervalDialog = false
            }
        )
    }
}

@Composable
private fun CompactAlarmRow(
    alarm: AlarmEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val timeText = "${alarm.hour.toString().padStart(2, '0')}:${alarm.minute.toString().padStart(2, '0')}".toPersianDigits()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.titleMedium,
                color = if (alarm.isEnabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alarm.label.ifBlank { if (alarm.isOneShotChime) "دینگ آرام" else "زنگ ممتد" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (alarm.linkedTaskId != null) {
                    Text(
                        text = "متصل به تسک",
                        style = MaterialTheme.typography.labelMedium,
                        color = ForsatPalette.IndigoSoft
                    )
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "حذف",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Switch(
                checked = alarm.isEnabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(checkedTrackColor = ForsatPalette.MintFresh)
            )
        }
    }
}

@Composable
private fun AddAlarmDialog(
    onDismiss: () -> Unit,
    onSave: (Int, Int, String, String, Boolean, String?, Float, Boolean) -> Unit
) {
    val context = LocalContext.current
    var hourStr by remember { mutableStateOf("08") }
    var minStr by remember { mutableStateOf("00") }
    var label by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("روتین روزانه") }
    var isOneShot by remember { mutableStateOf(true) }
    var volume by remember { mutableStateOf(0.45f) }
    var vibrate by remember { mutableStateOf(true) }
    var customSoundUri by remember { mutableStateOf<String?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) { }
            customSoundUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("آلارم جدید") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hourStr,
                        onValueChange = { hourStr = it.filter(Char::isDigit).take(2) },
                        label = { Text("ساعت (۰ تا ۲۳)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minStr,
                        onValueChange = { minStr = it.filter(Char::isDigit).take(2) },
                        label = { Text("دقیقه") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("عنوان (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = group,
                    onValueChange = { group = it },
                    label = { Text("گروه") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isOneShot, onCheckedChange = { isOneShot = it })
                    Text("تک‌صدای کوتاه (دینگ خودکار)", style = MaterialTheme.typography.bodyMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = vibrate, onCheckedChange = { vibrate = it })
                    Text("لرزش ملایم", style = MaterialTheme.typography.bodyMedium)
                }
                Text("میزان صدای مستقل: ${((volume * 100).toInt()).toPersian()}٪", style = MaterialTheme.typography.labelMedium)
                Slider(value = volume, onValueChange = { volume = it }, valueRange = 0.05f..1f)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { audioPicker.launch(arrayOf("audio/*")) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.MusicNote, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (customSoundUri == null) "صدای دلخواه" else "انتخاب شد", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { AlarmSoundPlayer.play(context, customSoundUri, volume, true) }
                    ) {
                        Text("تست صدا", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val h = (hourStr.toIntOrNull() ?: 8).coerceIn(0, 23)
                val m = (minStr.toIntOrNull() ?: 0).coerceIn(0, 59)
                onSave(h, m, label, group, isOneShot, customSoundUri, volume, vibrate)
            }) { Text("ذخیره") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

@Composable
private fun IntervalAlarmDialog(
    onDismiss: () -> Unit,
    onCreate: (Int, Int, Int, String, Float) -> Unit
) {
    var startHour by remember { mutableStateOf("8") }
    var endHour by remember { mutableStateOf("20") }
    var stepMin by remember { mutableStateOf("60") }
    var group by remember { mutableStateOf("روتین روزانه") }
    var volume by remember { mutableStateOf(0.4f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ساخت آلارم‌های بازه‌ای") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startHour,
                        onValueChange = { startHour = it.filter(Char::isDigit).take(2) },
                        label = { Text("از ساعت") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endHour,
                        onValueChange = { endHour = it.filter(Char::isDigit).take(2) },
                        label = { Text("تا ساعت") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = stepMin,
                    onValueChange = { stepMin = it.filter(Char::isDigit).take(3) },
                    label = { Text("فاصله (دقیقه، مثلاً ۶۰ یا ۹۰)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = group,
                    onValueChange = { group = it },
                    label = { Text("نام گروه") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("میزان صدای دینگ: ${((volume * 100).toInt()).toPersian()}٪", style = MaterialTheme.typography.labelMedium)
                Slider(value = volume, onValueChange = { volume = it }, valueRange = 0.05f..1f)
            }
        },
        confirmButton = {
            Button(onClick = {
                val s = (startHour.toIntOrNull() ?: 8).coerceIn(0, 23)
                val e = (endHour.toIntOrNull() ?: 20).coerceIn(s, 23)
                val step = (stepMin.toIntOrNull() ?: 60).coerceIn(10, 360)
                onCreate(s, e, step, group, volume)
            }) { Text("ساخت گروهی") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
