/**
 * Beanmaker SQL library: JDBC access, transactions and safe insertion of runtime identifiers in queries.
 * See package {@link org.beanmaker.v2.database.sql}.
 */
@SuppressWarnings("module")
module org.beanmaker.v2.database.sql {
    requires java.naming;
    requires java.sql;

    exports org.beanmaker.v2.database.sql;
}
