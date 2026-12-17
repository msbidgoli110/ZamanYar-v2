package com.zamanyar.control.util

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.zamanyar.control.data.InstalledAppInfo
import java.util.Calendar

object AppUsageTracker {

    fun getStartOfTodayMillis(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun getTodayUsageMillisMap(context: Context): Map<String, Long> {
        if (!PermissionHelper.hasUsageStatsPermission(context)) return emptyMap()

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val start = getStartOfTodayMillis()
        val end = System.currentTimeMillis()

        val events = usm.queryEvents(start, end) ?: return emptyMap()
        val event = UsageEvents.Event()

        val totals = HashMap<String, Long>()
        val openStart = HashMap<String, Long>()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName ?: continue
            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    openStart[pkg] = event.timeStamp
                }
                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.ACTIVITY_STOPPED -> {
                    val startedAt = openStart.remove(pkg)
                    if (startedAt != null && event.timeStamp > startedAt) {
                        val delta = event.timeStamp - startedAt
                        if (delta < 12 * 3600_000L) {
                            totals[pkg] = (totals[pkg] ?: 0L) + delta
                        }
                    }
                }
            }
        }

        for ((pkg, startedAt) in openStart) {
            if (end > startedAt) {
                val delta = end - startedAt
                if (delta < 6 * 3600_000L) {
                    totals[pkg] = (totals[pkg] ?: 0L) + delta
                }
            }
        }

        return totals
    }

    fun getRecentForegroundPackage(context: Context, lookbackMs: Long = 120_000L): String? {
        if (!PermissionHelper.hasUsageStatsPermission(context)) return null
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val start = end - lookbackMs
        val events = usm.queryEvents(start, end) ?: return null
        val event = UsageEvents.Event()
        var lastPkg: String? = null

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                lastPkg = event.packageName
            }
        }
        return lastPkg
    }

    fun getInstalledLaunchableApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val usageMap = getTodayUsageMillisMap(context)
        val ownPackage = context.packageName
        val launcherPackage = PermissionHelper.getDefaultLauncherPackage(context)

        val seen = HashSet<String>()
        val result = ArrayList<InstalledAppInfo>()

        for (info in resolveInfos) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == ownPackage || pkg == launcherPackage || !seen.add(pkg)) continue

            val label = try {
                info.loadLabel(pm).toString()
            } catch (_: Exception) {
                pkg
            }

            val icon = try {
                info.loadIcon(pm)
            } catch (_: Exception) {
                null
            }

            val mins = ((usageMap[pkg] ?: 0L) / 60_000L).toInt()
            result.add(
                InstalledAppInfo(
                    packageName = pkg,
                    appName = label,
                    icon = icon,
                    todayUsageMinutes = mins
                )
            )
        }

        return result.sortedWith(
            compareByDescending<InstalledAppInfo> { it.todayUsageMinutes }
                .thenBy { it.appName.lowercase() }
        )
    }

    fun getAppLabel(context: Context, packageName: String): String {
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            packageName
        }
    }
}
