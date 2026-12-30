package org.beanmaker.v2.runtime;

import org.beanmaker.v2.util.Dates;
import org.beanmaker.v2.util.DecimalValue;
import org.beanmaker.v2.util.Money;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

import java.util.Objects;

/**
 * Compares the values of two fields, null-safely. Used by the {@code isContentIdentical()} default method of the
 * generated {@code BeanDataModelBase} interfaces. Two null values are equal.
 */
public final class FieldEquality {

    private FieldEquality() { }

    /**
     * Compares two IDs.
     * @param id1 the first ID.
     * @param id2 the second ID.
     * @return true if the IDs are equal.
     */
    public static boolean areEqual(long id1, long id2) {
        return id1 == id2;
    }

    /**
     * Compares two boolean values.
     * @param field1 the first value, can be null.
     * @param field2 the second value, can be null.
     * @return true if the values are equal.
     */
    public static boolean areEqual(Boolean field1, Boolean field2) {
        return Objects.equals(field1, field2);
    }

    /**
     * Compares two integer values.
     * @param field1 the first value, can be null.
     * @param field2 the second value, can be null.
     * @return true if the values are equal.
     */
    public static boolean areEqual(Integer field1, Integer field2) {
        return Objects.equals(field1, field2);
    }

    /**
     * Compares two long values.
     * @param field1 the first value, can be null.
     * @param field2 the second value, can be null.
     * @return true if the values are equal.
     */
    public static boolean areEqual(Long field1, Long field2) {
        return Objects.equals(field1, field2);
    }

    /**
     * Compares two strings.
     * @param field1 the first value, can be null.
     * @param field2 the second value, can be null.
     * @return true if the values are equal.
     */
    public static boolean areEqual(String field1, String field2) {
        return Objects.equals(field1, field2);
    }

    /**
     * Compares two dates, by their year, month and day only.
     * @param field1 the first value, can be null.
     * @param field2 the second value, can be null.
     * @return true if the dates are the same day.
     */
    public static boolean areEqual(Date field1, Date field2) {
        if (field1 == null || field2 == null)
            return field1 == null && field2 == null;

        return Dates.compare(field1, field2) == 0;
    }

    /**
     * Compares two times, by their hours, minutes and seconds only.
     * @param field1 the first value, can be null.
     * @param field2 the second value, can be null.
     * @return true if the times are equal to the second.
     */
    public static boolean areEqual(Time field1, Time field2) {
        if (field1 == null || field2 == null)
            return field1 == null && field2 == null;

        return Dates.compare(field1, field2) == 0;
    }

    /**
     * Compares two timestamps, including their nanoseconds.
     * @param field1 the first value, can be null.
     * @param field2 the second value, can be null.
     * @return true if the timestamps are equal.
     */
    public static boolean areEqual(Timestamp field1, Timestamp field2) {
        return Objects.equals(field1, field2);
    }

    /**
     * Compares two money values.
     * @param field1 the first value, can be null.
     * @param field2 the second value, can be null.
     * @return true if the values are equal.
     * @deprecated Use {@link #areEqual(DecimalValue, DecimalValue)} instead.
     */
    @Deprecated(since = "2.5")
    public static boolean areEqual(Money field1, Money field2) {
        if (field1 == null || field2 == null)
            return field1 == null && field2 == null;

        return field1.compareTo(field2) == 0;
    }

    /**
     * Compares two decimal values, which must have the same number of decimals.
     * @param field1 the first value, can be null.
     * @param field2 the second value, can be null.
     * @return true if the values are equal.
     * @see DecimalValue#compareTo(DecimalValue)
     */
    public static boolean areEqual(DecimalValue field1, DecimalValue field2) {
        if (field1 == null || field2 == null)
            return field1 == null && field2 == null;

        return field1.compareTo(field2) == 0;
    }

}
