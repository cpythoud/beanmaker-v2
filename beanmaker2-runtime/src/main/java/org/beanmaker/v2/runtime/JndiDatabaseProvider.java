package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.Db;
import org.beanmaker.v2.database.sql.DbFromDataSource;

/**
 * Provides a database from a data source registered in JNDI by the application server.
 */
public abstract class JndiDatabaseProvider implements DatabaseProvider {

    /**
     * {@return the JNDI name of the data source}
     */
    protected abstract String getJndiName();

    /**
     * {@return a new Db object on the data source}
     */
    @Override
    public Db getDatabaseReference() {
        return new DbFromDataSource(getJndiName());
    }

}
