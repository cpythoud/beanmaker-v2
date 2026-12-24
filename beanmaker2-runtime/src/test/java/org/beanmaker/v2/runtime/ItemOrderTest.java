package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.Db;
import org.beanmaker.v2.database.sql.DbAccess;
import org.beanmaker.v2.database.sql.DbTransaction;
import org.beanmaker.v2.database.sql.DbType;
import org.beanmaker.v2.database.sql.SqlRuntimeException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the moves, deletions, updates and changes of group of beans with an item order, on an in-memory H2 database.
 * <p>
 * Table {@code items}: beans 1 to 4 have no group (NULL), beans 11 to 14 are in group 1, beans 21 to 24 in group 2.
 * Table {@code languages}: beans 1 to 5, with a global order.
 */
class ItemOrderTest {

    private static class TestDb implements Db {

        private final List<Connection> connections = new ArrayList<>();

        @Override
        public Connection getConnection() throws SQLException {
            var connection = DriverManager.getConnection("jdbc:h2:mem:item_order;DB_CLOSE_DELAY=-1");
            connections.add(connection);
            return connection;
        }

        @Override
        public DbType getType() {
            return DbType.MYSQL;
        }

        void assertAllConnectionsClosed() throws SQLException {
            for (var connection: connections)
                assertTrue(connection.isClosed(), "A connection was left open");
        }
    }

    private static class TestLocalization extends DbBeanLocalization {

        TestLocalization() {
            super(null, "test", "Test", null);
        }
    }

    private record TestParameters(String table, ItemOrderManager manager) implements DbBeanParameters {

        @Override
        public DbBeanLocalization getLocalization() {
            return new TestLocalization();
        }

        @Override
        public DbBeanLocalization getLocalization(DbBeanLanguage language) {
            return new TestLocalization();
        }

        @Override
        public ItemOrderManager getItemOrderManager() {
            return manager;
        }

        @Override
        public String getDatabaseTableName() {
            return table;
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
        public List<String> getNamingFields() {
            return List.of("id");
        }

        @Override
        public List<String> getOrderingFields() {
            return List.of("item_order");
        }
    }

    /** An editor that is never valid, as an old record that does not follow a new validation rule. */
    private class LanguageEditor extends DbBeanEditorWithItemOrder {

        LanguageEditor(long id) {
            super(new TestParameters("languages", new ItemOrderManager("languages")), dbAccess, db);
            setId(id);
        }

        @Override
        public void setId(long id, DbTransaction transaction) {
            this.id = id;
            initItemOrder(queryLong("SELECT item_order FROM languages WHERE id=" + id));
        }

        @Override
        public void setIdOrSid(String idOrSid, DbTransaction transaction) {
            setId(Long.parseLong(idOrSid), transaction);
        }

        @Override
        protected long createRecord(DbTransaction transaction) {
            throw new AssertionError("Must not be called");
        }

        @Override
        protected void updateRecord(DbTransaction transaction) {
            throw new AssertionError("Must not be called");
        }

        @Override
        protected boolean isDataOK(DbTransaction transaction) {
            return false;
        }

        @Override
        public void reset(DbTransaction transaction) { }

        @Override
        protected DbTransaction createDBTransaction() {
            return new DbTransaction(db);
        }

        @Override
        public DbBeanEditorInterface duplicate(DbTransaction transaction) {
            throw new UnsupportedOperationException();
        }
    }

    private class ItemEditor extends DbBeanEditorWithItemOrderAndSecondaryField {

        private long idGroup;

        ItemEditor(long id) {
            super(new TestParameters("items", new ItemOrderManager("items", "id_group")), dbAccess, db);
            if (id > 0)
                setId(id);
        }

        @Override
        public void setId(long id, DbTransaction transaction) {
            this.id = id;
            initItemOrder(queryLong("SELECT item_order FROM items WHERE id=" + id));
            idGroup = queryLong("SELECT id_group FROM items WHERE id=" + id);
        }

        @Override
        public void setIdOrSid(String idOrSid, DbTransaction transaction) {
            setId(Long.parseLong(idOrSid), transaction);
        }

        @Override
        public long getItemOrderSecondaryFieldID() {
            return idGroup;
        }

        @Override
        protected long createRecord(DbTransaction transaction) {
            throw new AssertionError("Must not be called");
        }

        @Override
        protected void updateRecord(DbTransaction transaction) {
            throw new AssertionError("Must not be called");
        }

        @Override
        protected boolean isDataOK(DbTransaction transaction) {
            return false;
        }

        @Override
        public void reset(DbTransaction transaction) { }

        @Override
        protected DbTransaction createDBTransaction() {
            return new DbTransaction(db);
        }

        @Override
        public DbBeanEditorInterface duplicate(DbTransaction transaction) {
            throw new UnsupportedOperationException();
        }
    }

    /** An editor that can be saved, with the same {@code updateRecord()} function as generated code. */
    private class ValidItemEditor extends ItemEditor {

        ValidItemEditor(long id) {
            super(id);
        }

        void setIdGroup(long idGroup) {
            super.idGroup = idGroup;
        }

        @Override
        protected void updateRecord(DbTransaction transaction) {
            updateItemOrder(transaction);
            writeFields(transaction, "");
        }

        void writeFields(DbTransaction transaction, String itemOrderAssignment) {
            long idGroup = getItemOrderSecondaryFieldID();
            transaction.processUpdate(
                    "UPDATE items SET id_group=" + (idGroup == 0 ? "NULL" : idGroup) + itemOrderAssignment
                            + " WHERE id=" + id
            );
        }

        @Override
        protected boolean isDataOK(DbTransaction transaction) {
            return true;
        }
    }

    /** A valid editor of a bean with a global order, with the same {@code updateRecord()} function as generated code. */
    private class ValidLanguageEditor extends LanguageEditor {

        ValidLanguageEditor(long id) {
            super(id);
        }

        @Override
        protected void updateRecord(DbTransaction transaction) {
            updateItemOrder(transaction);
        }

        @Override
        protected boolean isDataOK(DbTransaction transaction) {
            return true;
        }
    }

    private final TestDb db = new TestDb();
    private final DbAccess dbAccess = new DbAccess(db);

    @BeforeEach
    void createTables() {
        update("CREATE TABLE items (id INT PRIMARY KEY, id_group INT NULL, item_order INT NOT NULL)");
        update("CREATE TABLE languages (id INT PRIMARY KEY, item_order INT NOT NULL)");
        for (int group = 0; group < 3; ++group)
            for (int i = 1; i <= 4; ++i)
                update("INSERT INTO items VALUES (" + (group * 10 + i) + ", " + (group == 0 ? "NULL" : group) + ", " + i + ")");
        for (int i = 1; i <= 5; ++i)
            update("INSERT INTO languages VALUES (" + i + ", " + i + ")");
    }

    @AfterEach
    void dropTables() throws SQLException {
        db.assertAllConnectionsClosed();
        update("DROP ALL OBJECTS");
    }

    private void update(String query) {
        dbAccess.processUpdate(query);
    }

    private long queryLong(String query) {
        return dbAccess.processQuery(query, rs -> {
            rs.next();
            return rs.getLong(1);
        });
    }

    private String order(String table, String condition) {
        return dbAccess.processQuery(
                "SELECT id, item_order FROM " + table + " WHERE " + condition + " ORDER BY item_order, id",
                rs -> {
                    var order = new ArrayList<String>();
                    while (rs.next())
                        order.add(rs.getLong(1) + "@" + rs.getLong(2));
                    return String.join(" ", order);
                }
        );
    }

    private void assertItems(String noGroup, String group1, String group2) {
        assertEquals(noGroup, order("items", "id_group IS NULL"));
        assertEquals(group1, order("items", "id_group=1"));
        assertEquals(group2, order("items", "id_group=2"));
    }

    private static final String NO_GROUP = "1@1 2@2 3@3 4@4";
    private static final String GROUP_1 = "11@1 12@2 13@3 14@4";
    private static final String GROUP_2 = "21@1 22@2 23@3 24@4";

    // * Moves inside a group. The editors are not valid and cannot be saved: a move must not try to

    @Test
    void moveAfterPreviousBean() {
        var editor = new ItemEditor(14);
        editor.itemOrderMoveAfter(new ItemEditor(11));
        assertItems(NO_GROUP, "11@1 14@2 12@3 13@4", GROUP_2);
        assertEquals(2, editor.getItemOrder());
    }

    @Test
    void moveAfterNextBean() {
        var editor = new ItemEditor(11);
        editor.itemOrderMoveAfter(new ItemEditor(13));
        assertItems(NO_GROUP, "12@1 13@2 11@3 14@4", GROUP_2);
        assertEquals(3, editor.getItemOrder());
    }

    @Test
    void moveBeforePreviousBean() {
        new ItemEditor(13).itemOrderMoveBefore(new ItemEditor(11));
        assertItems(NO_GROUP, "13@1 11@2 12@3 14@4", GROUP_2);
    }

    @Test
    void moveBeforeNextBean() {
        new ItemEditor(11).itemOrderMoveBefore(new ItemEditor(14));
        assertItems(NO_GROUP, "12@1 13@2 11@3 14@4", GROUP_2);
    }

    @Test
    void moveWithoutEffect() {
        new ItemEditor(12).itemOrderMoveAfter(new ItemEditor(11));
        new ItemEditor(12).itemOrderMoveBefore(new ItemEditor(13));
        assertItems(NO_GROUP, GROUP_1, GROUP_2);
    }

    @Test
    void moveNextToItself() {
        var editor = new ItemEditor(11);
        editor.itemOrderMoveBefore(new ItemEditor(11));
        editor.itemOrderMoveAfter(new ItemEditor(11));
        assertItems(NO_GROUP, GROUP_1, GROUP_2);
        assertEquals(1, editor.getItemOrder());
    }

    @Test
    void moveWithoutGroup() {
        new ItemEditor(4).itemOrderMoveAfter(new ItemEditor(1));
        assertItems("1@1 4@2 2@3 3@4", GROUP_1, GROUP_2);
        new ItemEditor(1).itemOrderMoveAfter(new ItemEditor(3));
        assertItems("4@1 2@2 3@3 1@4", GROUP_1, GROUP_2);
    }

    @Test
    void moveInGlobalOrder() {
        new LanguageEditor(5).itemOrderMoveAfter(new LanguageEditor(2));
        assertEquals("1@1 2@2 5@3 3@4 4@5", order("languages", "1=1"));
        new LanguageEditor(1).itemOrderMoveBefore(new LanguageEditor(4));
        assertEquals("2@1 5@2 3@3 1@4 4@5", order("languages", "1=1"));
    }

    @Test
    void moveUsesPositionsFromDatabase() {
        var editor = new ItemEditor(14);
        var companion = new ItemEditor(11);
        new ItemEditor(13).itemOrderMoveBefore(new ItemEditor(11));
        editor.itemOrderMoveAfter(companion);
        assertItems(NO_GROUP, "13@1 11@2 14@3 12@4", GROUP_2);
    }

    // * Invalid moves

    @Test
    void moveToOtherGroupIsRejected() {
        var editor = new ItemEditor(23);
        assertThrows(IllegalArgumentException.class, () -> editor.itemOrderMoveAfter(new ItemEditor(14)));
        assertThrows(IllegalArgumentException.class, () -> editor.itemOrderMoveBefore(new ItemEditor(11)));
        assertThrows(IllegalArgumentException.class, () -> editor.itemOrderMoveAfter(new ItemEditor(1)));
        assertThrows(IllegalArgumentException.class, () -> new ItemEditor(1).itemOrderMoveAfter(editor));
        assertItems(NO_GROUP, GROUP_1, GROUP_2);
        assertEquals(3, editor.getItemOrder());
    }

    @Test
    void moveOfUnsavedBeanIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ItemEditor(0).itemOrderMoveAfter(new ItemEditor(11)));
        assertThrows(IllegalArgumentException.class, () -> new ItemEditor(11).itemOrderMoveAfter(new ItemEditor(0)));
        assertItems(NO_GROUP, GROUP_1, GROUP_2);
    }

    @Test
    void failedMoveIsRolledBack() {
        // * Moving bean 1 last succeeds in shifting the other beans, then violates the CHECK constraint added here
        update("UPDATE languages SET item_order=99 WHERE id=5");
        update("ALTER TABLE languages ADD CHECK (id <> 1 OR item_order < 50)");
        var editor = new LanguageEditor(1);
        assertThrows(SqlRuntimeException.class, () -> editor.itemOrderMoveAfter(new LanguageEditor(5)));
        assertEquals("1@1 2@2 3@3 4@4 5@99", order("languages", "1=1"));
        assertEquals(1, editor.getItemOrder());
    }

    @Test
    @SuppressWarnings("removal")
    void failedMoveUpIsRolledBack() {
        update("DELETE FROM languages WHERE id=2");
        assertThrows(IllegalArgumentException.class, () -> new LanguageEditor(3).itemOrderMoveUp());
        assertEquals("1@1 3@3 4@4 5@5", order("languages", "1=1"));
    }

    // * Moves by one position, supported until they are removed

    @Test
    @SuppressWarnings("removal")
    void moveUpAndDown() {
        new ItemEditor(12).itemOrderMoveUp();
        assertItems(NO_GROUP, "12@1 11@2 13@3 14@4", GROUP_2);
        new ItemEditor(11).itemOrderMoveDown();
        assertItems(NO_GROUP, "12@1 13@2 11@3 14@4", GROUP_2);
    }

    // * Deletions

    @Test
    void deleteClosesGap() {
        new ItemEditor(12).delete();
        new ItemEditor(24).delete();
        new ItemEditor(1).delete();
        new LanguageEditor(2).delete();
        assertItems("2@1 3@2 4@3", "11@1 13@2 14@3", "21@1 22@2 23@3");
        assertEquals("1@1 3@2 4@3 5@4", order("languages", "1=1"));
    }

    @Test
    void deleteSeveralBeansInOneTransaction() {
        var first = new ItemEditor(11);
        var second = new ItemEditor(12);
        var transaction = new DbTransaction(db);
        first.delete(transaction);
        second.delete(transaction);
        transaction.commit();
        assertItems(NO_GROUP, "13@1 14@2", GROUP_2);
    }

    @Test
    void deleteAfterCreationInSameTransaction() {
        var transaction = new DbTransaction(db);
        transaction.processUpdate("INSERT INTO items VALUES (15, 1, 5)");
        new ItemEditor(14).delete(transaction);
        transaction.commit();
        assertItems(NO_GROUP, "11@1 12@2 13@3 15@4", GROUP_2);
    }

    @Test
    void failedDeleteIsRolledBack() {
        var editor = new LanguageEditor(2) {
            @Override
            protected void deleteExtraDbActions(DbTransaction transaction) {
                throw new IllegalStateException("Failure after the deletion");
            }
        };
        assertThrows(IllegalStateException.class, editor::delete);
        assertEquals("1@1 2@2 3@3 4@4 5@5", order("languages", "1=1"));
        assertEquals(2, editor.getId());
    }

    @Test
    void deleteBeanAlreadyDeleted() {
        var editor = new ItemEditor(12);
        new ItemEditor(12).delete();
        editor.delete();
        assertItems(NO_GROUP, "11@1 13@2 14@3", GROUP_2);
    }

    // * Changes of the secondary field

    private static final String GROUP_1_WITHOUT_12 = "11@1 13@2 14@3";

    @Test
    void changeGroup() {
        var editor = new ValidItemEditor(12);
        editor.setIdGroup(2);
        editor.updateDB();
        assertItems(NO_GROUP, GROUP_1_WITHOUT_12, "21@1 22@2 23@3 24@4 12@5");
        assertEquals(5, editor.getItemOrder());
    }

    @Test
    void changeToEmptyGroup() {
        var editor = new ValidItemEditor(12);
        editor.setIdGroup(3);
        editor.updateDB();
        assertItems(NO_GROUP, GROUP_1_WITHOUT_12, GROUP_2);
        assertEquals("12@1", order("items", "id_group=3"));
    }

    @Test
    void updateWithoutChangeOfGroup() {
        new ValidItemEditor(12).updateDB();
        assertItems(NO_GROUP, GROUP_1, GROUP_2);
    }

    @Test
    void changeGroupTwiceBeforeUpdate() {
        var editor = new ValidItemEditor(12);
        editor.setIdGroup(2);
        editor.setIdGroup(3);
        editor.updateDB();
        assertItems(NO_GROUP, GROUP_1_WITHOUT_12, GROUP_2);
        assertEquals("12@1", order("items", "id_group=3"));
    }

    @Test
    void changeGroupAndBackBeforeUpdate() {
        var editor = new ValidItemEditor(12);
        editor.setIdGroup(2);
        editor.setIdGroup(1);
        editor.updateDB();
        assertItems(NO_GROUP, GROUP_1, GROUP_2);
    }

    @Test
    void updateTwiceAfterChangeOfGroup() {
        var editor = new ValidItemEditor(12);
        editor.setIdGroup(2);
        editor.updateDB();
        editor.updateDB();
        assertItems(NO_GROUP, GROUP_1_WITHOUT_12, "21@1 22@2 23@3 24@4 12@5");
    }

    @Test
    void successiveChangesOfGroup() {
        var editor = new ValidItemEditor(12);
        editor.setIdGroup(2);
        editor.updateDB();
        editor.setIdGroup(1);
        editor.updateDB();
        assertItems(NO_GROUP, "11@1 13@2 14@3 12@4", GROUP_2);
    }

    @Test
    void changeGroupUsesPositionFromDatabase() {
        var editor = new ValidItemEditor(12);
        new ItemEditor(14).itemOrderMoveBefore(new ItemEditor(11));
        editor.setIdGroup(2);
        editor.updateDB();
        assertItems(NO_GROUP, "14@1 11@2 13@3", "21@1 22@2 23@3 24@4 12@5");
    }

    @Test
    void changeGroupOfSeveralBeansInOneTransaction() {
        var first = new ValidItemEditor(11);
        var second = new ValidItemEditor(12);
        first.setIdGroup(2);
        second.setIdGroup(2);
        var transaction = new DbTransaction(db);
        first.updateDB(transaction);
        second.updateDB(transaction);
        transaction.commit();
        assertItems(NO_GROUP, "13@1 14@2", "21@1 22@2 23@3 24@4 11@5 12@6");
    }

    @Test
    void failedChangeOfGroupCanBeRetried() {
        update("ALTER TABLE items ADD CONSTRAINT no_change CHECK (id <> 12 OR id_group = 1)");
        var editor = new ValidItemEditor(12);
        editor.setIdGroup(2);
        assertThrows(SqlRuntimeException.class, editor::updateDB);
        assertItems(NO_GROUP, GROUP_1, GROUP_2);

        update("ALTER TABLE items DROP CONSTRAINT no_change");
        editor.updateDB();
        assertItems(NO_GROUP, GROUP_1_WITHOUT_12, "21@1 22@2 23@3 24@4 12@5");
    }

    @Test
    void changeGroupFromAndToNull() {
        var editor = new ValidItemEditor(12);
        editor.setIdGroup(0);
        editor.updateDB();
        assertItems("1@1 2@2 3@3 4@4 12@5", GROUP_1_WITHOUT_12, GROUP_2);
        editor.setIdGroup(2);
        editor.updateDB();
        assertItems(NO_GROUP, GROUP_1_WITHOUT_12, "21@1 22@2 23@3 24@4 12@5");
    }

    @Test
    void changeGroupWithUpdateQueryThatWritesItemOrder() {
        // * As in code generated by the first 2.5 snapshots
        var editor = new ValidItemEditor(12) {
            @Override
            protected void updateRecord(DbTransaction transaction) {
                updateItemOrderIfSecondaryFieldChanged(transaction);
                writeFields(transaction, ", item_order=" + itemOrder);
            }
        };
        editor.setIdGroup(2);
        editor.updateDB();
        assertItems(NO_GROUP, GROUP_1_WITHOUT_12, "21@1 22@2 23@3 24@4 12@5");
    }

    @Test
    void groupRestoredAfterFailedChange() {
        update("ALTER TABLE items ADD CONSTRAINT no_change CHECK (id <> 12 OR id_group = 1)");
        var editor = new ValidItemEditor(12);
        editor.setIdGroup(2);
        assertThrows(SqlRuntimeException.class, editor::updateDB);
        editor.setIdGroup(1);
        editor.updateDB();
        assertItems(NO_GROUP, GROUP_1, GROUP_2);
    }

    // * Updates: the item order is only written if it was set with setItemOrder()

    @Test
    void updateDoesNotWriteOldItemOrder() {
        var item = new ValidItemEditor(14);
        var language = new ValidLanguageEditor(5);
        new ItemEditor(14).itemOrderMoveBefore(new ItemEditor(11));
        new LanguageEditor(5).itemOrderMoveBefore(new LanguageEditor(1));
        item.updateDB();
        language.updateDB();
        assertItems(NO_GROUP, "14@1 11@2 12@3 13@4", GROUP_2);
        assertEquals("5@1 1@2 2@3 3@4 4@5", order("languages", "1=1"));
    }

    @Test
    void updateAfterDeletionOfPreviousBean() {
        var editor = new ValidItemEditor(13);
        new ItemEditor(11).delete();
        editor.updateDB();
        assertItems(NO_GROUP, "12@1 13@2 14@3", GROUP_2);
    }

    @Test
    void updateWritesItemOrderSetExplicitly() {
        var item = new ValidItemEditor(14);
        item.setItemOrder(9);
        item.updateDB();
        var language = new ValidLanguageEditor(5);
        language.setItemOrder(8);
        language.updateDB();
        assertItems(NO_GROUP, "11@1 12@2 13@3 14@9", GROUP_2);
        assertEquals("1@1 2@2 3@3 4@4 5@8", order("languages", "1=1"));
    }

    @Test
    void itemOrderSetExplicitlyIsWrittenOnce() {
        var editor = new ValidLanguageEditor(5);
        editor.setItemOrder(5);
        editor.updateDB();
        new LanguageEditor(5).itemOrderMoveBefore(new LanguageEditor(1));
        editor.updateDB();
        assertEquals("5@1 1@2 2@3 3@4 4@5", order("languages", "1=1"));
    }

    @Test
    void itemOrderSetExplicitlyIsForgottenWhenBeanIsLoaded() {
        var editor = new ValidLanguageEditor(1);
        editor.setItemOrder(9);
        editor.setId(5);
        new LanguageEditor(5).itemOrderMoveBefore(new LanguageEditor(1));
        editor.updateDB();
        assertEquals("5@1 1@2 2@3 3@4 4@5", order("languages", "1=1"));
    }

    @Test
    void updateAfterMoveWithSameEditor() {
        var editor = new ValidLanguageEditor(5);
        editor.itemOrderMoveBefore(new LanguageEditor(1));
        new LanguageEditor(4).itemOrderMoveBefore(new LanguageEditor(5));
        editor.updateDB();
        assertEquals("4@1 5@2 1@3 2@4 3@5", order("languages", "1=1"));
    }

    @Test
    void changeGroupReplacesItemOrderSetExplicitly() {
        var editor = new ValidItemEditor(12);
        editor.setItemOrder(9);
        editor.setIdGroup(2);
        editor.updateDB();
        assertItems(NO_GROUP, GROUP_1_WITHOUT_12, "21@1 22@2 23@3 24@4 12@5");
    }

}
