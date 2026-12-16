package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.util.DecimalValue;
import org.beanmaker.v2.util.Money;
import org.beanmaker.v2.util.MoneyFormat;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;

import java.util.HashSet;
import java.util.Set;

/**
 * Functions that read the first column of all the rows of a result set into a set, for use as the result
 * processor of a query, for example {@code dbAccess.processQuery(query, SetOf::longs)}.
 * Duplicates are removed; the order of the rows is lost.
 */
public final class SetOf {

    private SetOf() { }

    /**
     * Reads the first column of all the rows as booleans, with {@code ResultSet.getBoolean()}; SQL NULL values are read
     * as false.
     * @param rs the result set.
     * @return the set.
     * @throws SQLException if the result set cannot be read.
     */
    public static Set<Boolean> booleans(ResultSet rs) throws SQLException {
        Set<Boolean> set = new HashSet<>();

        while (rs.next())
            set.add(rs.getBoolean(1));

        return set;
    }

    /**
     * Reads the first column of all the rows as ints, with {@code ResultSet.getInt()}; SQL NULL values are read as 0.
     * @param rs the result set.
     * @return the set.
     * @throws SQLException if the result set cannot be read.
     */
    public static Set<Integer> integers(ResultSet rs) throws SQLException {
        Set<Integer> set = new HashSet<>();

        while (rs.next())
            set.add(rs.getInt(1));

        return set;
    }

    /**
     * Reads the first column of all the rows as longs, with {@code ResultSet.getLong()}; SQL NULL values are read as 0.
     * @param rs the result set.
     * @return the set.
     * @throws SQLException if the result set cannot be read.
     */
    public static Set<Long> longs(ResultSet rs) throws SQLException {
        Set<Long> set = new HashSet<>();

        while (rs.next())
            set.add(rs.getLong(1));

        return set;
    }

    /**
     * Reads the first column of all the rows as strings, with {@code ResultSet.getString()}; SQL NULL values are read
     * as null.
     * @param rs the result set.
     * @return the set.
     * @throws SQLException if the result set cannot be read.
     */
    public static Set<String> strings(ResultSet rs) throws SQLException {
        Set<String> set = new HashSet<>();

        while (rs.next())
            set.add(rs.getString(1));

        return set;
    }

    /**
     * Reads the first column of all the rows as dates, with {@code ResultSet.getDate()}; SQL NULL values are read as
     * null.
     * @param rs the result set.
     * @return the set.
     * @throws SQLException if the result set cannot be read.
     */
    public static Set<Date> dates(ResultSet rs) throws SQLException {
        Set<Date> set = new HashSet<>();

        while (rs.next())
            set.add(rs.getDate(1));

        return set;
    }

    /**
     * Reads the first column of all the rows as times, with {@code ResultSet.getTime()}; SQL NULL values are read as
     * null.
     * @param rs the result set.
     * @return the set.
     * @throws SQLException if the result set cannot be read.
     */
    public static Set<Time> times(ResultSet rs) throws SQLException {
        Set<Time> set = new HashSet<>();

        while (rs.next())
            set.add(rs.getTime(1));

        return set;
    }

    /**
     * Reads the first column of all the rows as timestamps, with {@code ResultSet.getTimestamp()}; SQL NULL values are
     * read as null.
     * @param rs the result set.
     * @return the set.
     * @throws SQLException if the result set cannot be read.
     */
    public static Set<Timestamp> timestamps(ResultSet rs) throws SQLException {
        Set<Timestamp> set = new HashSet<>();

        while (rs.next())
            set.add(rs.getTimestamp(1));

        return set;
    }

    /**
     * Reads the first column of all the rows as money amounts in cents, in the default format.
     * @param rs the result set.
     * @return the set.
     * @throws SQLException if the result set cannot be read.
     * @deprecated Use {@link #decimalValues(ResultSet, int)} instead.
     */
    @Deprecated(since = "2.5")
    public static Set<Money> monies(ResultSet rs) throws SQLException {
        return monies(rs, MoneyFormat.DEFAULT_FORMAT);
    }

    /**
     * Reads the first column of all the rows as money amounts in cents.
     * @param rs the result set.
     * @param moneyFormat the format of the amounts.
     * @return the set.
     * @throws SQLException if the result set cannot be read.
     * @deprecated Use {@link #decimalValues(ResultSet, int)} instead.
     */
    @Deprecated(since = "2.5")
    public static Set<Money> monies(ResultSet rs, MoneyFormat moneyFormat) throws SQLException {
        Set<Money> list = new HashSet<>();

        while (rs.next())
            list.add(new Money(rs.getLong(1), moneyFormat));

        return list;
    }

    /**
     * Reads the first column of all the rows as decimal values stored as integers of their smallest unit (for
     * example, cents).
     * @param rs the result set.
     * @param decimals the number of decimals.
     * @return the set.
     * @throws SQLException if the result set cannot be read.
     */
    public static Set<DecimalValue> decimalValues(ResultSet rs, int decimals) throws SQLException {
        Set<DecimalValue> set = new HashSet<>();

        while (rs.next())
            set.add(DecimalValue.from(rs.getLong(1), decimals));

        return set;
    }

}
