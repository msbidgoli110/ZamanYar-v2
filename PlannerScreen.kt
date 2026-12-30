package ir.forsat.app.ui.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.forsat.app.ui.tasks.TaskRowItem
import ir.forsat.app.ui.tasks.TaskViewModel
import ir.forsat.app.ui.theme.ForsatPalette
import ir.forsat.app.util.JalaliDate
import ir.forsat.app.util.toPersian
import java.time.LocalDate

enum class PlannerMode(val label: String) {
    DAILY("روزانه"),
    WEEKLY("هفتگی"),
    MONTHLY("ماهانه"),
    ANNUAL("سالانه")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(viewModel: TaskViewModel) {
    var mode by remember { mutableStateOf(PlannerMode.DAILY) }
    val selectedEpoch by viewModel.selectedDateEpoch.collectAsState()
    val visibleMonth by viewModel.visibleMonth.collectAsState()
    val visibleYear by viewModel.visibleYear.collectAsState()
    val monthTasks by viewModel.monthTasks.collectAsState()
    val yearTasks by viewModel.yearTasks.collectAsState()
    val dayTasks by viewModel.selectedDayTasks.collectAsState()
    val countdowns by viewModel.countdowns.collectAsState()

    var newTaskTitle by remember { mutableStateOf("") }
    var dialogHourToAdd by remember { mutableStateOf<Int?>(null) }

    val monthTaskDaysSet = remember(monthTasks) { monthTasks.map { it.dateEpochDay }.toSet() }
    val yearTaskDaysSet = remember(yearTasks) { yearTasks.map { it.dateEpochDay }.toSet() }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(12.dp))

        // سوئیچر چهارحالته: روزانه / هفتگی / ماهانه / سالانه
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            PlannerMode.entries.forEachIndexed { index, item ->
                SegmentedButton(
                    selected = mode == item,
                    onClick = { mode = item },
                    shape = SegmentedButtonDefaults.itemShape(index, PlannerMode.entries.size)
                ) {
                    Text(item.label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (mode == PlannerMode.ANNUAL) {
            AnnualCalendarView(
                year = visibleYear,
                taskDaysSet = yearTaskDaysSet,
                totalYearTasks = yearTasks.size,
                activeCountdownsCount = countdowns.size,
                onShiftYear = { viewModel.shiftYear(it) },
                onMonthClick = { clickedMonth ->
                    viewModel.selectMonth(visibleYear, clickedMonth)
                    mode = PlannerMode.MONTHLY
                }
            )
        } else {
            // بخش برجسته روزشمار رویدادها
            CountdownSection(
                countdowns = countdowns,
                onAddCountdown = { t, d, annual -> viewModel.addCountdown(t, d, annual) },
                onDeleteCountdown = { viewModel.deleteCountdown(it) }
            )

            Spacer(Modifier.height(8.dp))

            if (mode == PlannerMode.DAILY) {
                DailyTimelineView(
                    selectedEpoch = selectedEpoch,
                    dayTasks = dayTasks,
                    onSelectDate = { viewModel.selectDate(it) },
                    onHourSlotClick = { hour -> dialogHourToAdd = hour },
                    onTaskClick = { viewModel.toggleTask(it) }
                )
            } else {
                when (mode) {
                    PlannerMode.WEEKLY -> WeeklyStrip(selectedEpoch, monthTaskDaysSet) { viewModel.selectDate(it) }
                    PlannerMode.MONTHLY -> MonthlyGrid(
                        year = visibleMonth.first,
                        month = visibleMonth.second,
                        selectedEpoch = selectedEpoch,
                        taskDaysSet = monthTaskDaysSet,
                        onMonthShift = { viewModel.shiftMonth(it) },
                        onSelectDay = { viewModel.selectDate(it) }
                    )
                    else -> {}
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(8.dp))

                Text(
                    text = "برنامه ${JalaliDate.fromEpochDay(selectedEpoch).formatWithWeekday()}",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(dayTasks, key = { it.id }) { task ->
                        TaskRowItem(
                            task = task,
                            isOverdue = false,
                            onToggle = { viewModel.toggleTask(task) },
                            onPostponeClick = { viewModel.postponeTask(task.id, task.dateEpochDay + 1) },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        placeholder = { Text("ثبت برنامه برای این روز...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(ForsatPalette.HeroGradient)
                            .clickable {
                                viewModel.addTask(newTaskTitle, dateEpoch = selectedEpoch)
                                newTaskTitle = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "افزودن", tint = Color.White)
                    }
                }
            }
        }
    }

    // دیالوگ ثبت برنامه در ساعت انتخاب‌شده روی تایم‌لاین روزانه
    dialogHourToAdd?.let { chosenHour ->
        var title by remember { mutableStateOf("") }
        var minStr by remember { mutableStateOf("00") }
        var durStr by remember { mutableStateOf("60") }

        AlertDialog(
            onDismissRequest = { dialogHourToAdd = null },
            title = { Text("برنامه جدید برای ساعت ${chosenHour.toPersian()}:۰۰") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان کار یا جلسه") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minStr,
                            onValueChange = { minStr = it.filter(Char::isDigit).take(2) },
                            label = { Text("دقیقه شروع") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = durStr,
                            onValueChange = { durStr = it.filter(Char::isDigit).take(3) },
                            label = { Text("مدت (دقیقه)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val m = (minStr.toIntOrNull() ?: 0).coerceIn(0, 59)
                    val dur = (durStr.toIntOrNull() ?: 60).coerceIn(15, 360)
                    viewModel.addTask(
                        title = title,
                        dateEpoch = selectedEpoch,
                        timeMinutes = chosenHour * 60 + m,
                        durationMinutes = dur,
                        colorIndex = (chosenHour % 4)
                    )
                    dialogHourToAdd = null
                }) { Text("ثبت در تایم‌لاین") }
            },
            dismissButton = {
                TextButton(onClick = { dialogHourToAdd = null }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun WeeklyStrip(
    selectedEpoch: Long,
    taskDaysSet: Set<Long>,
    onSelect: (Long) -> Unit
) {
    val selectedLocal = LocalDate.ofEpochDay(selectedEpoch)
    val offsetFromSaturday = (selectedLocal.dayOfWeek.value + 1) % 7
    val saturdayEpoch = selectedEpoch - offsetFromSaturday

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        for (i in 0..6) {
            val epoch = saturdayEpoch + i
            val jDay = JalaliDate.fromEpochDay(epoch).day
            val isSelected = epoch == selectedEpoch
            val hasTask = epoch in taskDaysSet

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) ForsatPalette.TealPrimary else MaterialTheme.colorScheme.surface)
                    .clickable { onSelect(epoch) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = JalaliDate.WEEK_DAYS_SHORT[i],
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = jDay.toPersian(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier.size(5.dp).clip(CircleShape).background(
                        if (hasTask) (if (isSelected) Color.White else ForsatPalette.IndigoSoft)
                        else Color.Transparent
                    )
                )
            }
        }
    }
}

@Composable
private fun MonthlyGrid(
    year: Int,
    month: Int,
    selectedEpoch: Long,
    taskDaysSet: Set<Long>,
    onMonthShift: (Int) -> Unit,
    onSelectDay: (Long) -> Unit
) {
    val firstDayLocal = JalaliDate(year, month, 1).toLocalDate()
    val startOffset = (firstDayLocal.dayOfWeek.value + 1) % 7
    val daysCount = JalaliDate.daysInMonth(year, month)

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onMonthShift(-1) }) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = "ماه قبل")
            }
            Text("${JalaliDate.MONTH_NAMES[month - 1]} ${year.toPersian()}", style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { onMonthShift(1) }) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "ماه بعد")
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            JalaliDate.WEEK_DAYS_SHORT.forEach { dayName ->
                Text(
                    text = dayName,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(4.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.height(210.dp),
            userScrollEnabled = false
        ) {
            items(startOffset) { Box(Modifier.size(34.dp)) }
            items(daysCount) { index ->
                val day = index + 1
                val epoch = JalaliDate(year, month, day).toEpochDay()
                val isSelected = epoch == selectedEpoch
                val hasTask = epoch in taskDaysSet

                Column(
                    modifier = Modifier
                        .padding(2.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) ForsatPalette.TealPrimary else Color.Transparent)
                        .clickable { onSelectDay(epoch) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = day.toPersian(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    if (hasTask) {
                        Box(
                            modifier = Modifier.size(4.dp).clip(CircleShape).background(
                                if (isSelected) Color.White else ForsatPalette.IndigoSoft
                            )
                        )
                    }
                }
            }
        }
    }
}
