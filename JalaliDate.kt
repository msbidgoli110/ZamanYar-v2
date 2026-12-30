package ir.forsat.app.util

import java.time.DayOfWeek
import java.time.LocalDate

data class JalaliDate(val year: Int, val month: Int, val day: Int) {

    val monthName: String
        get() = MONTH_NAMES.getOrElse(month - 1) { "" }

    fun formatFull(): String = "${day.toPersian()} $monthName ${year.toPersian()}"

    fun formatWithWeekday(): String {
        val dow = toLocalDate().dayOfWeek
        val dayTitle = when (dow) {
            DayOfWeek.SATURDAY -> "شنبه"
            DayOfWeek.SUNDAY -> "یکشنبه"
            DayOfWeek.MONDAY -> "دوشنبه"
            DayOfWeek.TUESDAY -> "سه‌شنبه"
            DayOfWeek.WEDNESDAY -> "چهارشنبه"
            DayOfWeek.THURSDAY -> "پنج‌شنبه"
            DayOfWeek.FRIDAY -> "جمعه"
        }
        return "$dayTitle ${formatFull()}"
    }

    fun formatDayMonth(): String = "${day.toPersian()} $monthName"

    fun formatShort(): String =
        "$year/${month.toString().padStart(2, '0')}/${day.toString().padStart(2, '0')}".toPersianDigits()

    fun toLocalDate(): LocalDate {
        val jy = year - 979
        val jm = month - 1
        val jd = day - 1

        var jDayNo = 365 * jy + (jy / 33) * 8 + ((jy % 33) + 3) / 4
        for (i in 0 until jm) jDayNo += J_DAYS_IN_MONTH[i]
        jDayNo += jd

        var gDayNo = jDayNo + 79
        var gy = 1600 + 400 * (gDayNo / 146097)
        gDayNo %= 146097

        var leap = true
        if (gDayNo >= 36525) {
            gDayNo--
            gy += 100 * (gDayNo / 36524)
            gDayNo %= 36524
            if (gDayNo >= 365) gDayNo++ else leap = false
        }
        gy += 4 * (gDayNo / 1461)
        gDayNo %= 1461

        if (gDayNo >= 366) {
            leap = false
            gDayNo--
            gy += gDayNo / 365
            gDayNo %= 365
        }

        var gm = 0
        while (gm < 12) {
            val days = G_DAYS_IN_MONTH[gm] + if (gm == 1 && leap) 1 else 0
            if (gDayNo < days) break
            gDayNo -= days
            gm++
        }
        return LocalDate.of(gy, gm + 1, gDayNo + 1)
    }

    fun toEpochDay(): Long = toLocalDate().toEpochDay()

    companion object {
        val MONTH_NAMES = listOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )
        val WEEK_DAYS_SHORT = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        private val G_DAYS_IN_MONTH = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        private val J_DAYS_IN_MONTH = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

        fun today(): JalaliDate = fromLocalDate(LocalDate.now())

        fun fromEpochDay(epochDay: Long): JalaliDate =
            fromLocalDate(LocalDate.ofEpochDay(epochDay))

        fun fromLocalDate(date: LocalDate): JalaliDate {
            val gy = date.year - 1600
            val gm = date.monthValue - 1
            val gd = date.dayOfMonth - 1

            var gDayNo = 365 * gy + (gy + 3) / 4 - (gy + 99) / 100 + (gy + 399) / 400
            for (i in 0 until gm) gDayNo += G_DAYS_IN_MONTH[i]
            if (gm > 1 && ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0))) gDayNo++
            gDayNo += gd

            var jDayNo = gDayNo - 79
            val jNp = jDayNo / 12053
            jDayNo %= 12053

            var jy = 979 + 33 * jNp + 4 * (jDayNo / 1461)
            jDayNo %= 1461
            if (jDayNo >= 366) {
                jy += (jDayNo - 1) / 365
                jDayNo = (jDayNo - 1) % 365
            }

            var jm = 0
            while (jm < 11 && jDayNo >= J_DAYS_IN_MONTH[jm]) {
                jDayNo -= J_DAYS_IN_MONTH[jm]
                jm++
            }
            return JalaliDate(jy, jm + 1, jDayNo + 1)
        }

        fun daysInMonth(year: Int, month: Int): Int = when {
            month <= 6 -> 31
            month <= 11 -> 30
            isLeapYear(year) -> 30
            else -> 29
        }

        fun isLeapYear(year: Int): Boolean {
            val remainder = (year + 2346) % 2820
            return ((remainder + 474) % 128) in setOf(
                0, 4, 8, 12, 16, 20, 24, 29, 33, 37, 41, 45, 49, 53, 57,
                62, 66, 70, 74, 78, 82, 86, 90, 95, 99, 103, 107, 111, 115, 119, 124
            )
        }
    }
}
