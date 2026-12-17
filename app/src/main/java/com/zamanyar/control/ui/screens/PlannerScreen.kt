package com.zamanyar.control.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zamanyar.control.data.CalendarType
import com.zamanyar.control.data.WeeklyTask
import com.zamanyar.control.ui.components.TimeStepperCard
import com.zamanyar.control.ui.components.WeekDaySelector
import com.zamanyar.control.ui.theme.BrandPrimary
import com.zamanyar.control.ui.theme.BrandSecondary
import com.zamanyar.control.ui.theme.DangerRed
import com.zamanyar.control.ui.theme.SoftBorder
import com.zamanyar.control.ui.theme.SuccessBg
import com.zamanyar.control.ui.theme.SuccessGreen
import com.zamanyar.control.ui.theme.TextPrimary
import com.zamanyar.control.ui.theme.TextSecondary
import com.zamanyar.control.util.CalendarDateHelper
import com.zamanyar.control.util.PersianFormat
import com.zamanyar.control.util.ScheduleHelper
import java.util.Calendar
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    calendarType: CalendarType,
    weeklyTasks: List<WeeklyTask>,
    completedTodayIds: Set<String>,
    onSaveTask: (WeeklyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onToggleCompletedToday: (String) -> Unit
) {
    // 0 = Today's Checklist, 1 = Weekly Schedule
    var subTab by remember { mutableIntStateOf(0) }
    val todayDayIndex = remember { ScheduleHelper.currentIranianDayIndex() }
    var selectedDayIndex by remember { mutableIntStateOf(todayDayIndex) }

    var editingTask by remember { mutableStateOf<WeeklyTask?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }

    val todayTasks = remember(weeklyTasks, todayDayIndex) {
        weeklyTasks
            .filter { it.daysOfWeek.contains(todayDayIndex) }
            .sortedWith(
                compareBy<WeeklyTask> { if (it.hasTime) it.startHour * 60 + it.startMinute else 9999 }
                    .thenBy { it.title }
            )
    }

    val selectedDayTasks = remember(weeklyTasks, selectedDayIndex) {
        weeklyTasks
            .filter { it.daysOfWeek.contains(selectedDayIndex) }
            .sortedWith(
                compareBy<WeeklyTask> { if (it.hasTime) it.startHour * 60 + it.startMinute else 9999 }
                    .thenBy { it.title }
            )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header: Current Date Banner + Sub-tab Switcher
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFEFF6FF),
                border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = CalendarDateHelper.formatDateFull(Calendar.getInstance(), calendarType),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Checklist,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "چک‌لیست امروز (${PersianFormat.num(todayTasks.size)})",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "برنامه هفتگی",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (subTab == 0) {
            // TODAY'S CHECKLIST TAB
            val doneCount = todayTasks.count { completedTodayIds.contains(it.id) }
            val progress = if (todayTasks.isNotEmpty()) doneCount.toFloat() / todayTasks.size else 0f

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "پیشرفت چک‌لیست امروز",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${PersianFormat.num(doneCount)} از ${PersianFormat.num(todayTasks.size)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = SuccessGreen
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = SuccessGreen,
                                trackColor = Color(0xFFE2E8F0)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "این چک‌لیست به‌صورت خودکار از برنامه هفتگی گرفته می‌شود و در صفحه قفل هم نمایش داده خواهد شد.",
                                fontSize = 11.5.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                if (todayTasks.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, SoftBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "برای امروز کاری در برنامه هفتگی ثبت نشده است",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        selectedDayIndex = todayDayIndex
                                        isCreatingNew = true
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("افزودن کار به برنامه امروز", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(todayTasks, key = { it.id }) { task ->
                        val isDone = completedTodayIds.contains(task.id)
                        Card(
                            onClick = { onToggleCompletedToday(task.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDone) Color(0xFFF0FDF4) else Color.White
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isDone) SuccessGreen.copy(alpha = 0.4f) else SoftBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isDone) SuccessGreen else TextSecondary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = if (isDone) SuccessGreen else TextPrimary,
                                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    if (task.hasTime) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.AccessTime,
                                                contentDescription = null,
                                                tint = TextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${PersianFormat.formatTime(task.startHour, task.startMinute)} تا ${
                                                    PersianFormat.formatTime(task.endHour, task.endMinute)
                                                }",
                                                fontSize = 12.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // WEEKLY SCHEDULE TAB
            Column(modifier = Modifier.weight(1f)) {
                // 7-day strip with real Shamsi / Gregorian dates
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    (0..6).forEach { dayIdx ->
                        val isSelected = selectedDayIndex == dayIdx
                        val isToday = todayDayIndex == dayIdx
                        val dayCal = CalendarDateHelper.getCalendarForCurrentWeekDay(dayIdx)
                        val compactDate = CalendarDateHelper.formatDateCompact(dayCal, calendarType)
                        val countForDay = weeklyTasks.count { it.daysOfWeek.contains(dayIdx) }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isSelected -> BrandPrimary
                                isToday -> Color(0xFFDBEAFE)
                                else -> Color.White
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) BrandPrimary else SoftBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedDayIndex = dayIdx }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = PersianFormat.weekDayShortNames[dayIdx],
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = compactDate,
                                    fontSize = 9.5.sp,
                                    lineHeight = 11.sp,
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) Color.White.copy(alpha = 0.9f) else TextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) Color.White.copy(alpha = 0.25f) else Color(0xFFF1F5F9)
                                ) {
                                    Text(
                                        text = PersianFormat.num(countForDay),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else BrandSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Selected day full date title
                val selectedDayCal = CalendarDateHelper.getCalendarForCurrentWeekDay(selectedDayIndex)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = CalendarDateHelper.formatDateFull(selectedDayCal, calendarType),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                    Button(
                        onClick = { isCreatingNew = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("افزودن کار", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (selectedDayTasks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "برنامه‌ای برای ${PersianFormat.weekDayFullNames[selectedDayIndex]} ثبت نشده است",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(selectedDayTasks, key = { it.id }) { task ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, SoftBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        val infoParts = mutableListOf<String>()
                                        if (task.hasTime) {
                                            infoParts.add(
                                                "${PersianFormat.formatTime(task.startHour, task.startMinute)} تا ${
                                                    PersianFormat.formatTime(task.endHour, task.endMinute)
                                                }"
                                            )
                                        }
                                        if (task.daysOfWeek.size == 7) {
                                            infoParts.add("هر روز هفته")
                                        } else {
                                            infoParts.add(
                                                task.daysOfWeek.joinToString("، ") {
                                                    PersianFormat.weekDayFullNames.getOrElse(it) { "" }
                                                }
                                            )
                                        }
                                        Text(
                                            text = infoParts.joinToString(" • "),
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    IconButton(onClick = { editingTask = task }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "ویرایش",
                                            tint = BrandPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteTask(task.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "حذف",
                                            tint = DangerRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Task Modal Bottom Sheet
    if (isCreatingNew || editingTask != null) {
        val baseTask = editingTask ?: WeeklyTask(
            id = UUID.randomUUID().toString(),
            title = "",
            daysOfWeek = listOf(selectedDayIndex),
            hasTime = false,
            startHour = 16,
            startMinute = 0,
            endHour = 17,
            endMinute = 0
        )
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = {
                isCreatingNew = false
                editingTask = null
            },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            WeeklyTaskEditorSheet(
                initialTask = baseTask,
                isEditMode = editingTask != null,
                currentDayIndex = selectedDayIndex,
                onSave = { task ->
                    onSaveTask(task)
                    isCreatingNew = false
                    editingTask = null
                },
                onDelete = {
                    onDeleteTask(baseTask.id)
                    isCreatingNew = false
                    editingTask = null
                }
            )
        }
    }
}

@Composable
private fun WeeklyTaskEditorSheet(
    initialTask: WeeklyTask,
    isEditMode: Boolean,
    currentDayIndex: Int,
    onSave: (WeeklyTask) -> Unit,
    onDelete: () -> Unit
) {
    var title by remember { mutableStateOf(initialTask.title) }
    var days by remember { mutableStateOf(initialTask.daysOfWeek) }
    var hasTime by remember { mutableStateOf(initialTask.hasTime) }
    var startHour by remember { mutableStateOf(initialTask.startHour) }
    var startMinute by remember { mutableStateOf(initialTask.startMinute) }
    var endHour by remember { mutableStateOf(initialTask.endHour) }
    var endMinute by remember { mutableStateOf(initialTask.endMinute) }
    var errorMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = if (isEditMode) "ویرایش برنامه" else "افزودن کار به برنامه هفتگی",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                errorMsg = ""
            },
            label = { Text("عنوان کار") },
            placeholder = { Text("مثلاً: انجام تکالیف، مطالعه، ورزش، خواب...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "روزهای تکرار در هفته",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        WeekDaySelector(
            selectedDays = days,
            onToggleDay = { day ->
                days = if (days.contains(day)) days - day else (days + day).sorted()
                errorMsg = ""
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = days.size == 7,
                onClick = { days = listOf(0, 1, 2, 3, 4, 5, 6) },
                label = { Text("کل هفته", fontSize = 11.5.sp) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = days == listOf(0, 1, 2, 3, 4),
                onClick = { days = listOf(0, 1, 2, 3, 4) },
                label = { Text("شنبه تا چ", fontSize = 11.5.sp) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = days == listOf(currentDayIndex),
                onClick = { days = listOf(currentDayIndex) },
                label = { Text("همین روز", fontSize = 11.5.sp) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = SoftBorder)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تعیین ساعت انجام کار",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Text(
                    text = "اختیاری — برای مرتب‌سازی و نمایش بازه ساعتی",
                    fontSize = 11.5.sp,
                    color = TextSecondary
                )
            }
            Switch(
                checked = hasTime,
                onCheckedChange = { hasTime = it }
            )
        }

        if (hasTime) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TimeStepperCard(
                    label = "از ساعت",
                    hour = startHour,
                    minute = startMinute,
                    onTimeChange = { h, m ->
                        startHour = h
                        startMinute = m
                    },
                    modifier = Modifier.weight(1f)
                )
                TimeStepperCard(
                    label = "تا ساعت",
                    hour = endHour,
                    minute = endMinute,
                    onTimeChange = { h, m ->
                        endHour = h
                        endMinute = m
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (errorMsg.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = errorMsg, color = DangerRed, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isEditMode) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("حذف", color = DangerRed)
                }
            }
            Button(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isEmpty()) {
                        errorMsg = "لطفاً عنوان کار را وارد کنید"
                        return@Button
                    }
                    if (days.isEmpty()) {
                        errorMsg = "حداقل یک روز از هفته را انتخاب کنید"
                        return@Button
                    }
                    onSave(
                        initialTask.copy(
                            title = trimmed,
                            daysOfWeek = days,
                            hasTime = hasTime,
                            startHour = startHour,
                            startMinute = startMinute,
                            endHour = endHour,
                            endMinute = endMinute
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("ذخیره در برنامه هفتگی", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
