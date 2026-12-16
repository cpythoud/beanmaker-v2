package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.Db;

/**
 * Provides the database of the application.
 * @see JndiDatabaseProvider
 */
public interface DatabaseProvider {

    /**
     * {@return the database}
     */
    Db getDatabaseReference();

}
