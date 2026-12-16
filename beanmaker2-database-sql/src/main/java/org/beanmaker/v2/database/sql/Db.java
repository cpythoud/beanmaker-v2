package org.beanmaker.v2.database.sql;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Interface to represent a database: a source of connections, and the type of database they connect to.
 * <br>
 * Implementations should be immutable, therefore an application should never need to create more than
 * one such instance to represent the same database, unless there are differences in access rights.
 * @see DbFromDataSource
 * @see DbFromJDBCDriver
 */
public interface Db {

    /**
     * Returns a connection to the database.
     * @return a Connection to the database. The caller is responsible for closing the connection.
     * @throws SQLException if a connection cannot be obtained.
     */
    Connection getConnection() throws SQLException;

    /**
     * Returns the type of the database, which determines how table and column names are validated and quoted
     * in a {@link SecureQuery}.
     * @return the type of the database.
     */
    DbType getType();

}
