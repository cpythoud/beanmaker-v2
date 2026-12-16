package org.beanmaker.v2.database.sql;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * In conjunction with the {@link DbAccess} or {@link DbTransaction} class, use implementations of this interface
 * to process the results of a database query, when no value needs to be returned to the caller
 * (for example, to fill a collection that already exists).
 * @see DbQueryRetrieveData
 */
public interface DbQueryProcess {

    /**
     * Implement this function to process the ResultSet that will be handed to your class
     * by {@link DbAccess} or {@link DbTransaction}.
     * <br>
     * The ResultSet is closed by the caller after this function returns: do not keep a reference to it.
     * @param rs the ResultSet from the execution of the query, positioned before the first row.
     * @throws SQLException if a database error occurs.
     */
    void processResultSet(ResultSet rs) throws SQLException;

}
