package ir.forsat.app.ui.tasks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import ir.forsat.app.data.TaskEntity
import ir.forsat.app.ui.theme.ForsatPalette
import ir.forsat.app.util.JalaliDate
import ir.forsat.app.util.formatMinutesAsClock
import ir.forsat.app.util.toPersian

enum class TasksSubTab(val label: String) {
    TODAY("امروز"),
    PATHS("مسیرها (پروژه‌ها)")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    viewModel: TaskViewModel,
    onAddTaskAlarm: (TaskEntity, Int, Int) -> Unit
) {
    val tasks by viewModel.todayTasks.collectAsState()
    val projects by viewModel.projectsWithSteps.collectAsState()

    var activeSubTab by remember { mutableStateOf(TasksSubTab.TODAY) }
    var quickInput by remember { mutableStateOf("") }
    var quickHour by remember { mutableStateOf<Int?>(null) }
    var showTimePickDialog by remember { mutableStateOf(false) }

    var taskToPostpone by remember { mutableStateOf<TaskEntity?>(null) }
    var taskForAlarm by remember { mutableStateOf<TaskEntity?>(null) }
    var selectedProjectId by remember { mutableStateOf<Long?>(null) }
    var showCreateProjectDialog by remember { mutableStateOf(false) }

    val projectsMap = remember(projects) { projects.associateBy { it.project.id } }
    val stepsMap = remember(projects) {
        projects.flatMap { it.steps }.associateBy { it.step.id }
    }
    val todayJalali = remember { JalaliDate.today().formatWithWeekday() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))

        // هدر برند فرصت و تاریخ شمسی
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("فرصت", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = todayJalali,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = ForsatPalette.TealPrimary,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        // سوئیچر دوحالته: امروز | مسیرها (پروژه‌ها)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            TasksSubTab.entries.forEachIndexed { idx, tab ->
                SegmentedButton(
                    selected = activeSubTab == tab,
                    onClick = { activeSubTab = tab },
                    shape = SegmentedButtonDefaults.itemShape(idx, TasksSubTab.entries.size)
                ) {
                    Text(tab.label, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (activeSubTab == TasksSubTab.PATHS) {
            ProjectsListSection(
                projects = projects,
                onProjectClick = { selectedProjectId = it.project.id },
                onCreateProjectClick = { showCreateProjectDialog = true }
            )
        } else {
            val totalCount = tasks.size
            val doneCount = tasks.count { it.isDone }
            val progress = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()
            val percent = (progress * 100).toInt()

            // کارت پیشرفت روزانه با گرادیان پویا و حلقه پیشرفت
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ForsatPalette.HeroGradient)
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (totalCount == 0) "امروز صفحه تمیزی داری!"
                            else "${doneCount.toPersian()} از ${totalCount.toPersian()} کار انجام شده",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "فرصت امروز را بساز",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(62.dp)) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxSize(),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            strokeWidth = 6.dp
                        )
                        Text(
                            text = "${percent.toPersian()}٪",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "برای امروز کاری ثبت نشده است",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        val projInfo = task.projectId?.let { projectsMap[it] }
                        val stepInfo = task.stepId?.let { stepsMap[it] }
                        val badgeText = when {
                            projInfo != null && stepInfo != null ->
                                "${projInfo.project.title} › ${stepInfo.step.title}"
                            projInfo != null ->
                                "مسیر: ${projInfo.project.title}"
                            else -> null
                        }
                        TaskRowItem(
                            task = task,
                            isOverdue = task.dateEpochDay < viewModel.todayEpoch && !task.isDone,
                            projectBadge = badgeText,
                            projectProgress = stepInfo?.progress ?: projInfo?.progress,
                            onToggle = { viewModel.toggleTask(task) },
                            onProjectBadgeClick = projInfo?.let { { selectedProjectId = it.project.id } },
                            onAlarmClick = { taskForAlarm = task },
                            onPostponeClick = { taskToPostpone = task },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }
            }

            // کادر افزودن سریع کار + ساعت اختیاری
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = quickInput,
                    onValueChange = { quickInput = it },
                    placeholder = { Text("کار جدید برای امروز...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        IconButton(onClick = { showTimePickDialog = true }) {
                            Icon(
                                Icons.Outlined.Schedule,
                                contentDescription = "تعیین ساعت",
                                tint = if (quickHour != null) ForsatPalette.TealPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(ForsatPalette.HeroGradient)
                        .clickable {
                            viewModel.addTask(
                                title = quickInput,
                                timeMinutes = quickHour?.let { it * 60 },
                                colorIndex = (tasks.size % 4)
                            )
                            quickInput = ""
                            quickHour = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "افزودن", tint = Color.White)
                }
            }
        }
    }

    // شیت جزئیات مسیر با گام‌ها و زیرشاخه‌ها
    selectedProjectId?.let { pid ->
        val currentProj = projectsMap[pid]
        if (currentProj != null) {
            ProjectDetailSheet(
                item = currentProj,
                onDismiss = { selectedProjectId = null },
                onAddStep = { stepTitle -> viewModel.addStepToProject(pid, stepTitle) },
                onDeleteStep = { step -> viewModel.deleteStep(step) },
                onAddSubTask = { stepId, title, showInToday ->
                    viewModel.addSubTaskToStep(
                        projectId = pid,
                        stepId = stepId,
                        taskTitle = title,
                        colorIndex = currentProj.project.colorIndex,
                        showInToday = showInToday
                    )
                },
                onToggleTask = { viewModel.toggleTask(it) },
                onToggleTaskInToday = { viewModel.toggleTaskInToday(it) },
                onDeleteTask = { viewModel.deleteTask(it) },
                onDeleteProject = { viewModel.deleteProject(it) }
            )
        }
    }

    if (showCreateProjectDialog) {
        CreateProjectDialog(
            onDismiss = { showCreateProjectDialog = false },
            onCreate = { title, colorIdx, steps ->
                viewModel.createProject(title, colorIdx, steps) { newId ->
                    selectedProjectId = newId
                }
            }
        )
    }

    if (showTimePickDialog) {
        var hStr by remember { mutableStateOf((quickHour ?: 9).toString()) }
        AlertDialog(
            onDismissRequest = { showTimePickDialog = false },
            title = { Text("ساعت انجام کار (نمایش در تایم‌لاین)") },
            text = {
                OutlinedTextField(
                    value = hStr,
                    onValueChange = { hStr = it.filter(Char::isDigit).take(2) },
                    label = { Text("ساعت (۰ تا ۲۳)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    quickHour = (hStr.toIntOrNull() ?: 9).coerceIn(0, 23)
                    showTimePickDialog = false
                }) { Text("تأیید") }
            },
            dismissButton = {
                TextButton(onClick = {
                    quickHour = null
                    showTimePickDialog = false
                }) { Text("بدون ساعت") }
            }
        )
    }

    // شیت موکول کردن سریع + تاریخ شمسی دلخواه
    taskToPostpone?.let { task ->
        val todayJ = remember { JalaliDate.today() }
        var customY by remember { mutableStateOf(todayJ.year.toString()) }
        var customM by remember { mutableStateOf(todayJ.month.toString()) }
        var customD by remember { mutableStateOf(todayJ.day.toString()) }

        ModalBottomSheet(onDismissRequest = { taskToPostpone = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text("موکول کردن «${task.title}» به:", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))

                val options = listOf(
                    "فردا" to (viewModel.todayEpoch + 1),
                    "پس‌فردا" to (viewModel.todayEpoch + 2),
                    "شنبه آینده" to viewModel.nextSaturdayEpoch(),
                    "هفته آینده (۷ روز بعد)" to (viewModel.todayEpoch + 7)
                )

                options.forEach { (label, targetEpoch) ->
                    TextButton(
                        onClick = {
                            viewModel.postponeTask(task.id, targetEpoch)
                            taskToPostpone = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                JalaliDate.fromEpochDay(targetEpoch).formatShort(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text("یا انتخاب تاریخ شمسی دلخواه:", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customY,
                        onValueChange = { customY = it.filter(Char::isDigit).take(4) },
                        label = { Text("سال") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = customM,
                        onValueChange = { customM = it.filter(Char::isDigit).take(2) },
                        label = { Text("ماه") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                    OutlinedTextField(
                        value = customD,
                        onValueChange = { customD = it.filter(Char::isDigit).take(2) },
                        label = { Text("روز") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                    Button(onClick = {
                        val y = (customY.toIntOrNull() ?: todayJ.year).coerceIn(1350, 1500)
                        val m = (customM.toIntOrNull() ?: todayJ.month).coerceIn(1, 12)
                        val d = (customD.toIntOrNull() ?: todayJ.day).coerceIn(1, JalaliDate.daysInMonth(y, m))
                        viewModel.postponeTask(task.id, JalaliDate(y, m, d).toEpochDay())
                        taskToPostpone = null
                    }) { Text("ثبت") }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // دیالوگ تنظیم آلارم روی تسک
    taskForAlarm?.let { task ->
        var hourStr by remember { mutableStateOf(((task.timeMinutes ?: 540) / 60).toString().padStart(2, '0')) }
        var minStr by remember { mutableStateOf(((task.timeMinutes ?: 540) % 60).toString().padStart(2, '0')) }
        AlertDialog(
            onDismissRequest = { taskForAlarm = null },
            title = { Text("آلارم برای «${task.title}»") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hourStr,
                        onValueChange = { if (it.length <= 2) hourStr = it.filter(Char::isDigit) },
                        label = { Text("ساعت") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minStr,
                        onValueChange = { if (it.length <= 2) minStr = it.filter(Char::isDigit) },
                        label = { Text("دقیقه") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val h = (hourStr.toIntOrNull() ?: 9).coerceIn(0, 23)
                    val m = (minStr.toIntOrNull() ?: 0).coerceIn(0, 59)
                    onAddTaskAlarm(task, h, m)
                    taskForAlarm = null
                }) { Text("ثبت آلارم") }
            },
            dismissButton = {
                TextButton(onClick = { taskForAlarm = null }) { Text("انصراف") }
            }
        )
    }
}

@Composable
fun TaskRowItem(
    task: TaskEntity,
    isOverdue: Boolean,
    projectBadge: String? = null,
    projectProgress: Float? = null,
    onToggle: () -> Unit,
    onProjectBadgeClick: (() -> Unit)? = null,
    onAlarmClick: (() -> Unit)? = null,
    onPostponeClick: () -> Unit,
    onDelete: () -> Unit
) {
    val cardColor = when {
        isOverdue -> ForsatPalette.CoralTint.copy(alpha = 0.65f)
        task.isDone -> ForsatPalette.MintTint.copy(alpha = 0.5f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isOverdue -> ForsatPalette.CoralSoft.copy(alpha = 0.6f)
        task.isDone -> ForsatPalette.MintFresh.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = task.isDone,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = ForsatPalette.MintFresh,
                        uncheckedColor = if (isOverdue) ForsatPalette.CoralSoft else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (isOverdue) Color(0xFFA63434)
                        else if (task.isDone) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (task.timeMinutes != null) {
                            Text(
                                text = formatMinutesAsClock(task.timeMinutes),
                                style = MaterialTheme.typography.labelMedium,
                                color = ForsatPalette.TealPrimary
                            )
                        }
                        if (isOverdue) {
                            Text(
                                text = "معوقه (${JalaliDate.fromEpochDay(task.dateEpochDay).formatDayMonth()})",
                                style = MaterialTheme.typography.labelMedium,
                                color = ForsatPalette.CoralSoft
                            )
                        }
                    }

                    if (projectBadge != null) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = projectBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = ForsatPalette.IndigoSoft,
                            modifier = Modifier.clickable(enabled = onProjectBadgeClick != null) {
                                onProjectBadgeClick?.invoke()
                            }
                        )
                    }
                }

                if (onAlarmClick != null) {
                    IconButton(onClick = onAlarmClick, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Outlined.AlarmAdd,
                            contentDescription = "تنظیم آلارم",
                            tint = ForsatPalette.IndigoSoft,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                IconButton(onClick = onPostponeClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Outlined.EventRepeat,
                        contentDescription = "موکول کردن",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "حذف",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            if (projectProgress != null) {
                LinearProgressIndicator(
                    progress = { projectProgress },
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = ForsatPalette.IndigoSoft,
                    trackColor = ForsatPalette.IndigoTint
                )
            }
        }
    }
}
