package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.Db;
import org.beanmaker.v2.database.sql.DbAccess;
import org.beanmaker.v2.database.sql.DbTransaction;

/**
 * The base class of the editors of beans whose item order is relative to a secondary field: a bean reference, such
 * as the order of the lines of an invoice, which is relative to the invoice. Beans whose secondary field is 0 (NULL)
 * form an order of their own.
 */
public abstract class DbBeanEditorWithItemOrderAndSecondaryField extends DbBeanEditorWithItemOrder {

    /**
     * Creates an editor for a new bean.
     * @param parameters the parameters of the bean, which must provide an item order manager.
     * @param dbAccess the database access, used to read the item order.
     * @param db the database, used to create the transactions of the moves.
     */
    protected DbBeanEditorWithItemOrderAndSecondaryField(DbBeanParameters parameters, DbAccess dbAccess, Db db) {
        super(parameters, dbAccess, db);
    }

    /**
     * {@inheritDoc}
     * @return true.
     */
    @Override
    public boolean isItemOrderLinkedToSecondaryField() {
        return true;
    }

    /**
     * {@inheritDoc}
     * <p>
     * If the secondary field changes, the bean is moved to the end of its new order.
     */
    @Override
    protected void updateItemOrder(DbTransaction transaction) {
        // ! In this order: a change of the secondary field replaces an item order set with setItemOrder()
        updateItemOrderIfSecondaryFieldChanged(transaction);
        super.updateItemOrder(transaction);
    }

    /**
     * Moves the bean to the end of its new order, and closes the gap in the previous one, if its secondary field is not
     * the one stored in the database. Otherwise, the item order of the editor is not changed.
     * <p>
     * Must be called before the secondary field is written to the database.
     * @param transaction the transaction of the update.
     */
    protected final void updateItemOrderIfSecondaryFieldChanged(DbTransaction transaction) {
        itemOrder = dbBeanItemOrderManager.changeSecondaryField(
                transaction,
                id,
                itemOrder,
                getItemOrderSecondaryFieldID()
        );
    }

}
