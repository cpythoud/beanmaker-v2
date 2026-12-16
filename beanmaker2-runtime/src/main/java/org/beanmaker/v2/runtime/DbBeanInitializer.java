package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbExecutor;

import java.sql.ResultSet;

import java.util.function.Consumer;

/**
 * Reads the record of a bean, to initialize a read-only bean in its constructor.
 */
public final class DbBeanInitializer {

    private final long id;
    private final DbBeanParameters parameters;
    private final DbExecutor dbExecutor;
    private final Consumer<ResultSet> initializer;

    /**
     * Selects the record with the given ID (the table and the fields are given by the bean parameters) and passes the
     * result set, positioned on the record, to the initializer.
     * @param id the ID of the bean.
     * @param parameters the parameters of the bean.
     * @param dbExecutor the database access or transaction used to read the record.
     * @param initializer reads the values of the fields from the result set.
     * @throws IllegalArgumentException if id is not strictly positive, or if there is no record with this ID.
     */
    public static void initialize(long id, DbBeanParameters parameters, DbExecutor dbExecutor, Consumer<ResultSet> initializer) {
       new DbBeanInitializer(id, parameters, dbExecutor, initializer).initialize();
    }

    private DbBeanInitializer(long id, DbBeanParameters parameters, DbExecutor dbExecutor, Consumer<ResultSet> initializer) {
        if (id < 1)
            throw new IllegalArgumentException("ID must be > 0");

        this.id = id;
        this.parameters = parameters;
        this.dbExecutor = dbExecutor;
        this.initializer = initializer;
    }

    private void initialize() {
        dbExecutor.processQuery(
                "SELECT " + parameters.getDatabaseFieldList() + " FROM " + parameters.getDatabaseTableName() + " WHERE id=?",
                stat -> stat.setLong(1, id),
                rs -> {
                    if (rs.next())
                        initializer.accept(rs);
                    else
                        throw new IllegalArgumentException("No bean with ID #" + id);
                }
        );
    }

}
