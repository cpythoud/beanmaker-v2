package org.beanmaker.v2.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * A week of the ISO 8601 week date system: weeks start on Monday, and week 1 of a year is the week that contains
 * the first Thursday of the year (equivalently, January 4). A year has 52 or 53 weeks, and the first or last days
 * of a calendar year can belong to a week of the previous or next week-based year: December 30, 2024 is in week 1
 * of 2025.
 * <p>
 * Instances are immutable. The {@code year} of an IsoWeek is always a week-based year.
 * @see <a href="https://en.wikipedia.org/wiki/ISO_week_date">ISO week date</a>
 */
public final class IsoWeek {

    private final int year;
    private final int week;
    private final LocalDate monday; // * anchor
    private final LocalDate sunday;

    /**
     * Creates an IsoWeek.
     * @param year the week-based year.
     * @param week the week number, between 1 and {@link #getWeekCount(int)}.
     * @throws IllegalArgumentException if the week does not exist in that year.
     */
    public IsoWeek(int year, int week) {
        int maxWeeks = getWeekCount(year);
        if (week < 1 || week > maxWeeks) {
            throw new IllegalArgumentException(
                    "Invalid ISO week " + week + " for ISO year " + year + " (1.." + maxWeeks + ")"
            );
        }
        this.year = year;
        this.week = week;
        this.monday = getMonday(year, week);
        this.sunday = this.monday.with(WeekFields.ISO.dayOfWeek(), 7);
    }

    /**
     * Checks if a week exists in a week-based year.
     * @param year the week-based year.
     * @param week the week number.
     * @return true if week is between 1 and {@link #getWeekCount(int)}, false otherwise.
     */
    public static boolean isValid(int year, int week) {
        int maxWeeks = getWeekCount(year);
        return week >= 1 && week <= maxWeeks;
    }

    /**
     * Returns the number of weeks in a week-based year.
     * @param year the week-based year.
     * @return 52 or 53.
     */
    public static int getWeekCount(int year) {
        // * Dec 28 is always in the last ISO week of its week-based-year
        var dec28 = LocalDate.of(year, 12, 28);
        return dec28.get(WeekFields.ISO.weekOfWeekBasedYear());
    }

    /**
     * Returns the Monday of the week that contains a date.
     * @param date any date.
     * @return {@code date} if it is a Monday, the previous Monday otherwise.
     */
    public static LocalDate getWeekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * Returns the Sunday of the week that contains a date.
     * @param date any date.
     * @return {@code date} if it is a Sunday, the next Sunday otherwise.
     */
    public static LocalDate getWeekEnd(LocalDate date) {
        return date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
    }

    /**
     * Returns the Monday of a week. The week number is not checked: week 0 is the last week of the previous year.
     * @param year the week-based year.
     * @param week the week number.
     * @return the Monday of the week, which can be in the previous calendar year for week 1.
     */
    public static LocalDate getMonday(int year, int week) {
        // * Jan 4 is always in ISO week 1 of its week-based-year
        var base = LocalDate.of(year, 1, 4);
        return base.with(WeekFields.ISO.weekOfWeekBasedYear(), week)
                .with(WeekFields.ISO.dayOfWeek(), 1); // * 1 = Monday
    }

    /**
     * Returns the Sunday of a week. The week number is not checked.
     * @param year the week-based year.
     * @param week the week number.
     * @return the Sunday of the week, which can be in the next calendar year for the last week.
     */
    public static LocalDate getSunday(int year, int week) {
        return getMonday(year, week)
                .with(WeekFields.ISO.dayOfWeek(), 7); // * 7 = Sunday
    }

    /**
     * Returns the current week.
     * @return the week that contains today's date.
     */
    public static IsoWeek getCurrent() {
        return getWeek(LocalDate.now());
    }

    /**
     * Returns the week that contains a date.
     * @param date any date.
     * @return the week that contains {@code date}; its year is the week-based year of the date, which can differ
     * from its calendar year in the first and last days of the year.
     */
    public static IsoWeek getWeek(LocalDate date) {
        return new IsoWeek(
                date.get(WeekFields.ISO.weekBasedYear()),
                date.get(WeekFields.ISO.weekOfWeekBasedYear())
        );
    }

    /**
     * Returns all the weeks of a week-based year.
     * @param year the week-based year.
     * @return a list of the 52 or 53 weeks of the year, in order.
     */
    public static List<IsoWeek> getWeeks(int year) {
        var weeks = new ArrayList<IsoWeek>();
        int maxWeeks = getWeekCount(year);
        for (int week = 1; week <= maxWeeks; week++)
            weeks.add(new IsoWeek(year, week));

        return weeks;
    }

    /**
     * @return the week-based year of this week.
     */
    public int getYear() {
        return year;
    }

    /**
     * @return the number of this week in its week-based year.
     */
    public int getWeek() {
        return week;
    }

    /**
     * @return the first day (Monday) of this week.
     */
    public LocalDate getMonday() {
        return monday;
    }

    /**
     * @return the last day (Sunday) of this week.
     */
    public LocalDate getSunday() {
        return sunday;
    }

    /**
     * Returns a day of this week.
     * @param dayOfWeek the day to return.
     * @return the date of that day in this week.
     */
    public LocalDate getDay(DayOfWeek dayOfWeek) {
        Objects.requireNonNull(dayOfWeek, "dayOfWeek");
        return monday.with(WeekFields.ISO.dayOfWeek(), dayOfWeek.getValue());
    }

    /**
     * @return the seven days of this week, from Monday to Sunday.
     */
    public List<LocalDate> getDays() {
        var days = new ArrayList<LocalDate>(7);
        for (int i = 0; i < 7; i++) {
            days.add(monday.plusDays(i));
        }
        return days;
    }

    /**
     * Checks if a date belongs to this week.
     * @param date to check.
     * @return true if date is between Monday and Sunday of this week, inclusive.
     */
    public boolean contains(LocalDate date) {
        Objects.requireNonNull(date, "date");
        return !date.isBefore(monday) && !date.isAfter(sunday);
    }

    /**
     * @return true if this week ended before today.
     */
    public boolean isInThePast() {
        return sunday.isBefore(LocalDate.now());
    }

    /**
     * @return true if this week contains today's date.
     */
    public boolean isCurrentWeek() {
        var today = LocalDate.now();
        return !today.isBefore(monday) && !today.isAfter(sunday);
    }

    /**
     * @return true if this week starts after today.
     */
    public boolean isInTheFuture() {
        return monday.isAfter(LocalDate.now());
    }

    /**
     * Returns the first and last days of this week, formatted for a locale: {@code "<monday> - <sunday>"}.
     * @param formatStyle the localized date format style to use.
     * @param locale the locale to use.
     * @return the formatted Monday and Sunday of this week, separated by " - ".
     */
    public String print(FormatStyle formatStyle, Locale locale) {
        Objects.requireNonNull(formatStyle, "formatStyle");
        Objects.requireNonNull(locale, "locale");
        var formatter = DateTimeFormatter.ofLocalizedDate(formatStyle).withLocale(locale);
        return formatter.format(monday) + " - " + formatter.format(sunday);
    }

    /**
     * Returns a week relative to this one.
     * @param weeks the number of weeks to add, may be negative.
     * @return the week {@code weeks} weeks after this one (this week if {@code weeks} is 0).
     */
    public IsoWeek plusWeeks(int weeks) {
        if (weeks == 0)
            return this;

        return getWeek(monday.plusWeeks(weeks));
    }

    /**
     * @return the week before this one.
     */
    public IsoWeek getPreviousWeek() {
        return plusWeeks(-1);
    }

    /**
     * @return the week after this one.
     */
    public IsoWeek getNextWeek() {
        return plusWeeks(1);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof IsoWeek other))
            return false;

        return year == other.year && week == other.week;
    }

    @Override
    public int hashCode() {
        return Objects.hash(year, week);
    }

    @Override
    public String toString() {
        return "IsoWeek{year=" + year + ", week=" + week + ", monday=" + monday + ", sunday=" + sunday + '}';
    }

}
