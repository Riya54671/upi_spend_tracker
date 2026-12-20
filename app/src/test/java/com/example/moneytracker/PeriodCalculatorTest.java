package com.example.moneytracker;

import static org.junit.Assert.assertEquals;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.Test;

public class PeriodCalculatorTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    // Epoch millis for a date and time in Kolkata (seconds = 0)
    private long at(int year, int month, int day, int hour, int minute) {
        return ZonedDateTime.of(year, month, day, hour, minute, 0, 0, ZONE)
                .toInstant().toEpochMilli();
    }

    // Midnight at the start of a date
    private long midnight(int year, int month, int day) {
        return at(year, month, day, 0, 0);
    }

    // ---------- Reset day 1 (calendar month) ----------

    @Test
    public void resetDay1_neverReset_returnsFirstOfMonth() {
        long now = at(2026, 3, 15, 10, 30);
        assertEquals(midnight(2026, 3, 1),
                PeriodCalculator.getPeriodStart(now, 0, 1, ZONE));
    }

    @Test
    public void resetDay1_onTheFirstItself_returnsThatMidnight() {
        long now = at(2026, 3, 1, 9, 0);
        assertEquals(midnight(2026, 3, 1),
                PeriodCalculator.getPeriodStart(now, 0, 1, ZONE));
    }

    @Test
    public void resetDay1_lastMinuteOfMonth_stillSameMonth() {
        long now = at(2026, 3, 31, 23, 59);
        assertEquals(midnight(2026, 3, 1),
                PeriodCalculator.getPeriodStart(now, 0, 1, ZONE));
    }

    // ---------- Custom reset day ----------

    @Test
    public void resetDay5_nowOn10th_returns5thOfThisMonth() {
        long now = at(2026, 3, 10, 12, 0);
        assertEquals(midnight(2026, 3, 5),
                PeriodCalculator.getPeriodStart(now, 0, 5, ZONE));
    }

    @Test
    public void resetDay5_nowOn3rd_returns5thOfLastMonth() {
        long now = at(2026, 3, 3, 12, 0);
        assertEquals(midnight(2026, 2, 5),
                PeriodCalculator.getPeriodStart(now, 0, 5, ZONE));
    }

    @Test
    public void resetDay5_exactlyMidnightOnResetDay_returnsThatMidnight() {
        long now = midnight(2026, 3, 5);
        assertEquals(midnight(2026, 3, 5),
                PeriodCalculator.getPeriodStart(now, 0, 5, ZONE));
    }

    @Test
    public void resetDay5_oneMillisecondBeforeResetDay_returnsPreviousPeriod() {
        long now = ZonedDateTime.of(2026, 3, 4, 23, 59, 59, 999_000_000, ZONE)
                .toInstant().toEpochMilli();
        assertEquals(midnight(2026, 2, 5),
                PeriodCalculator.getPeriodStart(now, 0, 5, ZONE));
    }

    @Test
    public void resetDay5_inJanuaryBeforeThe5th_wrapsToPreviousDecember() {
        long now = at(2026, 1, 3, 12, 0);
        assertEquals(midnight(2025, 12, 5),
                PeriodCalculator.getPeriodStart(now, 0, 5, ZONE));
    }

    // ---------- Short months (day gets clamped) ----------

    @Test
    public void resetDay31_inFebruary_clampsToLastDayOfFebruary() {
        long now = at(2026, 2, 28, 12, 0);   // 2026 is not a leap year
        assertEquals(midnight(2026, 2, 28),
                PeriodCalculator.getPeriodStart(now, 0, 31, ZONE));
    }

    @Test
    public void resetDay31_earlyMarch_usesClampedFebruaryDate() {
        long now = at(2026, 3, 10, 12, 0);
        assertEquals(midnight(2026, 2, 28),
                PeriodCalculator.getPeriodStart(now, 0, 31, ZONE));
    }

    @Test
    public void resetDay31_leapYear_clampsToFeb29() {
        long now = at(2024, 3, 10, 12, 0);   // 2024 is a leap year
        assertEquals(midnight(2024, 2, 29),
                PeriodCalculator.getPeriodStart(now, 0, 31, ZONE));
    }

    @Test
    public void resetDay31_in31DayMonth_usesThe31st() {
        long now = at(2026, 3, 31, 12, 0);
        assertEquals(midnight(2026, 3, 31),
                PeriodCalculator.getPeriodStart(now, 0, 31, ZONE));
    }

    // ---------- Manual reset ----------

    @Test
    public void manualResetLaterThanScheduled_wins() {
        long now = at(2026, 3, 20, 12, 0);
        long reset = at(2026, 3, 12, 18, 30);
        assertEquals(reset,
                PeriodCalculator.getPeriodStart(now, reset, 5, ZONE));
    }

    @Test
    public void manualResetEarlierThanScheduled_isIgnored() {
        long now = at(2026, 3, 20, 12, 0);
        long reset = at(2026, 2, 12, 18, 30);   // before the 5th of March
        assertEquals(midnight(2026, 3, 5),
                PeriodCalculator.getPeriodStart(now, reset, 5, ZONE));
    }

    @Test
    public void manualResetExactlyAtScheduledStart_returnsThatTime() {
        long now = at(2026, 3, 20, 12, 0);
        long reset = midnight(2026, 3, 5);
        assertEquals(reset,
                PeriodCalculator.getPeriodStart(now, reset, 5, ZONE));
    }

    @Test
    public void manualResetLastMonth_losesOnceNewScheduledResetPasses() {
        // Reset pressed on Feb 12, but the 5th of March has now passed
        long now = at(2026, 3, 6, 9, 0);
        long reset = at(2026, 2, 12, 9, 0);
        assertEquals(midnight(2026, 3, 5),
                PeriodCalculator.getPeriodStart(now, reset, 5, ZONE));
    }
}