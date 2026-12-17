package com.zamanyar.control.data

import android.graphics.drawable.Drawable
import java.util.UUID

enum class CalendarType {
    SHAMSI,
    GREGORIAN,
    BOTH
}

data class WeeklyTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val daysOfWeek: List<Int> = listOf(0, 1, 2, 3, 4, 5, 6),
    val hasTime: Boolean = false,
    val startHour: Int = 16,
    val startMinute: Int = 0,
    val endHour: Int = 17,
    val endMinute: Int = 0
)

data class AppRule(
    val packageName: String = "",
    val enabled: Boolean = false,
    val blockInternet: Boolean = false,
    val dailyLimitMinutes: Int = 60,
    val scheduleEnabled: Boolean = false,
    val startHour: Int = 15,
    val startMinute: Int = 0,
    val endHour: Int = 20,
    val endMinute: Int = 0,
    val allowedDays: List<Int> = listOf(0, 1, 2, 3, 4, 5, 6)
)

data class InternetRule(
    val enabled: Boolean = false,
    val forceBlockNow: Boolean = false,
    val dailyDataLimitMb: Int = 500,
    val dailyTimeLimitMinutes: Int = 120,
    val scheduleEnabled: Boolean = false,
    val startHour: Int = 14,
    val startMinute: Int = 0,
    val endHour: Int = 21,
    val endMinute: Int = 0,
    val allowedDays: List<Int> = listOf(0, 1, 2, 3, 4, 5, 6)
)

data class DailyInternetUsage(
    val dateKey: String = "",
    val usedBytes: Long = 0L,
    val usedSeconds: Long = 0L,
    val lastRawTrafficBytes: Long = -1L
)

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val todayUsageMinutes: Int
)
