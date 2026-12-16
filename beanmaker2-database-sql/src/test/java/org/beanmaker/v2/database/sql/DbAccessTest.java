package org.beanmaker.v2.database.sql;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DbAccessTest {

    private final FakeJdbc.FakeConnection connection = new FakeJdbc.FakeConnection();
    private final DbAccess dbAccess = new DbAccess(FakeJdbc.db(connection, DbType.MYSQL));

    @Test
    void dbTypeComesFromDb() {
        assertEquals(DbType.MYSQL, dbAccess.dbType());
    }

    @Test
    void processUpdateSetsParametersAndClosesEverything() {
        connection.updateCount = 3;
        int count = dbAccess.processUpdate("UPDATE t SET a=? WHERE b=?", stat -> {
            stat.setInt(1, 5);
            stat.setString(2, "x");
        });

        assertEquals(3, count);
        var statement = connection.lastStatement();
        assertEquals("UPDATE t SET a=? WHERE b=?", statement.sql);
        assertEquals(5, statement.parameters.get(1));
        assertEquals("x", statement.parameters.get(2));
        assertTrue(statement.closed);
        assertEquals(1, connection.closeCount);
    }

    @Test
    void processUpdateWithoutSetup() {
        connection.updateCount = 7;
        assertEquals(7, dbAccess.processUpdate("DELETE FROM t"));
        assertTrue(connection.lastStatement().closed);
        assertTrue(connection.closed);
    }

    @Test
    void createRecordReturnsGeneratedKey() {
        connection.generatedKeys = List.of(123L);
        assertEquals(123L, dbAccess.createRecord("INSERT INTO t (a) VALUES (?)", stat -> stat.setInt(1, 1)));
        assertTrue(connection.closed);
    }

    @Test
    void processQueryReturnsResultAndClosesResultSet() {
        connection.queryRows = List.of(1L, 2L, 3L);
        long sum = dbAccess.processQuery("SELECT a FROM t", rs -> {
            long total = 0;
            while (rs.next())
                total += rs.getLong(1);
            return total;
        });

        assertEquals(6L, sum);
        assertTrue(connection.lastStatement().lastResultSet.closed);
        assertTrue(connection.closed);
    }

    @Test
    void processQueryWithSetupAndProcess() {
        connection.queryRows = List.of(10L);
        List<Long> values = new ArrayList<>();
        dbAccess.processQuery("SELECT a FROM t WHERE b=?", stat -> stat.setLong(1, 9L), rs -> {
            while (rs.next())
                values.add(rs.getLong(1));
        });

        assertEquals(List.of(10L), values);
        assertEquals(9L, connection.lastStatement().parameters.get(1));
        assertTrue(connection.closed);
    }

    @Test
    void processUpdatesAndQueriesReceiveTheStatement() {
        dbAccess.processUpdates("UPDATE t SET a=?", stat -> {
            stat.setInt(1, 1);
            stat.executeUpdate();
            stat.setInt(1, 2);
            stat.executeUpdate();
        });
        assertEquals(2, connection.lastStatement().executeCount);
        assertTrue(connection.lastStatement().closed);

        int executions = dbAccess.processQueries("SELECT a FROM t WHERE b=?", stat -> {
            stat.executeQuery();
            stat.executeQuery();
            stat.executeQuery();
            return 3;
        });
        assertEquals(3, executions);
        assertEquals(3, connection.lastStatement().executeCount);
        assertEquals(2, connection.closeCount);
    }

    @Test
    void sqlExceptionIsWrappedAndConnectionClosed() {
        var cause = new SQLException("boom");
        var ex = assertThrows(SqlRuntimeException.class, () -> dbAccess.processQuery("SELECT 1", (DbQueryProcess) rs -> {
            throw cause;
        }));

        assertSame(cause, ex.getSQLException());
        assertSame(cause, ex.getCause());
        assertEquals("boom", ex.getMessage());
        assertTrue(connection.lastStatement().closed);
        assertTrue(connection.closed);
    }

    @Test
    void runtimeExceptionFromCallbackPassesThroughAndConnectionClosed() {
        assertThrows(IllegalStateException.class, () -> dbAccess.processUpdate("UPDATE t SET a=1", stat -> {
            throw new IllegalStateException();
        }));

        assertTrue(connection.lastStatement().closed);
        assertTrue(connection.closed);
    }

    @Test
    void closeFailureIsReported() {
        connection.failOnClose = new SQLException("close failed");
        var ex = assertThrows(SqlRuntimeException.class, () -> dbAccess.processUpdate("DELETE FROM t"));
        assertSame(connection.failOnClose, ex.getSQLException());
    }

}
