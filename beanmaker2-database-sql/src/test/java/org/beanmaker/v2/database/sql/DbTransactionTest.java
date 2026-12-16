package org.beanmaker.v2.database.sql;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DbTransactionTest {

    private final FakeJdbc.FakeConnection connection = new FakeJdbc.FakeConnection();

    @Test
    void constructorTurnsAutoCommitOff() {
        new DbTransaction(FakeJdbc.db(connection));
        assertFalse(connection.autoCommit);
        assertFalse(connection.closed);
    }

    @Test
    void failingSetAutoCommitClosesConnection() {
        connection.failOnSetAutoCommit = new SQLException("no");
        var ex = assertThrows(SqlRuntimeException.class, () -> new DbTransaction(FakeJdbc.db(connection)));
        assertSame(connection.failOnSetAutoCommit, ex.getSQLException());
        assertTrue(connection.closed);
    }

    @Test
    void statementsShareTheConnectionUntilCommit() {
        var transaction = new DbTransaction(FakeJdbc.db(connection));
        transaction.processUpdate("UPDATE t SET a=1");
        transaction.createRecord("INSERT INTO t VALUES (?)", stat -> stat.setInt(1, 1));
        transaction.processQuery("SELECT a FROM t", rs -> { });

        assertEquals(3, connection.statements.size());
        assertTrue(connection.statements.stream().allMatch(statement -> statement.closed));
        assertFalse(connection.closed);

        transaction.commit();
        assertEquals(1, connection.commitCount);
        assertEquals(0, connection.rollbackCount);
        assertTrue(connection.closed);
    }

    @Test
    void rollbackClosesConnection() {
        var transaction = new DbTransaction(FakeJdbc.db(connection));
        transaction.processUpdate("UPDATE t SET a=1");
        transaction.rollback();

        assertEquals(0, connection.commitCount);
        assertEquals(1, connection.rollbackCount);
        assertTrue(connection.closed);
    }

    @Test
    void failingCommitRollsBackAndClosesConnection() {
        var transaction = new DbTransaction(FakeJdbc.db(connection));
        connection.failOnCommit = new SQLException("commit failed");

        var ex = assertThrows(SqlRuntimeException.class, transaction::commit);
        assertSame(connection.failOnCommit, ex.getSQLException());
        assertEquals(1, connection.rollbackCount);
        assertTrue(connection.closed);
    }

    @Test
    void failingStatementDoesNotEndTransaction() {
        var transaction = new DbTransaction(FakeJdbc.db(connection));
        assertThrows(SqlRuntimeException.class, () -> transaction.processQuery("SELECT 1", (DbQueryProcess) rs -> {
            throw new SQLException();
        }));

        assertFalse(connection.closed);
        assertEquals(0, connection.rollbackCount);
        transaction.rollback();
        assertTrue(connection.closed);
    }

    @Test
    @SuppressWarnings("deprecation")
    void deprecatedMethodsDelegate() {
        var transaction = new DbTransaction(FakeJdbc.db(connection));
        connection.updateCount = 4;
        assertEquals(4, transaction.addUpdate("UPDATE t SET a=?", stat -> stat.setInt(1, 1)));
        connection.updateCount = 1;
        assertEquals(42L, transaction.addRecordCreation("INSERT INTO t VALUES (1)", stat -> { }));
    }

}
