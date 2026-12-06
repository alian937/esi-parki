package com.example

import com.example.domain.JalaliDate
import com.example.domain.PersianFormatters
import com.example.domain.PlateInput
import com.example.domain.TariffCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun tariffCalculator_withinGracePeriod_returnsZero() {
        val result = TariffCalculator.calculate(
            entryTimeMillis = 0L,
            exitTimeMillis = 15L * 60_000L,
            gracePeriodMinutes = 15,
            firstHourFee = 20_000L,
            hourlyFee = 15_000L,
            dailyCapFee = 150_000L
        )
        assertTrue(result.isWithinGracePeriod)
        assertEquals(0L, result.totalFee)
    }

    @Test
    fun tariffCalculator_hourlyAndDailyCap_calculatesCorrectly() {
        // 2 hours = firstHour (20,000) + 1 additional hour (15,000) = 35,000
        val twoHours = TariffCalculator.calculate(
            entryTimeMillis = 0L,
            exitTimeMillis = 120L * 60_000L,
            gracePeriodMinutes = 15,
            firstHourFee = 20_000L,
            hourlyFee = 15_000L,
            dailyCapFee = 150_000L
        )
        assertEquals(35_000L, twoHours.totalFee)

        // 26 hours = 1 full day (150,000) + 2 remaining hours (2 * 15,000 = 30,000) = 180,000
        val twentySixHours = TariffCalculator.calculate(
            entryTimeMillis = 0L,
            exitTimeMillis = 26L * 60L * 60_000L,
            gracePeriodMinutes = 15,
            firstHourFee = 20_000L,
            hourlyFee = 15_000L,
            dailyCapFee = 150_000L
        )
        assertEquals(1L, twentySixHours.fullDays)
        assertEquals(2L, twentySixHours.remainingHours)
        assertEquals(180_000L, twentySixHours.totalFee)
    }

    @Test
    fun plateInput_validation_checksStandardAndCustomPlates() {
        val validStandard = PlateInput(part1 = "12", letter = "ب", part2 = "345", iranCode = "11")
        assertTrue(validStandard.isValid())

        val invalidStandard = PlateInput(part1 = "1", letter = "ب", part2 = "345", iranCode = "11")
        assertFalse(invalidStandard.isValid())

        val validCustom = PlateInput(customText = "123-4567", isCustom = true)
        assertTrue(validCustom.isValid())
    }

    @Test
    fun jalaliCalendar_convertsKnownGregorianDate() {
        // 2026-12-06 -> 1405-09-15 (Azar 15, 1405)
        val jalali = JalaliDate.fromGregorian(2026, 12, 6)
        assertEquals(1405, jalali.year)
        assertEquals(9, jalali.month)
        assertEquals(15, jalali.day)
        assertEquals("آذر", jalali.monthName)
    }

    @Test
    fun persianFormatters_convertsDigitsAndCurrency() {
        assertEquals("۱۲۳۴۵", PersianFormatters.toPersianDigits("12345"))
        assertEquals("12345", PersianFormatters.toEnglishDigits("۱۲۳۴۵"))
        assertEquals("۲۰،۰۰۰ تومان", PersianFormatters.formatToman(20_000L))
    }
}
