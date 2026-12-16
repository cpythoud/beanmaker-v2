package org.beanmaker.v2.database.sql;

import java.util.stream.Stream;

import static org.beanmaker.v2.database.sql.StrictSqlIdentifierPolicy.requireQualifiedSqlIdentifier;
import static org.beanmaker.v2.database.sql.StrictSqlIdentifierPolicy.requireSqlIdentifier;

/**
 * The {@link SqlIdentifierPolicy} for MySQL: identifiers are validated like in {@link StrictSqlIdentifierPolicy},
 * then quoted with backticks. Each part of a qualified column name is quoted separately
 * ({@code table.column} becomes {@code `table`.`column`}).
 */
public final class MySqlIdentifierPolicy implements SqlIdentifierPolicy {

    /**
     * Creates a MySQL identifier policy. The policy holds no state: prefer {@link SqlIdentifierPolicy#MYSQL}.
     */
    public MySqlIdentifierPolicy() { }

    /**
     * {@inheritDoc}
     * @return the table name, quoted with backticks.
     */
    @Override
    public String table(String table) {
        return quoteSqlIdentifier(requireSqlIdentifier(table, "table"));
    }

    /**
     * {@inheritDoc}
     * @return the column name, each part quoted with backticks.
     */
    @Override
    public String column(String column) {
        return quoteQualifiedSqlIdentifier(requireQualifiedSqlIdentifier(column, "column"));
    }

    /**
     * Quotes an identifier with backticks.
     * <br>
     * The identifier is not validated: backticks inside it are not escaped. Validate it first, for example with
     * {@link StrictSqlIdentifierPolicy#requireSqlIdentifier(String, String)}.
     * @param identifier the identifier to quote.
     * @return the identifier between backticks.
     */
    public static String quoteSqlIdentifier(String identifier) {
        return "`" + identifier + "`";
    }

    /**
     * Quotes each dot-separated part of a qualified identifier with backticks.
     * <br>
     * The identifier is not validated: backticks inside it are not escaped. Validate it first, for example with
     * {@link StrictSqlIdentifierPolicy#requireQualifiedSqlIdentifier(String, String)}.
     * @param identifier the identifier to quote (ex.: {@code table.column}).
     * @return the quoted identifier (ex.: {@code `table`.`column`}).
     */
    public static String quoteQualifiedSqlIdentifier(String identifier) {
        return String.join(
                ".",
                Stream.of(identifier.split("\\."))
                        .map(MySqlIdentifierPolicy::quoteSqlIdentifier)
                        .toList()
        );
    }

}
