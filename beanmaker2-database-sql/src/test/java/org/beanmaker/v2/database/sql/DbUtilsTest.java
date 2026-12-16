package org.beanmaker.v2.database.sql;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DbUtilsTest {

    private final FakeJdbc.FakeConnection connection = new FakeJdbc.FakeConnection();
    private final Connection conn = connection.proxy();

    @Test
    void createRecordReturnsGeneratedKeyAndClosesResources() throws SQLException {
        connection.generatedKeys = List.of(99L);
        assertEquals(99L, DbUtils.createRecord(conn, "INSERT INTO t VALUES (?)", stat -> stat.setInt(1, 1)));

        var statement = connection.lastStatement();
        assertTrue(statement.closed);
        assertTrue(statement.lastResultSet.closed);
        assertFalse(connection.closed);
    }

    @Test
    void createRecordRejectsWrongRowCount() {
        connection.updateCount = 2;
        var ex = assertThrows(
                IllegalArgumentException.class,
                () -> DbUtils.createRecord(conn, "INSERT INTO t SELECT * FROM u", stat -> { }));
        assertTrue(ex.getMessage().contains("Rows affected: 2"));
        assertTrue(connection.lastStatement().closed);
    }

    @Test
    void createRecordFailsWithoutGeneratedKey() {
        connection.generatedKeys = List.of();
        var ex = assertThrows(
                SQLException.class,
                () -> DbUtils.createRecord(conn, "INSERT INTO t VALUES (1)", stat -> { }));
        assertEquals("Record creation query did not return a generated key.", ex.getMessage());
        assertTrue(connection.lastStatement().closed);
    }

    @Test
    void statementIsClosedWhenCallbackThrows() {
        assertThrows(SQLException.class, () -> DbUtils.processQueries(conn, "SELECT 1", (DbQueriesNoReturn) stat -> {
            throw new SQLException();
        }));
        assertTrue(connection.lastStatement().closed);
        assertFalse(connection.closed);
    }

    @Test
    void silentCloseAcceptsNull() {
        assertDoesNotThrow(() -> DbUtils.connectionSilentClose(null));
        assertDoesNotThrow(() -> DbUtils.preparedStatementSilentClose(null));
    }

    @Test
    void silentCloseSwallowsExceptions() {
        connection.failOnClose = new SQLException("close failed");
        assertDoesNotThrow(() -> DbUtils.connectionSilentClose(conn));
        assertTrue(connection.closed);
    }

}
