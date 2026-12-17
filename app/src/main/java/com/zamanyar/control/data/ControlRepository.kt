package com.zamanyar.control.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.zamanyar.control.util.PersianFormat
import com.zamanyar.control.util.ScheduleHelper

class ControlRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "zamanyar_prefs"
        private const val KEY_PASSWORD = "parent_password"
        private const val KEY_PROTECTION_ENABLED = "protection_enabled"
        private const val KEY_APP_RULES = "app_rules_map"
        private const val KEY_INTERNET_RULE = "internet_rule"
        private const val KEY_INTERNET_USAGE = "internet_usage"
        private const val KEY_INTERNET_BLOCK_REASON = "internet_block_reason"
        private const val KEY_CUSTOM_LOCK_MESSAGE = "custom_lock_message"
        private const val KEY_CALENDAR_TYPE = "calendar_type"
        private const val KEY_WEEKLY_TASKS = "weekly_tasks"
        private const val KEY_CHECKLIST_DATE = "checklist_date"
        private const val KEY_CHECKLIST_COMPLETED_IDS = "checklist_completed_ids"
    }

    fun hasPassword(): Boolean = !prefs.getString(KEY_PASSWORD, null).isNullOrEmpty()

    fun savePassword(password: String) {
        val normalized = PersianFormat.normalizeDigits(password)
        prefs.edit().putString(KEY_PASSWORD, normalized).apply()
    }

    fun verifyPassword(password: String): Boolean {
        val saved = prefs.getString(KEY_PASSWORD, "") ?: ""
        val normalizedInput = PersianFormat.normalizeDigits(password)
        return saved.isNotEmpty() && saved == normalizedInput
    }

    fun getCustomLockMessage(): String {
        return prefs.getString(KEY_CUSTOM_LOCK_MESSAGE, "") ?: ""
    }

    fun saveCustomLockMessage(message: String) {
        prefs.edit().putString(KEY_CUSTOM_LOCK_MESSAGE, message.trim()).apply()
    }

    fun getCalendarType(): CalendarType {
        val name = prefs.getString(KEY_CALENDAR_TYPE, CalendarType.SHAMSI.name)
        return try {
            CalendarType.valueOf(name ?: CalendarType.SHAMSI.name)
        } catch (_: Exception) {
            CalendarType.SHAMSI
        }
    }

    fun saveCalendarType(type: CalendarType) {
        prefs.edit().putString(KEY_CALENDAR_TYPE, type.name).apply()
    }

    // Weekly Planner & Daily Checklist
    fun getWeeklyTasks(): List<WeeklyTask> {
        val json = prefs.getString(KEY_WEEKLY_TASKS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<WeeklyTask>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveWeeklyTasks(tasks: List<WeeklyTask>) {
        prefs.edit().putString(KEY_WEEKLY_TASKS, gson.toJson(tasks)).apply()
    }

    fun addOrUpdateWeeklyTask(task: WeeklyTask): List<WeeklyTask> {
        val current = getWeeklyTasks().toMutableList()
        val idx = current.indexOfFirst { it.id == task.id }
        if (idx >= 0) {
            current[idx] = task
        } else {
            current.add(task)
        }
        saveWeeklyTasks(current)
        return current
    }

    fun deleteWeeklyTask(taskId: String): List<WeeklyTask> {
        val updated = getWeeklyTasks().filterNot { it.id == taskId }
        saveWeeklyTasks(updated)
        val completed = getTodayCompletedTaskIds().toMutableSet()
        if (completed.remove(taskId)) {
            saveTodayCompletedTaskIds(completed)
        }
        return updated
    }

    fun getTasksForDay(iranianDayIndex: Int): List<WeeklyTask> {
        return getWeeklyTasks()
            .filter { it.daysOfWeek.contains(iranianDayIndex) }
            .sortedWith(
                compareBy<WeeklyTask> { if (it.hasTime) it.startHour * 60 + it.startMinute else 9999 }
                    .thenBy { it.title }
            )
    }

    fun getTodayTasks(): List<WeeklyTask> {
        return getTasksForDay(ScheduleHelper.currentIranianDayIndex())
    }

    fun getTodayCompletedTaskIds(): Set<String> {
        val today = ScheduleHelper.todayDateKey()
        val storedDate = prefs.getString(KEY_CHECKLIST_DATE, "")
        if (storedDate != today) {
            return emptySet()
        }
        val json = prefs.getString(KEY_CHECKLIST_COMPLETED_IDS, null) ?: return emptySet()
        return try {
            val type = object : TypeToken<Set<String>>() {}.type
            gson.fromJson(json, type) ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun saveTodayCompletedTaskIds(ids: Set<String>) {
        prefs.edit()
            .putString(KEY_CHECKLIST_DATE, ScheduleHelper.todayDateKey())
            .putString(KEY_CHECKLIST_COMPLETED_IDS, gson.toJson(ids))
            .apply()
    }

    fun toggleTaskCompletedToday(taskId: String): Set<String> {
        val set = getTodayCompletedTaskIds().toMutableSet()
        if (set.contains(taskId)) {
            set.remove(taskId)
        } else {
            set.add(taskId)
        }
        saveTodayCompletedTaskIds(set)
        return set
    }

    // Protection & Rules
    fun isProtectionEnabled(): Boolean = prefs.getBoolean(KEY_PROTECTION_ENABLED, false)

    fun setProtectionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PROTECTION_ENABLED, enabled).apply()
    }

    fun getAllAppRules(): Map<String, AppRule> {
        val json = prefs.getString(KEY_APP_RULES, null) ?: return emptyMap()
        return try {
            val type = object : TypeToken<Map<String, AppRule>>() {}.type
            gson.fromJson(json, type) ?: emptyMap()
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun getAppRule(packageName: String): AppRule {
        return getAllAppRules()[packageName] ?: AppRule(packageName = packageName)
    }

    fun saveAppRule(rule: AppRule) {
        val map = getAllAppRules().toMutableMap()
        if (!rule.enabled && !rule.blockInternet && !rule.scheduleEnabled && rule.dailyLimitMinutes == 60 && rule.allowedDays.size == 7) {
            map.remove(rule.packageName)
        } else {
            map[rule.packageName] = rule
        }
        prefs.edit().putString(KEY_APP_RULES, gson.toJson(map)).apply()
    }

    fun saveAppRulesBatch(packageNames: Collection<String>, templateRule: AppRule) {
        val map = getAllAppRules().toMutableMap()
        for (pkg in packageNames) {
            map[pkg] = templateRule.copy(packageName = pkg)
        }
        prefs.edit().putString(KEY_APP_RULES, gson.toJson(map)).apply()
    }

    fun removeAppRule(packageName: String) {
        val map = getAllAppRules().toMutableMap()
        map.remove(packageName)
        prefs.edit().putString(KEY_APP_RULES, gson.toJson(map)).apply()
    }

    fun removeAppRulesBatch(packageNames: Collection<String>) {
        val map = getAllAppRules().toMutableMap()
        for (pkg in packageNames) {
            map.remove(pkg)
        }
        prefs.edit().putString(KEY_APP_RULES, gson.toJson(map)).apply()
    }

    fun getInternetRule(): InternetRule {
        val json = prefs.getString(KEY_INTERNET_RULE, null) ?: return InternetRule()
        return try {
            gson.fromJson(json, InternetRule::class.java) ?: InternetRule()
        } catch (_: Exception) {
            InternetRule()
        }
    }

    fun saveInternetRule(rule: InternetRule) {
        prefs.edit().putString(KEY_INTERNET_RULE, gson.toJson(rule)).apply()
    }

    fun getDailyInternetUsage(): DailyInternetUsage {
        val today = ScheduleHelper.todayDateKey()
        val json = prefs.getString(KEY_INTERNET_USAGE, null)
        val stored = if (json != null) {
            try {
                gson.fromJson(json, DailyInternetUsage::class.java)
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
        return if (stored == null || stored.dateKey != today) {
            DailyInternetUsage(dateKey = today, usedBytes = 0L, usedSeconds = 0L, lastRawTrafficBytes = -1L)
        } else {
            stored
        }
    }

    fun saveDailyInternetUsage(usage: DailyInternetUsage) {
        prefs.edit().putString(KEY_INTERNET_USAGE, gson.toJson(usage)).apply()
    }

    fun resetTodayInternetUsage(currentRawTraffic: Long = -1L) {
        val fresh = DailyInternetUsage(
            dateKey = ScheduleHelper.todayDateKey(),
            usedBytes = 0L,
            usedSeconds = 0L,
            lastRawTrafficBytes = currentRawTraffic
        )
        saveDailyInternetUsage(fresh)
    }

    fun getInternetBlockReason(): String {
        return prefs.getString(KEY_INTERNET_BLOCK_REASON, "") ?: ""
    }

    fun setInternetBlockReason(reason: String) {
        prefs.edit().putString(KEY_INTERNET_BLOCK_REASON, reason).apply()
    }
}
