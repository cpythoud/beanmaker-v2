package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StringsTest {

    @Test
    void isEmpty() {
        assertTrue(Strings.isEmpty(null));
        assertTrue(Strings.isEmpty(""));
        assertTrue(Strings.isEmpty(" \t\r\n"));
        assertFalse(Strings.isEmpty(" a "));
        // * Unlike String.isBlank(), the non-breaking space is not white space
        assertFalse(Strings.isEmpty(" "));
    }

    @Test
    void capitalization() {
        assertEquals("Abc", Strings.capitalize("abc"));
        assertEquals("aBC", Strings.uncapitalize("ABC"));
        assertEquals("", Strings.capitalize(""));
        assertEquals("", Strings.uncapitalize(""));
    }

    @Test
    void camelize() {
        assertEquals("SomeKindOfString", Strings.camelize("some_kind_of_string"));
        assertEquals("SomeString", Strings.camelize("SOME_STRING"));
        assertEquals("Id", Strings.camelize("id"));
        assertThrows(IllegalArgumentException.class, () -> Strings.camelize("_id"));
        assertThrows(IllegalArgumentException.class, () -> Strings.camelize("id_"));
        assertThrows(IllegalArgumentException.class, () -> Strings.camelize("a__b"));
        assertThrows(IllegalArgumentException.class, () -> Strings.camelize("a-b"));
    }

    @Test
    void uncamelize() {
        assertEquals("some_kind_of_string", Strings.uncamelize("someKindOfString"));
        assertEquals("some_kind_of_string", Strings.uncamelize("SomeKindOfString"));
        assertEquals("a_b_c", Strings.uncamelize("ABC"));
        assertThrows(IllegalArgumentException.class, () -> Strings.uncamelize("some_string"));
    }

    @Test
    void numericConversions() {
        assertEquals(42, Strings.getIntVal("42"));
        assertEquals(-42, Strings.getIntVal("-42"));
        assertEquals(0, Strings.getIntVal(null));
        assertEquals(0, Strings.getIntVal(""));
        assertEquals(0, Strings.getIntVal(" 42"));
        assertEquals(0, Strings.getIntVal("4.2"));
        assertEquals(0, Strings.getIntVal("3000000000"));

        assertEquals(3_000_000_000L, Strings.getLongVal("3000000000"));
        assertEquals(0, Strings.getLongVal(null));
        assertEquals(0, Strings.getLongVal("abc"));

        assertEquals(1.5f, Strings.getFloatVal("1.5"));
        assertEquals(0.0f, Strings.getFloatVal(null));
        assertEquals(2.5d, Strings.getDoubleVal("2.5"));
        assertEquals(0.0d, Strings.getDoubleVal(null));
        assertEquals(0.0d, Strings.getDoubleVal("abc"));
    }

    @Test
    void occurrenceCount() {
        assertEquals(2, Strings.occurrenceCount("a.b.c", "."));
        assertEquals(2, Strings.occurrenceCount("aaa", "aa"));
        assertEquals(0, Strings.occurrenceCount("abc", "d"));
        assertThrows(IllegalArgumentException.class, () -> Strings.occurrenceCount("abc", ""));
    }

    @Test
    void replaceMany() {
        var replacements = new LinkedHashMap<String, String>();
        replacements.put("a", "b");
        replacements.put("b", "c");
        assertEquals("cc", Strings.replaceMany("ab", replacements));
        assertEquals("x-1", Strings.regexReplaceMany("x1", Map.of("(\\d)", "-$1")));
    }

    @Test
    void quote() {
        assertEquals("\"a\\\"b\"", Strings.quote("a\"b", '"', '"'));
        assertEquals("[a\\]b]", Strings.quote("a]b", '[', ']'));
        // * A supplementary character must be copied once
        assertEquals("\"😀\"", Strings.quote("😀", '"', '"'));
        assertThrows(NullPointerException.class, () -> Strings.quote(null, '"', '"'));
        assertEquals("\"abc\"", Strings.quickQuote("abc"));
        assertEquals("<abc>", Strings.quickQuote("abc", "<", ">"));
    }

    @Test
    void zeroFill() {
        assertEquals("007", Strings.zeroFill(7, 3));
        assertEquals("999", Strings.zeroFill(999, 3));
        assertEquals("000", Strings.zeroFill(0, 3));
        assertEquals("00", Strings.zeroFill(2));
        assertEquals("999999999999999999", Strings.zeroFill(999_999_999_999_999_999L, 18));
        assertThrows(IllegalArgumentException.class, () -> Strings.zeroFill(1000, 3));
        assertThrows(IllegalArgumentException.class, () -> Strings.zeroFill(-1, 3));
        assertThrows(IllegalArgumentException.class, () -> Strings.zeroFill(1, 1));
        assertThrows(IllegalArgumentException.class, () -> Strings.zeroFill(1, 19));
        assertThrows(IllegalArgumentException.class, () -> Strings.zeroFill(19));
    }

    @Test
    void removals() {
        assertEquals("abc", Strings.removeWhiteSpace(" a \tb\nc "));
        assertEquals("Creme brulee", Strings.removeAccents("Crème brûlée"));
        assertEquals("abc", Strings.putOnOneLine("a\nb\r\nc"));
        assertEquals("abc", Strings.putOnOneLineNoTabs("a\tb\rc"));
    }

    @Test
    void replaceWithParameters() {
        assertEquals(
                "Hello World, 3 times, ${unknown}",
                Strings.replaceWithParameters(
                        "Hello ${name}, ${count} times, ${unknown}",
                        Map.of("name", "World", "count", 3)));
    }

    @Test
    void getShortenedText() {
        assertEquals("short", Strings.getShortenedText("short", 10));
        assertEquals("0123456789", Strings.getShortenedText("0123456789", 10));
        assertEquals("one two ...", Strings.getShortenedText("one two three", 10));
        // * The word ending exactly at maxLength is kept
        assertEquals("one twothr ...", Strings.getShortenedText("one twothr four", 10));
        assertEquals("0123456789 ...", Strings.getShortenedText("0123456789abc", 10));
        assertThrows(IllegalArgumentException.class, () -> Strings.getShortenedText("text", 9));
    }

    @Test
    void splitIntoLines() {
        assertEquals(
                List.of("one two", "three four", "five", "new", "paragraph"),
                Strings.splitIntoLines("one two three four five\nnew paragraph", 10));
        // * A word ending exactly at maxLength fits on the line
        assertEquals(List.of("0123456789", "abc"), Strings.splitIntoLines("0123456789 abc", 10));
        assertThrows(IllegalStateException.class, () -> Strings.splitIntoLines("0123456789a b", 10));
        assertThrows(IllegalArgumentException.class, () -> Strings.splitIntoLines("text", 9));
    }

    @Test
    void rightPad() {
        assertEquals("ab   ", Strings.rightPad("ab", 5));
        assertEquals("abcdef", Strings.rightPad("abcdef", 5));
    }

    @Test
    void replaceUnknownChars() {
        assertEquals("ab_c_", Strings.replaceUnknownChars("ab-c!", "abc"));
        assertThrows(IllegalArgumentException.class, () -> Strings.replaceUnknownChars(null, "abc"));
    }

    @Test
    void jsonPrettyPrint() {
        String pretty = Strings.jsonPrettyPrint("{\"a\":1,\"b\":[true]}");
        assertTrue(pretty.lines().count() > 1);
        assertEquals("{\"a\":1,\"b\":[true]}", Strings.removeWhiteSpace(pretty));
    }

    @Test
    @SuppressWarnings("deprecation")
    void deprecatedWrappers() {
        assertEquals("a-b", Strings.replace("a.b", ".", "-"));
        assertEquals("a-b", Strings.regexReplace("a1b", "\\d", "-"));
        assertEquals("ababab", Strings.repeatString("ab", 3));
        assertEquals("a, b", Strings.concatWithSeparator(", ", "a", "b"));
        assertEquals("", Strings.concatWithSeparator(", ", List.of()));
        assertEquals(List.of("1", "2"), Strings.asListOfStrings(List.of(1, 2)));
        assertEquals(List.of("a", "😀", "b"), Strings.toLetterList("a😀b"));
        assertThrows(IllegalArgumentException.class, () -> Strings.getFromResourceFile("/no-such-resource"));
    }

}
