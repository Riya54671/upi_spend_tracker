package com.example.moneytracker;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;

public class PeriodCalculator {

    public static long getPeriodStart(long currentTime,
                                      long lastReset,
                                      int resetDay,
                                      ZoneId zone) {
        // 1. Today's date, taken from the currentTime that was passed in
        LocalDate today = Instant.ofEpochMilli(currentTime).atZone(zone).toLocalDate();

        // 2. This month's reset date (day clamped to the month's length)
        LocalDate thisMonthReset = resetDateIn(YearMonth.from(today), resetDay);

        // 3. If today is before it, the period began last month
        LocalDate scheduledReset = today.isBefore(thisMonthReset)
                ? resetDateIn(YearMonth.from(today).minusMonths(1), resetDay)
                : thisMonthReset;

        // 4. Midnight of that date, as epoch milliseconds
        long scheduledStart = scheduledReset.atStartOfDay(zone).toInstant().toEpochMilli();

        // 5. The later of the scheduled start and the manual reset
        return Math.max(scheduledStart, lastReset);
    }

    // Clamps the day, so resetDay 31 in February becomes the 28th or 29th
    private static LocalDate resetDateIn(YearMonth month, int resetDay) {
        return month.atDay(Math.min(resetDay, month.lengthOfMonth()));
    }
}