package org.beanmaker.v2.database.sql;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SecureQueryTest {

    @Test
    void parseReplacesTableFieldAndFieldListPlaceholders() {
        String query = SecureQuery.builder(
                        "SELECT [FIELD_LIST_1] FROM [TABLE_1] WHERE [FIELD_1]=? AND [FIELD_2]=?")
                .fieldList(1, "id", "name", "email")
                .table(1, "users")
                .field(1, "status")
                .field(2, "type")
                .build()
                .parse(DbType.GENERIC_SQL);

        assertEquals(
                "SELECT id, name, email FROM users WHERE status=? AND type=?",
                query
        );
    }

    @Test
    void parseAppliesMySqlIdentifierPolicy() {
        String query = SecureQuery.builder(
                        "SELECT [FIELD_LIST_1] FROM [TABLE_1] WHERE [FIELD_1]=?")
                .fieldList(1, "id", "user_name")
                .table(1, "users")
                .field(1, "account_status")
                .build()
                .parse(DbType.MYSQL);

        assertEquals(
                "SELECT `id`, `user_name` FROM `users` WHERE `account_status`=?",
                query
        );
    }

    @Test
    void parseThrowsWhenTablePlaceholderIsMissing() {
        SecureQuery query = SecureQuery.builder("SELECT [FIELD_1] FROM [TABLE_1]")
                .field(1, "id")
                .build();

        assertThrows(IllegalArgumentException.class, () -> query.parse(DbType.GENERIC_SQL));
    }

    @Test
    void parseThrowsWhenFieldPlaceholderIsMissing() {
        SecureQuery query = SecureQuery.builder("SELECT [FIELD_1] FROM [TABLE_1]")
                .table(1, "users")
                .build();

        assertThrows(IllegalArgumentException.class, () -> query.parse(DbType.GENERIC_SQL));
    }

    @Test
    void parseThrowsWhenFieldListPlaceholderIsMissing() {
        SecureQuery query = SecureQuery.builder("SELECT [FIELD_LIST_1] FROM [TABLE_1]")
                .table(1, "users")
                .build();

        assertThrows(IllegalArgumentException.class, () -> query.parse(DbType.GENERIC_SQL));
    }

    @Test
    void parseKeepsPreparedStatementPlaceholdersUnchanged() {
        String query = SecureQuery.builder(
                        "SELECT [FIELD_1] FROM [TABLE_1] WHERE [FIELD_1]=? AND [FIELD_2]=?")
                .table(1, "users")
                .field(1, "id")
                .field(2, "status")
                .build()
                .parse(DbType.GENERIC_SQL);

        assertEquals(
                "SELECT id FROM users WHERE id=? AND status=?",
                query
        );
    }

    @Test
    void parseAcceptsCompositeFieldName() {
        String query = SecureQuery.builder(
                        "SELECT [FIELD_1] FROM [TABLE_1] WHERE [FIELD_1]=?")
                .table(1, "users")
                .field(1, "users.id")
                .build()
                .parse(DbType.GENERIC_SQL);

        assertEquals(
                "SELECT users.id FROM users WHERE users.id=?",
                query
        );
    }

    @Test
    void parseAcceptsCompositeFieldNamesInFieldList() {
        String query = SecureQuery.builder(
                        "SELECT [FIELD_LIST_1] FROM [TABLE_1]")
                .table(1, "users")
                .fieldList(1, "users.id", "users.name", "users.email")
                .build()
                .parse(DbType.GENERIC_SQL);

        assertEquals(
                "SELECT users.id, users.name, users.email FROM users",
                query
        );
    }

    @Test
    void parseQuotesCompositeFieldNamesWithMySqlPolicy() {
        String query = SecureQuery.builder(
                        "SELECT [FIELD_LIST_1] FROM [TABLE_1] WHERE [FIELD_1]=?")
                .table(1, "users")
                .fieldList(1, "users.id", "users.name", "users.email")
                .field(1, "users.status")
                .build()
                .parse(DbType.MYSQL);

        assertEquals(
                "SELECT `users`.`id`, `users`.`name`, `users`.`email` FROM `users` WHERE `users`.`status`=?",
                query
        );
    }

    @Test
    void builderRejectsNegativeIndex() {
        var builder = SecureQuery.builder("SELECT 1");
        assertThrows(IllegalArgumentException.class, () -> builder.table(-1, "users"));
        assertThrows(IllegalArgumentException.class, () -> builder.field(-1, "id"));
        assertThrows(IllegalArgumentException.class, () -> builder.fieldList(-1, "id"));
        assertThrows(IllegalArgumentException.class, () -> builder.fieldList(-1, List.of("id")));
    }

    @Test
    void builderRejectsEmptyFieldList() {
        var builder = SecureQuery.builder("SELECT 1");
        assertThrows(IllegalArgumentException.class, () -> builder.fieldList(1));
        assertThrows(IllegalArgumentException.class, () -> builder.fieldList(1, List.of()));
    }

    @Test
    void builderRejectsNulls() {
        assertThrows(NullPointerException.class, () -> SecureQuery.builder(null));
        var builder = SecureQuery.builder("SELECT 1");
        assertThrows(NullPointerException.class, () -> builder.table(1, null));
        assertThrows(NullPointerException.class, () -> builder.field(1, null));
        assertThrows(NullPointerException.class, () -> builder.fieldList(1, (String[]) null));
        assertThrows(NullPointerException.class, () -> builder.fieldList(1, (List<String>) null));
    }

    @Test
    void fieldListAcceptsCollection() {
        String query = SecureQuery.builder("SELECT [FIELD_LIST_0] FROM [TABLE_0]")
                .table(0, "users")
                .fieldList(0, List.of("id", "name"))
                .build()
                .parse(DbType.MYSQL);

        assertEquals("SELECT `id`, `name` FROM `users`", query);
    }

    @Test
    void textOutsidePlaceholderSyntaxIsLeftAlone() {
        String query = SecureQuery.builder("SELECT [COLUMN_1], [TABLE_X], '$1' FROM [TABLE_1]")
                .table(1, "users")
                .table(2, "unused")
                .build()
                .parse(DbType.GENERIC_SQL);

        assertEquals("SELECT [COLUMN_1], [TABLE_X], '$1' FROM users", query);
    }

    @Test
    void parseRejectsInjectionAttempts() {
        assertThrows(IllegalArgumentException.class, () -> SecureQuery.builder("SELECT * FROM [TABLE_1]")
                .table(1, "users`; DROP TABLE users; --")
                .build()
                .parse(DbType.MYSQL));
        assertThrows(IllegalArgumentException.class, () -> SecureQuery.builder("SELECT [FIELD_LIST_1] FROM t")
                .fieldList(1, "id", "$0")
                .build()
                .parse(DbType.GENERIC_SQL));
    }

    @Test
    void builtQueryIsNotAffectedByLaterBuilderChanges() {
        var builder = SecureQuery.builder("SELECT * FROM [TABLE_1]").table(1, "users");
        var query = builder.build();
        builder.table(1, "accounts");

        assertEquals("SELECT * FROM users", query.parse(DbType.GENERIC_SQL));
        assertEquals("SELECT * FROM accounts", builder.build().parse(DbType.GENERIC_SQL));
    }

}
