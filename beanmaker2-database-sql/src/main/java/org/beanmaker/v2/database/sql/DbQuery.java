package org.beanmaker.v2.database.sql;

import java.util.Objects;

/**
 * A SQL query that is either a plain string ({@link Raw}) or a {@link SecureQuery} ({@link Secure}).
 * <br>
 * Use it as the type of an argument or field when a function must accept both forms of query: the query is turned
 * into SQL by {@link #parse(DbType)}, usually by a {@link DbExecutor}.
 */
public sealed interface DbQuery permits DbQuery.Raw, DbQuery.Secure {

    /**
     * Returns the SQL text of the query for a type of database.
     * @param dbType the type of database the query is meant for.
     * @return the SQL text of the query.
     * @throws IllegalArgumentException if the query is a SecureQuery that cannot be parsed.
     */
    String parse(DbType dbType);

    /**
     * Creates a DbQuery from a plain SQL string.
     * @param query the SQL query.
     * @return a {@link Raw} DbQuery.
     * @throws NullPointerException if {@code query} is null.
     */
    static DbQuery of(String query) {
        return new Raw(query);
    }

    /**
     * Creates a DbQuery from a SecureQuery.
     * @param query the SecureQuery.
     * @return a {@link Secure} DbQuery.
     * @throws NullPointerException if {@code query} is null.
     */
    static DbQuery of(SecureQuery query) {
        return new Secure(query);
    }

    /**
     * A query given as a plain SQL string, used as is whatever the database type.
     * @param query the SQL query; cannot be null.
     */
    record Raw(String query) implements DbQuery {
        /**
         * Creates a Raw query.
         * @param query the SQL query; cannot be null.
         * @throws NullPointerException if {@code query} is null.
         */
        public Raw {
            Objects.requireNonNull(query);
        }

        /**
         * Returns the query unchanged.
         * @param dbType ignored.
         * @return the SQL query given to the constructor.
         */
        @Override
        public String parse(DbType dbType) {
            return query;
        }
    }

    /**
     * A query given as a SecureQuery, parsed for the database type.
     * @param query the SecureQuery; cannot be null.
     */
    record Secure(SecureQuery query) implements DbQuery {
        /**
         * Creates a Secure query.
         * @param query the SecureQuery; cannot be null.
         * @throws NullPointerException if {@code query} is null.
         */
        public Secure {
            Objects.requireNonNull(query);
        }

        /**
         * Parses the SecureQuery for the database type.
         * @param dbType the type of database the query is meant for.
         * @return the result of {@link SecureQuery#parse(DbType)}.
         * @throws IllegalArgumentException if the SecureQuery cannot be parsed.
         */
        @Override
        public String parse(DbType dbType) {
            return query.parse(dbType);
        }
    }

}
