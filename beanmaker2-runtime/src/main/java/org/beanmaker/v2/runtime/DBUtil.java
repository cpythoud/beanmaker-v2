package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbExecutor;
import org.beanmaker.v2.database.sql.DbQuerySetup;
import org.beanmaker.v2.database.sql.SqlRuntimeException;

import org.beanmaker.v2.util.DecimalValue;
import org.beanmaker.v2.util.Money;

import org.beanmaker.v2.util.Strings;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;

import java.util.ArrayList;
import java.util.List;

import java.util.function.Function;

// TODO: rename class
/**
 * Database functions used by generated beans and editors.
 * <ul>
 *     <li>Typed getters that read a column of a result set and return null for SQL NULL, and typed setters that
 *     write null values as SQL NULL. Every SQLException thrown by a getter is rethrown as a
 *     {@link SqlRuntimeException}.</li>
 *     <li>Selections and counts driven by the {@link DbBeanParameters} of a bean, on its table or on its versioning
 *     view.</li>
 *     <li>Unicity checks, lists of {@link IdNamePair}s for drop-down lists, ID checks and human-readable titles.</li>
 * </ul>
 * A bean reference is written with {@link #setID(PreparedStatement, int, long)}, which turns an ID of 0 into NULL,
 * and an empty string is written as NULL by {@link #setString(PreparedStatement, int, String)}.
 */
public final class DBUtil {

    private DBUtil() { }

    /**
     * Reads a boolean column.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @return the value, or null if it is NULL.
     */
    public static Boolean getBoolean(ResultSet rs, int index) {
        try {
            boolean b = rs.getBoolean(index);
            if (rs.wasNull())
                return null;
            return b;
        } catch (SQLException sqlEx) {
            throw new SqlRuntimeException(sqlEx);
        }
    }

    /**
     * Reads an integer column.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @return the value, or null if it is NULL.
     */
    public static Integer getInt(ResultSet rs, int index) {
        try {
            int i = rs.getInt(index);
            if (rs.wasNull())
                return null;
            return i;
        } catch (SQLException sqlEx) {
            throw new SqlRuntimeException(sqlEx);
        }
    }

    /**
     * Reads a long column.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @return the value, or null if it is NULL.
     */
    public static Long getLong(ResultSet rs, int index) {
        try {
            long l = rs.getLong(index);
            if (rs.wasNull())
                return null;
            return l;
        } catch (SQLException sqlEx) {
            throw new SqlRuntimeException(sqlEx);
        }
    }

    /**
     * Reads a bean reference.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @return the ID, or 0 if it is NULL.
     */
    public static long getBeanID(ResultSet rs, int index) {
        try {
            return rs.getLong(index);
        } catch (SQLException sqlEx) {
            throw new SqlRuntimeException(sqlEx);
        }
    }

    /**
     * Reads the {@code bean_version} field.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @return the version, or 0 if it is NULL.
     */
    public static int getBeanVersion(ResultSet rs, int index) {
        try {
            return rs.getInt(index);
        } catch (SQLException sqlEx) {
            throw new SqlRuntimeException(sqlEx);
        }
    }

    /**
     * Reads the {@code item_order} field.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @return the item order, or 0 if it is NULL.
     */
    public static long getItemOrder(ResultSet rs, int index) {
        try {
            return rs.getLong(index);
        } catch (SQLException sqlEx) {
            throw new SqlRuntimeException(sqlEx);
        }
    }

    /**
     * Reads a string column.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @return the value, or null if it is NULL.
     */
    public static String getString(ResultSet rs, int index) {
        try {
            return rs.getString(index);
        } catch (SQLException sqlEx) {
            throw new SqlRuntimeException(sqlEx);
        }
    }

    /**
     * Reads a date column.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @return the value, or null if it is NULL.
     */
    public static Date getDate(ResultSet rs, int index) {
        try {
            return rs.getDate(index);
        } catch (SQLException sqlEx) {
            throw new SqlRuntimeException(sqlEx);
        }
    }

    /**
     * Reads a time column.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @return the value, or null if it is NULL.
     */
    public static Time getTime(ResultSet rs, int index) {
        try {
            return rs.getTime(index);
        } catch (SQLException sqlEx) {
            throw new SqlRuntimeException(sqlEx);
        }
    }

    /**
     * Reads a timestamp column.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @return the value, or null if it is NULL.
     */
    public static Timestamp getTimestamp(ResultSet rs, int index) {
        try {
            return rs.getTimestamp(index);
        } catch (SQLException sqlEx) {
            throw new SqlRuntimeException(sqlEx);
        }
    }

    /**
     * Reads a money value, stored as an integer number of cents.
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @param formatter gives the format of the value.
     * @return the value, or null if it is NULL.
     * @deprecated Use {@link #getDecimalValue(ResultSet, int, int)} instead.
     */
    @Deprecated(since = "2.5")
    public static Money getMoney(ResultSet rs, int index, DbBeanFormatter formatter) {
        Long amount = getLong(rs, index);
        if (amount == null)
            return null;
        return new Money(amount, formatter.getDefaultMoneyFormat());
    }

    /**
     * Reads a decimal value, stored as an integer number of its smallest unit (for example, cents).
     * @param rs the result set, positioned on a row.
     * @param index the index of the column, from 1.
     * @param decimals the number of decimals of the value.
     * @return the value, or null if it is NULL.
     */
    public static DecimalValue getDecimalValue(ResultSet rs, int index, int decimals) {
        Long digits = getLong(rs, index);
        if (digits == null)
            return null;
        return DecimalValue.from(digits, decimals);
    }

    // ------------

    /**
     * Sets a boolean parameter.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setBoolean(PreparedStatement stat, int index, Boolean value) throws SQLException {
        if (value == null)
            stat.setNull(index, Types.BOOLEAN);
        else
            stat.setBoolean(index, value);
    }

    /**
     * Sets an integer parameter.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setInt(PreparedStatement stat, int index, Integer value) throws SQLException {
        setInt(stat, index, value, Types.INTEGER);
    }

    /**
     * Sets an integer parameter.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @param sqlType the SQL type used for NULL, from {@link Types}.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setInt(PreparedStatement stat, int index, Integer value, int sqlType) throws SQLException {
        if (value == null)
            stat.setNull(index, sqlType);
        else
            stat.setInt(index, value);
    }

    /**
     * Sets a long parameter.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setLong(PreparedStatement stat, int index, Long value) throws SQLException {
        setLong(stat, index, value, Types.INTEGER);
    }

    /**
     * Sets a long parameter.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @param sqlType the SQL type used for NULL, from {@link Types}.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setLong(PreparedStatement stat, int index, Long value, int sqlType) throws SQLException {
        if (value == null)
            stat.setNull(index, sqlType);
        else
            stat.setLong(index, value);
    }

    /**
     * Sets a money parameter, as an integer number of cents.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @throws SQLException if the parameter cannot be set.
     * @deprecated Use {@link #setDecimalValue(PreparedStatement, int, DecimalValue)} instead.
     */
    @Deprecated(since = "2.5")
    public static void setMoney(PreparedStatement stat, int index, Money value) throws SQLException {
        setMoney(stat, index, value, Types.INTEGER);
    }

    /**
     * Sets a money parameter, as an integer number of cents.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @param sqlType the SQL type used for NULL, from {@link Types}.
     * @throws SQLException if the parameter cannot be set.
     * @deprecated Use {@link #setDecimalValue(PreparedStatement, int, DecimalValue, int)} instead.
     */
    @Deprecated(since = "2.5")
    public static void setMoney(PreparedStatement stat, int index, Money value, int sqlType) throws SQLException {
        if (value == null)
            setLong(stat, index, null, sqlType);
        else
            setLong(stat, index, value.getVal());
    }

    /**
     * Sets a decimal value parameter, as an integer number of its smallest unit (for example, cents).
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setDecimalValue(PreparedStatement stat, int index, DecimalValue value) throws SQLException {
        setDecimalValue(stat, index, value, Types.INTEGER);
    }

    /**
     * Sets a decimal value parameter, as an integer number of its smallest unit (for example, cents).
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @param sqlType the SQL type used for NULL, from {@link Types}.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setDecimalValue(PreparedStatement stat, int index, DecimalValue value, int sqlType) throws SQLException {
        if (value == null)
            setLong(stat, index, null, sqlType);
        else
            setLong(stat, index, value.toLong());
    }

    /**
     * Sets a bean reference parameter.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param id the ID of the referenced bean, 0 for NULL.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setID(PreparedStatement stat, int index, long id) throws SQLException {
        if (id == 0)
            stat.setNull(index, Types.INTEGER);
        else
            stat.setLong(index, id);
    }

    /**
     * Sets a string parameter.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value; null or an empty string for NULL.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setString(PreparedStatement stat, int index, String value) throws SQLException {
        if (Strings.isEmpty(value)) {
            stat.setNull(index, Types.VARCHAR);
        } else {
            stat.setString(index, value);
        }
    }

    /**
     * Sets a date parameter.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setDate(PreparedStatement stat, int index, Date value) throws SQLException {
        if (value == null) {
            stat.setNull(index, Types.DATE);
        } else {
            stat.setDate(index, value);
        }
    }

    /**
     * Sets a time parameter.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setTime(PreparedStatement stat, int index, Time value) throws SQLException {
        if (value == null) {
            stat.setNull(index, Types.TIME);
        } else {
            stat.setTime(index, value);
        }
    }

    /**
     * Sets a timestamp parameter.
     * @param stat the statement.
     * @param index the index of the parameter, from 1.
     * @param value the value, null for NULL.
     * @throws SQLException if the parameter cannot be set.
     */
    public static void setTimestamp(PreparedStatement stat, int index, Timestamp value) throws SQLException {
        if (value == null) {
            stat.setNull(index, Types.TIMESTAMP);
        } else {
            stat.setTimestamp(index, value);
        }
    }

    // ------------

    /**
     * Reads the result of a {@code SELECT COUNT(...)} query.
     * @param rs the result set, before its first row.
     * @return the count.
     * @throws SQLException if the result cannot be read.
     */
    public static long getCount(ResultSet rs) throws SQLException {
        rs.next();
        return rs.getLong(1);
    }

    // ------------

    /**
     * Selects beans from the table of a bean, with the fields of {@link DbBeanParameters#getDatabaseFieldList()}.
     * @param parameters the parameters of the bean.
     * @param whereClause the WHERE clause, without the keyword WHERE, or null to select all records.
     * @param orderBy the ORDER BY clause, without the keywords ORDER BY, or null.
     * @param setup sets the parameters of the WHERE clause, or null if it has none.
     * @param listFunction creates the beans from the result set.
     * @param dbExecutor the database access or transaction to use.
     * @param <B> the type of the beans.
     * @return the beans.
     * @throws IllegalArgumentException if setup is not null but whereClause is.
     */
    public static <B> List<B> getSelection(
            DbBeanParameters parameters,
            String whereClause,
            String orderBy,
            DbQuerySetup setup,
            Function<ResultSet, List<B>> listFunction,
            DbExecutor dbExecutor)
    {
        return getSelection(
                parameters.getDatabaseTableName(),
                parameters.getDatabaseFieldList(),
                whereClause,
                orderBy,
                setup,
                listFunction,
                dbExecutor
        );
    }

    /**
     * Selects beans from a table or view.
     * @param databaseTableName the table or view.
     * @param databaseFieldList the fields to select, separated by commas.
     * @param whereClause the WHERE clause, without the keyword WHERE, or null to select all records.
     * @param orderBy the ORDER BY clause, without the keywords ORDER BY, or null.
     * @param setup sets the parameters of the WHERE clause, or null if it has none.
     * @param listFunction creates the beans from the result set.
     * @param dbExecutor the database access or transaction to use.
     * @param <B> the type of the beans.
     * @return the beans.
     * @throws IllegalArgumentException if setup is not null but whereClause is.
     */
    public static <B> List<B> getSelection(
            String databaseTableName,
            String databaseFieldList,
            String whereClause,
            String orderBy,
            DbQuerySetup setup,
            Function<ResultSet, List<B>> listFunction,
            DbExecutor dbExecutor)
    {
        if (whereClause == null && setup != null)
            throw new IllegalArgumentException("Cannot accept setup code without a WHERE clause.");

        StringBuilder query = new StringBuilder();
        query.append("SELECT ").append(databaseFieldList).append(" FROM ").append(databaseTableName);
        if (whereClause != null)
            query.append(" WHERE ").append(whereClause);
        if (orderBy != null)
            query.append(" ORDER BY ").append(orderBy);

        if (whereClause == null || setup == null)
            return dbExecutor.processQuery(query.toString(), listFunction::apply);

        return dbExecutor.processQuery(query.toString(), setup, listFunction::apply);
    }

    /**
     * Counts the records of the table of a bean that match a WHERE clause.
     * @param parameters the parameters of the bean.
     * @param whereClause the WHERE clause, without the keyword WHERE; cannot be null or blank.
     * @param setup sets the parameters of the WHERE clause, or null if it has none.
     * @param dbExecutor the database access or transaction to use.
     * @return the number of records.
     * @throws IllegalArgumentException if whereClause is null or blank.
     */
    public static long getSelectionCount(
            DbBeanParameters parameters,
            String whereClause,
            DbQuerySetup setup,
            DbExecutor dbExecutor)
    {
        return getSelectionCount(parameters.getDatabaseTableName(), whereClause, setup, dbExecutor);
    }

    /**
     * Counts the records of a table or view that match a WHERE clause.
     * @param databaseTableName the table or view.
     * @param whereClause the WHERE clause, without the keyword WHERE; cannot be null or blank.
     * @param setup sets the parameters of the WHERE clause, or null if it has none.
     * @param dbExecutor the database access or transaction to use.
     * @return the number of records.
     * @throws IllegalArgumentException if whereClause is null or blank.
     */
    public static long getSelectionCount(
            String databaseTableName,
            String whereClause,
            DbQuerySetup setup,
            DbExecutor dbExecutor)
    {
        if (whereClause == null || whereClause.isBlank())
            throw new IllegalArgumentException("Cannot count a selection without a WHERE clause.");

        String query = "SELECT COUNT(id) FROM " + databaseTableName + " WHERE " + whereClause;

        if (setup == null)
            return dbExecutor.processQuery(query, DBUtil::getCount);

        return dbExecutor.processQuery(query, setup, DBUtil::getCount);
    }

    /**
     * Counts all the records of the table of a bean.
     * @param parameters the parameters of the bean.
     * @param dbExecutor the database access or transaction to use.
     * @return the number of records.
     */
    public static long getFullCount(DbBeanParameters parameters, DbExecutor dbExecutor) {
        return dbExecutor.processQuery("SELECT COUNT(id) FROM " + parameters.getDatabaseTableName(), DBUtil::getCount);
    }

    /**
     * Selects beans from the versioning view of a bean, which contains only the latest version of each bean.
     * @param parameters the parameters of the bean, which must be versioned.
     * @param whereClause the WHERE clause, without the keyword WHERE, or null to select all records.
     * @param orderBy the ORDER BY clause, without the keywords ORDER BY, or null.
     * @param setup sets the parameters of the WHERE clause, or null if it has none.
     * @param listFunction creates the beans from the result set.
     * @param dbExecutor the database access or transaction to use.
     * @param <B> the type of the beans.
     * @return the beans.
     * @throws IllegalArgumentException if setup is not null but whereClause is.
     * @throws UnsupportedOperationException if the bean is not versioned.
     */
    public static <B> List<B> getVersionedSelection(
            DbBeanParameters parameters,
            String whereClause,
            String orderBy,
            DbQuerySetup setup,
            Function<ResultSet, List<B>> listFunction,
            DbExecutor dbExecutor)
    {
        return getSelection(
                parameters.getVersionedDatabaseViewName(),
                parameters.getVersionedDatabaseFieldList(),
                whereClause,
                orderBy,
                setup,
                listFunction,
                dbExecutor
        );
    }

    /**
     * Counts the records of the versioning view of a bean that match a WHERE clause.
     * @param parameters the parameters of the bean, which must be versioned.
     * @param whereClause the WHERE clause, without the keyword WHERE; cannot be null or blank.
     * @param setup sets the parameters of the WHERE clause, or null if it has none.
     * @param dbExecutor the database access or transaction to use.
     * @return the number of records.
     * @throws IllegalArgumentException if whereClause is null or blank.
     * @throws UnsupportedOperationException if the bean is not versioned.
     */
    public static long getVersionedSelectionCount(
            DbBeanParameters parameters,
            String whereClause,
            DbQuerySetup setup,
            DbExecutor dbExecutor)
    {
        return getSelectionCount(parameters.getVersionedDatabaseViewName(), whereClause, setup, dbExecutor);
    }

    /**
     * Counts all the records of the versioning view of a bean, which contains only the latest version of each bean.
     * To count all the versions, use {@link #getFullCount(DbBeanParameters, DbExecutor)}.
     * @param parameters the parameters of the bean, which must be versioned.
     * @param dbExecutor the database access or transaction to use.
     * @return the number of records.
     * @throws UnsupportedOperationException if the bean is not versioned.
     */
    public static long getVersionedFullCount(DbBeanParameters parameters, DbExecutor dbExecutor) {
        return dbExecutor.processQuery(
                "SELECT COUNT(id) FROM " + parameters.getVersionedDatabaseViewName(),
                DBUtil::getCount
        );
    }

    // ------------

    /**
     * Selects the beans whose given field (typically a bean reference) has a given value, in the default order of the
     * bean.
     * @param parameters the parameters of the bean.
     * @param fieldName the field.
     * @param id the value of the field.
     * @param collector creates the beans from the result set.
     * @param dbExecutor the database access or transaction to use.
     * @param <B> the type of the beans.
     * @return the beans.
     */
    public static <B extends DbBeanInterface> List<B> getInventory(
            DbBeanParameters parameters,
            String fieldName,
            long id,
            Function<ResultSet, List<B>> collector,
            DbExecutor dbExecutor)
    {
        return dbExecutor.processQuery(
                "SELECT " + parameters.getDatabaseFieldList() + " FROM " + parameters.getDatabaseTableName()
                        + " WHERE " + fieldName + "=? ORDER BY " + parameters.getOrderByFields(),
                stat -> stat.setLong(1, id),
                collector::apply
        );
    }

    /**
     * Counts the records whose given field (typically a bean reference) has a given value.
     * @param parameters the parameters of the bean.
     * @param fieldName the field.
     * @param id the value of the field.
     * @param dbExecutor the database access or transaction to use.
     * @return the number of records.
     */
    public static long getInventorySize(DbBeanParameters parameters, String fieldName, long id, DbExecutor dbExecutor) {
        return dbExecutor.processQuery(
                "SELECT COUNT(id) FROM " + parameters.getDatabaseTableName() + " WHERE " + fieldName + "=?",
                stat -> stat.setLong(1, id),
                DBUtil::getCount
        );
    }

    // ------------

    /**
     * Checks that no other record of the table has the same value in a field.
     * @param parameters the parameters of the bean.
     * @param fieldName the field.
     * @param value the value; a Boolean, Integer, Long, String, Date, Time, Timestamp or DecimalValue, not null.
     * @param id the ID of the bean, excluded from the check; 0 for a new bean.
     * @param dbExecutor the database access or transaction to use.
     * @return true if no other record has this value.
     * @throws IllegalArgumentException if the type of the value is not supported.
     */
    public static boolean checkUnicity(
            DbBeanParameters parameters,
            String fieldName,
            Object value,
            long id,
            DbExecutor dbExecutor)
    {
        return !dbExecutor.processQuery(
                getUnicityQuery(parameters, fieldName),
                stat -> {
                    setValueForUnicityCheck(stat, value);
                    stat.setLong(2, id);
                },
                ResultSet::next
        );
    }

    private static String getUnicityQuery(DbBeanParameters parameters, String fieldName) {
        return "SELECT id FROM " + parameters.getDatabaseTableName() + " WHERE " + fieldName + "=? AND id <> ?";
    }

    @SuppressWarnings("deprecation")  // * Money is still supported until it is removed
    private static void setValueForUnicityCheck(PreparedStatement stat, Object value) throws SQLException {
        String typeName = value.getClass().getName();
        switch (typeName) {
            case "java.lang.Boolean":
                stat.setBoolean(1, (Boolean) value);
                break;
            case "java.lang.Integer":
                stat.setInt(1, (Integer) value);
                break;
            case "java.lang.Long":
                stat.setLong(1, (Long) value);
                break;
            case "java.lang.String":
                stat.setString(1, (String) value);
                break;
            case "java.sql.Date":
                stat.setDate(1, (Date) value);
                break;
            case "java.sql.Time":
                stat.setTime(1, (Time) value);
                break;
            case "java.sql.Timestamp":
                stat.setTimestamp(1, (Timestamp) value);
                break;
            case "org.beanmaker.v2.util.Money":
                stat.setLong(1, ((Money) value).getVal());
                break;
            case "org.beanmaker.v2.util.DecimalValue":
                stat.setLong(1, ((DecimalValue) value).toLong());
                break;
            default:
                throw new IllegalArgumentException("Unsupported object type: " + typeName);
        }
    }

    /**
     * Checks that no other record of the table has the same value in a field, among the records that have the same
     * value in another field (typically a bean reference): for example, a line number that is unique per invoice.
     * @param parameters the parameters of the bean.
     * @param fieldName the field.
     * @param value the value; a Boolean, Integer, Long, String, Date, Time, Timestamp or DecimalValue, not null.
     * @param id the ID of the bean, excluded from the check; 0 for a new bean.
     * @param associatedBeanFieldName the field that qualifies the unicity.
     * @param idAssociatedBean the value of that field.
     * @param dbExecutor the database access or transaction to use.
     * @return true if no other record has this value.
     * @throws IllegalArgumentException if the type of the value is not supported.
     */
    public static boolean checkQualifiedUnicity(
            DbBeanParameters parameters,
            String fieldName,
            Object value,
            long id,
            String associatedBeanFieldName,
            long idAssociatedBean,
            DbExecutor dbExecutor)
    {
        return !dbExecutor.processQuery(
                getQualifiedUnicityQuery(parameters, fieldName, associatedBeanFieldName),
                stat -> {
                    setValueForUnicityCheck(stat, value);
                    stat.setLong(2, idAssociatedBean);
                    stat.setLong(3, id);
                },
                ResultSet::next
        );
    }

    private static String getQualifiedUnicityQuery(
            DbBeanParameters parameters,
            String fieldName,
            String associatedBeanFieldName)
    {
        return "SELECT id FROM " + parameters.getDatabaseTableName()
                + " WHERE " + fieldName + "=? AND " + associatedBeanFieldName + "=? AND id <> ?";
    }

    // ------------

    /**
     * Creates the options of a drop-down list for all the records of a bean, named with the naming fields of the bean
     * and in its default order.
     * @param parameters the parameters of the bean.
     * @param dbExecutor the database access or transaction to use.
     * @return the pairs.
     */
    public static List<IdNamePair> getIdNamePairs(DbBeanParameters parameters, DbExecutor dbExecutor) {
        return getIdNamePairs(parameters, null, dbExecutor);
    }

    /**
     * Creates the options of a drop-down list for the records of a bean that match a WHERE clause, named with the
     * naming fields of the bean and in its default order.
     * @param parameters the parameters of the bean.
     * @param whereClause the WHERE clause, without the keyword WHERE and without parameters, or null.
     * @param dbExecutor the database access or transaction to use.
     * @return the pairs.
     */
    public static List<IdNamePair> getIdNamePairs(
            DbBeanParameters parameters,
            String whereClause,
            DbExecutor dbExecutor)
    {
        return getIdNamePairs(
                parameters,
                whereClause,
                parameters.getNamingFields(),
                parameters.getOrderingFields(),
                dbExecutor
        );
    }

    /**
     * Creates the options of a drop-down list for all the records of a bean.
     * @param parameters the parameters of the bean.
     * @param dataFields the fields whose values, separated by spaces, make up the names; must not be empty.
     * @param orderingFields the fields of the ORDER BY clause; must not be empty.
     * @param dbExecutor the database access or transaction to use.
     * @return the pairs.
     */
    public static List<IdNamePair> getIdNamePairs(
            DbBeanParameters parameters,
            List<String> dataFields,
            List<String> orderingFields,
            DbExecutor dbExecutor)
    {
        return getIdNamePairs(parameters, null,dataFields, orderingFields, dbExecutor);
    }

    /**
     * Creates the options of a drop-down list for the records of a bean that match a WHERE clause. The pairs use the
     * ID of the records, never their SID.
     * @param parameters the parameters of the bean.
     * @param whereClause the WHERE clause, without the keyword WHERE and without parameters, or null.
     * @param dataFields the fields whose values, separated by spaces, make up the names; must not be empty.
     * @param orderingFields the fields of the ORDER BY clause; must not be empty.
     * @param dbExecutor the database access or transaction to use.
     * @return the pairs.
     */
    public static List<IdNamePair> getIdNamePairs(
            DbBeanParameters parameters,
            String whereClause,
            List<String> dataFields,
            List<String> orderingFields,
            DbExecutor dbExecutor)
    {
        var pairs = new ArrayList<IdNamePair>();

        StringBuilder query = new StringBuilder();
        query.append("SELECT id, ");
        for (String field: dataFields) {
            query.append(field);
            query.append(", ");
        }
        query.delete(query.length() - 2, query.length());
        query.append(" FROM ");
        query.append(parameters.getDatabaseTableName());
        if (whereClause != null) {
            query.append(" WHERE ");
            query.append(whereClause);
        }
        query.append(" ORDER BY ");
        for (String field: orderingFields) {
            query.append(field);
            query.append(", ");
        }
        query.delete(query.length() - 2, query.length());

        dbExecutor.processQuery(
                query.toString(),
                rs -> {
                    while (rs.next()) {
                        StringBuilder name = new StringBuilder();
                        for (int i = 0; i < dataFields.size(); i++) {
                            name.append(rs.getString(2 + i));
                            if (i < dataFields.size() - 1)
                                name.append(" ");
                        }
                        pairs.add(new IdNamePair(rs.getLong(1), name.toString()));
                    }
                });

        return pairs;
    }

    // ------------

    /**
     * Checks that a record exists.
     * @param parameters the parameters of the bean.
     * @param id the ID.
     * @param dbExecutor the database access or transaction to use.
     * @return true if the table has a record with this ID.
     */
    public static boolean isIdOK(DbBeanParameters parameters, long id, DbExecutor dbExecutor) {
        return dbExecutor.processQuery(
                "SELECT id FROM " + parameters.getDatabaseTableName() + " WHERE id=?",
                stat -> stat.setLong(1, id),
                ResultSet::next
        );
    }

    // ------------

    /**
     * Returns the title of a bean: the values of its naming fields, separated by spaces. A naming field named
     * {@code id_..._label} is a label field, replaced by the text of the label in the given language.
     * @param parameters the parameters of the bean.
     * @param id the ID of the bean.
     * @param dbExecutor the database access or transaction to use.
     * @param labelFunctions reads the labels.
     * @param language the language of the labels.
     * @return the title.
     * @throws IllegalArgumentException if there is no record with this ID.
     */
    public static String getHumanReadableTitle(
            DbBeanParameters parameters,
            long id,
            DbExecutor dbExecutor,
            DbBeanLabelBasicFunctions labelFunctions,
            DbBeanLanguage language)
    {
        if (!isIdOK(parameters, id, dbExecutor))
            throw new IllegalArgumentException("No such id (" + id + ") in database for table " + parameters.getDatabaseTableName());

        var name = new StringBuilder();
        for (String field: parameters.getNamingFields()) {
            if (isLabelField(field))
                name.append(getBeanNamingLabelValue(field, parameters, id, dbExecutor, labelFunctions, language));
            else
                name.append(getBeanNamingFieldValue(field, parameters, id, dbExecutor));
            name.append(" ");
        }
        name.delete(name.length() - 1, name.length());
        return name.toString();
    }

    private static boolean isLabelField(String field) {
        return field.startsWith("id_") && field.endsWith("_label");
    }

    private static String getBeanNamingFieldValue(
            String field,
            DbBeanParameters parameters,
            long id,
            DbExecutor dbExecutor)
    {
        return dbExecutor.processQuery(
                "SELECT " + field + " FROM " + parameters.getDatabaseTableName() + " WHERE id=?",
                stat -> stat.setLong(1, id),
                rs -> {
                    rs.next();
                    return rs.getString(1);
                }
        );

    }

    private static String getBeanNamingLabelValue(
            String field,
            DbBeanParameters parameters,
            long id,
            DbExecutor dbExecutor,
            DbBeanLabelBasicFunctions labelFunctions,
            DbBeanLanguage language)
    {
        return dbExecutor.processQuery(
                "SELECT " + field + " FROM " + parameters.getDatabaseTableName() + " WHERE id=?",
                stat -> stat.setLong(1, id),
                rs -> {
                    rs.next();
                    return labelFunctions.getLabel(rs.getLong(1)).getSafeValue(language);
                }
        );

    }

    // ------------

    /**
     * Copies a date.
     * @param date the date, can be null.
     * @return a new object with the same value, or null.
     */
    public static Date copy(Date date) {
        if (date == null)
            return null;

        return new Date(date.getTime());
    }

    /**
     * Copies a time.
     * @param time the time, can be null.
     * @return a new object with the same value, or null.
     */
    public static Time copy(Time time) {
        if (time == null)
            return null;

        return new Time(time.getTime());
    }

    /**
     * Copies a timestamp, including its nanoseconds.
     * @param timestamp the timestamp, can be null.
     * @return a new object with the same value, or null.
     */
    public static Timestamp copy(Timestamp timestamp) {
        if (timestamp == null)
            return null;

        var copy = new Timestamp(timestamp.getTime());
        copy.setNanos(timestamp.getNanos());
        return copy;
    }
    
}
