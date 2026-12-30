package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.Db;
import org.beanmaker.v2.database.sql.DbAccess;
import org.beanmaker.v2.database.sql.DbType;

import org.beanmaker.v2.runtime.DbBeanLanguage;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LocalLabelCacheTest {

    private static final DbBeanLanguage FRENCH = new TestLanguage(1, "fr");
    private static final DbBeanLanguage ENGLISH = new TestLanguage(2, "en");

    // * Language ID -> record ID -> text. The order of the texts differs from the numeric (and hash) order of the IDs.
    private static final Map<Long, Map<Long, String>> TEXTS = Map.of(
            1L, Map.of(1L, "Poire", 2L, "Cerise", 3L, "Banane", 40L, "Abricot"),
            2L, Map.of(1L, "Pear", 2L, "Cherry", 3L, "Banana", 40L, "Apricot", 5L, "Mango", 6L, "Avocado")
    );

    private record TestLanguage(long id, String iso) implements DbBeanLanguage {

        @Override
        public long getId() {
            return id;
        }

        @Override
        public String getName() {
            return iso;
        }

        @Override
        public String getIso() {
            return iso;
        }

        @Override
        public String getNameForIdNamePairsAndTitles(DbBeanLanguage language) {
            return iso;
        }
    }

    // * Stand-ins for the JDBC objects: they only implement the functions used to load the cache.

    private interface Call {
        Object handle(String name, Object[] args);
    }

    private static <T> T proxy(Class<T> type, Call call) {
        return type.cast(Proxy.newProxyInstance(
                type.getClassLoader(),
                new Class<?>[] { type },
                (self, method, args) -> method.getName().equals("close") ? null : call.handle(method.getName(), args)));
    }

    private static Object unsupported(String name) {
        throw new UnsupportedOperationException(name);
    }

    private static ResultSet resultSet(Map<Long, String> texts) {
        var rows = new ArrayList<>(texts.entrySet());
        int[] position = { -1 };
        return proxy(ResultSet.class, (name, args) -> switch (name) {
            case "next" -> ++position[0] < rows.size();
            case "getString" -> {
                var row = rows.get(position[0]);
                yield args[0].equals(1) ? String.valueOf(row.getKey()) : row.getValue();
            }
            default -> unsupported(name);
        });
    }

    private static PreparedStatement statement() {
        long[] idLanguage = { 0 };
        return proxy(PreparedStatement.class, (name, args) -> switch (name) {
            case "setLong" -> {
                idLanguage[0] = (Long) args[1];
                yield null;
            }
            case "executeQuery" -> resultSet(TEXTS.get(idLanguage[0]));
            default -> unsupported(name);
        });
    }

    private static final DbAccess DB_ACCESS = new DbAccess(new Db() {
        @Override
        public Connection getConnection() {
            return proxy(Connection.class, (name, args) -> switch (name) {
                case "prepareStatement" -> statement();
                default -> unsupported(name);
            });
        }

        @Override
        public DbType getType() {
            throw new UnsupportedOperationException();
        }
    });

    @Test
    void idsOfSortedSimpleCacheAreInTheOrderOfTheTexts() {
        var cache = LocalLabelCache.createSortedSimpleCache("fruits", FRENCH, DB_ACCESS);
        assertEquals(List.of("40", "3", "2", "1"), List.copyOf(cache.getKeys()));
        assertEquals(List.of(40L, 3L, 2L, 1L), List.copyOf(cache.getIds()));
    }

    @Test
    void idsOfSortedSmartCacheAreInTheOrderOfTheTexts() {
        var cache = LocalLabelCache.createSortedSmartCache("fruits", FRENCH, ENGLISH, DB_ACCESS);
        // * Abricot, Avocado (en), Banane, Cerise, Mango (en), Poire
        assertEquals(List.of("40", "6", "3", "2", "5", "1"), List.copyOf(cache.getKeys()));
        assertEquals(List.of(40L, 6L, 3L, 2L, 5L, 1L), List.copyOf(cache.getIds()));
    }

    @Test
    void idsOfUnsortedCacheAreComplete() {
        var cache = LocalLabelCache.createSimpleCache("fruits", FRENCH, DB_ACCESS);
        assertEquals(Set.of(1L, 2L, 3L, 40L), cache.getIds());
        assertEquals("Cerise", cache.getLabel(2));
        assertNull(cache.getLabel(5));
    }

    @Test
    void changingTheReturnedIdsDoesNotChangeTheCache() {
        var cache = LocalLabelCache.createSortedSimpleCache("fruits", FRENCH, DB_ACCESS);
        cache.getIds().clear();
        assertEquals(4, cache.getIds().size());
        assertEquals("Cerise", cache.getLabel(2));
    }

}
