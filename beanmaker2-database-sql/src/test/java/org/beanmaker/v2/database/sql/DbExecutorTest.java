package org.beanmaker.v2.database.sql;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DbExecutorTest {

    private final FakeJdbc.FakeConnection connection = new FakeJdbc.FakeConnection();

    private static SecureQuery deleteQuery() {
        return SecureQuery.builder("DELETE FROM [TABLE_1] WHERE [FIELD_1]=?")
                .table(1, "users")
                .field(1, "id")
                .build();
    }

    @Test
    void secureQueryIsParsedWithExecutorDbType() {
        DbExecutor executor = new DbAccess(FakeJdbc.db(connection, DbType.MYSQL));
        executor.processUpdate(deleteQuery(), stat -> stat.setLong(1, 1L));
        assertEquals("DELETE FROM `users` WHERE `id`=?", connection.lastStatement().sql);

        DbExecutor generic = new DbAccess(FakeJdbc.db(connection, DbType.GENERIC_SQL));
        generic.processUpdate(deleteQuery(), stat -> stat.setLong(1, 1L));
        assertEquals("DELETE FROM users WHERE id=?", connection.lastStatement().sql);
    }

    @Test
    void dbQueryOverloadsAcceptBothForms() {
        DbExecutor executor = new DbTransaction(FakeJdbc.db(connection, DbType.MYSQL));
        executor.processUpdate(DbQuery.of(deleteQuery()), stat -> stat.setLong(1, 1L));
        assertEquals("DELETE FROM `users` WHERE `id`=?", connection.lastStatement().sql);

        executor.processUpdate(DbQuery.of("DELETE FROM users"));
        assertEquals("DELETE FROM users", connection.lastStatement().sql);
    }

    @Test
    void invalidSecureQueryFailsBeforeReachingTheDatabase() {
        DbExecutor executor = new DbAccess(FakeJdbc.db(connection, DbType.MYSQL));
        var query = SecureQuery.builder("SELECT * FROM [TABLE_1]").table(1, "users; DROP TABLE users").build();

        assertThrows(IllegalArgumentException.class, () -> executor.processQuery(query, rs -> { }));
        assertTrue(connection.statements.isEmpty());
    }

    @Test
    void dbQueryRejectsNull() {
        assertThrows(NullPointerException.class, () -> DbQuery.of((String) null));
        assertThrows(NullPointerException.class, () -> DbQuery.of((SecureQuery) null));
    }

    @Test
    void rawDbQueryIgnoresDbType() {
        assertEquals("SELECT [TABLE_1]", DbQuery.of("SELECT [TABLE_1]").parse(DbType.MYSQL));
    }

}
