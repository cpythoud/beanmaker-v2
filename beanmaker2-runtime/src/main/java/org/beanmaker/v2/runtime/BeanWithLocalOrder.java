package org.beanmaker.v2.runtime;

/**
 * @deprecated Local orderings of tables are no longer supported and will be removed in a future version.
 */
@Deprecated(since = "2.5")
public interface BeanWithLocalOrder {

    long getId();

    String getLocalOrderTable();

    long getItemOrder(final TableLocalOrderContext context);
}
