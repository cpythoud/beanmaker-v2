package org.beanmaker.v2.database.sql;

/**
 * Types of database, each with the {@link SqlIdentifierPolicy} used to validate and quote table and column names
 * in a {@link SecureQuery}.
 * <br>
 * Beanmaker itself only supports MySQL for now: the other types only differ by their identifier policy.
 */
public enum DbType {
    /** Any database; identifiers are validated but not quoted ({@link SqlIdentifierPolicy#STRICT}). */
    GENERIC_SQL(SqlIdentifierPolicy.STRICT),
    /** MySQL or MariaDB; identifiers are validated and quoted with backticks ({@link SqlIdentifierPolicy#MYSQL}). */
    MYSQL(SqlIdentifierPolicy.MYSQL),
    /** PostgreSQL; for now, identifiers are validated but not quoted ({@link SqlIdentifierPolicy#STRICT}). */
    POSTGRESQL(SqlIdentifierPolicy.STRICT),
    /** SQLite; for now, identifiers are validated but not quoted ({@link SqlIdentifierPolicy#STRICT}). */
    SQLITE(SqlIdentifierPolicy.STRICT);

    private final SqlIdentifierPolicy sqlIdentifierPolicy;

    DbType(SqlIdentifierPolicy sqlIdentifierPolicy) {
        this.sqlIdentifierPolicy = sqlIdentifierPolicy;
    }

    /**
     * Returns the policy used to validate and quote table and column names for this type of database.
     * @return the identifier policy of this database type.
     */
    public SqlIdentifierPolicy getSqlIdentifierPolicy() {
        return sqlIdentifierPolicy;
    }

}
