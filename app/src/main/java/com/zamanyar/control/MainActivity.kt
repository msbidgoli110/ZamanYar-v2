package com.zamanyar.control

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.TrafficStats
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.zamanyar.control.data.AppRule
import com.zamanyar.control.data.CalendarType
import com.zamanyar.control.data.ControlRepository
import com.zamanyar.control.data.DailyInternetUsage
import com.zamanyar.control.data.InstalledAppInfo
import com.zamanyar.control.data.InternetRule
import com.zamanyar.control.data.WeeklyTask
import com.zamanyar.control.service.MonitorService
import com.zamanyar.control.ui.screens.AppsScreen
import com.zamanyar.control.ui.screens.DashboardScreen
import com.zamanyar.control.ui.screens.InternetScreen
import com.zamanyar.control.ui.screens.PinScreen
import com.zamanyar.control.ui.screens.PlannerScreen
import com.zamanyar.control.ui.screens.SettingsScreen
import com.zamanyar.control.ui.theme.SurfaceBackground
import com.zamanyar.control.ui.theme.TextPrimary
import com.zamanyar.control.ui.theme.ZamanYarTheme
import com.zamanyar.control.util.AppUsageTracker
import com.zamanyar.control.util.PermissionHelper
import com.zamanyar.control.util.ScheduleHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private lateinit var repository: ControlRepository

    private var isUnlocked by mutableStateOf(false)
    private var isChangingPin by mutableStateOf(false)
    private var selectedTab by mutableIntStateOf(0)

    private var protectionEnabled by mutableStateOf(false)
    private var customLockMessage by mutableStateOf("")
    private var calendarType by mutableStateOf(CalendarType.SHAMSI)
    private var weeklyTasks by mutableStateOf<List<WeeklyTask>>(emptyList())
    private var completedTodayIds by mutableStateOf<Set<String>>(emptySet())

    private var installedApps by mutableStateOf<List<InstalledAppInfo>>(emptyList())
    private var appRulesMap by mutableStateOf<Map<String, AppRule>>(emptyMap())
    private var internetRule by mutableStateOf(InternetRule())
    private var internetUsage by mutableStateOf(DailyInternetUsage())
    private var internetBlockReason by mutableStateOf("")

    private var hasUsagePermission by mutableStateOf(false)
    private var hasOverlayPermission by mutableStateOf(false)
    private var hasVpnPermission by mutableStateOf(false)
    private var hasNotificationPermission by mutableStateOf(false)
    private var ignoringBatteryOptimizations by mutableStateOf(false)

    private var returningFromPermissionScreen = false

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refreshPermissions()
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        refreshPermissions()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = ControlRepository(this)
        loadAllState()

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ZamanYarTheme {
                    AppRoot()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissions()
        refreshDynamicUsage()
        completedTodayIds = repository.getTodayCompletedTaskIds()
        returningFromPermissionScreen = false
    }

    override fun onStop() {
        super.onStop()
        if (!returningFromPermissionScreen && repository.hasPassword()) {
            isUnlocked = false
            isChangingPin = false
        }
    }

    private fun loadAllState() {
        protectionEnabled = repository.isProtectionEnabled()
        customLockMessage = repository.getCustomLockMessage()
        calendarType = repository.getCalendarType()
        weeklyTasks = repository.getWeeklyTasks()
        completedTodayIds = repository.getTodayCompletedTaskIds()
        appRulesMap = repository.getAllAppRules()
        internetRule = repository.getInternetRule()
        internetUsage = repository.getDailyInternetUsage()
        internetBlockReason = repository.getInternetBlockReason()
        refreshPermissions()
        loadInstalledApps()

        if (protectionEnabled && !MonitorService.isServiceRunning) {
            MonitorService.start(this)
        }
    }

    private fun refreshPermissions() {
        hasUsagePermission = PermissionHelper.hasUsageStatsPermission(this)
        hasOverlayPermission = PermissionHelper.hasOverlayPermission(this)
        hasVpnPermission = PermissionHelper.hasVpnPermission(this)
        hasNotificationPermission = PermissionHelper.hasNotificationPermission(this)
        ignoringBatteryOptimizations = PermissionHelper.isIgnoringBatteryOptimizations(this)
    }

    private fun refreshDynamicUsage() {
        internetUsage = repository.getDailyInternetUsage()
        internetBlockReason = repository.getInternetBlockReason()
    }

    private fun loadInstalledApps() {
        lifecycleScope.launch {
            val list = withContext(Dispatchers.IO) {
                AppUsageTracker.getInstalledLaunchableApps(this@MainActivity)
            }
            installedApps = list
        }
    }

    private fun toggleProtection(enable: Boolean) {
        protectionEnabled = enable
        repository.setProtectionEnabled(enable)
        if (enable) {
            MonitorService.start(this)
        } else {
            MonitorService.stop(this)
            internetBlockReason = ""
            repository.setInternetBlockReason("")
        }
    }

    private fun openUsageSettings() {
        returningFromPermissionScreen = true
        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }

    private fun openOverlaySettings() {
        returningFromPermissionScreen = true
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }

    private fun requestVpnAccess() {
        val intent = VpnService.prepare(this)
        if (intent != null) {
            returningFromPermissionScreen = true
            vpnPermissionLauncher.launch(intent)
        } else {
            refreshPermissions()
        }
    }

    private fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            returningFromPermissionScreen = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    @SuppressLint("BatteryLife")
    private fun requestBatteryExemption() {
        returningFromPermissionScreen = true
        try {
            val intent = Intent(
                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun AppRoot() {
        val needsSetup = !repository.hasPassword() || isChangingPin
        if (!isUnlocked || isChangingPin) {
            PinScreen(
                isSetupMode = needsSetup,
                canCancelSetup = isChangingPin && repository.hasPassword(),
                onCancelSetup = { isChangingPin = false },
                onPinVerified = {
                    isUnlocked = true
                    isChangingPin = false
                },
                onVerifyPin = { pw -> repository.verifyPassword(pw) },
                onSaveNewPin = { pw -> repository.savePassword(pw) }
            )
            return
        }

        LaunchedEffect(Unit) {
            while (true) {
                refreshDynamicUsage()
                delay(3000L)
            }
        }

        val tabTitles = listOf("ZamanYar", "برنامه‌ها", "برنامه‌ریزی", "اینترنت", "تنظیمات")
        val missingPermissions = listOf(
            hasUsagePermission,
            hasOverlayPermission,
            hasVpnPermission,
            hasNotificationPermission
        ).count { !it }

        val todayIdx = ScheduleHelper.currentIranianDayIndex()
        val todayTasks = weeklyTasks.filter { it.daysOfWeek.contains(todayIdx) }
        val todayDoneCount = todayTasks.count { completedTodayIds.contains(it.id) }

        Scaffold(
            containerColor = SurfaceBackground,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = tabTitles[selectedTab],
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                    },
                    actions = {
                        IconButton(onClick = { isUnlocked = false }) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "قفل کردن برنامه",
                                tint = TextPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = SurfaceBackground
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                        label = { Text("خانه", fontSize = 10.5.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Rounded.Apps, contentDescription = null) },
                        label = { Text("برنامه‌ها", fontSize = 10.5.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                        label = { Text("برنامه", fontSize = 10.5.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Rounded.Wifi, contentDescription = null) },
                        label = { Text("اینترنت", fontSize = 10.5.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                        label = { Text("تنظیمات", fontSize = 10.5.sp) }
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (selectedTab) {
                    0 -> DashboardScreen(
                        protectionEnabled = protectionEnabled,
                        calendarType = calendarType,
                        todayTasksTotal = todayTasks.size,
                        todayTasksDone = todayDoneCount,
                        restrictedAppsCount = appRulesMap.values.count { it.enabled },
                        internetBlockedAppsCount = appRulesMap.values.count { it.enabled && it.blockInternet },
                        totalScreenMinutesToday = installedApps.sumOf { it.todayUsageMinutes },
                        internetRule = internetRule,
                        internetUsage = internetUsage,
                        internetBlockReason = internetBlockReason,
                        missingPermissionsCount = missingPermissions,
                        onToggleProtection = { toggleProtection(it) },
                        onOpenSettingsTab = { selectedTab = 4 },
                        onOpenInternetTab = { selectedTab = 3 },
                        onOpenAppsTab = { selectedTab = 1 },
                        onOpenPlannerTab = { selectedTab = 2 }
                    )

                    1 -> AppsScreen(
                        apps = installedApps,
                        rulesMap = appRulesMap,
                        onSaveRule = { rule ->
                            repository.saveAppRule(rule)
                            appRulesMap = repository.getAllAppRules()
                        },
                        onSaveRulesBatch = { pkgs, templateRule ->
                            repository.saveAppRulesBatch(pkgs, templateRule)
                            appRulesMap = repository.getAllAppRules()
                        },
                        onRemoveRule = { pkg ->
                            repository.removeAppRule(pkg)
                            appRulesMap = repository.getAllAppRules()
                        },
                        onRemoveRulesBatch = { pkgs ->
                            repository.removeAppRulesBatch(pkgs)
                            appRulesMap = repository.getAllAppRules()
                        },
                        onRefreshApps = { loadInstalledApps() }
                    )

                    2 -> PlannerScreen(
                        calendarType = calendarType,
                        weeklyTasks = weeklyTasks,
                        completedTodayIds = completedTodayIds,
                        onSaveTask = { task ->
                            weeklyTasks = repository.addOrUpdateWeeklyTask(task)
                        },
                        onDeleteTask = { id ->
                            weeklyTasks = repository.deleteWeeklyTask(id)
                            completedTodayIds = repository.getTodayCompletedTaskIds()
                        },
                        onToggleCompletedToday = { id ->
                            completedTodayIds = repository.toggleTaskCompletedToday(id)
                        }
                    )

                    3 -> InternetScreen(
                        rule = internetRule,
                        usage = internetUsage,
                        blockReason = internetBlockReason,
                        hasVpnPermission = hasVpnPermission,
                        onUpdateRule = { updated ->
                            internetRule = updated
                            repository.saveInternetRule(updated)
                        },
                        onRequestVpnPermission = { requestVpnAccess() },
                        onResetTodayUsage = {
                            val rx = TrafficStats.getTotalRxBytes()
                            val tx = TrafficStats.getTotalTxBytes()
                            val raw = if (rx >= 0 && tx >= 0) rx + tx else -1L
                            repository.resetTodayInternetUsage(raw)
                            refreshDynamicUsage()
                        }
                    )

                    4 -> SettingsScreen(
                        customLockMessage = customLockMessage,
                        calendarType = calendarType,
                        hasUsagePermission = hasUsagePermission,
                        hasOverlayPermission = hasOverlayPermission,
                        hasVpnPermission = hasVpnPermission,
                        hasNotificationPermission = hasNotificationPermission,
                        ignoringBatteryOptimizations = ignoringBatteryOptimizations,
                        onSaveCustomLockMessage = { msg ->
                            repository.saveCustomLockMessage(msg)
                            customLockMessage = repository.getCustomLockMessage()
                        },
                        onChangeCalendarType = { type ->
                            repository.saveCalendarType(type)
                            calendarType = type
                        },
                        onRequestUsagePermission = { openUsageSettings() },
                        onRequestOverlayPermission = { openOverlaySettings() },
                        onRequestVpnPermission = { requestVpnAccess() },
                        onRequestNotificationPermission = { requestNotifications() },
                        onRequestBatteryOptimization = { requestBatteryExemption() },
                        onChangePinClick = { isChangingPin = true }
                    )
                }
            }
        }
    }
}
