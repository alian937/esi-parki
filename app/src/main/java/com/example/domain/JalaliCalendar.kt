package com.example.domain

import java.util.Calendar

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val dayOfWeekName: String
) {
    val monthName: String
        get() = monthNames.getOrElse(month - 1) { "" }

    fun formatFull(): String {
        val d = PersianFormatters.formatInt(day)
        val y = PersianFormatters.formatInt(year)
        return "$dayOfWeekName $d $monthName $y"
    }

    fun formatShort(): String {
        val y = PersianFormatters.formatInt(year)
        val m = PersianFormatters.toPersianDigits(month.toString().padStart(2, '0'))
        val d = PersianFormatters.toPersianDigits(day.toString().padStart(2, '0'))
        return "$y/$m/$d"
    }

    companion object {
        private val monthNames = listOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )

        fun fromMillis(millis: Long): JalaliDate {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return fromGregorian(
                gy = cal.get(Calendar.YEAR),
                gm = cal.get(Calendar.MONTH) + 1,
                gd = cal.get(Calendar.DAY_OF_MONTH),
                dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            )
        }

        fun fromDayKey(dayKey: String): JalaliDate {
            val cal = PersianFormatters.calendarFromDayKey(dayKey)
            return fromMillis(cal.timeInMillis)
        }

        fun fromGregorian(gy: Int, gm: Int, gd: Int, dayOfWeek: Int = Calendar.SATURDAY): JalaliDate {
            val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
            val gy2 = if (gm > 2) gy + 1 else gy
            var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
                ((gy2 + 399) / 400) + gd + gdm[gm - 1]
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
            val dowName = when (dayOfWeek) {
                Calendar.SATURDAY -> "شنبه"
                Calendar.SUNDAY -> "یکشنبه"
                Calendar.MONDAY -> "دوشنبه"
                Calendar.TUESDAY -> "سه‌شنبه"
                Calendar.WEDNESDAY -> "چهارشنبه"
                Calendar.THURSDAY -> "پنج‌شنبه"
                Calendar.FRIDAY -> "جمعه"
                else -> ""
            }
            return JalaliDate(year = jy, month = jm, day = jd, dayOfWeekName = dowName)
        }
    }
}
