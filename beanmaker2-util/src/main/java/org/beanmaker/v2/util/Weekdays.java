package org.beanmaker.v2.util;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Days of the weeks of an ISO 8601 week-based year.
 * @deprecated Use {@link IsoWeek}: {@code IsoWeek.getWeekCount(year)} replaces {@link #getWeekCount()} and
 * {@code new IsoWeek(year, week).getDay(weekday)} replaces {@link #getWeekday(DayOfWeek, int)}.
 */
@Deprecated(since = "2.5")
public class Weekdays {

    private final int year;
    private final int weekCount;

    /**
     * Creates a Weekdays for a week-based year.
     * @param year the week-based year.
     */
    public Weekdays(int year) {
        this.year = year;
        weekCount = IsoWeek.getWeekCount(year);
    }

    /**
     * @return the number of weeks (52 or 53) in the year.
     */
    public int getWeekCount() {
        return weekCount;
    }

    /**
     * Returns a day of a week of the year.
     * @param weekday the day of the week.
     * @param week the week number, between 1 and {@link #getWeekCount()}.
     * @return the date of that day; it can belong to the previous calendar year in week 1, or to the next calendar
     * year in the last week.
     * @throws IllegalArgumentException if the week does not exist in the year.
     */
    public LocalDate getWeekday(DayOfWeek weekday, int week) {
        if (week < 1 || week > weekCount)
            throw new IllegalArgumentException("For year " + year + " week must be comprised between 1 and " + weekCount);

        return new IsoWeek(year, week).getDay(weekday);
    }

}
