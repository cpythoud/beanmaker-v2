package org.beanmaker.v2.database.sql;

/**
 * Validates table and column names before they are inserted in a SQL query, and quotes them if the database
 * requires it.
 * <br>
 * Used by {@link SecureQuery} to make sure that identifiers that are only known at runtime cannot be used for
 * SQL injection. Each {@link DbType} has its own policy.
 */
public interface SqlIdentifierPolicy {

    /** Validates identifiers without quoting them. */
    SqlIdentifierPolicy STRICT = new StrictSqlIdentifierPolicy();
    /** Validates identifiers and quotes them with backticks, as MySQL does. */
    SqlIdentifierPolicy MYSQL = new MySqlIdentifierPolicy();

    /**
     * Validates a table name and returns it as it must appear in a SQL query.
     * @param table the table name.
     * @return the table name, quoted if the policy requires it.
     * @throws IllegalArgumentException if the table name is null or invalid.
     */
    String table(String table);

    /**
     * Validates a column name, optionally qualified by a table name ({@code table.column}), and returns it as it
     * must appear in a SQL query.
     * @param column the column name.
     * @return the column name, quoted if the policy requires it.
     * @throws IllegalArgumentException if the column name is null or invalid.
     */
    String column(String column);

}
