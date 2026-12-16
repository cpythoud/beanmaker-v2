package org.beanmaker.v2.runtime;

/**
 * The item order of a bean, as needed to move it (see {@link ItemOrderManager}).
 * <p>
 * The item order of a bean can be global (one order for all the records of the table), or relative to a secondary
 * field: a bean reference, such as the order of the lines of an invoice, which is relative to the invoice.
 */
public interface BasicItemOrderOperations {

    /**
     * {@return the ID of the bean}
     */
    long getId();
    /**
     * {@return the item order of the bean, from 1}
     */
    long getItemOrder();

    /**
     * {@return true if the bean is the first one in its order}
     */
    boolean isFirstInItemOrder();
    /**
     * {@return true if the bean is the last one in its order}
     */
    boolean isLastInItemOrder();

    /**
     * {@return true if the item order is relative to a secondary field; false by default}
     */
    default boolean isItemOrderLinkedToSecondaryField() {
        return false;
    }

    /**
     * Returns the value of the secondary field.
     * @return the ID of the bean referenced by the secondary field.
     * @throws UnsupportedOperationException if the item order is not relative to a secondary field, which is the
     *                                       default.
     */
    default long getItemOrderSecondaryFieldID() {
        throw new UnsupportedOperationException();
    }

}
