package org.beanmaker.v2.database.sql;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Runs SQL statements inside a single JDBC transaction.
 * <br>
 * The constructor obtains a connection from the {@link Db} and turns auto-commit off. Every statement run through
 * the object then uses that connection, until {@link #commit()} or {@link #rollback()} is called. Both of them
 * close the connection, so the object cannot be used anymore afterwards: create a new one for the next transaction.
 * <br>
 * One of {@link #commit()} or {@link #rollback()} must always be called, otherwise the connection is never closed.
 * A DbTransaction is meant to be used by one thread only.
 * <br>
 * Every {@link SQLException} is rethrown as a {@link SqlRuntimeException}. A failing statement does not roll the
 * transaction back by itself: the caller is expected to catch the exception and call {@link #rollback()}.
 */
public class DbTransaction implements DbExecutor {

    private final Db db;
    private final Connection conn;

    /**
     * Creates a transaction: obtains a connection from the database and turns auto-commit off.
     * @param db a {@link Db} object to obtain connections to the database.
     * @throws SqlRuntimeException if the connection cannot be obtained or set up; in the latter case, the connection
     * is closed before the exception is thrown.
     */
    public DbTransaction(Db db) {
        this.db = db;
        Connection connection = null;
        try {
            connection = db.getConnection();
            connection.setAutoCommit(false);
        } catch (SQLException ex) {
            DbUtils.connectionSilentClose(connection);
            throw new SqlRuntimeException(ex);
        }
        conn = connection;
    }

    /**
     * {@inheritDoc}
     * @return the type of the underlying {@link Db}.
     */
    @Override
    public DbType dbType() {
        return db.getType();
    }

    /**
     * Use this method to update the database.
     * If you need to get the id of a newly created row, use {@link #createRecord(String, DbQuerySetup)}.
     * @param query SQL query.
     * @param querySetup an object implementing the {@link DbQuerySetup} interface, used to set up the parameters
     *                   for the update.
     * @return the number of database rows affected by the update.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown
     * as a SqlRuntimeException.
     * @see DbTransaction#createRecord(String, DbQuerySetup)
     */
    @Override
    public int processUpdate(String query, DbQuerySetup querySetup) {
        try {
            return DbUtils.processUpdate(conn, query, querySetup);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Same as {@link #processUpdate(String, DbQuerySetup)}.
     * @param query SQL query.
     * @param querySetup an object implementing the {@link DbQuerySetup} interface.
     * @return the number of database rows affected by the update.
     * @deprecated use {@link #processUpdate(String, DbQuerySetup)} instead. Will be removed in a future version.
     */
    @Deprecated(since = "2.4", forRemoval = true)
    public int addUpdate(String query, DbQuerySetup querySetup) {
        return processUpdate(query, querySetup);
    }

    /**
     * Use this method to update the database with a query that has no parameters.
     * If you need to get the id of a newly created row, use {@link #createRecord(String, DbQuerySetup)}.
     * @param query SQL query.
     * @return the number of database rows affected by the update.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown
     * as a SqlRuntimeException.
     * @see DbTransaction#createRecord(String, DbQuerySetup)
     */
    @Override
    public int processUpdate(String query) {
        try {
            return DbUtils.processUpdate(conn, query);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Use this method to insert a single new row in the database and obtain its ID.
     * If you need to insert more than one row at a time, use {@link #processUpdate(String, DbQuerySetup)} instead.
     * @param query SQL query used to insert the row.
     * @param querySetup an object implementing the {@link DbQuerySetup} interface, used to set up the data used
     *                   in the query.
     * @return the id of the newly created row as a long; if you need an int, you will have to cast it.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown
     * as a SqlRuntimeException.
     * @throws IllegalArgumentException if the number of rows affected in the database is not strictly one.
     * @see DbTransaction#processUpdate(String, DbQuerySetup)
     */
    @Override
    public long createRecord(String query, DbQuerySetup querySetup) {
        try {
            return DbUtils.createRecord(conn, query, querySetup);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Same as {@link #createRecord(String, DbQuerySetup)}.
     * @param query SQL query used to insert the row.
     * @param querySetup an object implementing the {@link DbQuerySetup} interface.
     * @return the id of the newly created row.
     * @deprecated use {@link #createRecord(String, DbQuerySetup)} instead. Will be removed in a future version.
     */
    @Deprecated(since = "2.4", forRemoval = true)
    public long addRecordCreation(String query, DbQuerySetup querySetup) {
        return createRecord(query, querySetup);
    }

    /**
     * Use this method to query the database.
     * @param query SQL query.
     * @param querySetup an object implementing the {@link DbQuerySetup} interface, used to set up the query
     *                   parameters.
     * @param queryProcess an object implementing the {@link DbQueryProcess} interface, used to process
     *                     the query results.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown
     * as a SqlRuntimeException.
     * @see DbTransaction#processQuery(String, DbQueryProcess)
     */
    @Override
    public void processQuery(String query, DbQuerySetup querySetup, DbQueryProcess queryProcess) {
        try {
            DbUtils.processQuery(conn, query, querySetup, queryProcess);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Same as {@link #processQuery(String, DbQuerySetup, DbQueryProcess)}.
     * @param query SQL query.
     * @param querySetup an object implementing the {@link DbQuerySetup} interface.
     * @param queryProcess an object implementing the {@link DbQueryProcess} interface.
     * @deprecated use {@link #processQuery(String, DbQuerySetup, DbQueryProcess)} instead. Will be removed in a future version.
     */
    @Deprecated(since = "2.4", forRemoval = true)
    public void addQuery(String query, DbQuerySetup querySetup, DbQueryProcess queryProcess) {
        processQuery(query, querySetup, queryProcess);
    }

    /**
     * Use this method to query the database with a query that has no parameters.
     * @param query SQL query.
     * @param queryProcess an object implementing the {@link DbQueryProcess} interface, used to process the query
     *                     results.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown
     * as a SqlRuntimeException.
     * @see DbTransaction#processQuery(String, DbQuerySetup, DbQueryProcess)
     */
    @Override
    public void processQuery(String query, DbQueryProcess queryProcess) {
        try {
            DbUtils.processQuery(conn, query, queryProcess);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Same as {@link #processQuery(String, DbQueryProcess)}.
     * @param query SQL query.
     * @param queryProcess an object implementing the {@link DbQueryProcess} interface.
     * @deprecated use {@link #processQuery(String, DbQueryProcess)} instead. Will be removed in a future version.
     */
    @Deprecated(since = "2.4", forRemoval = true)
    public void addQuery(String query, DbQueryProcess queryProcess) {
        processQuery(query, queryProcess);
    }

    /**
     * Use this method to query the database and retrieve the result.
     * @param query SQL query.
     * @param querySetup an object implementing the {@link DbQuerySetup} interface, used to set up the query
     *                   parameters.
     * @param queryRetrieveData an object implementing the {@link DbQueryRetrieveData} interface, used to process
     *                          the query results.
     * @param <T> type of query result.
     * @return result of the query.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown
     * as a SqlRuntimeException.
     * @see DbTransaction#processQuery(String, DbQueryRetrieveData)
     */
    @Override
    public <T> T processQuery(String query, DbQuerySetup querySetup, DbQueryRetrieveData<T> queryRetrieveData) {
        try {
            return DbUtils.processQuery(conn, query, querySetup, queryRetrieveData);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Same as {@link #processQuery(String, DbQuerySetup, DbQueryRetrieveData)}.
     * @param query SQL query.
     * @param querySetup an object implementing the {@link DbQuerySetup} interface.
     * @param queryRetrieveData an object implementing the {@link DbQueryRetrieveData} interface.
     * @param <T> type of query result.
     * @return result of the query.
     * @deprecated use {@link #processQuery(String, DbQuerySetup, DbQueryRetrieveData)} instead. Will be removed in a future version.
     */
    @Deprecated(since = "2.4", forRemoval = true)
    public <T> T addQuery(String query, DbQuerySetup querySetup, DbQueryRetrieveData<T> queryRetrieveData) {
        return processQuery(query, querySetup, queryRetrieveData);
    }

    /**
     * Use this method to query the database with a query that has no parameters and retrieve the result.
     * @param query SQL query.
     * @param queryRetrieveData an object implementing the {@link DbQueryRetrieveData} interface, used to process
     *                          the query results.
     * @param <T> type of query result.
     * @return result of the query.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown
     * as a SqlRuntimeException.
     * @see DbTransaction#processQuery(String, DbQuerySetup, DbQueryRetrieveData)
     */
    @Override
    public <T> T processQuery(String query, DbQueryRetrieveData<T> queryRetrieveData) {
        try {
            return DbUtils.processQuery(conn, query, queryRetrieveData);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Same as {@link #processQuery(String, DbQueryRetrieveData)}.
     * @param query SQL query.
     * @param queryRetrieveData an object implementing the {@link DbQueryRetrieveData} interface.
     * @param <T> type of query result.
     * @return result of the query.
     * @deprecated use {@link #processQuery(String, DbQueryRetrieveData)} instead. Will be removed in a future version.
     */
    @Deprecated(since = "2.4", forRemoval = true)
    public <T> T addQuery(String query, DbQueryRetrieveData<T> queryRetrieveData) {
        return processQuery(query, queryRetrieveData);
    }

    /**
     * Use this method to update the database by executing the same prepared statement several times.
     * @param query SQL query.
     * @param updates an object implementing the {@link DbUpdates} interface, used to execute the updates.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown
     * as a SqlRuntimeException.
     */
    @Override
    public void processUpdates(String query, DbUpdates updates) {
        try {
            DbUtils.processUpdates(conn, query, updates);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Same as {@link #processUpdates(String, DbUpdates)}.
     * @param query SQL query.
     * @param updates an object implementing the {@link DbUpdates} interface.
     * @deprecated use {@link #processUpdates(String, DbUpdates)} instead. Will be removed in a future version.
     */
    @Deprecated(since = "2.4", forRemoval = true)
    public void addUpdates(String query, DbUpdates updates) {
        processUpdates(query, updates);
    }

    /**
     * Use this method to execute the same prepared query several times and retrieve the aggregated result.
     * @param query SQL query.
     * @param queries an object implementing the {@link DbQueries} interface, used to run the queries and aggregate
     *                their result.
     * @param <T> type of queries result.
     * @return result of the queries.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown
     * as a SqlRuntimeException.
     * @see DbTransaction#processQueries(String, DbQueriesNoReturn)
     */
    @Override
    public <T> T processQueries(String query, DbQueries<T> queries) {
        try {
            return DbUtils.processQueries(conn, query, queries);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Same as {@link #processQueries(String, DbQueries)}.
     * @param query SQL query.
     * @param queries an object implementing the {@link DbQueries} interface.
     * @param <T> type of queries result.
     * @return result of the queries.
     * @deprecated use {@link #processQueries(String, DbQueries)} instead. Will be removed in a future version.
     */
    @Deprecated(since = "2.4", forRemoval = true)
    public <T> T addQueries(String query, DbQueries<T> queries) {
        return processQueries(query, queries);
    }

    /**
     * Use this method to execute the same prepared query several times without returning a result to the caller.
     * @param query SQL query.
     * @param queries an object implementing the {@link DbQueriesNoReturn} interface, used to run the queries and
     *                process their results.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown
     * as a SqlRuntimeException.
     * @see  DbTransaction#processQueries(String, DbQueries)
     */
    @Override
    public void processQueries(String query, DbQueriesNoReturn queries) {
        try {
            DbUtils.processQueries(conn, query, queries);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Same as {@link #processQueries(String, DbQueriesNoReturn)}.
     * @param query SQL query.
     * @param queries an object implementing the {@link DbQueriesNoReturn} interface.
     * @deprecated use {@link #processQueries(String, DbQueriesNoReturn)} instead. Will be removed in a future version.
     */
    @Deprecated(since = "2.4", forRemoval = true)
    public void addQueries(String query, DbQueriesNoReturn queries) {
        processQueries(query, queries);
    }

    /**
     * Commits the changes made through the other methods of this class, once you are done setting up the
     * transaction, then closes the connection.
     * <br>
     * If the commit fails, a rollback is attempted before the connection is closed.
     * @throws SqlRuntimeException if the commit fails or the connection cannot be closed.
     */
    public void commit() {
        try {
            conn.commit();
        } catch (SQLException ex) {
            silentRollback();
            DbUtils.connectionSilentClose(conn);
            throw new SqlRuntimeException(ex);
        }
        close();
    }

    /**
     * Rolls back all changes made through the other methods of this class, then closes the connection.
     * @throws SqlRuntimeException if the rollback fails or the connection cannot be closed.
     */
    public void rollback() {
        try {
            conn.rollback();
        } catch (SQLException ex) {
            DbUtils.connectionSilentClose(conn);
            throw new SqlRuntimeException(ex);
        }
        close();
    }

    private void silentRollback() {
        try {
            conn.rollback();
        } catch (SQLException ignore) { }
    }

    private void close() {
        try {
            conn.close();
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

}
