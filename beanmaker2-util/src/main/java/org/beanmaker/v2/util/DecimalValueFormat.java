package org.beanmaker.v2.util;

import java.util.Objects;
import java.util.Optional;

/**
 * Formats {@link DecimalValue}s as text: an optional minus sign, the integer part (optionally with a decorator
 * between groups of three digits, such as the apostrophe in {@code 1'234.50}), the separator, and exactly as
 * many decimals as the value has. Instances are immutable and thread-safe.
 * @see DecimalValueParser
 */
public final class DecimalValueFormat {

    /** Dot separator, no decorator: {@code 1234.50}. */
    public static final DecimalValueFormat DOT = new DecimalValueFormat(".");
    /** Comma separator, no decorator: {@code 1234,50}. */
    public static final DecimalValueFormat COMMA = new DecimalValueFormat(",");

    private final String separator;
    private final String decorator;

    /**
     * Creates a format without decorator.
     * @param separator between the integer and fractional parts; must not be empty.
     */
    public DecimalValueFormat(String separator) {
        this(separator, null);
    }

    /**
     * Creates a format.
     * @param separator between the integer and fractional parts; must not be empty.
     * @param decorator between groups of three digits in the integer part, or {@code null} (or empty) for none;
     *                  must differ from the separator.
     * @throws IllegalArgumentException if the separator is empty or equal to the decorator.
     */
    public DecimalValueFormat(String separator, String decorator) {
        Objects.requireNonNull(separator, "separator cannot be null");
        if (separator.isEmpty())
            throw new IllegalArgumentException("separator cannot be empty");
        if (separator.equals(decorator))
            throw new IllegalArgumentException("separator and decorator cannot be identical: " + separator);

        this.separator = separator;
        if (decorator == null || decorator.isEmpty())
            this.decorator = null;
        else
            this.decorator = decorator;
    }

    /**
     * @return the separator between the integer and fractional parts.
     */
    public String getSeparator() {
        return separator;
    }

    /**
     * @return the decorator between groups of three digits, if any.
     */
    public Optional<String> getDecorator() {
        return Optional.ofNullable(decorator);
    }

    /**
     * Formats a value with all its decimals: 1.5 with 2 decimals is {@code 1.50}.
     * @param value to format.
     * @return the formatted value.
     */
    public String format(DecimalValue value) {
        if (value.getDecimals() == 0)
            return getSign(value) + formatIntegerPart(value);

        return getSign(value) + formatIntegerPart(value) + separator + formatFractionalPart(value);
    }

    private String getSign(DecimalValue value) {
        return value.isNegative() ? "-" : "";
    }

    private String formatIntegerPart(DecimalValue value) {
        String digits = Long.toString(value.getIntegerPart());

        if (decorator == null)
            return digits;

        // * The first group has 1 to 3 digits, the following ones exactly 3.
        int firstGroupLength = digits.length() % 3 == 0 ? 3 : digits.length() % 3;
        var buf = new StringBuilder(digits.substring(0, firstGroupLength));
        for (int i = firstGroupLength; i < digits.length(); i += 3)
            buf.append(decorator).append(digits, i, i + 3);

        return buf.toString();
    }

    private String formatFractionalPart(DecimalValue value) {
        String digits = Long.toString(value.getFractionalPart());

        if (digits.length() == value.getDecimals())
            return digits;

        return "0".repeat(Math.max(0, value.getDecimals() - digits.length())) + digits;
    }

    /**
     * Formats a value without the trailing zeros of its fractional part, and without the separator if no
     * decimal is left: 1.50 is {@code 1.5}, 2.00 is {@code 2}.
     * @param value to format.
     * @return the formatted value.
     */
    public String scrapeTrailingZeros(DecimalValue value) {
        String integerPart = getSign(value) + formatIntegerPart(value);
        if (value.getDecimals() == 0)
            return integerPart;

        String fractionalPart = formatFractionalPart(value);
        int end = fractionalPart.length();
        while (end > 0 && fractionalPart.charAt(end - 1) == '0')
            end--;

        if (end == 0)
            return integerPart;

        return integerPart + separator + fractionalPart.substring(0, end);
    }

}
