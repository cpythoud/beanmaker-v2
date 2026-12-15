package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DurationTest {

    private static final SimpleInputDurationFormat FORMAT = new SimpleInputDurationFormat("d", "h", "m");

    @Test
    void durationData() {
        var duration = new DurationData(1500);
        assertEquals(1, duration.getDays());
        assertEquals(1, duration.getHours());
        assertEquals(0, duration.getMinutes());
        assertEquals(1500, duration.getTotalMinutes());
        assertEquals(90, new DurationData(0, 0, 90).getTotalMinutes());
    }

    @Test
    void format() {
        assertEquals("1d 2h 30m", new DurationData(1, 2, 30).format(FORMAT, false));
        assertEquals("1d 2h30", new DurationData(1, 2, 30).format(FORMAT, true));
        assertEquals("1d 30m", new DurationData(1, 0, 30).format(FORMAT, false));
        assertEquals("1d 30m", new DurationData(1, 0, 30).format(FORMAT, true));
        assertEquals("2h", new DurationData(0, 2, 0).format(FORMAT, false));
        assertEquals("45m", new DurationData(45).format(FORMAT, false));
        assertEquals("", new DurationData(0).format(FORMAT, false));
        assertEquals("0m", new DurationData(0).format(FORMAT, false, true));
    }

    @Test
    void validation() {
        assertTrue(FORMAT.validate("1d 2h 30m"));
        assertTrue(FORMAT.validate("1d30m"));
        assertTrue(FORMAT.validate("2h30"));
        assertTrue(FORMAT.validate("2h"));
        assertTrue(FORMAT.validate("45"));
        assertFalse(FORMAT.validate(""));
        assertFalse(FORMAT.validate("2h1d"));
        assertFalse(FORMAT.validate("d"));
        assertFalse(FORMAT.validate("1x"));
        assertFalse(FORMAT.validate("1234567890m"));
        assertThrows(IllegalArgumentException.class, () -> new SimpleInputDurationFormat("d", "", "m"));
    }

    @Test
    void parse() {
        var duration = FORMAT.parse("1d 2h 30m");
        assertEquals(1, duration.getDays());
        assertEquals(2, duration.getHours());
        assertEquals(30, duration.getMinutes());
        assertEquals(150, FORMAT.parse("2h30").getTotalMinutes());
        assertEquals(90, FORMAT.parse("90m").getMinutes());
        assertThrows(IllegalArgumentException.class, () -> FORMAT.parse("1234567890m"));
    }

    @Test
    void multiCharacterSymbols() {
        var format = new SimpleInputDurationFormat("j", "h", "min");
        assertTrue(format.validate("1j 2h 30min"));
        assertEquals(30, format.parse("30min").getMinutes());
        assertFalse(format.validate("30minh"));
    }

}
