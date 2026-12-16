package org.beanmaker.v2.database.sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Uses a JDBC driver directly, through {@link DriverManager}, to implement the {@link Db} interface.
 * <br>
 * This class is not optimized in any way and does not implement any pooling or caching mechanism: each call to
 * {@link #getConnection()} opens a new physical connection. It should therefore only be used for tests, console
 * applications or other extremely simple applications requiring few database connections.
 * <br>
 * Web applications should get their connections from a container providing DataSources and use
 * {@link DbFromDataSource} instead of this class.
 */
public class DbFromJDBCDriver implements Db {

    private final String url;
    private final String username;
    private final String password;
    private final DbType dbType;

    /**
     * Creates a Db object for a database of type {@link DbType#GENERIC_SQL}.
     * @param driver the full class name of the driver (ex.: com.mysql.cj.jdbc.Driver), must be in the CLASSPATH or
     *               otherwise accessible.
     * @param url the JDBC url (ex.: jdbc:mysql://localhost/mydb).
     * @param username to access the database.
     * @param password to access the database.
     * @throws RuntimeException if the driver class cannot be found; the ClassNotFoundException can be retrieved
     * with {@link RuntimeException#getCause()}.
     */
    public DbFromJDBCDriver(String driver, String url, String username, String password) {
        this(driver, url, username, password, DbType.GENERIC_SQL);
    }

    /**
     * Creates a Db object.
     * @param driver the full class name of the driver (ex.: com.mysql.cj.jdbc.Driver), must be in the CLASSPATH or
     *               otherwise accessible.
     * @param url the JDBC url (ex.: jdbc:mysql://localhost/mydb).
     * @param username to access the database.
     * @param password to access the database.
     * @param dbType the type of the database.
     * @throws RuntimeException if the driver class cannot be found; the ClassNotFoundException can be retrieved
     * with {@link RuntimeException#getCause()}.
     */
    public DbFromJDBCDriver(String driver, String url, String username, String password, DbType dbType) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.dbType = dbType;

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException cnfex) {
            throw new RuntimeException(cnfex.getMessage(), cnfex);
        }
    }

    /**
     * Returns a new connection to the database.
     * @return a Connection from the JDBC driver manager; it's the caller's responsibility to close that connection.
     * @throws SQLException if something goes wrong with the driver.
     */
    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * {@inheritDoc}
     * @return the type given to the constructor ({@link DbType#GENERIC_SQL} if none was given).
     */
    @Override
    public DbType getType() {
        return dbType;
    }

}
