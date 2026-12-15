package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DecimalValueTest {

    private static final DecimalValueParser STANDARD_PARSER = DecimalValueParser.create(".");
    private static final DecimalValueParser COMMA_SPACE_PARSER =
            DecimalValueParser.builder().addSeparator(",").addDecorator(" ").decimals(3).build();
    private static final DecimalValueParser LENIENT_PARSER =
            DecimalValueParser.builder().addSeparator(".").decimals(3).lenient(true).build();
    
    private static final DecimalValueFormat COMMA_APOSTROPHY = new DecimalValueFormat(",", "'");

    @Test
    public void testBasicParsing() {
        DecimalValue decimalValue = STANDARD_PARSER.parse("123.456", 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123456, decimalValue.toInt());
        assertEquals(123456, decimalValue.toLong());
        assertEquals("123.456", decimalValue.toBigDecimal().toString());
        assertEquals("123.456", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123,456", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123,456", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123.456", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123,456", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123,456", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = DecimalValue.from(123456, 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(123456L, 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(new BigDecimal("123.456"), 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());
    }

    @Test
    public void testParseLargeNumber() {
        DecimalValue decimalValue = COMMA_SPACE_PARSER.parse("634 412 123,456");
        assertEquals(634412123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        var ex = assertThrows(NumberFormatException.class, decimalValue::toInt);
        assertEquals("DecimalValue cannot be converted to int", ex.getMessage());
        assertEquals(634412123456L, decimalValue.toLong());
        assertEquals("634412123.456", decimalValue.toBigDecimal().toString());
        assertEquals("634412123.456", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("634412123,456", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("634'412'123,456", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("634412123.456", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("634412123,456", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("634'412'123,456", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        // * DecimalValue.from(int) cannot be used here

        decimalValue = DecimalValue.from(634412123456L, 3);
        assertEquals(634412123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(new BigDecimal("634412123.456"), 3);
        assertEquals(634412123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        DecimalValueParser parser = DecimalValueParser.builder()
                .addSeparator(",")
                .addDecorator(" ")
                .addDecorator("'")
                .decimals(3)
                .build();
        decimalValue = parser.parse("634 412 123,456");
        assertEquals(634412123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        parser = DecimalValueParser.builder()
                .addSeparator(".")
                .addSeparator(",")
                .addDecorator(" ")
                .decimals(3)
                .build();
        decimalValue = parser.parse("634 412 123,456");
        assertEquals(634412123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        parser = DecimalValueParser.builder()
                .addSeparators(List.of(".", ","))
                .addDecorators(List.of(" ", "'"))
                .decimals(3)
                .build();
        decimalValue = parser.parse("634 412 123,456");
        assertEquals(634412123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        parser = DecimalValueParser.builder()
                .addSeparators(List.of(".", ","))
                .decimals(3)
                .build();
        decimalValue = parser.parse("634412123.456");
        assertEquals(634412123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());
    }

    @Test
    public void testParseMediumNumber() {
        DecimalValue decimalValue = COMMA_SPACE_PARSER.parse("54 321,789");
        assertEquals(54321, decimalValue.getIntegerPart());
        assertEquals(789, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(54321789, decimalValue.toInt());
        assertEquals(54321789, decimalValue.toLong());
        assertEquals("54321.789", decimalValue.toBigDecimal().toString());
        assertEquals("54321.789", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("54321,789", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("54'321,789", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("54321.789", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("54321,789", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("54'321,789", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = DecimalValue.from(54321789, 3);
        assertEquals(54321, decimalValue.getIntegerPart());
        assertEquals(789, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(54321789L, 3);
        assertEquals(54321, decimalValue.getIntegerPart());
        assertEquals(789, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(new BigDecimal("54321.789"), 3);
        assertEquals(54321, decimalValue.getIntegerPart());
        assertEquals(789, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());
    }

    @Test
    public void testParseNegativeNumber() {
        DecimalValue decimalValue = STANDARD_PARSER.parse("-123.456", 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());

        assertEquals(-123456, decimalValue.toInt());
        assertEquals(-123456, decimalValue.toLong());
        assertEquals("-123.456", decimalValue.toBigDecimal().toString());
        assertEquals("-123.456", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("-123,456", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("-123,456", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("-123.456", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("-123,456", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("-123,456", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = DecimalValue.from(-123456, 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());

        decimalValue = DecimalValue.from(-123456L, 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());

        decimalValue = DecimalValue.from(new BigDecimal("-123.456"), 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());
    }

    @Test
    public void testParseZero() {
        DecimalValue decimalValue = STANDARD_PARSER.parse("0", 3);
        assertEquals(0, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(0, decimalValue.toInt());
        assertEquals(0, decimalValue.toLong());
        assertEquals("0.000", decimalValue.toBigDecimal().toString());
        assertEquals("0.000", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("0,000", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("0,000", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("0", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("0", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("0", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = DecimalValue.from(0, 3);
        assertEquals(0, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(0L, 3);
        assertEquals(0, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(new BigDecimal("0"), 3);
        assertEquals(0, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(BigDecimal.ZERO, 3);
        assertEquals(0, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());
    }

    @Test
    public void testParseNegativeZero() {
        DecimalValue decimalValue = STANDARD_PARSER.parse("-0", 3);
        assertEquals(0, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(0, decimalValue.toInt());
        assertEquals(0, decimalValue.toLong());
        assertEquals("0.000", decimalValue.toBigDecimal().toString());
        assertEquals("0.000", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("0,000", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("0,000", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("0", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("0", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("0", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = DecimalValue.from(-0, 3);
        assertEquals(0, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(-0L, 3);
        assertEquals(0, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(new BigDecimal("-0"), 3);
        assertEquals(0, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());
    }

    @Test
    public void testParseFewDecimals() {
        DecimalValue decimalValue = STANDARD_PARSER.parse("123.45", 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(450, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123450, decimalValue.toInt());
        assertEquals(123450, decimalValue.toLong());
        assertEquals("123.450", decimalValue.toBigDecimal().toString());
        assertEquals("123.450", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123,450", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123,450", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123.45", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123,45", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123,45", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = DecimalValue.from(123450, 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(450, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(123450L, 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(450, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(new BigDecimal("123.45"), 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(450, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123450, decimalValue.toInt());
        assertEquals(123450, decimalValue.toLong());
        assertEquals("123.450", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123,450", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123,450", COMMA_APOSTROPHY.format(decimalValue));
    }

    @Test
    public void testParseTooManyDecimals() {
        var ex = assertThrows(IllegalArgumentException.class, () -> STANDARD_PARSER.parse("123.456789", 3));
        assertEquals("You specified 3 decimals. Fraction part 456789 is too large", ex.getMessage());

        DecimalValue decimalValue = LENIENT_PARSER.parse("123.456789", 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(457, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123457, decimalValue.toInt());
        assertEquals(123457, decimalValue.toLong());
        assertEquals("123.457", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123,457", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123,457", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123.457", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123,457", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123,457", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = DecimalValue.from(new BigDecimal("123.456789"), 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(457, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());
    }

    @Test
    public void testParseNoDecimals() {
        DecimalValue decimalValue = STANDARD_PARSER.parse("123", 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123000, decimalValue.toInt());
        assertEquals(123000, decimalValue.toLong());
        assertEquals("123.000", decimalValue.toBigDecimal().toString());
        assertEquals("123.000", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123,000", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123,000", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = DecimalValue.from(123000, 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(123000L, 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(new BigDecimal("123"), 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());
    }

    @Test
    public void testParseNoDecimalsAndNoneRequired() {
        DecimalValue decimalValue = STANDARD_PARSER.parse("123", 0);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(0, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123, decimalValue.toInt());
        assertEquals(123, decimalValue.toLong());
        assertEquals("123", decimalValue.toBigDecimal().toString());
        assertEquals("123", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = DecimalValue.from(123, 0);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(0, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(123L, 0);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(0, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(new BigDecimal("123"), 0);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(0, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());
    }

    @Test
    public void testParseDecimalsWhenZeroExpected() {
        var ex = assertThrows(IllegalArgumentException.class, () -> STANDARD_PARSER.parse("123.456789", 0));
        assertEquals("You specified 0 decimals. Fraction part 456789 is too large", ex.getMessage());
        ex = assertThrows(IllegalArgumentException.class, () -> STANDARD_PARSER.parse("123.1", 0));
        assertEquals("You specified 0 decimals. Fraction part 1 is too large", ex.getMessage());

        DecimalValue decimalValue = STANDARD_PARSER.parse("123.0", 0);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(0, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123, decimalValue.toInt());
        assertEquals(123, decimalValue.toLong());
        assertEquals("123", decimalValue.toBigDecimal().toString());
        assertEquals("123", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = STANDARD_PARSER.parse("123.000", 0);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(0, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123, decimalValue.toInt());
        assertEquals(123, decimalValue.toLong());
        assertEquals("123", decimalValue.toBigDecimal().toString());
        assertEquals("123", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = STANDARD_PARSER.parse("123.000000", 0);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(0, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123, decimalValue.toInt());
        assertEquals(123, decimalValue.toLong());
        assertEquals("123", decimalValue.toBigDecimal().toString());
        assertEquals("123", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));
    }

    @Test
    public void testBadParsers() {
        var ex = assertThrows(IllegalStateException.class, () -> DecimalValueParser.builder().build());
        assertEquals("At least one separator must be provided", ex.getMessage());

        ex = assertThrows(IllegalStateException.class, () ->
                DecimalValueParser.builder()
                        .addSeparators(List.of(".", ","))
                        .addDecorators(List.of(" ", "'", ","))
                        .build()
        );
        assertEquals("Separator also present in decorators: [,], not allowed", ex.getMessage());
    }

    @Test
    public void testLenientParsingLimitCases() {
        DecimalValueParser twoDecimalParser =
                DecimalValueParser.builder()
                        .decimals(2)
                        .addSeparators(".", ",")
                        .addDecorator(" ")
                        .lenient(true)
                        .build();

        DecimalValue decimalValue = twoDecimalParser.parse("123.456");
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(46, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("123.455");
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(46, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("123.454");
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(45, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("123.5555555");
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(56, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("12.3879");
        assertEquals(12, decimalValue.getIntegerPart());
        assertEquals(39, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("173.9968");
        assertEquals(174, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("107.996");
        assertEquals(108, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("-123.456");
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(46, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("-123.455");
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(46, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("-123.454");
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(45, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("-123.5555555");
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(56, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("-12.3879");
        assertEquals(12, decimalValue.getIntegerPart());
        assertEquals(39, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("-173.9968");
        assertEquals(174, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());

        decimalValue = twoDecimalParser.parse("-107.996");
        assertEquals(108, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(2, decimalValue.getDecimals());
        assertTrue(decimalValue.isNegative());
    }

    @Test
    public void testZeroDecimalsFirstParsing() {
        DecimalValue decimalValue = STANDARD_PARSER.parse("123.006", 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(6, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123006, decimalValue.toInt());
        assertEquals(123006, decimalValue.toLong());
        assertEquals("123.006", decimalValue.toBigDecimal().toString());
        assertEquals("123.006", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123,006", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123,006", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123.006", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123,006", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123,006", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = DecimalValue.from(123006, 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(6, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(123006L, 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(6, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = DecimalValue.from(new BigDecimal("123.006"), 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(6, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        decimalValue = STANDARD_PARSER.parse("123.000854", 3, true);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(1, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123001, decimalValue.toInt());
        assertEquals(123001, decimalValue.toLong());
        assertEquals("123.001", decimalValue.toBigDecimal().toString());
        assertEquals("123.001", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123,001", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123,001", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123.001", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123,001", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123,001", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));

        decimalValue = STANDARD_PARSER.parse("123.000454", 3, true);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(0, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        assertEquals(123000, decimalValue.toInt());
        assertEquals(123000, decimalValue.toLong());
        assertEquals("123.000", decimalValue.toBigDecimal().toString());
        assertEquals("123.000", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals("123,000", DecimalValueFormat.COMMA.format(decimalValue));
        assertEquals("123,000", COMMA_APOSTROPHY.format(decimalValue));
        assertEquals("123", DecimalValueFormat.DOT.scrapeTrailingZeros(decimalValue));
        assertEquals("123", DecimalValueFormat.COMMA.scrapeTrailingZeros(decimalValue));
        assertEquals("123", COMMA_APOSTROPHY.scrapeTrailingZeros(decimalValue));
    }

    @Test
    public void testComparisonAndEquality() {
        DecimalValue decimalValue = STANDARD_PARSER.parse("123.456", 3);
        assertEquals(123, decimalValue.getIntegerPart());
        assertEquals(456, decimalValue.getFractionalPart());
        assertEquals(3, decimalValue.getDecimals());
        assertFalse(decimalValue.isNegative());

        DecimalValue decimalValue2 = decimalValue;
        assertEquals(decimalValue, decimalValue2);
        assertEquals(0, decimalValue.compareTo(decimalValue2));
        DecimalValue decimalValue3 = COMMA_SPACE_PARSER.parse("123,456", 3);
        assertEquals(decimalValue, decimalValue3);
        assertEquals(0, decimalValue.compareTo(decimalValue3));

        DecimalValue dv1 = STANDARD_PARSER.parse("12.45", 2);
        DecimalValue dv2 = STANDARD_PARSER.parse("-72", 2);
        DecimalValue dv3 = STANDARD_PARSER.parse("23.56", 2);
        assertNotEquals(dv1, dv2);
        assertNotEquals(dv1, dv3);
        assertNotEquals(dv2, dv3);
        assertNotEquals(dv1.hashCode(), dv2.hashCode());
        assertNotEquals(dv1.hashCode(), dv3.hashCode());
        assertNotEquals(dv2.hashCode(), dv3.hashCode());
        assertTrue(dv1.compareTo(dv2) > 0);
        assertTrue(dv1.compareTo(dv3) < 0);
        assertTrue(dv2.compareTo(dv1) < 0);
        assertTrue(dv2.compareTo(dv3) < 0);
        assertTrue(dv3.compareTo(dv1) > 0);
        assertTrue(dv3.compareTo(dv2) > 0);
        assertTrue(dv1.compareNumerically(dv2) > 0);
        assertTrue(dv1.compareNumerically(dv3) < 0);
        assertTrue(dv2.compareNumerically(dv1) < 0);
        assertTrue(dv2.compareNumerically(dv3) < 0);
        assertTrue(dv3.compareNumerically(dv1) > 0);
        assertTrue(dv3.compareNumerically(dv2) > 0);

        DecimalValue dv4 = STANDARD_PARSER.parse("17.875", 3);
        var ex = assertThrows(IllegalArgumentException.class, () -> dv4.compareTo(dv1));
        assertEquals(
                "Cannot compare DecimalValue instances with different decimal precision: 3 vs 2",
                ex.getMessage()
        );
        assertTrue(dv4.compareNumerically(dv1) > 0);
        assertTrue(dv4.compareNumerically(dv2) > 0);
        assertTrue(dv4.compareNumerically(dv3) < 0);

        DecimalValue dv5 = STANDARD_PARSER.parse("17.875", 5);
        ex = assertThrows(IllegalArgumentException.class, () -> dv4.compareTo(dv5));
        assertEquals(
                "Cannot compare DecimalValue instances with different decimal precision: 3 vs 5",
                ex.getMessage()
        );
        assertEquals(0, dv4.compareNumerically(dv5));
    }

    @Test
    public void testParseNegativeBelowOne() {
        DecimalValue decimalValue = STANDARD_PARSER.parse("-0.50");
        assertTrue(decimalValue.isNegative());
        assertEquals(-50, decimalValue.toLong());
        assertEquals("-0.50", DecimalValueFormat.DOT.format(decimalValue));

        decimalValue = STANDARD_PARSER.parse("-.5");
        assertEquals(-50, decimalValue.toLong());

        DecimalValueParser lenientParser = DecimalValueParser.create(".", 2, true);
        assertEquals(-100, lenientParser.parse("-0.995").toLong());

        decimalValue = lenientParser.parse("-0.001");
        assertEquals(0, decimalValue.toLong());
        assertFalse(decimalValue.isNegative());
    }

    @Test
    public void testLenientRoundingHalfUp() {
        DecimalValueParser lenientParser = DecimalValueParser.create(".", 2, true);
        assertEquals(124, lenientParser.parse("1.235").toLong());
        assertEquals(124, lenientParser.parse("1.2350").toLong());
        assertEquals(124, lenientParser.parse("1.2351").toLong());
        assertEquals(124, lenientParser.parse("1.2356").toLong());
        assertEquals(123, lenientParser.parse("1.2349").toLong());
        assertEquals(-124, lenientParser.parse("-1.2350").toLong());
    }

    @Test
    public void testParseInvalidFraction() {
        assertThrows(NumberFormatException.class, () -> STANDARD_PARSER.parse("1.2x"));
        assertThrows(NumberFormatException.class, () -> DecimalValueParser.create(".", 2, true).parse("1.234x"));
    }

    @Test
    @SuppressWarnings("deprecation")
    public void testReplacementOfConvertMoneyAmountToCents() {
        assertEquals(
                Strings.convertMoneyAmountToCents("2.55", 2, "."),
                DecimalValueParser.create(".", 2).parse("2.55").toInt());
        assertEquals(
                Strings.convertMoneyAmountToCents("2,55", 2, ","),
                DecimalValueParser.create(",", 2).parse("2,55").toInt());
        assertEquals(
                Strings.convertMoneyAmountToCents("6.4", 2, "."),
                DecimalValueParser.create(".", 2).parse("6.4").toInt());
        assertEquals(
                Strings.convertMoneyAmountToCents("1", 2, "."),
                DecimalValueParser.create(".", 2).parse("1").toInt());
        assertEquals(
                Strings.convertMoneyAmountToCents("8.15", 3, "."),
                DecimalValueParser.create(".", 3).parse("8.15").toInt());
        assertEquals(
                Strings.convertMoneyAmountToCents("-0.50", 2, "."),
                DecimalValueParser.create(".", 2).parse("-0.50").toInt());
    }

    @Test
    public void testMultiCharacterSeparatorAndDecorator() {
        var parser = DecimalValueParser.builder().addSeparator("::").addDecorator("&nbsp;").build();
        DecimalValue decimalValue = parser.parse("1&nbsp;234::56");
        assertEquals(1234, decimalValue.getIntegerPart());
        assertEquals(56, decimalValue.getFractionalPart());

        var format = new DecimalValueFormat("::", "&nbsp;");
        assertEquals("1&nbsp;234::56", format.format(decimalValue));
        assertEquals("1&nbsp;234::56", format.scrapeTrailingZeros(decimalValue));
        assertEquals("123&nbsp;456&nbsp;789::00", format.format(DecimalValue.from(12345678900L, 2)));
        assertEquals("123&nbsp;456&nbsp;789", format.scrapeTrailingZeros(DecimalValue.from(12345678900L, 2)));
        assertEquals("1'234'567,00", COMMA_APOSTROPHY.format(DecimalValue.from(123456700, 2)));
        assertThrows(IllegalArgumentException.class, () -> new DecimalValueFormat(".", "."));
    }

    @Test
    public void testNoNegativeZero() {
        DecimalValue decimalValue = DecimalValue.from(new BigDecimal("-0.001"), 2);
        assertFalse(decimalValue.isNegative());
        assertEquals("0.00", DecimalValueFormat.DOT.format(decimalValue));
        assertEquals(DecimalValue.from(0, 2), decimalValue);
        assertFalse(new DecimalValue(0, 0, 2, true).isNegative());
        assertEquals(0, new DecimalValue(0, 0, 2, true).compareTo(DecimalValue.from(0, 2)));
    }

    @Test
    public void testFormatErrorsAreNumberFormatExceptions() {
        assertThrows(NumberFormatException.class, () -> STANDARD_PARSER.parse(""));
        assertThrows(NumberFormatException.class, () -> STANDARD_PARSER.parse("1.2.3"));
        assertThrows(NumberFormatException.class, () -> STANDARD_PARSER.parse("."));
        assertThrows(NumberFormatException.class, () -> STANDARD_PARSER.parse("--1"));
        assertThrows(NumberFormatException.class, () -> STANDARD_PARSER.parse("-+1"));
        assertThrows(NumberFormatException.class, () -> STANDARD_PARSER.parse("1a.00"));
        assertThrows(NumberFormatException.class,
                () -> DecimalValueParser.builder().addSeparators(".", ",").build().parse("1.000,00"));
    }

    @Test
    public void testLenientCarryUsesRequestedDecimals() {
        // * The parser has 3 decimals by default; the carry must be computed with the requested 2.
        assertEquals("1.10", DecimalValueFormat.DOT.format(LENIENT_PARSER.parse("1.0995", 2)));
        assertEquals("2.00", DecimalValueFormat.DOT.format(LENIENT_PARSER.parse("1.995", 2)));
        assertEquals("124", DecimalValueFormat.DOT.format(LENIENT_PARSER.parse("123.5", 0)));
        assertEquals("123", DecimalValueFormat.DOT.format(LENIENT_PARSER.parse("123.4", 0)));
    }

    @Test
    public void testLimits() {
        assertThrows(IllegalArgumentException.class, () -> DecimalValue.from(1, DecimalValue.MAX_DECIMALS + 1));
        assertThrows(IllegalArgumentException.class, () -> STANDARD_PARSER.parse("1", -1));
        assertThrows(ArithmeticException.class, () -> new DecimalValue(Long.MAX_VALUE, 0, 2, false).toLong());
        assertThrows(ArithmeticException.class, () -> DecimalValue.from(Long.MIN_VALUE, 2));
        assertEquals(Long.MAX_VALUE, DecimalValue.from(Long.MAX_VALUE, 2).toLong());
    }

}
