package org.beanmaker.v2.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import java.util.HashSet;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatesTest {

    // * The java.sql types depend on the default time zone; Zurich has daylight saving time.
    private static TimeZone defaultTimeZone;

    @BeforeAll
    static void setTimeZone() {
        defaultTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Zurich"));
    }

    @AfterAll
    static void restoreTimeZone() {
        TimeZone.setDefault(defaultTimeZone);
    }

    @Test
    void dateParts() {
        var date = Date.valueOf("2024-03-05");
        assertEquals(5, Dates.getDay(date));
        assertEquals(3, Dates.getMonth(date));
        assertEquals(2024, Dates.getYear(date));

        var time = Time.valueOf("13:04:05");
        assertEquals(13, Dates.getHours(time));
        assertEquals(4, Dates.getMinutes(time));
        assertEquals(5, Dates.getSeconds(time));
        assertEquals(13 * 3600 + 4 * 60 + 5, Dates.getTimeInSeconds(time));
    }

    @Test
    void currentValues() {
        var today = LocalDate.now();
        assertEquals(Date.valueOf(today), Dates.getCurrentDate());
        assertEquals(today.getYear(), Dates.getCurrentYear());
        assertEquals(today.getMonthValue(), Dates.getCurrentMonth());
        assertEquals(today.getDayOfMonth(), Dates.getCurrentDayOfMonth());

        var currentTime = Dates.getCurrentTime();
        assertEquals("1970-01-01", new Date(currentTime.getTime()).toString());
        assertEquals(0, currentTime.getTime() % 1000);
    }

    @Test
    void meaningfulTimeStampIsThreadSafe() throws InterruptedException {
        var results = ConcurrentHashMap.<Long>newKeySet();
        var errors = ConcurrentHashMap.<Throwable>newKeySet();
        try (var executor = Executors.newFixedThreadPool(8)) {
            for (int i = 0; i < 2000; i++)
                executor.submit(() -> {
                    try {
                        results.add(Dates.getMeaningfulTimeStamp());
                    } catch (Throwable t) {
                        errors.add(t);
                    }
                });
            executor.shutdown();
            assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS));
        }
        assertTrue(errors.isEmpty(), () -> "Errors: " + errors);
        long now = Dates.getMeaningfulTimeStamp();
        for (long value: new HashSet<>(results)) {
            // * 17 digits, plausible date, not later than now
            assertEquals(17, Long.toString(value).length());
            assertTrue(value <= now);
            assertTrue(LocalDateTime.now().getYear() - value / 10_000_000_000_000L <= 1);
        }
    }

    @Test
    void dateValidation() {
        assertTrue(Dates.isDateOK(29, 2, 2024));
        assertFalse(Dates.isDateOK(29, 2, 2023));
        assertFalse(Dates.isDateOK(31, 4, 2024));
        assertFalse(Dates.isDateOK("a", "1", "2024"));

        assertTrue(Dates.isYYMDDateOK("2024-02-29", "-"));
        assertFalse(Dates.isYYMDDateOK("2024-02-30", "-"));
        assertFalse(Dates.isYYMDDateOK("2024-02", "-"));
        assertTrue(Dates.isDMYYDateOK("29.02.2024", "\\."));
        assertTrue(Dates.isMDYYDateOK("02/29/2024", "/"));
        assertFalse(Dates.isMDYYDateOK("29/02/2024", "/"));
        // ! Separators are regular expressions: "." splits on every character
        assertFalse(Dates.isDMYYDateOK("29.02.2024", "."));
    }

    @Test
    void timeValidation() {
        assertTrue(Dates.isTimeOK(23, 59, 59));
        assertFalse(Dates.isTimeOK(24, 0, 0));
        assertTrue(Dates.isTimeOK("12:30:00", ":"));
        assertFalse(Dates.isTimeOK("12:30", ":"));
        assertTrue(Dates.isShortTimeOK("12:30", ":"));
        assertTrue(Dates.isShortTimeOK("12.30", "\\."));
        assertFalse(Dates.isShortTimeOK("12:60", ":"));
        assertFalse(Dates.isShortTimeOK("12:30:00", ":"));
    }

    @Test
    void timestampValidation() {
        assertTrue(Dates.isYYMDTimestampOK("2024-03-05 12:30:00", "-", ":"));
        assertTrue(Dates.isYYMDTimestampOK("2024-03-05 12:30:00.5", "-", ":"));
        assertTrue(Dates.isYYMDTimestampOK("2024-03-05 12:30:00.123456789", "-", ":"));
        assertFalse(Dates.isYYMDTimestampOK("2024-03-05 12:30:00.1234567890", "-", ":"));
        assertFalse(Dates.isYYMDTimestampOK("2024-03-05T12:30:00", "-", ":"));
        assertThrows(IllegalArgumentException.class, () -> Dates.isYYMDTimestampOK("x", "-", "-"));
        assertTrue(Dates.isDMYYTimestampOK("05.03.2024 12:30:00", "\\.", ":"));
        assertTrue(Dates.isMDYYTimestampOK("03/05/2024 12:30:00", "/", ":"));
    }

    @Test
    void parsing() {
        assertEquals(Date.valueOf("2024-03-05"), Dates.getDateFromYYMD("2024-3-5", "-"));
        assertEquals(Date.valueOf("2024-03-05"), Dates.getDateFromDMYY("05.03.2024", "\\."));
        assertEquals(Date.valueOf("2024-03-05"), Dates.getDateFromMDYY("03/05/2024", "/"));
        assertThrows(IllegalArgumentException.class, () -> Dates.getDateFromYYMD("2024-02-30", "-"));
        var ex = assertThrows(IllegalArgumentException.class, () -> Dates.getDateFromMDYY("2024", "/"));
        assertTrue(ex.getMessage().startsWith("Invalid format: must be [m]m/[d]d/yyyy"));
    }

    @Test
    void timeParsingIsNormalized() {
        var time = Dates.getTimeFromString("13:04:05", ":");
        assertEquals(Time.valueOf("13:04:05"), time);
        assertEquals(Time.valueOf(LocalTime.of(13, 4, 5)).getTime(), time.getTime());

        var shortTime = Dates.getTimeFromShortString("13:04", ":");
        assertEquals(Time.valueOf("13:04:00"), shortTime);
        assertThrows(IllegalArgumentException.class, () -> Dates.getTimeFromString("13:04", ":"));
        assertThrows(IllegalArgumentException.class, () -> Dates.getTimeFromShortString("25:04", ":"));
    }

    @Test
    void timestampParsing() {
        assertEquals(
                Timestamp.valueOf("2024-03-05 12:30:00"),
                Dates.getTimestampFromYYMD("2024-03-05 12:30:00", "-", ":"));
        // * The fraction is a fraction of a second, as printed by Timestamp.toString()
        assertEquals(
                Timestamp.valueOf("2024-03-05 12:30:00.5"),
                Dates.getTimestampFromYYMD("2024-03-05 12:30:00.5", "-", ":"));
        assertEquals(
                500_000_000,
                Dates.getTimestampFromYYMD("2024-03-05 12:30:00.5", "-", ":").getNanos());
        assertEquals(
                123_456_000,
                Dates.getTimestampFromYYMD("2024-03-05 12:30:00.123456", "-", ":").getNanos());
        var timestamp = Timestamp.valueOf("2024-10-26 02:30:15.25");
        assertEquals(timestamp, Dates.getTimestampFromYYMD(timestamp.toString(), "-", ":"));

        assertThrows(IllegalArgumentException.class,
                () -> Dates.getTimestampFromYYMD("2024-03-05 12:30:00.x", "-", ":"));
        var ex = assertThrows(IllegalArgumentException.class,
                () -> Dates.getTimestampFromYYMD("2024-02-30 12:30:00", "-", ":"));
        assertEquals("Submitted date (2024-02-30) is invalid.", ex.getMessage());
    }

    @Test
    void compare() {
        var date = Date.valueOf("2024-03-05");
        var sameDayLater = new Date(date.getTime() + MilliSeconds.ONE_HOUR);
        assertEquals(0, Dates.compare(date, sameDayLater));
        assertTrue(Dates.compare(date, Date.valueOf("2024-03-06")) < 0);
        assertTrue(Dates.compare(Time.valueOf("12:00:00"), Time.valueOf("11:59:59")) > 0);

        assertTrue(Dates.isBetween(date, Date.valueOf("2024-03-01"), Date.valueOf("2024-03-05")));
        assertTrue(Dates.isBetween(date, Date.valueOf("2024-03-31"), Date.valueOf("2024-03-01")));
        assertFalse(Dates.isBetween(date, Date.valueOf("2024-03-06"), Date.valueOf("2024-03-31")));

        assertTrue(Dates.isToday(Dates.getCurrentDate()));
        assertTrue(Dates.isTodayAfter(Date.valueOf("2000-01-01")));
        assertTrue(Dates.isTodayBefore(Date.valueOf("2999-01-01")));
    }

    @Test
    void additionsAcrossDaylightSavingTime() {
        // * In Zurich, 2024-03-31 has 23 hours and 2024-10-27 has 25 hours
        assertEquals(Date.valueOf("2024-03-31"), Dates.minusDays(Date.valueOf("2024-04-01"), 1));
        assertEquals(Date.valueOf("2024-04-01"), Dates.plusDays(Date.valueOf("2024-03-31"), 1));
        assertEquals(Date.valueOf("2024-10-28"), Dates.plusDays(Date.valueOf("2024-10-27"), 1));
        assertEquals(Date.valueOf("2024-10-27"), Dates.minusDays(Date.valueOf("2024-10-28"), 1));
        assertEquals(Date.valueOf("2024-04-02"), Dates.plusWeeks(Date.valueOf("2024-03-26"), 1));
        assertEquals(Date.valueOf("2024-03-26"), Dates.minusWeeks(Date.valueOf("2024-04-02"), 1));
        assertEquals(1, Dates.getNumberOfDaysBetween(Date.valueOf("2024-03-31"), Date.valueOf("2024-04-01")));
        assertEquals(365, Dates.getNumberOfDaysBetween(Date.valueOf("2025-01-01"), Date.valueOf("2024-01-02")));
    }

    @Test
    void months() {
        assertEquals(Date.valueOf("2024-02-01"), Dates.getFirstDayOfMonth(2, 2024));
        assertEquals(Date.valueOf("2024-02-29"), Dates.getLastDayOfMonth(2, 2024));
        assertEquals(Date.valueOf("2023-02-28"), Dates.getLastDayOfMonth(2, 2023));
        // * Normalized to midnight
        assertEquals(Date.valueOf("2024-12-31").getTime(), Dates.getLastDayOfMonth(12, 2024).getTime());
        assertThrows(IllegalArgumentException.class, () -> Dates.getFirstDayOfMonth(13, 2024));
    }

    @Test
    void yearsAndCombinations() {
        assertTrue(Dates.isLeapYear(2000));
        assertFalse(Dates.isLeapYear(1900));
        assertTrue(Dates.isLeapYear(2024));
        assertEquals(Date.valueOf("2023-02-28"), Dates.changeYear(Date.valueOf("2024-02-29"), 2023));
        assertEquals(Date.valueOf("2030-03-05"), Dates.changeYear(Date.valueOf("2024-03-05"), 2030));
        assertEquals(
                Timestamp.valueOf("2024-03-05 13:04:05"),
                Dates.getTimestamp(Date.valueOf("2024-03-05"), Time.valueOf("13:04:05")));
    }

    @Test
    void creationAndIso8601() {
        assertEquals("2024-03-05", Dates.formatIso8601dString(Dates.createDate(2024, 3, 5)));
        assertEquals("13:04:05", Dates.formatIso8601dString(Dates.createTime(13, 4, 5)));
        assertEquals("2024-03-05T13:04:05",
                Dates.formatIso8601dString(Dates.createTimestamp(2024, 3, 5, 13, 4, 5)));
    }

}
