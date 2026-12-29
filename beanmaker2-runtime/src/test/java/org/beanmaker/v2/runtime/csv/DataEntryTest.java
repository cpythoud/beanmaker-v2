package org.beanmaker.v2.runtime.csv;

import org.beanmaker.v2.util.DecimalValueParser;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests how the values of a CSV record are read: missing columns, empty values, valid and invalid values.
 */
class DataEntryTest {

    private static final long LINE_NUMBER = 7;
    private static final long LARGE_NUMBER = 5_000_000_000L;
    private static final List<String> EMPTY_HEADERS = List.of("empty", "blank", "null");

    private final DataEntry dataEntry = createDataEntry();

    private static DataEntry createDataEntry() {
        var data = new HashMap<String, String>();
        data.put("empty", "");
        data.put("blank", "  ");
        data.put("null", null);
        data.put("text", "abc");
        data.put("number", "12");
        data.put("large", Long.toString(LARGE_NUMBER));
        data.put("decimal", "1.25");
        data.put("boolean", "yes");
        return new DataEntry(LINE_NUMBER, data);
    }

    private Object getBoolean(String header) {
        return dataEntry.getBooleanValue(header, DataValidator.getDefaultBooleanValues(), false);
    }

    private Object getDecimal(String header) {
        return dataEntry.getDecimalValue(header, DecimalValueParser.DOT);
    }

    private List<Function<String, Object>> getNullableAccessors() {
        return List.of(
                dataEntry::getStringValue,
                dataEntry::getLongValue,
                dataEntry::getIntegerValue,
                this::getBoolean,
                this::getDecimal
        );
    }

    private List<Function<String, Object>> getPrimitiveAccessors() {
        return List.of(dataEntry::getBeanId, dataEntry::getItemOrder);
    }

    private static void assertFails(Function<String, Object> accessor, String header) {
        var exception = assertThrows(IllegalArgumentException.class, () -> accessor.apply(header));
        assertTrue(exception.getMessage().contains("@line #" + LINE_NUMBER), exception.getMessage());
    }

    @Test
    void missingColumnIsAnError() {
        for (var accessor: getNullableAccessors())
            assertFails(accessor, "missing");
        for (var accessor: getPrimitiveAccessors())
            assertFails(accessor, "missing");
    }

    @Test
    void emptyValueIsNull() {
        for (var accessor: getNullableAccessors())
            for (String header: EMPTY_HEADERS)
                assertNull(accessor.apply(header));
    }

    @Test
    void emptyIdOrItemOrderIsZero() {
        for (var accessor: getPrimitiveAccessors())
            for (String header: EMPTY_HEADERS)
                assertEquals(0L, accessor.apply(header));
    }

    @Test
    void validValues() {
        assertEquals("abc", dataEntry.getStringValue("text"));
        assertEquals(12, dataEntry.getIntegerValue("number"));
        assertEquals(LARGE_NUMBER, dataEntry.getLongValue("large"));
        assertEquals(12L, dataEntry.getBeanId("number"));
        assertEquals(12L, dataEntry.getItemOrder("number"));
        assertEquals(true, getBoolean("boolean"));
        assertEquals(DecimalValueParser.DOT.parse("1.25"), getDecimal("decimal"));
    }

    @Test
    void invalidValueIsAnError() {
        assertFails(dataEntry::getLongValue, "text");
        assertFails(dataEntry::getIntegerValue, "text");
        assertFails(dataEntry::getIntegerValue, "large");
        assertFails(dataEntry::getBeanId, "text");
        assertFails(dataEntry::getItemOrder, "text");
        assertFails(this::getBoolean, "text");
        assertFails(this::getDecimal, "text");
    }

}
