package org.beanmaker.v2.database.sql;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Runs SQL statements outside of any explicit transaction.
 * <br>
 * Each call obtains a new connection from the {@link Db}, runs a single prepared statement in auto-commit mode,
 * and closes the connection before returning, even if an exception is thrown. An instance holds no connection
 * and can therefore be kept for the lifetime of the application and shared between threads, as long as the
 * {@link Db} can.
 * <br>
 * Use a {@link DbTransaction} when several statements must succeed or fail together.
 * <br>
 * Every {@link SQLException} is rethrown as a {@link SqlRuntimeException}.
 */
public class DbAccess implements DbExecutor {

    private final Db db;

    /**
     * Creates a DbAccess object.
     * @param db a {@link Db} object to get connections to the database.
     */
    public DbAccess(Db db) {
        this.db = db;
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
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown as a
     * SqlRuntimeException.
     * @see DbAccess#createRecord(String, DbQuerySetup)
     */
    @Override
    public int processUpdate(String query, DbQuerySetup querySetup) {
        try (Connection conn = db.getConnection()) {
            return DbUtils.processUpdate(conn, query, querySetup);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Use this method to update the database with a query that has no parameters.
     * If you need to get the id of a newly created row, use {@link #createRecord(String, DbQuerySetup)}.
     * @param query SQL query.
     * @return the number of database rows affected by the update.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown as a
     * SqlRuntimeException.
     * @see DbAccess#createRecord(String, DbQuerySetup)
     */
    @Override
    public int processUpdate(String query) {
        try (Connection conn = db.getConnection()) {
            return DbUtils.processUpdate(conn, query);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Use this method to insert a single new row in the database and obtain its ID.
     * If you need to insert more than one row at a time, use {@link #processUpdate(String, DbQuerySetup)} instead.
     * @param query SQL query used to insert the row.
     * @param querySetup an object implementing the {@link DbQuerySetup} interface, used to set up the data used in
     *                   the query.
     * @return the id of the newly created row as a long; if you need an int, you will have to cast it.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown as a
     * SqlRuntimeException.
     * @throws IllegalArgumentException if the number of rows affected in the database is not strictly one.
     * @see DbAccess#processUpdate(String, DbQuerySetup)
     */
    @Override
    public long createRecord(String query, DbQuerySetup querySetup) {
        try (Connection conn = db.getConnection()) {
            return DbUtils.createRecord(conn, query, querySetup);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Use this method to query the database.
     * @param query SQL query.
     * @param querySetup an object implementing the {@link DbQuerySetup} interface, used to set up the query
     *                   parameters.
     * @param queryProcess an object implementing the {@link DbQueryProcess} interface, used to process the query
     *                     results.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown as a
     * SqlRuntimeException.
     * @see DbAccess#processQuery(String, DbQueryProcess)
     */
    @Override
    public void processQuery(String query, DbQuerySetup querySetup, DbQueryProcess queryProcess) {
        try (Connection conn = db.getConnection()) {
            DbUtils.processQuery(conn, query, querySetup, queryProcess);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Use this method to query the database with a query that has no parameters.
     * @param query SQL query.
     * @param queryProcess an object implementing the {@link DbQueryProcess} interface, used to process the query
     *                     results.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown as a
     * SqlRuntimeException.
     * @see DbAccess#processQuery(String, DbQuerySetup, DbQueryProcess)
     */
    @Override
    public void processQuery(String query, DbQueryProcess queryProcess) {
        try (Connection conn = db.getConnection()) {
            DbUtils.processQuery(conn, query, queryProcess);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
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
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown as a
     * SqlRuntimeException.
     * @see DbAccess#processQuery(String, DbQueryRetrieveData)
     */
    @Override
    public <T> T processQuery(String query, DbQuerySetup querySetup, DbQueryRetrieveData<T> queryRetrieveData) {
        try (Connection conn = db.getConnection()) {
            return DbUtils.processQuery(conn, query, querySetup, queryRetrieveData);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Use this method to query the database with a query that has no parameters and retrieve the result.
     * @param query SQL query.
     * @param retrieveData an object implementing the {@link DbQueryRetrieveData} interface, used to process the
     *                     query results.
     * @param <T> type of query result.
     * @return result of the query.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown as a
     * SqlRuntimeException.
     * @see DbAccess#processQuery(String, DbQuerySetup, DbQueryRetrieveData)
     */
    @Override
    public <T> T processQuery(String query, DbQueryRetrieveData<T> retrieveData) {
        try (Connection conn = db.getConnection()) {
            return DbUtils.processQuery(conn, query, retrieveData);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Use this method to update the database by executing the same prepared statement several times.
     * <br>
     * The statements are run in auto-commit mode: if one fails, the previous ones are not rolled back.
     * Use a {@link DbTransaction} if they must succeed or fail together.
     * @param query SQL query.
     * @param updates an object implementing the {@link DbUpdates} interface, used to execute the updates.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown as a
     * SqlRuntimeException.
     */
    @Override
    public void processUpdates(String query, DbUpdates updates) {
        try (Connection conn = db.getConnection()) {
            DbUtils.processUpdates(conn, query, updates);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Use this method to execute the same prepared query several times and retrieve the aggregated result.
     * @param query SQL query.
     * @param queries an object implementing the {@link DbQueries} interface, used to run the queries and aggregate
     *                their result.
     * @param <T> type of queries result.
     * @return result of the queries.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown as a
     * SqlRuntimeException.
     * @see DbAccess#processQueries(String, DbQueriesNoReturn)
     */
    @Override
    public <T> T processQueries(String query, DbQueries<T> queries) {
        try (Connection conn = db.getConnection()) {
            return DbUtils.processQueries(conn, query, queries);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

    /**
     * Use this method to execute the same prepared query several times without returning a result to the caller.
     * @param query SQL query.
     * @param queries an object implementing the {@link DbQueriesNoReturn} interface, used to run the queries and
     *                process their results.
     * @throws SqlRuntimeException if an SQLException is thrown during database access, it will be rethrown as a
     * SqlRuntimeException.
     * @see DbAccess#processQueries(String, DbQueries)
     */
    @Override
    public void processQueries(String query, DbQueriesNoReturn queries) {
        try (Connection conn = db.getConnection()) {
            DbUtils.processQueries(conn, query, queries);
        } catch (SQLException ex) {
            throw new SqlRuntimeException(ex);
        }
    }

}
