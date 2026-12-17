package com.zamanyar.control.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.zamanyar.control.MainActivity
import com.zamanyar.control.R
import com.zamanyar.control.data.ControlRepository
import com.zamanyar.control.util.AppUsageTracker
import com.zamanyar.control.util.PermissionHelper
import com.zamanyar.control.util.PersianFormat
import com.zamanyar.control.util.ScheduleHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitorJob: Job? = null

    private lateinit var repository: ControlRepository
    private lateinit var overlayManager: LockOverlayManager

    private var lastKnownForegroundPkg: String? = null
    private var cachedUsageMap: Map<String, Long> = emptyMap()
    private var lastUsageRefreshTime: Long = 0L

    companion object {
        private const val CHANNEL_ID = "zamanyar_monitor_channel"
        private const val NOTIFICATION_ID = 1001
        private const val POLL_INTERVAL_MS = 2000L

        @Volatile
        var isServiceRunning: Boolean = false
            private set

        fun start(context: Context) {
            val intent = Intent(context, MonitorService::class.java)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            InternetBlockerVpnService.stopBlocking(context)
            context.stopService(Intent(context, MonitorService::class.java))
        }
    }

    override fun onCreate() {
        super.onCreate()
        repository = ControlRepository(this)
        overlayManager = LockOverlayManager(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = buildNotification("محافظت ZamanYar فعال است")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        isServiceRunning = true
        startLoop()
        return START_STICKY
    }

    private fun startLoop() {
        if (monitorJob?.isActive == true) return

        monitorJob = serviceScope.launch {
            while (isActive) {
                try {
                    if (!repository.isProtectionEnabled()) {
                        overlayManager.dismiss()
                        InternetBlockerVpnService.stopBlocking(this@MonitorService)
                        repository.setInternetBlockReason("")
                        stopSelf()
                        break
                    }

                    val screenOn = isScreenInteractive()
                    checkAndTrackInternet(screenOn)
                    if (screenOn) {
                        checkForegroundApp()
                    } else {
                        overlayManager.dismiss()
                    }
                } catch (_: Exception) {
                }

                delay(POLL_INTERVAL_MS)
            }
        }
    }

    private fun isScreenInteractive(): Boolean {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isInteractive
    }

    private fun hasActiveNetwork(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        val hasTransport = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        return hasTransport && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun checkAndTrackInternet(screenOn: Boolean) {
        val rule = repository.getInternetRule()
        var usage = repository.getDailyInternetUsage()

        val totalRx = TrafficStats.getTotalRxBytes()
        val totalTx = TrafficStats.getTotalTxBytes()
        val rawTotal = if (totalRx >= 0 && totalTx >= 0) totalRx + totalTx else -1L

        var updatedBytes = usage.usedBytes
        var updatedRaw = usage.lastRawTrafficBytes
        if (rawTotal >= 0) {
            if (updatedRaw >= 0 && rawTotal >= updatedRaw) {
                val delta = rawTotal - updatedRaw
                if (delta in 1..(500L * 1024L * 1024L) && !InternetBlockerVpnService.isBlockingAll) {
                    updatedBytes += delta
                }
            }
            updatedRaw = rawTotal
        }

        var updatedSeconds = usage.usedSeconds
        if (screenOn && hasActiveNetwork() && !InternetBlockerVpnService.isBlockingAll) {
            updatedSeconds += (POLL_INTERVAL_MS / 1000L)
        }

        usage = usage.copy(
            usedBytes = updatedBytes,
            usedSeconds = updatedSeconds,
            lastRawTrafficBytes = updatedRaw
        )
        repository.saveDailyInternetUsage(usage)

        var globalBlockReason = ""
        if (rule.enabled) {
            val usedMb = usage.usedBytes / (1024L * 1024L)
            val usedMinutes = (usage.usedSeconds / 60L).toInt()

            if (rule.forceBlockNow) {
                globalBlockReason = "اینترنت به صورت دستی قطع شده است"
            } else {
                val (scheduleAllowed, scheduleReason) = ScheduleHelper.isAllowedNow(
                    allowedDays = rule.allowedDays,
                    scheduleEnabled = rule.scheduleEnabled,
                    startHour = rule.startHour,
                    startMinute = rule.startMinute,
                    endHour = rule.endHour,
                    endMinute = rule.endMinute
                )
                if (!scheduleAllowed) {
                    globalBlockReason = scheduleReason
                } else if (rule.dailyDataLimitMb > 0 && usedMb >= rule.dailyDataLimitMb) {
                    globalBlockReason = "سقف حجم اینترنت امروز (${PersianFormat.num(rule.dailyDataLimitMb)} مگابایت) تمام شد"
                } else if (rule.dailyTimeLimitMinutes > 0 && usedMinutes >= rule.dailyTimeLimitMinutes) {
                    globalBlockReason = "سقف زمان اینترنت امروز (${PersianFormat.formatMinutes(rule.dailyTimeLimitMinutes)}) تمام شد"
                }
            }
        }

        val blockedAppPackages = repository.getAllAppRules().values
            .filter { it.enabled && it.blockInternet }
            .map { it.packageName }
            .toSet()

        repository.setInternetBlockReason(globalBlockReason)

        if (globalBlockReason.isNotEmpty()) {
            if (PermissionHelper.hasVpnPermission(this)) {
                InternetBlockerVpnService.updateBlocking(this, blockAll = true, blockedPackages = emptySet())
            }
        } else if (blockedAppPackages.isNotEmpty()) {
            if (PermissionHelper.hasVpnPermission(this)) {
                InternetBlockerVpnService.updateBlocking(this, blockAll = false, blockedPackages = blockedAppPackages)
            }
        } else {
            InternetBlockerVpnService.stopBlocking(this)
        }
    }

    private fun checkForegroundApp() {
        if (!PermissionHelper.hasUsageStatsPermission(this)) return

        val recentPkg = AppUsageTracker.getRecentForegroundPackage(this, lookbackMs = 15_000L)
        if (recentPkg != null) {
            lastKnownForegroundPkg = recentPkg
        } else if (lastKnownForegroundPkg == null) {
            lastKnownForegroundPkg = AppUsageTracker.getRecentForegroundPackage(this, lookbackMs = 30 * 60_000L)
        }

        val currentPkg = lastKnownForegroundPkg ?: return
        val launcherPkg = PermissionHelper.getDefaultLauncherPackage(this)
        if (currentPkg == packageName || currentPkg == launcherPkg || currentPkg == "com.android.systemui") {
            overlayManager.dismiss()
            return
        }

        val rule = repository.getAppRule(currentPkg)
        if (!rule.enabled) {
            overlayManager.dismiss()
            return
        }

        val now = System.currentTimeMillis()
        if (now - lastUsageRefreshTime >= 10_000L || !cachedUsageMap.containsKey(currentPkg)) {
            cachedUsageMap = AppUsageTracker.getTodayUsageMillisMap(this)
            lastUsageRefreshTime = now
        }

        val customMessage = repository.getCustomLockMessage()

        val (scheduleAllowed, scheduleReason) = ScheduleHelper.isAllowedNow(
            allowedDays = rule.allowedDays,
            scheduleEnabled = rule.scheduleEnabled,
            startHour = rule.startHour,
            startMinute = rule.startMinute,
            endHour = rule.endHour,
            endMinute = rule.endMinute
        )

        val appName = AppUsageTracker.getAppLabel(this, currentPkg)
        if (!scheduleAllowed) {
            overlayManager.show(currentPkg, appName, scheduleReason, customMessage)
            return
        }

        if (rule.dailyLimitMinutes > 0) {
            val usedMillis = cachedUsageMap[currentPkg] ?: 0L
            val usedMinutes = (usedMillis / 60_000L).toInt()
            if (usedMinutes >= rule.dailyLimitMinutes) {
                val reason = "سقف مجاز روزانه (${PersianFormat.formatMinutes(rule.dailyLimitMinutes)}) به پایان رسیده است."
                overlayManager.show(currentPkg, appName, reason, customMessage)
                return
            }
        }

        overlayManager.dismiss()
    }

    override fun onDestroy() {
        isServiceRunning = false
        monitorJob?.cancel()
        serviceScope.cancel()
        overlayManager.dismiss()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "سرویس محافظت ZamanYar",
            NotificationManager.IMPORTANCE_LOW
        )
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("ZamanYar")
            .setContentText(text)
            .setContentIntent(pi)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
}
