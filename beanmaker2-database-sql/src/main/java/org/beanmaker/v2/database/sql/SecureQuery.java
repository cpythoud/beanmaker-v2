package org.beanmaker.v2.database.sql;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * A SQL query in which table and column names known only at runtime are inserted safely.
 * <br>
 * Values must still be passed as {@code ?} parameters of the prepared statement: a SecureQuery only deals with
 * identifiers, which cannot be passed as parameters. The query text contains placeholders, numbered from 0 or 1
 * at will, which are given values through a {@link Builder}:
 * <ul>
 *     <li>{@code [TABLE_n]} is replaced by a table name;</li>
 *     <li>{@code [FIELD_n]} is replaced by a column name, optionally qualified ({@code table.column});</li>
 *     <li>{@code [FIELD_LIST_n]} is replaced by a comma-separated list of column names.</li>
 * </ul>
 * {@link #parse(DbType)} validates each name with the {@link SqlIdentifierPolicy} of the database type, quotes it
 * if the policy requires it, and returns the final SQL text. A placeholder can appear several times in a query.
 * Text that does not match the placeholder syntax exactly (for example {@code [COLUMN_1]}) is left as is,
 * and values that no placeholder uses are ignored.
 * <br>
 * Example:
 * <pre>{@code
 * SecureQuery query = SecureQuery.builder("SELECT [FIELD_LIST_1] FROM [TABLE_1] WHERE [FIELD_1]=?")
 *         .table(1, "users")
 *         .fieldList(1, "id", "name")
 *         .field(1, "status")
 *         .build();
 * query.parse(DbType.MYSQL);  // SELECT `id`, `name` FROM `users` WHERE `status`=?
 * }</pre>
 * Instances are immutable. They are usually handed to a {@link DbExecutor}, which parses them for its own
 * database type.
 */
public class SecureQuery {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\[(TABLE|FIELD|FIELD_LIST)_(\\d+)]");

    private final String query;
    private final Map<Integer, String> tables;
    private final Map<Integer, String> fields;
    private final Map<Integer, List<String>> fieldLists;

    private SecureQuery(
            String query,
            Map<Integer, String> tables,
            Map<Integer, String> fields,
            Map<Integer, List<String>> fieldLists)
    {
        this.query = query;
        this.tables = Map.copyOf(tables);
        this.fields = Map.copyOf(fields);
        this.fieldLists = copyFieldLists(fieldLists);
    }

    private static Map<Integer, List<String>> copyFieldLists(Map<Integer, List<String>> fieldLists) {
        Map<Integer, List<String>> copy = new HashMap<>();
        for (var entry : fieldLists.entrySet()) {
            copy.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        return Map.copyOf(copy);
    }

    /**
     * Starts building a SecureQuery.
     * @param query the SQL text, with placeholders.
     * @return a new Builder.
     * @throws NullPointerException if {@code query} is null.
     */
    public static Builder builder(String query) {
        return new Builder(query);
    }

    /**
     * Builder for {@link SecureQuery} objects. Setting a value for an index that already has one replaces it.
     * Names are only validated when the query is parsed.
     */
    public static class Builder {
        private final String query;
        private final Map<Integer, String> tables = new HashMap<>();
        private final Map<Integer, String> fields = new HashMap<>();
        private final Map<Integer, List<String>> fieldLists = new HashMap<>();

        private Builder(String query) {
            this.query = Objects.requireNonNull(query);
        }

        /**
         * Sets the table name that replaces {@code [TABLE_index]}.
         * @param index the placeholder number.
         * @param table the table name.
         * @return this builder.
         * @throws IllegalArgumentException if {@code index} is negative.
         * @throws NullPointerException if {@code table} is null.
         */
        public Builder table(int index, String table) {
            if (index < 0)
                throw new IllegalArgumentException("Index cannot be negative");

            tables.put(index, Objects.requireNonNull(table));
            return this;
        }

        /**
         * Sets the column name that replaces {@code [FIELD_index]}.
         * @param index the placeholder number.
         * @param field the column name, optionally qualified ({@code table.column}).
         * @return this builder.
         * @throws IllegalArgumentException if {@code index} is negative.
         * @throws NullPointerException if {@code field} is null.
         */
        public Builder field(int index, String field) {
            if (index < 0)
                throw new IllegalArgumentException("Index cannot be negative");

            fields.put(index, Objects.requireNonNull(field));
            return this;
        }

        /**
         * Sets the column names that replace {@code [FIELD_LIST_index]}, separated by commas.
         * @param index the placeholder number.
         * @param fields the column names, each optionally qualified ({@code table.column}).
         * @return this builder.
         * @throws IllegalArgumentException if {@code index} is negative or {@code fields} is empty.
         * @throws NullPointerException if {@code fields} is null or contains null.
         */
        public Builder fieldList(int index, String... fields) {
            if (index < 0)
                throw new IllegalArgumentException("Index cannot be negative");
            Objects.requireNonNull(fields);
            if (fields.length == 0)
                throw new IllegalArgumentException("Field list cannot be empty");

            fieldLists.put(index, List.of(fields));
            return this;
        }

        /**
         * Sets the column names that replace {@code [FIELD_LIST_index]}, separated by commas, in iteration order.
         * @param index the placeholder number.
         * @param fields the column names, each optionally qualified ({@code table.column}).
         * @return this builder.
         * @throws IllegalArgumentException if {@code index} is negative or {@code fields} is empty.
         * @throws NullPointerException if {@code fields} is null or contains null.
         */
        public Builder fieldList(int index, Collection<String> fields) {
            if (index < 0)
                throw new IllegalArgumentException("Index cannot be negative");
            Objects.requireNonNull(fields);
            if (fields.isEmpty())
                throw new IllegalArgumentException("Field list cannot be empty");

            fieldLists.put(index, List.copyOf(fields));
            return this;
        }

        /**
         * Creates the SecureQuery. The builder can be reused afterwards: later changes do not affect the queries
         * already built.
         * @return a new SecureQuery.
         */
        public SecureQuery build() {
            return new SecureQuery(query, tables, fields, fieldLists);
        }

    }

    /**
     * Replaces the placeholders with the validated, and if required quoted, table and column names.
     * @param dbType the type of database, whose {@link SqlIdentifierPolicy} is applied.
     * @return the SQL text of the query.
     * @throws IllegalArgumentException if a placeholder has no value, or if a name is invalid for the policy.
     */
    public String parse(DbType dbType) {
        var matcher = PLACEHOLDER_PATTERN.matcher(query);
        var parsedQuery = new StringBuilder();
        var policy = dbType.getSqlIdentifierPolicy();

        while (matcher.find()) {
            String type = matcher.group(1);
            int index = Integer.parseInt(matcher.group(2));

            String replacement = switch (type) {
                case "TABLE" -> policy.table(getRequiredValue(tables, index, "table"));
                case "FIELD" -> policy.column(getRequiredValue(fields, index, "field"));
                case "FIELD_LIST" -> getRequiredValue(fieldLists, index, "field list")
                        .stream()
                        .map(policy::column)
                        .collect(Collectors.joining(", "));
                default -> throw new IllegalArgumentException("Unsupported placeholder type: " + type);
            };

            matcher.appendReplacement(parsedQuery, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(parsedQuery);
        return parsedQuery.toString();
    }

    private static <T> T getRequiredValue(Map<Integer, T> values, int index, String type) {
        T value = values.get(index);
        if (value == null)
            throw new IllegalArgumentException("No " + type + " defined for index: " + index);

        return value;
    }

}
