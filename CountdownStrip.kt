package ir.forsat.app.ui.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.forsat.app.data.CountdownEntity
import ir.forsat.app.ui.theme.ForsatPalette
import ir.forsat.app.util.JalaliDate
import ir.forsat.app.util.toPersian
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CountdownSection(
    countdowns: List<CountdownEntity>,
    onAddCountdown: (String, JalaliDate, Boolean) -> Unit,
    onDeleteCountdown: (CountdownEntity) -> Unit
) {
    val todayEpoch = remember { LocalDate.now().toEpochDay() }
    var showAddDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<CountdownEntity?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "روزشمار رویدادها",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(
                onClick = { showAddDialog = true },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(3.dp))
                Text("مناسبت جدید", style = MaterialTheme.typography.labelMedium)
            }
        }

        if (countdowns.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ForsatPalette.SkyTint.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, ForsatPalette.SkyCalm.copy(alpha = 0.3f)),
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "برای مناسبت‌ها و ددلاین‌ها روزشمار بسازید",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForsatPalette.DeepTeal
                    )
                    Icon(Icons.Outlined.Add, contentDescription = null, tint = ForsatPalette.TealPrimary)
                }
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                itemsIndexed(countdowns, key = { _, it -> it.id }) { idx, item ->
                    val daysLeft = calculateDaysLeft(item, todayEpoch)
                    val accent = ForsatPalette.accentAt(idx)
                    val tint = ForsatPalette.tintAt(idx)
                    val badgeText = when {
                        daysLeft == 0L -> "امروز!"
                        daysLeft > 0L -> "${daysLeft.toPersian()} روز مانده"
                        else -> "${(-daysLeft).toPersian()} روز گذشته"
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = tint,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                        modifier = Modifier.combinedClickable(
                            onClick = {},
                            onLongClick = { itemToDelete = item }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = accent
                            ) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    itemToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("حذف روزشمار") },
            text = { Text("آیا «${target.title}» حذف شود؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCountdown(target)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForsatPalette.CoralSoft)
                ) { Text("حذف") }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) { Text("انصراف") }
            }
        )
    }

    if (showAddDialog) {
        val today = remember { JalaliDate.today() }
        var title by remember { mutableStateOf("") }
        var yearStr by remember { mutableStateOf(today.year.toString()) }
        var monthStr by remember { mutableStateOf(today.month.toString()) }
        var dayStr by remember { mutableStateOf(today.day.toString()) }
        var isAnnual by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("روزشمار مناسبت جدید") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان مناسبت (مثلاً عید نوروز، تحویل پروژه)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = yearStr,
                            onValueChange = { yearStr = it.filter(Char::isDigit).take(4) },
                            label = { Text("سال") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                        OutlinedTextField(
                            value = monthStr,
                            onValueChange = { monthStr = it.filter(Char::isDigit).take(2) },
                            label = { Text("ماه") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dayStr,
                            onValueChange = { dayStr = it.filter(Char::isDigit).take(2) },
                            label = { Text("روز") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isAnnual, onCheckedChange = { isAnnual = it })
                        Text("تکرار سالانه شمسی", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        "برای حذف هر کارت روزشمار، آن را لمس طولانی کنید.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val y = (yearStr.toIntOrNull() ?: today.year).coerceIn(1300, 1500)
                    val m = (monthStr.toIntOrNull() ?: today.month).coerceIn(1, 12)
                    val maxD = JalaliDate.daysInMonth(y, m)
                    val d = (dayStr.toIntOrNull() ?: today.day).coerceIn(1, maxD)
                    onAddCountdown(title, JalaliDate(y, m, d), isAnnual)
                    showAddDialog = false
                }) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("انصراف") }
            }
        )
    }
}

private fun calculateDaysLeft(item: CountdownEntity, todayEpoch: Long): Long {
    if (!item.isAnnualJalali) return item.targetEpochDay - todayEpoch

    val todayJ = JalaliDate.fromEpochDay(todayEpoch)
    val targetJ = JalaliDate.fromEpochDay(item.targetEpochDay)
    val clampedDayThisYear = targetJ.day.coerceAtMost(JalaliDate.daysInMonth(todayJ.year, targetJ.month))
    var nextOccurrence = JalaliDate(todayJ.year, targetJ.month, clampedDayThisYear).toEpochDay()
    if (nextOccurrence < todayEpoch) {
        val nextYear = todayJ.year + 1
        val clampedNext = targetJ.day.coerceAtMost(JalaliDate.daysInMonth(nextYear, targetJ.month))
        nextOccurrence = JalaliDate(nextYear, targetJ.month, clampedNext).toEpochDay()
    }
    return nextOccurrence - todayEpoch
}
