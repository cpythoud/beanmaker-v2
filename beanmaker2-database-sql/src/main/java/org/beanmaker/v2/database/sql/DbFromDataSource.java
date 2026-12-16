package org.beanmaker.v2.database.sql;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * This class implements the {@link Db} interface with a {@link DataSource}, usually provided by the application
 * container and found by its JNDI name.
 * <br>
 * This is the implementation to use in web applications: connection pooling is left to the DataSource.
 */
public class DbFromDataSource implements Db {

    private final DataSource dataSource;
    private final DbType dbType;

    /**
     * Creates a new Db object from the JNDI name of a DataSource, for a database of type {@link DbType#GENERIC_SQL}.
     * @param dataSourceName the JNDI name of the DataSource to be used.
     * @throws RuntimeException if the name cannot be resolved to a DataSource; the NamingException can be retrieved
     * with {@link RuntimeException#getCause()}.
     */
    public DbFromDataSource(String dataSourceName) {
        this(dataSourceName, DbType.GENERIC_SQL);
    }

    /**
     * Creates a new Db object from the JNDI name of a DataSource.
     * @param dataSourceName the JNDI name of the DataSource to be used.
     * @param dbType the type of the database.
     * @throws RuntimeException if the name cannot be resolved to a DataSource; the NamingException can be retrieved
     * with {@link RuntimeException#getCause()}.
     */
    public DbFromDataSource(String dataSourceName, DbType dbType) {
        try {
            InitialContext ctx = new InitialContext();
            dataSource = (DataSource) ctx.lookup(dataSourceName);
        } catch (NamingException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        this.dbType = dbType;
    }

    /**
     * Creates a new Db object from a DataSource, for a database of type {@link DbType#GENERIC_SQL}.
     * @param dataSource the DataSource to be used.
     */
    public DbFromDataSource(DataSource dataSource) {
        this(dataSource, DbType.GENERIC_SQL);
    }

    /**
     * Creates a new Db object from a DataSource.
     * @param dataSource the DataSource to be used.
     * @param dbType the type of the database.
     */
    public DbFromDataSource(DataSource dataSource, DbType dbType) {
        this.dataSource = dataSource;
        this.dbType = dbType;
    }

    /**
     * Returns a connection to the database.
     * @return a Connection from the DataSource initialized by the constructor; the caller is responsible for
     * closing it, which usually returns it to the pool.
     * @throws SQLException if a database error occurs.
     */
    @Override
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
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
