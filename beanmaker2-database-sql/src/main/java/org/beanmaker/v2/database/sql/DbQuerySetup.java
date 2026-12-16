package org.beanmaker.v2.database.sql;

import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * In conjunction with the {@link DbAccess} or {@link DbTransaction} class, use implementations of this interface
 * to set the parameters of a prepared query or update before it is executed.
 */
public interface DbQuerySetup {

    /**
     * Implement this function to set the parameters of the PreparedStatement that will be handed to your class
     * by {@link DbAccess} or {@link DbTransaction}. The statement is executed after this function returns:
     * do not execute or close it.
     * @param stat the PreparedStatement to be set up by your code.
     * @throws SQLException if a database error occurs.
     */
    void setupPreparedStatement(PreparedStatement stat) throws SQLException;

}
