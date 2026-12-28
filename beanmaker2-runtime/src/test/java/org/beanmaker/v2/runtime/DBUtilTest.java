package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.Db;
import org.beanmaker.v2.database.sql.DbAccess;
import org.beanmaker.v2.database.sql.DbType;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the counts, on an in-memory H2 database, and the copy of timestamps.
 * <p>
 * Table {@code docs} contains three versions of document 1 and one version of document 4. View
 * {@code versioned_docs} contains the latest version of each document.
 */
class DBUtilTest {

    private static final DbBeanParameters PARAMETERS = new TestParameters();

    private static class TestDb implements Db {

        @Override
        public Connection getConnection() throws SQLException {
            return DriverManager.getConnection("jdbc:h2:mem:db_util;DB_CLOSE_DELAY=-1");
        }

        @Override
        public DbType getType() {
            return DbType.MYSQL;
        }
    }

    private static class TestParameters implements DbBeanParameters {

        @Override
        public DbBeanLocalization getLocalization() {
            throw new AssertionError("Must not be called");
        }

        @Override
        public DbBeanLocalization getLocalization(DbBeanLanguage language) {
            throw new AssertionError("Must not be called");
        }

        @Override
        public String getDatabaseTableName() {
            return "docs";
        }

        @Override
        public String getDatabaseFieldList() {
            return "id";
        }

        @Override
        public List<String> getDatabaseFields() {
            return List.of("id");
        }

        @Override
        public String getVersionedDatabaseViewName() {
            return "versioned_docs";
        }

        @Override
        public List<String> getNamingFields() {
            return List.of("id");
        }

        @Override
        public List<String> getOrderingFields() {
            return List.of("id");
        }
    }

    private final DbAccess dbAccess = new DbAccess(new TestDb());

    @BeforeEach
    void createTables() {
        dbAccess.processUpdate("CREATE TABLE docs (id BIGINT PRIMARY KEY, original BIGINT NOT NULL)");
        dbAccess.processUpdate("INSERT INTO docs (id, original) VALUES (1, 1), (2, 1), (3, 1), (4, 4)");
        dbAccess.processUpdate(
                "CREATE VIEW versioned_docs AS SELECT MAX(id) AS id, original FROM docs GROUP BY original");
    }

    @AfterEach
    void dropTables() {
        dbAccess.processUpdate("DROP ALL OBJECTS");
    }

    @Test
    void fullCounts() {
        assertEquals(4, DBUtil.getFullCount(PARAMETERS, dbAccess));
        assertEquals(2, DBUtil.getVersionedFullCount(PARAMETERS, dbAccess));
    }

    @Test
    void selectionCounts() {
        assertEquals(3, DBUtil.getSelectionCount(PARAMETERS, "original=1", null, dbAccess));
        assertEquals(3, DBUtil.getSelectionCount(PARAMETERS, "original=?", stat -> stat.setLong(1, 1), dbAccess));
        assertEquals(1, DBUtil.getVersionedSelectionCount(PARAMETERS, "original=1", null, dbAccess));
    }

    @Test
    void selectionCountsRequireAWhereClause() {
        for (String whereClause: new String[] { null, "", "  " }) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> DBUtil.getSelectionCount(PARAMETERS, whereClause, null, dbAccess));
            assertThrows(
                    IllegalArgumentException.class,
                    () -> DBUtil.getVersionedSelectionCount(PARAMETERS, whereClause, null, dbAccess));
        }
    }

    @Test
    void copyOfTimestampKeepsNanoseconds() {
        for (String value: List.of("2026-12-28 10:20:30.123456789", "1960-01-02 03:04:05.000000001")) {
            var timestamp = Timestamp.valueOf(value);
            var copy = DBUtil.copy(timestamp);
            assertEquals(timestamp, copy);
            assertNotSame(timestamp, copy);
        }
        assertNull(DBUtil.copy((Timestamp) null));
    }

}
