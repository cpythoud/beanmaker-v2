package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IsoWeekTest {

    @Test
    void weekCount() {
        assertEquals(53, IsoWeek.getWeekCount(2020));
        assertEquals(52, IsoWeek.getWeekCount(2024));
        assertEquals(53, IsoWeek.getWeekCount(2026));
        assertTrue(IsoWeek.isValid(2026, 53));
        assertFalse(IsoWeek.isValid(2024, 53));
        assertThrows(IllegalArgumentException.class, () -> new IsoWeek(2024, 53));
        assertThrows(IllegalArgumentException.class, () -> new IsoWeek(2024, 0));
        assertEquals(53, IsoWeek.getWeeks(2026).size());
    }

    @Test
    void weekLimits() {
        var week = new IsoWeek(2026, 1);
        assertEquals(LocalDate.of(2025, 12, 29), week.getMonday());
        assertEquals(LocalDate.of(2026, 1, 4), week.getSunday());
        assertEquals(LocalDate.of(2026, 1, 2), week.getDay(DayOfWeek.FRIDAY));
        assertEquals(7, week.getDays().size());
        assertTrue(week.contains(LocalDate.of(2025, 12, 29)));
        assertFalse(week.contains(LocalDate.of(2026, 1, 5)));
        assertEquals(LocalDate.of(2027, 1, 3), IsoWeek.getSunday(2026, 53));
    }

    @Test
    void getWeekUsesWeekBasedYear() {
        assertEquals(new IsoWeek(2025, 1), IsoWeek.getWeek(LocalDate.of(2024, 12, 30)));
        assertEquals(new IsoWeek(2026, 53), IsoWeek.getWeek(LocalDate.of(2027, 1, 1)));
        assertEquals(new IsoWeek(2024, 34), IsoWeek.getWeek(LocalDate.of(2024, 8, 21)));
    }

    @Test
    void navigation() {
        assertEquals(new IsoWeek(2027, 1), new IsoWeek(2026, 53).getNextWeek());
        assertEquals(new IsoWeek(2026, 53), new IsoWeek(2027, 1).getPreviousWeek());
        assertEquals(new IsoWeek(2025, 1), new IsoWeek(2024, 50).plusWeeks(3));
        var week = new IsoWeek(2024, 10);
        assertEquals(week, week.plusWeeks(0));
        assertEquals(week.hashCode(), new IsoWeek(2024, 10).hashCode());
    }

    @Test
    void weekStartAndEnd() {
        assertEquals(LocalDate.of(2024, 12, 30), IsoWeek.getWeekStart(LocalDate.of(2025, 1, 1)));
        assertEquals(LocalDate.of(2025, 1, 5), IsoWeek.getWeekEnd(LocalDate.of(2025, 1, 1)));
        assertEquals(LocalDate.of(2025, 1, 5), IsoWeek.getWeekEnd(LocalDate.of(2025, 1, 5)));
    }

}
