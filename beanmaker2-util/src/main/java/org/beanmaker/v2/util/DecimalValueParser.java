package org.beanmaker.v2.util;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Reads {@link DecimalValue}s from text, such as form input: an optional sign ({@code -} or {@code +}), digits,
 * at most one separator, and digits. The integer or the fractional part can be left out ({@code ".5"},
 * {@code "5."}), but not both. Decorators (such as thousands separators) are removed wherever they are.
 * <p>
 * A parser accepts one or more separators (for example both {@code .} and {@code ,}), and has a default number
 * of decimals (2 unless specified). A value with fewer decimals is padded with zeros. A value with more decimals is
 * rejected, unless the parser is <em>lenient</em>: then it is rounded half up (away from zero).
 * <p>
 * All format errors are reported with a {@link NumberFormatException}. Instances are immutable and thread-safe;
 * create them with {@link #builder()} or the {@code create()} functions.
 * @see DecimalValueFormat
 */
public final class DecimalValueParser {

    /** Parser with a dot separator, 2 decimals, not lenient. */
    public static final DecimalValueParser DOT = DecimalValueParser.create(".");
    /** Parser with a comma separator, 2 decimals, not lenient. */
    public static final DecimalValueParser COMMA = DecimalValueParser.create(",");

    private static final Pattern DIGITS = Pattern.compile("[0-9]+");

    private final int decimals;
    private final List<String> separators;
    private final List<String> decorators;
    private final boolean lenient;

    private DecimalValueParser(int decimals, List<String> separators, List<String> decorators, boolean lenient) {
        this.decimals = decimals;
        this.separators = separators;
        this.decorators = decorators;
        this.lenient = lenient;
    }

    /**
     * @return a new Builder, to configure a parser.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a parser with one separator, 2 decimals, not lenient.
     * @param separator between the integer and fractional parts.
     * @return the parser.
     */
    public static DecimalValueParser create(String separator) {
        return builder().addSeparator(separator).build();
    }

    /**
     * Creates a parser with one separator, not lenient.
     * @param separator between the integer and fractional parts.
     * @param decimals default number of decimals, at least 1.
     * @return the parser.
     */
    public static DecimalValueParser create(String separator, int decimals) {
        return builder().addSeparator(separator).decimals(decimals).build();
    }

    /**
     * Creates a parser with one separator and 2 decimals.
     * @param separator between the integer and fractional parts.
     * @param lenient if true, values with too many decimals are rounded instead of rejected.
     * @return the parser.
     */
    public static DecimalValueParser create(String separator, boolean lenient) {
        return builder().addSeparator(separator).lenient(lenient).build();
    }

    /**
     * Creates a parser with one separator.
     * @param separator between the integer and fractional parts.
     * @param decimals default number of decimals, at least 1.
     * @param lenient if true, values with too many decimals are rounded instead of rejected.
     * @return the parser.
     */
    public static DecimalValueParser create(String separator, int decimals, boolean lenient) {
        return builder().addSeparator(separator).decimals(decimals).lenient(lenient).build();
    }

    /**
     * Returns a parser identical to another one except for the number of decimals.
     * @param parser the parser to copy.
     * @param decimals default number of decimals, at least 1.
     * @return {@code parser} itself if it already has that number of decimals, a new parser otherwise.
     */
    public static DecimalValueParser from(DecimalValueParser parser, int decimals) {
        Objects.requireNonNull(parser, "source parser must not be null");
        if (parser.decimals == decimals)
            return parser;

        return createFromOtherParser(parser, decimals, parser.lenient);
    }

    /**
     * Returns a parser identical to another one except for leniency.
     * @param parser the parser to copy.
     * @param lenient if true, values with too many decimals are rounded instead of rejected.
     * @return {@code parser} itself if it already has that leniency, a new parser otherwise.
     */
    public static DecimalValueParser from(DecimalValueParser parser, boolean lenient) {
        Objects.requireNonNull(parser, "source parser must not be null");
        if (parser.lenient == lenient)
            return parser;

        return createFromOtherParser(parser, parser.decimals, lenient);
    }

    /**
     * Returns a parser identical to another one except for the number of decimals and leniency.
     * @param parser the parser to copy.
     * @param decimals default number of decimals, at least 1.
     * @param lenient if true, values with too many decimals are rounded instead of rejected.
     * @return {@code parser} itself if it already has these settings, a new parser otherwise.
     */
    public static DecimalValueParser from(DecimalValueParser parser, int decimals, boolean lenient) {
        Objects.requireNonNull(parser, "source parser must not be null");
        if (parser.decimals == decimals && parser.lenient == lenient)
            return parser;

        return createFromOtherParser(parser, decimals, lenient);
    }

    private static DecimalValueParser createFromOtherParser(DecimalValueParser parser, int decimals, boolean lenient) {
        checkDecimals(decimals);

        return new DecimalValueParser(decimals, parser.separators, parser.decorators, lenient);
    }

    private static void checkDecimals(int decimals) {
        if (decimals <= 0)
            throw new IllegalArgumentException("Decimals must be positive");
        if (decimals > DecimalValue.MAX_DECIMALS)
            throw new IllegalArgumentException("Decimals must be at most " + DecimalValue.MAX_DECIMALS);
    }

    /**
     * Parses a value with the settings of this parser.
     * @param value to parse.
     * @return the parsed value.
     * @throws NumberFormatException if the value is empty or not correctly formatted.
     */
    public DecimalValue parse(String value) {
        return parse(value, decimals, lenient);
    }

    /**
     * Parses a value with a specific number of decimals.
     * @param value to parse.
     * @param decimals number of decimals of the result, between 0 and {@link DecimalValue#MAX_DECIMALS}.
     * @return the parsed value.
     * @throws NumberFormatException if the value is empty or not correctly formatted.
     * @throws IllegalArgumentException if decimals is out of range.
     */
    public DecimalValue parse(String value, int decimals) {
        return parse(value, decimals, lenient);
    }

    /**
     * Parses a value with a specific leniency.
     * @param value to parse.
     * @param lenient if true, values with too many decimals are rounded instead of rejected.
     * @return the parsed value.
     * @throws NumberFormatException if the value is empty or not correctly formatted.
     */
    public DecimalValue parse(String value, boolean lenient) {
        return parse(value, decimals, lenient);
    }

    /**
     * Parses a value with a specific number of decimals and leniency.
     * @param value to parse.
     * @param decimals number of decimals of the result, between 0 and {@link DecimalValue#MAX_DECIMALS}.
     * @param lenient if true, values with too many decimals are rounded instead of rejected.
     * @return the parsed value.
     * @throws NumberFormatException if the value is empty or not correctly formatted.
     * @throws IllegalArgumentException if decimals is out of range.
     */
    public DecimalValue parse(String value, int decimals, boolean lenient) {
        Objects.requireNonNull(value);
        if (decimals < 0 || decimals > DecimalValue.MAX_DECIMALS)
            throw new IllegalArgumentException("Decimals must be between 0 and " + DecimalValue.MAX_DECIMALS);
        if (Strings.isEmpty(value))
            throw new NumberFormatException("String value must not be empty");

        String selectedSeparator = separators.iterator().next();
        int separatorCount = 0;
        for (String separator : separators) {
            int count = getSeparatorCount(value, separator);
            if (count > 0)
                selectedSeparator = separator;
            separatorCount += count;
        }
        if (separatorCount > 1) {
            throw new NumberFormatException(
                    "Too many separators (" + String.join(", ", separators) + ") in value: " + value);
        }

        return parse(value, decimals, selectedSeparator, lenient);
    }

    private DecimalValue parse(String value, int decimals, String separator, boolean lenient) {
        if (hasTooManySeparators(value,  separator))
            throw new NumberFormatException("Too many separators (" + separator + ") in value: " + value);

        boolean negative = false;
        String noSignValue;
        if (value.startsWith("-")) {
            negative = true;
            noSignValue = value.substring(1);
        } else if (value.startsWith("+")) {
            noSignValue = value.substring(1);
        } else {
            noSignValue = value;
        }

        String decoratorLessValue = noSignValue;
        for (String decorator : decorators) {
            if (decorator != null && !decorator.isEmpty())
                decoratorLessValue = decoratorLessValue.replace(decorator, "");
        }

        String integerDigits;
        String fractionalPart;
        int separatorIndex = decoratorLessValue.indexOf(separator);
        if (separatorIndex == -1) {
            integerDigits = decoratorLessValue;
            fractionalPart = "";
        } else {
            integerDigits = decoratorLessValue.substring(0, separatorIndex);
            fractionalPart = decoratorLessValue.substring(separatorIndex + separator.length());
        }
        if (integerDigits.isEmpty() && fractionalPart.isEmpty())
            throw new NumberFormatException("No digits in value: " + value);

        long integerPart = 0;
        if (!integerDigits.isEmpty()) {
            if (!DIGITS.matcher(integerDigits).matches())
                throw new NumberFormatException("Integer part must only contain digits: " + value);
            integerPart = Long.parseLong(integerDigits);
        }

        long fractionPart = calcActualFractionPart(fractionalPart, decimals, lenient);
        if (lenient) {
            if (isOversized(fractionPart, decimals)) {
                fractionPart = 0;
                integerPart++;
            }
        }

        // ! Only once both parts are final: "-0.50" must stay negative, "-0.001" rounded to 2 decimals must not.
        if (integerPart == 0 && fractionPart == 0)
            negative = false;  // * We do not want a negative zero

        return new DecimalValue(
                integerPart,
                fractionPart,
                decimals,
                negative
        );
    }

    private static boolean hasTooManySeparators(String value, String separator) {
        return getSeparatorCount(value, separator) > 1;
    }

    private static int getSeparatorCount(String value, String separator) {
        int count = 0, from = 0;
        while ((from = value.indexOf(separator, from)) != -1) {
            count++;
            from += separator.length();
        }
        return count;
    }

    private long calcActualFractionPart(String fractionalPart, int decimals, boolean lenient) {
        if  (Strings.isEmpty(fractionalPart) || fractionalPart.matches("0+"))
            return 0;

        if (!fractionalPart.matches("[0-9]+"))
            throw new NumberFormatException("Fraction part must only contain digits: " + fractionalPart);

        if (fractionalPart.length() == decimals)
            return Long.parseLong(fractionalPart);
        else if (!lenient && fractionalPart.length() > decimals)
            throw new NumberFormatException(
                "You specified " + decimals + " decimals. Fraction part "  + fractionalPart + " is too large");

        if (fractionalPart.length() < decimals)
            return zeroPadDigits(fractionalPart, decimals);

        return roundFraction(fractionalPart, decimals);
    }

    private long zeroPadDigits(String fractionPart, int decimals) {
        return Long.parseLong(fractionPart + "0".repeat(decimals - fractionPart.length()));
    }

    private long roundFraction(String fractionPart, int decimals) {
        long value = decimals == 0 ? 0 : Long.parseLong(fractionPart.substring(0, decimals));
        // * Half up (away from zero): only the first dropped digit matters.
        if (Character.digit(fractionPart.charAt(decimals), 10) >= 5)
            ++value;
        return value;
    }

    // * Rounding .995 to 2 decimals gives 100, which does not fit: it is carried to the integer part.
    private static boolean isOversized(long fractionPart, int decimals) {
        return fractionPart > 0 && Long.toString(fractionPart).length() > decimals;
    }

    /**
     * Configures and creates a {@link DecimalValueParser}. By default: 2 decimals, no decorator, not lenient; at
     * least one separator must be added.
     */
    public static class Builder {
        private int decimals = 2;
        private final Set<String> separators = new LinkedHashSet<>();
        private final Set<String> decorators = new LinkedHashSet<>();
        private boolean lenient = false;

        private Builder() { }

        /**
         * Sets the default number of decimals.
         * @param decimals at least 1.
         * @return this Builder.
         */
        public Builder decimals(int decimals) {
            checkDecimals(decimals);

            this.decimals = decimals;
            return this;
        }

        /**
         * Adds an accepted separator between the integer and fractional parts.
         * @param separator not empty.
         * @return this Builder.
         */
        public Builder addSeparator(String separator) {
            Objects.requireNonNull(separator, "separator must not be null");
            if (separator.isEmpty())
                throw new IllegalArgumentException("Separators must not be empty");

            separators.add(separator);
            return this;
        }

        /**
         * Adds accepted separators between the integer and fractional parts.
         * @param separators not empty.
         * @return this Builder.
         */
        public Builder addSeparators(Collection<String> separators) {
            for (String separator : separators)
                addSeparator(separator);

            return this;
        }

        /**
         * Adds accepted separators between the integer and fractional parts.
         * @param separators not empty.
         * @return this Builder.
         */
        public Builder addSeparators(String... separators) {
            return addSeparators(Arrays.asList(separators));
        }

        /**
         * Adds a decorator, a String that is ignored wherever it appears (such as a thousands separator).
         * @param decorator not empty, and not a separator.
         * @return this Builder.
         */
        public Builder addDecorator(String decorator) {
            Objects.requireNonNull(decorator, "decorator must not be null");
            if (decorator.isEmpty())
                throw new IllegalArgumentException("Decorators must not be empty");

            decorators.add(decorator);
            return this;
        }

        /**
         * Adds decorators.
         * @param decorators not empty, and not separators.
         * @return this Builder.
         */
        public Builder addDecorators(Collection<String> decorators) {
            for (String decorator : decorators)
                addDecorator(decorator);

            return this;
        }

        /**
         * Adds decorators.
         * @param decorators not empty, and not separators.
         * @return this Builder.
         */
        public Builder addDecorators(String... decorators) {
            return addDecorators(Arrays.asList(decorators));
        }

        /**
         * Sets leniency.
         * @param lenient if true, values with too many decimals are rounded instead of rejected.
         * @return this Builder.
         */
        public Builder lenient(boolean lenient) {
            this.lenient = lenient;
            return this;
        }

        /**
         * Creates the parser.
         * @return the parser.
         * @throws IllegalStateException if no separator was added, or a separator is also a decorator.
         */
        public DecimalValueParser build() {
            if (separators.isEmpty())
                throw new IllegalStateException("At least one separator must be provided");

            for (var separator : separators) {
                if (decorators.contains(separator)) {
                    throw new IllegalStateException(
                            "Separator also present in decorators: [" + separator + "], not allowed");
                }
            }

            return new DecimalValueParser(
                    decimals,
                    List.copyOf(separators),
                    List.copyOf(decorators),
                    lenient
            );
        }
    }

}
