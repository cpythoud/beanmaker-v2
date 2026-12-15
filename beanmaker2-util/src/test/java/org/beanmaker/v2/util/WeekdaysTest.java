package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SuppressWarnings("deprecation")
public class WeekdaysTest {

    @Test
    void testWeekdayCalculation() {
        var wds = new Weekdays(2022);
        assertEquals("2022-08-26", wds.getWeekday(DayOfWeek.FRIDAY, 34).toString());
        assertEquals("2022-11-04", wds.getWeekday(DayOfWeek.FRIDAY, 44).toString());
    }

    @Test
    void testLimitCases() {
        // * Week 1 of 2026 starts in 2025
        var wds = new Weekdays(2026);
        assertEquals(53, wds.getWeekCount());
        assertEquals(LocalDate.of(2025, 12, 29), wds.getWeekday(DayOfWeek.MONDAY, 1));
        assertEquals(LocalDate.of(2027, 1, 3), wds.getWeekday(DayOfWeek.SUNDAY, 53));
        assertEquals(52, new Weekdays(2025).getWeekCount());
        assertThrows(IllegalArgumentException.class, () -> new Weekdays(2025).getWeekday(DayOfWeek.MONDAY, 53));
    }

}
