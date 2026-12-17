package com.zamanyar.control.util

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import com.zamanyar.control.data.CalendarType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object PersianFormat {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    val weekDayShortNames = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
    val weekDayFullNames = listOf(
        "شنبه",
        "یکشنبه",
        "دوشنبه",
        "سه‌شنبه",
        "چهارشنبه",
        "پنجشنبه",
        "جمعه"
    )

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun num(value: Number): String = toPersianDigits(value.toString())

    fun formatTime(hour: Int, minute: Int): String {
        val raw = String.format(Locale.US, "%02d:%02d", hour, minute)
        return toPersianDigits(raw)
    }

    fun formatMinutes(totalMinutes: Int): String {
        if (totalMinutes <= 0) return "۰ دقیقه"
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return when {
            hours > 0 && mins > 0 -> "${num(hours)} ساعت و ${num(mins)} دقیقه"
            hours > 0 -> "${num(hours)} ساعت"
            else -> "${num(mins)} دقیقه"
        }
    }

    fun formatBytesMb(bytes: Long): String {
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1024.0) {
            val gb = String.format(Locale.US, "%.2f", mb / 1024.0)
            "${toPersianDigits(gb)} گیگابایت"
        } else {
            val mbStr = String.format(Locale.US, "%.1f", mb)
            "${toPersianDigits(mbStr)} مگابایت"
        }
    }
}

object CalendarDateHelper {
    private val jalaliMonths = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    private val gregorianMonthsFa = listOf(
        "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
        "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
    )

    private val gregorianMonthsShortEn = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }

    fun getIranianDayIndex(cal: Calendar): Int {
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
    }

    fun getCalendarForCurrentWeekDay(targetIranianDayIndex: Int): Calendar {
        val cal = Calendar.getInstance()
        val todayIndex = getIranianDayIndex(cal)
        val diff = targetIranianDayIndex - todayIndex
        cal.add(Calendar.DAY_OF_MONTH, diff)
        return cal
    }

    fun formatDateFull(cal: Calendar, calendarType: CalendarType): String {
        val dayName = PersianFormat.weekDayFullNames.getOrElse(getIranianDayIndex(cal)) { "" }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val (jy, jm, jd) = gregorianToJalali(gy, gm, gd)

        val shamsiStr = "${PersianFormat.num(jd)} ${jalaliMonths[jm - 1]} ${PersianFormat.num(jy)}"
        val gregorianStr = "${PersianFormat.num(gd)} ${gregorianMonthsFa[gm - 1]} ${PersianFormat.num(gy)}"

        return when (calendarType) {
            CalendarType.SHAMSI -> "$dayName $shamsiStr"
            CalendarType.GREGORIAN -> "$dayName $gregorianStr"
            CalendarType.BOTH -> "$dayName $shamsiStr • $gregorianStr"
        }
    }

    fun formatDateCompact(cal: Calendar, calendarType: CalendarType): String {
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val (jy, jm, jd) = gregorianToJalali(gy, gm, gd)

        return when (calendarType) {
            CalendarType.SHAMSI -> "${PersianFormat.num(jd)} ${jalaliMonths[jm - 1]}"
            CalendarType.GREGORIAN -> "$gd ${gregorianMonthsShortEn[gm - 1]}"
            CalendarType.BOTH -> "${PersianFormat.num(jd)}/${PersianFormat.num(jm)}
$gd ${gregorianMonthsShortEn[gm - 1]}"
        }
    }
}

object ScheduleHelper {
    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun currentIranianDayIndex(): Int {
        return CalendarDateHelper.getIranianDayIndex(Calendar.getInstance())
    }

    fun isAllowedNow(
        allowedDays: List<Int>,
        scheduleEnabled: Boolean,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int
    ): Pair<Boolean, String> {
        val todayIndex = currentIranianDayIndex()
        if (!allowedDays.contains(todayIndex)) {
            val dayName = PersianFormat.weekDayFullNames.getOrElse(todayIndex) { "امروز" }
            return false to "استفاده در روز $dayName غیرفعال است"
        }
        if (!scheduleEnabled) {
            return true to ""
        }
        val cal = Calendar.getInstance()
        val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val startMins = startHour * 60 + startMinute
        val endMins = endHour * 60 + endMinute

        val inRange = if (startMins <= endMins) {
            nowMins in startMins until endMins
        } else {
            nowMins >= startMins || nowMins < endMins
        }

        return if (inRange) {
            true to ""
        } else {
            val rangeText = "${PersianFormat.formatTime(startHour, startMinute)} تا ${PersianFormat.formatTime(endHour, endMinute)}"
            false to "خارج از بازه ساعتی مجاز ($rangeText)"
        }
    }
}

object PermissionHelper {
    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun hasOverlayPermission(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun hasVpnPermission(context: Context): Boolean {
        return VpnService.prepare(context) == null
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun getDefaultLauncherPackage(context: Context): String? {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = context.packageManager.resolveActivity(
            intent,
            PackageManager.MATCH_DEFAULT_ONLY
        )
        return resolveInfo?.activityInfo?.packageName
    }
}
