package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.util.DecimalValue;
import org.beanmaker.v2.util.Money;
import org.beanmaker.v2.util.MoneyFormat;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

/**
 * Functions that read the first column of all the rows of a result set into a list, for use as the result
 * processor of a query, for example {@code dbAccess.processQuery(query, ListOf::longs)}.
 * The list keeps the order of the rows.
 */
public final class ListOf {

    private ListOf() { }

    /**
     * Reads the first column of all the rows as booleans, with {@code ResultSet.getBoolean()}; SQL NULL values are read
     * as false.
     * @param rs the result set.
     * @return the list.
     * @throws SQLException if the result set cannot be read.
     */
    public static List<Boolean> booleans(ResultSet rs) throws SQLException {
        List<Boolean> list = new ArrayList<>();

        while (rs.next())
            list.add(rs.getBoolean(1));

        return list;
    }

    /**
     * Reads the first column of all the rows as ints, with {@code ResultSet.getInt()}; SQL NULL values are read as 0.
     * @param rs the result set.
     * @return the list.
     * @throws SQLException if the result set cannot be read.
     */
    public static List<Integer> integers(ResultSet rs) throws SQLException {
        List<Integer> list = new ArrayList<>();

        while (rs.next())
            list.add(rs.getInt(1));

        return list;
    }

    /**
     * Reads the first column of all the rows as longs, with {@code ResultSet.getLong()}; SQL NULL values are read as 0.
     * @param rs the result set.
     * @return the list.
     * @throws SQLException if the result set cannot be read.
     */
    public static List<Long> longs(ResultSet rs) throws SQLException {
        List<Long> list = new ArrayList<>();

        while (rs.next())
            list.add(rs.getLong(1));

        return list;
    }

    /**
     * Reads the first column of all the rows as strings, with {@code ResultSet.getString()}; SQL NULL values are read
     * as null.
     * @param rs the result set.
     * @return the list.
     * @throws SQLException if the result set cannot be read.
     */
    public static List<String> strings(ResultSet rs) throws SQLException {
        List<String> list = new ArrayList<>();

        while (rs.next())
            list.add(rs.getString(1));

        return list;
    }

    /**
     * Reads the first column of all the rows as dates, with {@code ResultSet.getDate()}; SQL NULL values are read as
     * null.
     * @param rs the result set.
     * @return the list.
     * @throws SQLException if the result set cannot be read.
     */
    public static List<Date> dates(ResultSet rs) throws SQLException {
        List<Date> list = new ArrayList<>();

        while (rs.next())
            list.add(rs.getDate(1));

        return list;
    }

    /**
     * Reads the first column of all the rows as times, with {@code ResultSet.getTime()}; SQL NULL values are read as
     * null.
     * @param rs the result set.
     * @return the list.
     * @throws SQLException if the result set cannot be read.
     */
    public static List<Time> times(ResultSet rs) throws SQLException {
        List<Time> list = new ArrayList<>();

        while (rs.next())
            list.add(rs.getTime(1));

        return list;
    }

    /**
     * Reads the first column of all the rows as timestamps, with {@code ResultSet.getTimestamp()}; SQL NULL values are
     * read as null.
     * @param rs the result set.
     * @return the list.
     * @throws SQLException if the result set cannot be read.
     */
    public static List<Timestamp> timestamps(ResultSet rs) throws SQLException {
        List<Timestamp> list = new ArrayList<>();

        while (rs.next())
            list.add(rs.getTimestamp(1));

        return list;
    }

    /**
     * Reads the first column of all the rows as money amounts in cents, in the default format.
     * @param rs the result set.
     * @return the list.
     * @throws SQLException if the result set cannot be read.
     * @deprecated Use {@link #decimalValues(ResultSet, int)} instead.
     */
    @Deprecated(since = "2.5")
    public static List<Money> monies(ResultSet rs) throws SQLException {
        return monies(rs, MoneyFormat.DEFAULT_FORMAT);
    }

    /**
     * Reads the first column of all the rows as money amounts in cents.
     * @param rs the result set.
     * @param moneyFormat the format of the amounts.
     * @return the list.
     * @throws SQLException if the result set cannot be read.
     * @deprecated Use {@link #decimalValues(ResultSet, int)} instead.
     */
    @Deprecated(since = "2.5")
    public static List<Money> monies(ResultSet rs, MoneyFormat moneyFormat) throws SQLException {
        List<Money> list = new ArrayList<>();

        while (rs.next())
            list.add(new Money(rs.getLong(1), moneyFormat));

        return list;
    }

    /**
     * Reads the first column of all the rows as decimal values stored as integers of their smallest unit (for
     * example, cents).
     * @param rs the result set.
     * @param decimals the number of decimals.
     * @return the list.
     * @throws SQLException if the result set cannot be read.
     */
    public static List<DecimalValue> decimalValues(ResultSet rs, int decimals) throws SQLException {
        List<DecimalValue> list = new ArrayList<>();

        while (rs.next())
            list.add(DecimalValue.from(rs.getLong(1), decimals));

        return list;
    }

}
