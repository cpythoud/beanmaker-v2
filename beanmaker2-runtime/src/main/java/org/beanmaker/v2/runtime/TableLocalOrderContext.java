package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

/**
 * Context of a local ordering, used by {@link TableLocalOrderUtil}.
 *
 * @deprecated Local orderings of tables are no longer supported and will be removed in a future version.
 */
@Deprecated(since = "2.5")
public interface TableLocalOrderContext {

    long getId();

    String getCode();

    DbTransaction getDBTransaction();

}
