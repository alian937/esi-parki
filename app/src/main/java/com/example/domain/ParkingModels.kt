package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

enum class SpotStatus {
    AVAILABLE,
    OCCUPIED,
    RESERVED
}

enum class SessionStatus {
    ACTIVE,
    RESERVED,
    COMPLETED,
    CANCELLED
}

enum class AppThemeMode {
    DARK,
    SYSTEM,
    LIGHT
}

data class PlateInput(
    val part1: String = "",
    val letter: String = "ب",
    val part2: String = "",
    val iranCode: String = "",
    val customText: String = "",
    val isCustom: Boolean = false
) {
    fun toCanonicalDisplay(): String {
        return if (isCustom) {
            customText.trim()
        } else {
            "${part1.trim()} ${letter.trim()} ${part2.trim()} | ایران ${iranCode.trim()}"
        }
    }

    fun isValid(): Boolean {
        return if (isCustom) {
            customText.trim().length >= 3
        } else {
            part1.trim().length == 2 &&
                part1.all { it.isDigit() } &&
                letter.isNotBlank() &&
                part2.trim().length == 3 &&
                part2.all { it.isDigit() } &&
                iranCode.trim().length == 2 &&
                iranCode.all { it.isDigit() }
        }
    }
}

data class TariffBreakdown(
    val durationMinutes: Long,
    val fullDays: Long,
    val remainingHours: Long,
    val dailyFeeTotal: Long,
    val hourlyFeeTotal: Long,
    val totalFee: Long,
    val isWithinGracePeriod: Boolean
)

object TariffCalculator {
    fun calculate(
        entryTimeMillis: Long,
        exitTimeMillis: Long,
        gracePeriodMinutes: Int,
        firstHourFee: Long,
        hourlyFee: Long,
        dailyCapFee: Long
    ): TariffBreakdown {
        val elapsedMillis = max(0L, exitTimeMillis - entryTimeMillis)
        val durationMinutes = elapsedMillis / 60_000L

        if (durationMinutes <= gracePeriodMinutes.coerceAtLeast(0)) {
            return TariffBreakdown(
                durationMinutes = durationMinutes,
                fullDays = 0L,
                remainingHours = 0L,
                dailyFeeTotal = 0L,
                hourlyFeeTotal = 0L,
                totalFee = 0L,
                isWithinGracePeriod = true
            )
        }

        val effectiveMinutes = max(1L, durationMinutes)
        val minutesInDay = 24L * 60L
        val fullDays = effectiveMinutes / minutesInDay
        val remainderMinutes = effectiveMinutes % minutesInDay

        val remainingHours = if (remainderMinutes == 0L) {
            0L
        } else {
            ceil(remainderMinutes / 60.0).toLong().coerceAtLeast(1L)
        }

        val rawHourlyFee = if (remainingHours == 0L) {
            0L
        } else if (fullDays == 0L) {
            firstHourFee.coerceAtLeast(0L) +
                (remainingHours - 1L).coerceAtLeast(0L) * hourlyFee.coerceAtLeast(0L)
        } else {
            remainingHours * hourlyFee.coerceAtLeast(0L)
        }

        val cappedRemainderFee = if (dailyCapFee > 0L) {
            rawHourlyFee.coerceAtMost(dailyCapFee)
        } else {
            rawHourlyFee
        }

        val dailyTotal = fullDays * dailyCapFee.coerceAtLeast(0L)
        val total = dailyTotal + cappedRemainderFee

        return TariffBreakdown(
            durationMinutes = durationMinutes,
            fullDays = fullDays,
            remainingHours = remainingHours,
            dailyFeeTotal = dailyTotal,
            hourlyFeeTotal = cappedRemainderFee,
            totalFee = total,
            isWithinGracePeriod = false
        )
    }
}

object PersianFormatters {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    val iranianPlateLetters = listOf(
        "الف", "ب", "پ", "ت", "ث", "ج", "د", "ز", "س", "ش",
        "ص", "ط", "ع", "ف", "ق", "ک", "گ", "ل", "م", "ن",
        "و", "ه", "ی", "معلولین", "D", "S"
    )

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '0'..'9' -> sb.append(persianDigits[ch - '0'])
                in '٠'..'٩' -> sb.append(persianDigits[ch - '٠'])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
                in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatInt(number: Int): String = toPersianDigits(number.toString())

    fun formatLong(number: Long): String = toPersianDigits(number.toString())

    fun formatToman(amount: Long): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = '،'
        }
        val formatted = DecimalFormat("#,###", symbols).format(amount)
        return "${toPersianDigits(formatted)} تومان"
    }

    fun formatNumberWithCommas(amount: Long): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = '،'
        }
        return toPersianDigits(DecimalFormat("#,###", symbols).format(amount))
    }

    fun formatDuration(minutes: Long): String {
        val safeMinutes = max(0L, minutes)
        val days = safeMinutes / (24 * 60)
        val hours = (safeMinutes % (24 * 60)) / 60
        val mins = safeMinutes % 60
        return buildString {
            if (days > 0) append("${formatLong(days)} روز ")
            if (hours > 0) append("${formatLong(hours)} ساعت ")
            if (mins > 0 || (days == 0L && hours == 0L)) append("${formatLong(mins)} دقیقه")
        }.trim()
    }

    fun formatCompactDuration(minutes: Long): String {
        val safeMinutes = max(0L, minutes)
        val hours = safeMinutes / 60
        val mins = safeMinutes % 60
        val hStr = hours.toString().padStart(2, '0')
        val mStr = mins.toString().padStart(2, '0')
        return toPersianDigits("$hStr:$mStr")
    }

    fun formatClockTime(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val h = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
        val m = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
        return toPersianDigits("$h:$m")
    }

    fun dayKeyFromMillis(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val y = cal.get(Calendar.YEAR)
        val m = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
        val d = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        return "$y-$m-$d"
    }

    fun shiftDayKey(dayKey: String, offsetDays: Int): String {
        val cal = calendarFromDayKey(dayKey)
        cal.add(Calendar.DAY_OF_MONTH, offsetDays)
        return dayKeyFromMillis(cal.timeInMillis)
    }

    fun calendarFromDayKey(dayKey: String): Calendar {
        val parts = dayKey.split("-")
        return Calendar.getInstance().apply {
            if (parts.size == 3) {
                set(Calendar.YEAR, parts[0].toIntOrNull() ?: get(Calendar.YEAR))
                set(Calendar.MONTH, ((parts[1].toIntOrNull() ?: 1) - 1))
                set(Calendar.DAY_OF_MONTH, parts[2].toIntOrNull() ?: 1)
            }
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}
