package org.beanmaker.v2.database.sql;

import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * In conjunction with the {@link DbAccess} or {@link DbTransaction} class, use implementations of this interface
 * to run the same prepared query several times, with different parameters, and aggregate the results.
 * @param <T> type of the aggregated result.
 * @see DbQueriesNoReturn
 */
public interface DbQueries<T> {

    /**
     * Implement this function to run the queries with the PreparedStatement that will be handed to your class
     * by {@link DbAccess} or {@link DbTransaction}. Typically, for each query, you set the parameters, call
     * {@link PreparedStatement#executeQuery()} and read the ResultSet.
     * <br>
     * The statement is closed by the caller after this function returns: do not close it, and do not keep a
     * reference to it or to its result sets.
     * @param stat the prepared statement, without parameters set.
     * @return the aggregated result of the queries.
     * @throws SQLException if a database error occurs.
     */
    T process(PreparedStatement stat) throws SQLException;

}
