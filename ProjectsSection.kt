package ir.forsat.app.ui.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import ir.forsat.app.data.ProjectEntity
import ir.forsat.app.data.ProjectStepEntity
import ir.forsat.app.data.TaskEntity
import ir.forsat.app.ui.theme.ForsatPalette
import ir.forsat.app.util.toPersian

@Composable
fun ProjectsListSection(
    projects: List<ProjectWithSteps>,
    onProjectClick: (ProjectWithSteps) -> Unit,
    onCreateProjectClick: () -> Unit
) {
    val totalProjects = projects.size
    val totalTasksAll = projects.sumOf { it.totalTasks }
    val doneTasksAll = projects.sumOf { it.completedTasks }
    val avgProgress = if (totalTasksAll == 0) 0 else ((doneTasksAll.toFloat() / totalTasksAll.toFloat()) * 100).toInt()

    Column(modifier = Modifier.fillMaxSize()) {
        // کارت خلاصه مسیرها با گرادیان آرامش‌بخش
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(ForsatPalette.PathHeroGradient)
                .padding(18.dp)
        ) {
            Column {
                Text(
                    text = "${totalProjects.toPersian()} مسیر در جریان  •  پیشرفت کل ${avgProgress.toPersian()}٪",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { avgProgress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "همه گام‌ها و زیرشاخه‌ها هم‌زمان باز و قابل انجام هستند",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        if (projects.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Outlined.AccountTree,
                        contentDescription = null,
                        modifier = Modifier.size(44.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "هنوز مسیری تعریف نکرده‌اید",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "هر مسیر می‌تواند چند گام و هر گام چندین تسک زیرشاخه داشته باشد",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(projects, key = { it.project.id }) { item ->
                    ProjectSummaryCard(
                        item = item,
                        onClick = { onProjectClick(item) }
                    )
                }
            }
        }

        Button(
            onClick = onCreateProjectClick,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .height(50.dp)
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("مسیر جدید", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun ProjectSummaryCard(
    item: ProjectWithSteps,
    onClick: () -> Unit
) {
    val accent = ForsatPalette.accentAt(item.project.colorIndex)
    val tint = ForsatPalette.tintAt(item.project.colorIndex)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.project.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { item.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = accent,
                        trackColor = tint
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${item.progressPercent.toPersian()}٪",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Text(
                        text = "${item.completedTasks.toPersian()} از ${item.totalTasks.toPersian()} تسک",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (item.steps.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(item.steps, key = { it.step.id }) { st ->
                        val chipBg = if (st.isAllDone) ForsatPalette.MintTint else tint.copy(alpha = 0.65f)
                        val chipFg = if (st.isAllDone) ForsatPalette.MintFresh else accent
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = chipBg
                        ) {
                            Text(
                                text = "${st.step.title} (${st.completedTasks.toPersian()}/${st.totalTasks.toPersian()})",
                                style = MaterialTheme.typography.labelMedium,
                                color = chipFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailSheet(
    item: ProjectWithSteps,
    onDismiss: () -> Unit,
    onAddStep: (String) -> Unit,
    onDeleteStep: (ProjectStepEntity) -> Unit,
    onAddSubTask: (stepId: Long, title: String, showInToday: Boolean) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onToggleTaskInToday: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = ForsatPalette.accentAt(item.project.colorIndex)
    val tint = ForsatPalette.tintAt(item.project.colorIndex)
    var newStepTitle by remember { mutableStateOf("") }
    var stepToAddSubTask by remember { mutableStateOf<ProjectStepEntity?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp)
        ) {
            // هدر نام مسیر و دکمه حذف
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "مسیر: ${item.project.title}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = {
                    onDeleteProject(item.project)
                    onDismiss()
                }) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "حذف مسیر",
                        tint = ForsatPalette.CoralSoft
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // بنر پیشرفت کلی مسیر
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ForsatPalette.PathHeroGradient)
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.progressPercent.toPersian()}٪ پیشرفت کلی",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "${item.totalSteps.toPersian()} گام • ${item.completedTasks.toPersian()} از ${item.totalTasks.toPersian()} تسک",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { item.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "گام‌ها و زیرشاخه‌ها (قابل انجام هم‌زمان)",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))

            // لیست گام‌ها با زیرشاخه تسک‌ها (هیچ گامی قفل نیست)
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(item.steps, key = { it.step.id }) { stepWithTasks ->
                    StepBranchCard(
                        stepWithTasks = stepWithTasks,
                        accent = accent,
                        tint = tint,
                        onAddSubTaskClick = { stepToAddSubTask = stepWithTasks.step },
                        onDeleteStep = { onDeleteStep(stepWithTasks.step) },
                        onToggleTask = onToggleTask,
                        onToggleTaskInToday = onToggleTaskInToday,
                        onDeleteTask = onDeleteTask
                    )
                }

                // سازگاری با تسک‌های قدیمی نسخه قبلی
                if (item.legacyTasks.isNotEmpty()) {
                    item(key = "legacy_group") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "سایر تسک‌های مسیر",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                item.legacyTasks.forEach { task ->
                                    SubTaskBranchRow(
                                        task = task,
                                        accent = accent,
                                        onToggle = { onToggleTask(task) },
                                        onToggleToday = { onToggleTaskInToday(task) },
                                        onDelete = { onDeleteTask(task) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // افزودن گام جدید به مسیر
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newStepTitle,
                    onValueChange = { newStepTitle = it },
                    placeholder = { Text("افزودن گام جدید به مسیر...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(
                    onClick = {
                        if (newStepTitle.isNotBlank()) {
                            onAddStep(newStepTitle)
                            newStepTitle = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "افزودن گام")
                }
            }
        }
    }

    // دیالوگ افزودن تسک زیرشاخه به یک گام خاص
    stepToAddSubTask?.let { targetStep ->
        var taskInput by remember { mutableStateOf("") }
        var showInToday by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { stepToAddSubTask = null },
            title = { Text("تسک جدید برای «${targetStep.title}»") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = taskInput,
                        onValueChange = { taskInput = it },
                        label = { Text("عنوان تسک (یا چند تسک در چند خط)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = showInToday, onCheckedChange = { showInToday = it })
                        Text("در لیست «امروز» هم نمایش داده شود", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val lines = taskInput.lines().map { it.trim() }.filter { it.isNotEmpty() }
                    lines.forEach { line ->
                        onAddSubTask(targetStep.id, line, showInToday)
                    }
                    stepToAddSubTask = null
                }) { Text("افزودن") }
            },
            dismissButton = {
                TextButton(onClick = { stepToAddSubTask = null }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun StepBranchCard(
    stepWithTasks: StepWithTasks,
    accent: Color,
    tint: Color,
    onAddSubTaskClick: () -> Unit,
    onDeleteStep: () -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onToggleTaskInToday: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }
    val step = stepWithTasks.step
    val badgeColor = if (stepWithTasks.isAllDone) ForsatPalette.MintFresh else accent

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (stepWithTasks.isAllDone) ForsatPalette.MintFresh.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            // سرستون گام
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (stepWithTasks.isAllDone) {
                        Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text(
                            text = step.stepOrder.toPersian(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (stepWithTasks.totalTasks == 0) "هنوز تسکی ثبت نشده"
                        else "${stepWithTasks.completedTasks.toPersian()} از ${stepWithTasks.totalTasks.toPersian()} تسک انجام شده",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDeleteStep, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "حذف گام",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (stepWithTasks.totalTasks > 0) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { stepWithTasks.progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                    color = badgeColor,
                    trackColor = tint
                )
            }

            // زیرشاخه تسک‌های این گام
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        // خط عمودی زیرشاخه
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(badgeColor.copy(alpha = 0.35f))
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            stepWithTasks.tasks.forEach { subTask ->
                                SubTaskBranchRow(
                                    task = subTask,
                                    accent = accent,
                                    onToggle = { onToggleTask(subTask) },
                                    onToggleToday = { onToggleTaskInToday(subTask) },
                                    onDelete = { onDeleteTask(subTask) }
                                )
                            }

                            TextButton(
                                onClick = onAddSubTaskClick,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Outlined.Add, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("افزودن تسک به این گام", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubTaskBranchRow(
    task: TaskEntity,
    accent: Color,
    onToggle: () -> Unit,
    onToggleToday: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (task.isDone) ForsatPalette.MintTint.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = ForsatPalette.MintFresh)
            )
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (task.isDone) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            // دکمه سریع نمایش/مخفی در تب «امروز»
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (task.isStepActive) accent.copy(alpha = 0.16f) else Color.Transparent,
                border = BorderStroke(
                    width = 0.8.dp,
                    color = if (task.isStepActive) accent else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.clickable(onClick = onToggleToday)
            ) {
                Text(
                    text = if (task.isStepActive) "در امروز" else "+ امروز",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (task.isStepActive) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = "حذف تسک",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun CreateProjectDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, colorIndex: Int, steps: List<String>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var stepsMultiline by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(0) }

    val stepsPlaceholder = remember {
        listOf(
            "مثلاً:",
            "تحقیق و ایده‌پردازی",
            "طراحی و پیاده‌سازی",
            "تست و انتشار"
        ).joinToString("\n")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ساخت مسیر (پروژه چندگامی)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان مسیر یا پروژه") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stepsMultiline,
                    onValueChange = { stepsMultiline = it },
                    label = { Text("گام‌های مسیر (هر گام در یک خط)") },
                    placeholder = { Text(stepsPlaceholder) },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "پس از ساخت، می‌توانید زیر هر گام چندین تسک اضافه کنید.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("رنگ مسیر:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ForsatPalette.AccentList.forEachIndexed { idx, color ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (selectedColor == idx) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable { selectedColor = idx }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val steps = stepsMultiline.lines().map { it.trim() }.filter { it.isNotEmpty() }
                if (title.isNotBlank()) {
                    onCreate(title, selectedColor, steps)
                    onDismiss()
                }
            }) { Text("ایجاد مسیر") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
