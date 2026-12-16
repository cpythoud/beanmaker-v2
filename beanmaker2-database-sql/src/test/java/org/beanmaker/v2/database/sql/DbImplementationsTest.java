package org.beanmaker.v2.database.sql;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DbImplementationsTest {

    @Test
    void jdbcDriverConstructorFailsOnUnknownDriver() {
        var ex = assertThrows(
                RuntimeException.class,
                () -> new DbFromJDBCDriver("com.example.NoSuchDriver", "jdbc:none:", "user", "pwd"));
        assertInstanceOf(ClassNotFoundException.class, ex.getCause());
    }

    @Test
    void jdbcDriverDefaultsToGenericSql() {
        var db = new DbFromJDBCDriver(DbImplementationsTest.class.getName(), "jdbc:none:", "user", "pwd");
        assertEquals(DbType.GENERIC_SQL, db.getType());
    }

    @Test
    void dataSourceProvidesConnectionsAndType() throws SQLException {
        var connection = new FakeJdbc.FakeConnection();
        var db = new DbFromDataSource(FakeJdbc.dataSource(connection), DbType.MYSQL);
        assertEquals(DbType.MYSQL, db.getType());

        db.getConnection().close();
        assertTrue(connection.closed);

        assertEquals(DbType.GENERIC_SQL, new DbFromDataSource(FakeJdbc.dataSource(connection)).getType());
    }

    @Test
    void dbTypePolicies() {
        assertEquals(SqlIdentifierPolicy.MYSQL, DbType.MYSQL.getSqlIdentifierPolicy());
        assertEquals(SqlIdentifierPolicy.STRICT, DbType.GENERIC_SQL.getSqlIdentifierPolicy());
        assertEquals(SqlIdentifierPolicy.STRICT, DbType.POSTGRESQL.getSqlIdentifierPolicy());
        assertEquals(SqlIdentifierPolicy.STRICT, DbType.SQLITE.getSqlIdentifierPolicy());
    }

}
