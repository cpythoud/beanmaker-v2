package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.Db;
import org.beanmaker.v2.database.sql.DbAccess;
import org.beanmaker.v2.database.sql.DbTransaction;

/**
 * The base class of the editors of beans whose table has an {@code item_order} field, with a global order (one
 * order for the whole table).
 * <p>
 * The item order of a new bean is set when its record is created, and the gap is closed when a bean is deleted. The
 * moves are delegated to the {@link ItemOrderManager} of the bean.
 * @see DbBeanEditorWithItemOrderAndSecondaryField
 */
public abstract class DbBeanEditorWithItemOrder extends DbBeanEditor implements BasicItemOrderOperations {

    private final DbAccess dbAccess;
    private final Db db;
    private final String tableName;

    /**
     * The item order manager of the bean.
     */
    protected final ItemOrderManager dbBeanItemOrderManager;

    /**
     * The item order of the bean, 0 for a new bean.
     */
    protected long itemOrder;

    // * True if the item order was set with setItemOrder(), and must be written by the next update
    private boolean itemOrderSet = false;

    /**
     * Creates an editor for a new bean.
     * @param parameters the parameters of the bean, which must provide an item order manager.
     * @param dbAccess the database access, used to read the item order.
     * @param db the database, used to create the transactions of the moves.
     */
    protected DbBeanEditorWithItemOrder(DbBeanParameters parameters, DbAccess dbAccess, Db db) {
        super(parameters);
        this.dbAccess = dbAccess;
        this.db = db;
        tableName = parameters.getDatabaseTableName();
        dbBeanItemOrderManager = parameters.getItemOrderManager();
    }

    /**
     * Sets the item order of the bean, to be written as is by the next {@link #updateDB()}: the other beans are not
     * shifted, so the caller is responsible for the consistency of the order. Public because it is needed by CSV
     * imports; the item order is normally managed by the {@link ItemOrderManager}, and an update without a call to this
     * function does not write it. Ignored if the secondary field of an existing bean changes in the same update: the
     * bean is then placed at the end of its new order.
     * @param itemOrder the item order.
     */
    public void setItemOrder(long itemOrder) {
        this.itemOrder = itemOrder;
        itemOrderSet = true;
    }

    /**
     * Initializes the item order with the value stored in the database, or 0 for a new bean. Unlike
     * {@link #setItemOrder(long)}, does not cause it to be written by the next update. Called by generated code when a
     * bean is loaded.
     * @param itemOrder the item order.
     */
    protected final void initItemOrder(long itemOrder) {
        this.itemOrder = itemOrder;
        itemOrderSet = false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long updateDB(DbTransaction transaction) {
        long id = super.updateDB(transaction);
        itemOrderSet = false;
        return id;
    }

    /**
     * Writes the item order of an existing bean, only if it was set with {@link #setItemOrder(long)}. Otherwise, the
     * item order in the database is left alone, as the one of the editor can be out of date.
     * <p>
     * Called by the generated {@code updateRecord()} function, just before it writes the other fields.
     * @param transaction the transaction of the update.
     */
    protected void updateItemOrder(DbTransaction transaction) {
        if (itemOrderSet)
            dbBeanItemOrderManager.setItemOrder(transaction, id, itemOrder);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getItemOrder() {
        return itemOrder;
    }

    /**
     * {@return true if the item order must be set when the bean is created; true by default}
     * @deprecated Never used by the library; will be removed in a future version, with no replacement.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    public boolean isItemOrderRequired() {
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isFirstInItemOrder() {
        return dbBeanItemOrderManager.isFirstInItemOrder(this);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isLastInItemOrder() {
        return dbBeanItemOrderManager.isLastInItemOrder(this, dbAccess);
    }

    /**
     * Moves the bean one position up (swaps it with the previous bean), in a transaction of its own.
     * @deprecated Use {@link #itemOrderMoveBefore(BasicItemOrderOperations)}. Moves by one position are no longer supported
     *             and will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    public void itemOrderMoveUp() {
        dbBeanItemOrderManager.itemOrderMoveUp(this, db);
    }

    /**
     * Moves the bean one position down (swaps it with the next bean), in a transaction of its own.
     * @deprecated Use {@link #itemOrderMoveAfter(BasicItemOrderOperations)}. Moves by one position are no longer supported
     *             and will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    public void itemOrderMoveDown() {
        dbBeanItemOrderManager.itemOrderMoveDown(this, db);
    }

    /**
     * Moves the bean just after another bean, in a transaction of its own. Only the item order is saved, without
     * validation: the update hooks are not called.
     * @param bean the other bean, with the same secondary field if there is one.
     * @throws IllegalArgumentException if one of the beans is not saved, or if their secondary fields are different.
     */
    public void itemOrderMoveAfter(BasicItemOrderOperations bean) {
        dbBeanItemOrderManager.itemOrderMoveAfter(this, bean, db);
    }

    /**
     * Moves the bean just before another bean, in a transaction of its own. Only the item order is saved, without
     * validation: the update hooks are not called.
     * @param bean the other bean, with the same secondary field if there is one.
     * @throws IllegalArgumentException if one of the beans is not saved, or if their secondary fields are different.
     */
    public void itemOrderMoveBefore(BasicItemOrderOperations bean) {
        dbBeanItemOrderManager.itemOrderMoveBefore(this, bean, db);
    }

    /**
     * Not supported: always throws an exception. To move the bean to the end of the order of another value of the
     * secondary field, set this field with its own setter and call {@link #updateDB()}.
     * @param secondaryFieldID ignored.
     * @throws IllegalCallerException always.
     * @deprecated Only overridden by code generated before version 2.5. Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    public void setItemOrderSecondaryFieldID(long secondaryFieldID) {
        throw new IllegalCallerException(
                "Not supported: use the setter of the secondary field, then updateDB(), to change the secondary field");
    }

    /**
     * {@inheritDoc}
     * <p>
     * The item order of the beans that follow the deleted bean, with the same secondary field if there is one, is
     * decreased by one, to close the gap.
     */
    @Override
    public void delete(DbTransaction transaction) {
        checkReferenced(transaction);
        checkVersionedBean();
        preDeleteExtraDbActions(transaction);
        // ! Must be read after the hook, which can change the item orders, and before the deletion
        var position = dbBeanItemOrderManager.getPosition(transaction, id);
        transaction.processUpdate("DELETE FROM " + tableName + " WHERE id=?", stat -> stat.setLong(1, id));
        position.ifPresent(deleted -> dbBeanItemOrderManager.closeGap(transaction, deleted));
        deleteLabels(transaction);
        deleteExtraDbActions(transaction);
    }

}
