package org.beanmaker.v2.util;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import java.util.regex.Pattern;

/**
 * Validates and parses durations typed in forms, made of days, hours and minutes, each followed by its symbol, in
 * that order: with the symbols {@code "d"}, {@code "h"} and {@code "m"}, {@code "1d 2h 30m"}, {@code "2h"},
 * {@code "1d30m"} and {@code "2h30"} are valid. Each part is optional, but at least one must be present. The
 * minute symbol can be left out after the hours (or alone: {@code "45"} is 45 minutes). White space is ignored.
 * Each number has at most 9 digits.
 * @see DurationData
 */
public class SimpleInputDurationFormat {

    // * At most 9 digits, so that every validated number can be parsed as an int.
    private static final Pattern DIGITS = Pattern.compile("[0-9]{1,9}");

    private final String daySymbol;
    private final String hourSymbol;
    private final String minuteSymbol;

    /**
     * Creates a duration format.
     * @param daySymbol the symbol that follows the number of days, such as {@code "d"}; must not be empty.
     * @param hourSymbol the symbol that follows the number of hours, such as {@code "h"}; must not be empty.
     * @param minuteSymbol the symbol that follows the number of minutes, such as {@code "m"}; must not be empty.
     * @throws IllegalArgumentException if a symbol is empty.
     */
    public SimpleInputDurationFormat(String daySymbol, String hourSymbol, String minuteSymbol) {
        if (daySymbol.isEmpty() || hourSymbol.isEmpty() || minuteSymbol.isEmpty())
            throw new IllegalArgumentException("Symbols cannot be empty");

        this.daySymbol = daySymbol;
        this.hourSymbol = hourSymbol;
        this.minuteSymbol = minuteSymbol;
    }

    /**
     * @return the symbol that follows the number of days.
     */
    public String getDaySymbol() {
        return daySymbol;
    }

    /**
     * @return the symbol that follows the number of hours.
     */
    public String getHourSymbol() {
        return hourSymbol;
    }

    /**
     * @return the symbol that follows the number of minutes.
     */
    public String getMinuteSymbol() {
        return minuteSymbol;
    }

    /**
     * Validates a duration.
     * @param duration to be validated.
     * @return true if the duration is valid according to this format, false otherwise.
     */
    public boolean validate(String duration) {
        return validateAndParse(duration).ok();
    }

    private record ValidationResults(boolean ok, List<String> results) { }
    private record DigitsAndOffset(String digits, int offset) { }

    private ValidationResults validateAndParse(String durationParameter) {
        String duration = Strings.removeWhiteSpace(durationParameter);
        List<String> results = new ArrayList<>();

        int offset = 0;

        DigitsAndOffset dayDigitsAndOffset =
                getDigitsAndOffset(duration, offset, daySymbol, false);
        if (dayDigitsAndOffset.digits() == null)
            return returnFalse();
        results.add(dayDigitsAndOffset.digits());
        offset = dayDigitsAndOffset.offset();

        DigitsAndOffset hourDigitsAndOffset =
                getDigitsAndOffset(duration, offset, hourSymbol, false);
        if (hourDigitsAndOffset.digits() == null)
            return returnFalse();
        results.add(hourDigitsAndOffset.digits());
        offset = hourDigitsAndOffset.offset();

        DigitsAndOffset minuteDigitsAndOffset =
                getDigitsAndOffset(duration, offset, minuteSymbol, true);
        if (minuteDigitsAndOffset.digits() == null)
            return returnFalse();
        results.add(minuteDigitsAndOffset.digits());
        offset = minuteDigitsAndOffset.offset();

        if (offset != duration.length())
            return returnFalse();

        for (String result: results)
            if (!Strings.isEmpty(result))
                return new ValidationResults(true, results);

        return returnFalse();
    }

    private DigitsAndOffset getDigitsAndOffset(
            String duration,
            int offset,
            String symbol,
            boolean symbolOptional)
    {
        int pos = duration.indexOf(symbol, offset);
        if (pos != -1) {
            if (pos == offset)
                return new DigitsAndOffset(null, offset);
            String digits = duration.substring(offset, pos);
            if (checkDigits(digits))
                return new DigitsAndOffset(digits, pos + symbol.length());

            return new DigitsAndOffset(null, offset);
        }

        if (symbolOptional) {
            String digits = duration.substring(offset);
            if (checkDigits(digits))
                return new DigitsAndOffset(digits, duration.length());
        }

        return new DigitsAndOffset("", offset);
    }

    private ValidationResults returnFalse() {
        return new ValidationResults(false, Collections.emptyList());
    }

    private boolean checkDigits(String digits) {
        return DIGITS.matcher(digits).matches();
    }

    /**
     * Parses a duration. The parts are not normalized: {@code "90m"} gives 0 hours and 90 minutes.
     * @param duration to be parsed.
     * @return the parsed duration.
     * @throws IllegalArgumentException if the duration is not valid according to this format.
     */
    public DurationData parse(String duration) {
        ValidationResults parsedData = validateAndParse(duration);
        if (!parsedData.ok())
            throw new IllegalArgumentException("Illegal duration format: " + duration);

        String dayStr = parsedData.results().get(0);
        String hourStr = parsedData.results().get(1);
        String minuteStr = parsedData.results().get(2);

        int days;
        if (Strings.isEmpty(dayStr))
            days = 0;
        else
            days = Integer.parseInt(dayStr);

        int hours;
        if (Strings.isEmpty(hourStr))
            hours = 0;
        else
            hours = Integer.parseInt(hourStr);

        int minutes;
        if (Strings.isEmpty(minuteStr))
            minutes = 0;
        else
            minutes = Integer.parseInt(minuteStr);

        return new DurationData(days, hours, minutes);
    }

}
