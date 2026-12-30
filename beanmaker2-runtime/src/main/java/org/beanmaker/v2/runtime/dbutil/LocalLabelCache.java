package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbAccess;

import org.beanmaker.v2.runtime.DbBeanLanguage;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Loads in memory, in one query per language, the texts of the <i>Label</i> field of all the records of a table,
 * for example to fill a long drop-down list. The texts are found by the ID of the record, as a string or a number.
 * <p>
 * A <em>smart</em> cache also loads the texts of the bare language and of the default language, used for the
 * records that have no text in the requested language. A <em>sorted</em> cache keeps its keys in the order of their
 * text.
 */
public class LocalLabelCache {

    private final Map<String, String> cache;

    /**
     * Creates a cache with the default table and field names.
     * @param tableName the table whose label field is loaded.
     * @param language the language of the texts.
     * @param dbAccess the database access.
     * @return the cache.
     */
    public static LocalLabelCache createSimpleCache(String tableName, DbBeanLanguage language, DbAccess dbAccess) {
        return builder(tableName, language, dbAccess).build();
    }

    /**
     * Creates a cache that falls back on the bare language and the default language.
     * @param tableName the table whose label field is loaded.
     * @param language the language of the texts.
     * @param defaultLanguage the default language.
     * @param dbAccess the database access.
     * @return the cache.
     */
    public static LocalLabelCache createSmartCache(
            String tableName,
            DbBeanLanguage language,
            DbBeanLanguage defaultLanguage,
            DbAccess dbAccess)
    {
        return builder(tableName, language, dbAccess).smartCache(defaultLanguage).build();
    }

    /**
     * Creates a cache whose keys are sorted by text.
     * @param tableName the table whose label field is loaded.
     * @param language the language of the texts.
     * @param dbAccess the database access.
     * @return the cache.
     */
    public static LocalLabelCache createSortedSimpleCache(String tableName, DbBeanLanguage language, DbAccess dbAccess) {
        return builder(tableName, language, dbAccess).sorted().build();
    }

    /**
     * Creates a cache whose keys are sorted by text, and that falls back on the bare language and the default language.
     * @param tableName the table whose label field is loaded.
     * @param language the language of the texts.
     * @param defaultLanguage the default language.
     * @param dbAccess the database access.
     * @return the cache.
     */
    public static LocalLabelCache createSortedSmartCache(
            String tableName,
            DbBeanLanguage language,
            DbBeanLanguage defaultLanguage,
            DbAccess dbAccess)
    {
        return builder(tableName, language, dbAccess).smartCache(defaultLanguage).sorted().build();
    }

    /**
     * Starts building a cache.
     * @param tableName the table whose label field is loaded.
     * @param language the language of the texts.
     * @param dbAccess the database access.
     * @return the builder.
     */
    public static CacheBuilder builder(String tableName, DbBeanLanguage language, DbAccess dbAccess) {
        return new CacheBuilder(tableName, language, dbAccess);
    }

    /**
     * Builds a {@link LocalLabelCache}. The table and field names default to the standard names of the label tables
     * ({@code label_data}, {@code data}, {@code id_label}, {@code id_language}) and of the loaded table ({@code id},
     * {@code id_label}). Names are inserted into the SQL as is.
     */
    public static class CacheBuilder {
        private String labelDataTable = "label_data";
        private String labelDataTableDataField = "`data`";
        private String labelDataTableLabelField = "id_label";
        private String labelDataTableLanguageField = "id_language";
        private String idField = "id";
        private String labelField = "id_label";
        private final String tableName;
        private final DbBeanLanguage language;
        private final DbAccess dbAccess;
        private DbBeanLanguage defaultLanguage = null;
        private boolean sorted = false;
        private String sqlFilter;

        private CacheBuilder(String tableName, DbBeanLanguage language, DbAccess dbAccess) {
            this.tableName = tableName;
            this.language = language;
            this.dbAccess = dbAccess;
        }

        /**
         * Sets the name of the label data table.
         * @param labelDataTable the name.
         * @return this builder.
         */
        public CacheBuilder labelDataTable(String labelDataTable) {
            this.labelDataTable = labelDataTable;
            return this;
        }

        /**
         * Sets the name of the text field of the label data table.
         * @param labelDataTableDataField the name.
         * @return this builder.
         */
        public CacheBuilder labelDataTableDataField(String labelDataTableDataField) {
            this.labelDataTableDataField = labelDataTableDataField;
            return this;
        }

        /**
         * Sets the name of the label ID field of the label data table.
         * @param labelDataTableLabelField the name.
         * @return this builder.
         */
        public CacheBuilder labelDataTableLabelField(String labelDataTableLabelField) {
            this.labelDataTableLabelField = labelDataTableLabelField;
            return this;
        }

        /**
         * Sets the name of the language ID field of the label data table.
         * @param labelDataTableLanguageField the name.
         * @return this builder.
         */
        public CacheBuilder labelDataTableLanguageField(String labelDataTableLanguageField) {
            this.labelDataTableLanguageField = labelDataTableLanguageField;
            return this;
        }

        /**
         * Sets the name of the ID field of the loaded table.
         * @param idField the name.
         * @return this builder.
         */
        public CacheBuilder idField(String idField) {
            this.idField = idField;
            return this;
        }

        /**
         * Sets the name of the label field of the loaded table.
         * @param labelField the name.
         * @return this builder.
         */
        public CacheBuilder labelField(String labelField) {
            this.labelField = labelField;
            return this;
        }

        /**
         * Makes the cache fall back on the bare language and the default language.
         * @param defaultLanguage the default language.
         * @return this builder.
         */
        public CacheBuilder smartCache(DbBeanLanguage defaultLanguage) {
            this.defaultLanguage = defaultLanguage;
            return this;
        }

        /**
         * Sorts the keys of the cache by text, in natural (Unicode) order.
         * @return this builder.
         */
        public CacheBuilder sorted() {
            this.sorted = true;
            return this;
        }

        /**
         * Adds a condition to the query, to load only some records.
         * @param sqlFilter the SQL condition, added after {@code AND}.
         * @return this builder.
         */
        public CacheBuilder sqlFilter(String sqlFilter) {
            this.sqlFilter = sqlFilter;
            return this;
        }

        // * SELECT table.id, label_data.data FROM table
        // * INNER JOIN label_data ON label_data.id_label=table.id_xxx_label
        // * WHERE label_data.id_language=?
        private static final String QUERY_TEMPLATE =
                "SELECT %s.%s, %s.%s FROM %s INNER JOIN %s ON %s.%s=%s.%s WHERE %s.%s=?";

        private String composeQuery() {
            String query = QUERY_TEMPLATE.formatted(
                    tableName,
                    idField,
                    labelDataTable,
                    labelDataTableDataField,
                    tableName,
                    labelDataTable,
                    labelDataTable,
                    labelDataTableLabelField,
                    tableName,
                    labelField,
                    labelDataTable,
                    labelDataTableLanguageField
            );

            if (sqlFilter != null)
                query += " AND " + sqlFilter;

            return query;
        }

        /**
         * Creates the cache and loads its texts.
         * @return the cache.
         */
        public LocalLabelCache build() {
            return new LocalLabelCache(composeQuery(), language, dbAccess, defaultLanguage, sorted);
        }
    }

    private LocalLabelCache(
            String query,
            DbBeanLanguage language,
            DbAccess dbAccess,
            DbBeanLanguage defaultLanguage,
            boolean sorted)
    {
        if (sorted)
            cache = new LinkedHashMap<>();
        else
            cache = new HashMap<>();

        populateCache(query, language, dbAccess, defaultLanguage, sorted);
    }

    private void populateCache(
            String query,
            DbBeanLanguage language,
            DbAccess dbAccess,
            DbBeanLanguage defaultLanguage,
            boolean sorted)
    {
        var languages = new LinkedHashSet<DbBeanLanguage>();
        languages.add(language);
        if (defaultLanguage != null) {
            languages.add(language.getBareLanguage());
            languages.add(defaultLanguage);
        }

        if (sorted) {
            var rawMap = new HashMap<String, String>();
            for (var actualLanguage : languages) {
                dbAccess.processQuery(
                        query,
                        stat -> stat.setLong(1, actualLanguage.getId()),
                        rs -> {
                            while (rs.next())
                                rawMap.putIfAbsent(rs.getString(1), rs.getString(2));
                        }
                );
            }

            rawMap.entrySet()
                    .stream()
                    .sorted(Map.Entry.comparingByValue())
                    .forEach(entry -> cache.put(entry.getKey(), entry.getValue()));
        } else {
            for (var actualLanguage : languages) {
                dbAccess.processQuery(
                        query,
                        stat -> stat.setLong(1, actualLanguage.getId()),
                        rs -> {
                            while (rs.next())
                                cache.putIfAbsent(rs.getString(1), rs.getString(2));
                        }
                );
            }
        }
    }

    /**
     * Returns the text of a record.
     * @param key the ID of the record, as a string.
     * @return the text, or null if there is none.
     */
    public String getLabel(String key) {
        return cache.get(key);
    }

    /**
     * Returns the text of a record.
     * @param id the ID of the record.
     * @return the text, or null if there is none.
     */
    public String getLabel(long id) {
        return cache.get(String.valueOf(id));
    }

    /**
     * {@return the IDs of the records that have a text, as strings, sorted by text if the cache is sorted}
     */
    public Set<String> getKeys() {
        return cache.keySet();
    }

    /**
     * Returns the IDs of the records that have a text, sorted by text if the cache is sorted.
     * <p>
     * Every call builds a new set: to check that a record has a text, use {@link #getLabel(long)}, which is much
     * faster.
     * @return the IDs, in a new set.
     */
    public Set<Long> getIds() {
        return getKeys().stream().map(Long::valueOf).collect(Collectors.toCollection(LinkedHashSet::new));
    }

}
