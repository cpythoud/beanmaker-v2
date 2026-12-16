package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbAccess;

import java.util.HashMap;
import java.util.Map;

/**
 * An in-memory map from IDs to IDs, loaded once from a query, for example to find the record associated with
 * another record without a query per record.
 */
public class IdMapCache {

    private final Map<Long, Long> idMap = new HashMap<>();

    /**
     * Loads the map. The query must return the key in its first column and the value in its second.
     * @param query the query.
     * @param dbAccess the database access.
     * @throws IllegalStateException if a key appears more than once.
     */
    public IdMapCache(String query, DbAccess dbAccess) {
        dbAccess.processQuery(
                query,
                rs -> {
                    while (rs.next()) {
                        long key = rs.getLong(1);
                        Long previousValue = idMap.putIfAbsent(key, rs.getLong(2));
                        if (previousValue != null)
                            throw new IllegalStateException("There is already an entry for ID #" + key);
                    }
                }
        );
    }

    /**
     * Returns the ID associated with an ID.
     * @param id the key.
     * @return the associated ID, or 0 if there is none.
     */
    public long getId(long id) {
        return idMap.getOrDefault(id, 0L);
    }

}
