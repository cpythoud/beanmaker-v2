package org.beanmaker.v2.database.sql;

import java.util.regex.Pattern;

/**
 * An {@link SqlIdentifierPolicy} that only accepts plain identifiers and does not quote them.
 * <br>
 * An identifier must start with an ASCII letter or an underscore, followed by ASCII letters, digits or underscores
 * ({@code [A-Za-z_][A-Za-z0-9_]*}). A column name can be qualified by one or more prefixes separated by dots
 * ({@code table.column}); a table name cannot.
 */
public final class StrictSqlIdentifierPolicy implements SqlIdentifierPolicy {

    private static final Pattern SQL_IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    private static final Pattern QUALIFIED_SQL_IDENTIFIER =
            Pattern.compile("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*");

    /**
     * Creates a strict identifier policy. The policy holds no state: prefer {@link SqlIdentifierPolicy#STRICT}.
     */
    public StrictSqlIdentifierPolicy() { }

    /**
     * {@inheritDoc}
     * @return the table name, unchanged.
     */
    @Override
    public String table(String table) {
        return requireSqlIdentifier(table, "table");
    }

    /**
     * {@inheritDoc}
     * @return the column name, unchanged.
     */
    @Override
    public String column(String column) {
        return requireQualifiedSqlIdentifier(column, "column");
    }

    /**
     * Checks that a string is a valid, unqualified SQL identifier.
     * @param identifier the identifier to check.
     * @param description what the identifier is (ex.: "table"), used in the exception message.
     * @return the identifier, unchanged.
     * @throws IllegalArgumentException if the identifier is null or invalid.
     */
    public static String requireSqlIdentifier(String identifier, String description) {
        if (identifier == null)
            throw new IllegalArgumentException("SQL " + description + " cannot be null.");

        if (!SQL_IDENTIFIER.matcher(identifier).matches())
            throw new IllegalArgumentException("Invalid SQL " + description + ": " + identifier);

        return identifier;
    }

    /**
     * Checks that a string is a valid SQL identifier, optionally qualified with dots (ex.: {@code table.column}).
     * @param identifier the identifier to check.
     * @param description what the identifier is (ex.: "column"), used in the exception message.
     * @return the identifier, unchanged.
     * @throws IllegalArgumentException if the identifier is null or invalid.
     */
    public static String requireQualifiedSqlIdentifier(String identifier, String description) {
        if (identifier == null)
            throw new IllegalArgumentException("SQL " + description + " cannot be null.");

        if (!QUALIFIED_SQL_IDENTIFIER.matcher(identifier).matches())
            throw new IllegalArgumentException("Invalid SQL " + description + ": " + identifier);

        return identifier;
    }

}
