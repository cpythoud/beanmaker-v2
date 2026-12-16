package org.beanmaker.v2.database.sql;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * In conjunction with the {@link DbAccess} or {@link DbTransaction} class, use implementations of this interface
 * to turn the results of a database query into a value returned to the caller.
 * @param <T> type of the value extracted from the query results.
 * @see DbQueryProcess
 */
public interface DbQueryRetrieveData<T> {

    /**
     * Implement this function to process the ResultSet that will be handed to your class
     * by {@link DbAccess} or {@link DbTransaction}.
     * <br>
     * The ResultSet is closed by the caller after this function returns: extract the data you need and do not
     * return or keep a reference to it.
     * @param rs the ResultSet from the execution of the query, positioned before the first row.
     * @return the data extracted from the ResultSet.
     * @throws SQLException if a database error occurs.
     */
    T processResultSet(ResultSet rs) throws SQLException;

}
