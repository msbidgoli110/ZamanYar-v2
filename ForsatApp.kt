package ir.forsat.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import ir.forsat.app.alarm.AlarmScheduler
import ir.forsat.app.data.ForsatDatabase
import ir.forsat.app.ui.alarms.AlarmViewModel
import ir.forsat.app.ui.alarms.AlarmsScreen
import ir.forsat.app.ui.notes.NoteViewModel
import ir.forsat.app.ui.notes.NotesScreen
import ir.forsat.app.ui.planner.PlannerScreen
import ir.forsat.app.ui.tasks.TaskViewModel
import ir.forsat.app.ui.tasks.TasksScreen

enum class ForsatTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TASKS("tasks", "تسک‌ها", Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle),
    PLANNER("planner", "برنامه‌ریزی", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    ALARMS("alarms", "آلارم‌ها", Icons.Filled.Alarm, Icons.Outlined.Alarm),
    NOTES("notes", "یادداشت‌ها", Icons.Filled.Description, Icons.Outlined.Description)
}

@Composable
fun ForsatApp() {
    val context = LocalContext.current
    val db = remember { ForsatDatabase.getInstance(context) }
    val scheduler = remember { AlarmScheduler(context) }

    val taskViewModel: TaskViewModel = viewModel(
        factory = TaskViewModel.Factory(
            db.taskDao(),
            db.projectDao(),
            db.projectStepDao(),
            db.countdownDao()
        )
    )
    val alarmViewModel: AlarmViewModel = viewModel(
        factory = AlarmViewModel.Factory(db.alarmDao(), scheduler)
    )
    val noteViewModel: NoteViewModel = viewModel(
        factory = NoteViewModel.Factory(db.noteDao())
    )

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ForsatTab.TASKS.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                HorizontalDivider(
                    thickness = 0.7.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    ForsatTab.entries.forEach { tab ->
                        val isSelected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ForsatTab.TASKS.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ForsatTab.TASKS.route) {
                TasksScreen(
                    viewModel = taskViewModel,
                    onAddTaskAlarm = { task, h, m ->
                        alarmViewModel.addAlarm(
                            hour = h,
                            minute = m,
                            label = task.title,
                            groupName = "تسک‌ها",
                            isOneShotChime = true,
                            soundUri = null,
                            volume = 0.45f,
                            vibrate = true,
                            linkedTaskId = task.id
                        )
                    }
                )
            }
            composable(ForsatTab.PLANNER.route) { PlannerScreen(taskViewModel) }
            composable(ForsatTab.ALARMS.route) { AlarmsScreen(alarmViewModel) }
            composable(ForsatTab.NOTES.route) { NotesScreen(noteViewModel) }
        }
    }
}
