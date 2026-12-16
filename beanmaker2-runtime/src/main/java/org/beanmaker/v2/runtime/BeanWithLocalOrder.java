package org.beanmaker.v2.runtime;

/**
 * A bean that can be ordered in local orderings (see {@link TableLocalOrderUtil}).
 * @deprecated Local orderings of tables are no longer supported and will be removed in a future version.
 */
@Deprecated(since = "2.5")
public interface BeanWithLocalOrder {

    long getId();

    String getLocalOrderTable();

    long getItemOrder(final TableLocalOrderContext context);
}
