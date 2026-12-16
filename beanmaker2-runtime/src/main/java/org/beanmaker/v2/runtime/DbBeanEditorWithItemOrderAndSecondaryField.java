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

    private final Db db;
    private final String tableName;

    /**
     * Creates an editor for a new bean.
     * @param parameters the parameters of the bean, which must provide an item order manager.
     * @param dbAccess the database access, used to read the item order.
     * @param db the database, used to create the transactions of the moves.
     */
    protected DbBeanEditorWithItemOrderAndSecondaryField(DbBeanParameters parameters, DbAccess dbAccess, Db db) {
        super(parameters, dbAccess, db);
        this.db = db;
        tableName = parameters.getDatabaseTableName();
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
     * Moves the bean to the end of the order of another value of the secondary field, in a transaction of its
     * own, and closes the gap in its previous order.
     * @param idAssociatedBean the new value of the secondary field.
     * @see ItemOrderManager#itemOrderReassociateWith(DbBeanEditorWithItemOrder, long, Db)
     */
    public void itemOrderReassociateWith(long idAssociatedBean) {
        dbBeanItemOrderManager.itemOrderReassociateWith(this, idAssociatedBean, db);
    }

    /**
     * {@inheritDoc}
     * <p>
     * The item order of the beans that follow the deleted bean, with the same secondary field, is decreased by one.
     */
    @Override
    public void delete(DbTransaction transaction) {
        checkReferenced(transaction);
        checkVersionedBean();
        preDeleteExtraDbActions(transaction);
        long curItemOrder;
        if (isLastInItemOrder())
            curItemOrder = 0;
        else
            curItemOrder = itemOrder;
        transaction.processUpdate("DELETE FROM " + tableName + " WHERE id=?", stat -> stat.setLong(1, id));
        if (curItemOrder > 0) {
            long itemOrderSecondaryFieldID = getItemOrderSecondaryFieldID();
            if (itemOrderSecondaryFieldID == 0)
                dbBeanItemOrderManager.updateItemOrdersAbove(
                        dbBeanItemOrderManager.getUpdateItemOrdersAboveQueryWithNullSecondaryField(),
                        transaction,
                        curItemOrder
                );
            else
                dbBeanItemOrderManager.updateItemOrdersAbove(
                        dbBeanItemOrderManager.getUpdateItemOrdersAboveQuery(),
                        transaction,
                        curItemOrder,
                        itemOrderSecondaryFieldID
                );
        }
        deleteLabels(transaction);
        deleteExtraDbActions(transaction);
    }

}
