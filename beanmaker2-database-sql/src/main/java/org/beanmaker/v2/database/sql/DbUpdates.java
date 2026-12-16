package org.beanmaker.v2.database.sql;

import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * In conjunction with the {@link DbAccess} or {@link DbTransaction} class, use implementations of this interface
 * to run the same prepared update several times, with different parameters.
 */
public interface DbUpdates {

    /**
     * Implement this function to execute the updates with the PreparedStatement that will be handed to your class
     * by {@link DbAccess} or {@link DbTransaction}. Typically, for each update, you set the parameters and call
     * {@link PreparedStatement#executeUpdate()}, or use {@link PreparedStatement#addBatch()} and
     * {@link PreparedStatement#executeBatch()}.
     * <br>
     * The statement is closed by the caller after this function returns: do not close it or keep a reference to it.
     * @param stat the prepared statement, without parameters set.
     * @throws SQLException if a database error occurs.
     */
    void execute(PreparedStatement stat) throws SQLException;

}
