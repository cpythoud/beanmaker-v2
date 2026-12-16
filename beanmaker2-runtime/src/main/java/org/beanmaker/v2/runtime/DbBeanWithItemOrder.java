package org.beanmaker.v2.runtime;

/**
 * Implemented by the read-only beans whose table has an {@code item_order} field.
 * @see ItemOrderManager
 */
public interface DbBeanWithItemOrder extends DbBeanInterface, BasicItemOrderOperations { }
