package org.beanmaker.v2.util;

/**
 * A duration in days, hours and minutes, as entered in forms and parsed by {@link SimpleInputDurationFormat}.
 * Instances are immutable. The parts are not normalized by {@link #DurationData(int, int, int)}: 90 minutes stay
 * 90 minutes; use {@link #DurationData(int)} with {@link #getTotalMinutes()} to normalize.
 */
public class DurationData {

    private final int days;
    private final int hours;
    private final int minutes;

    /**
     * Creates a duration from its parts, which are kept as they are.
     * @param days number of days.
     * @param hours number of hours.
     * @param minutes number of minutes.
     */
    public DurationData(int days, int hours, int minutes) {
        this.days = days;
        this.hours = hours;
        this.minutes = minutes;
    }

    /**
     * Creates a normalized duration from a number of minutes: 1500 minutes are 1 day, 1 hour and 0 minutes.
     * @param minutes total number of minutes, normally non-negative.
     */
    public DurationData(int minutes) {
        days = minutes / 1440;
        hours = (minutes % 1440) / 60;
        this.minutes = minutes % 60;
    }

    /**
     * @return the number of days.
     */
    public int getDays() {
        return days;
    }

    /**
     * @return the number of hours.
     */
    public int getHours() {
        return hours;
    }

    /**
     * @return the number of minutes.
     */
    public int getMinutes() {
        return minutes;
    }

    /**
     * @return the total duration in minutes.
     */
    public int getTotalMinutes() {
        return 1440 * days + 60 * hours + minutes;
    }

    /**
     * Formats the duration. Parts that are 0 are left out, and the parts are separated by a space:
     * {@code "1d 2h 30m"}, {@code "1d 30m"}, {@code "2h"}.
     * @param daySymbol to append to the number of days.
     * @param hourSymbol to append to the number of hours.
     * @param minuteSymbol to append to the number of minutes.
     * @param skipMinuteSymbol if true and the duration has hours, the minutes are appended to the hours without
     *                         a space nor a symbol: {@code "2h30"}.
     * @return the formatted duration, or an empty String for a zero duration.
     */
    public String format(
            String daySymbol,
            String hourSymbol,
            String minuteSymbol,
            boolean skipMinuteSymbol)
    {
        return format(daySymbol, hourSymbol, minuteSymbol, skipMinuteSymbol, false);
    }

    /**
     * Formats the duration. Parts that are 0 are left out, and the parts are separated by a space:
     * {@code "1d 2h 30m"}, {@code "1d 30m"}, {@code "2h"}.
     * @param daySymbol to append to the number of days.
     * @param hourSymbol to append to the number of hours.
     * @param minuteSymbol to append to the number of minutes.
     * @param skipMinuteSymbol if true and the duration has hours, the minutes are appended to the hours without
     *                         a space nor a symbol: {@code "2h30"}.
     * @param showZero if true, a zero duration is formatted as {@code "0"} followed by the minute symbol instead
     *                 of an empty String.
     * @return the formatted duration.
     */
    public String format(
            String daySymbol,
            String hourSymbol,
            String minuteSymbol,
            boolean skipMinuteSymbol,
            boolean showZero)
    {
        var buf = new StringBuilder();

        if (days > 0)
            buf.append(days).append(daySymbol);

        if (hours > 0) {
            if (!buf.isEmpty())
                buf.append(" ");
            buf.append(hours).append(hourSymbol);
        }

        if (minutes > 0) {
            if (hours > 0 && skipMinuteSymbol)
                buf.append(minutes);
            else {
                if (!buf.isEmpty())
                    buf.append(" ");
                buf.append(minutes).append(minuteSymbol);
            }
        }

        if (showZero && buf.isEmpty())
            return "0" + minuteSymbol;

        return buf.toString();
    }

    /**
     * Formats the duration with the symbols of a {@link SimpleInputDurationFormat}.
     * @param simpleInputDurationFormat providing the symbols.
     * @param skipMinuteSymbol see {@link #format(String, String, String, boolean)}.
     * @return the formatted duration, or an empty String for a zero duration.
     */
    public String format(SimpleInputDurationFormat simpleInputDurationFormat, boolean skipMinuteSymbol) {
        return format(simpleInputDurationFormat, skipMinuteSymbol, false);
    }

    /**
     * Formats the duration with the symbols of a {@link SimpleInputDurationFormat}.
     * @param simpleInputDurationFormat providing the symbols.
     * @param skipMinuteSymbol see {@link #format(String, String, String, boolean, boolean)}.
     * @param showZero see {@link #format(String, String, String, boolean, boolean)}.
     * @return the formatted duration.
     */
    public String format(
            SimpleInputDurationFormat simpleInputDurationFormat,
            boolean skipMinuteSymbol,
            boolean showZero)
    {
        return format(
                simpleInputDurationFormat.getDaySymbol(),
                simpleInputDurationFormat.getHourSymbol(),
                simpleInputDurationFormat.getMinuteSymbol(),
                skipMinuteSymbol,
                showZero);
    }

}
