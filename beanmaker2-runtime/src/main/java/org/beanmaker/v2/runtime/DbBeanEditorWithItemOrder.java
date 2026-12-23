package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.Db;
import org.beanmaker.v2.database.sql.DbAccess;
import org.beanmaker.v2.database.sql.DbTransaction;

import static java.lang.StackWalker.Option.RETAIN_CLASS_REFERENCE;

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

    // !! public instead of protected because required for CSV import !!
    // TODO: analyse implication - to be taken into account into item_order rewrite/debug/refactoring
    /**
     * Sets the item order of the bean. Public because it is needed by CSV imports; the item order is normally managed
     * by the {@link ItemOrderManager}.
     * @param itemOrder the item order.
     */
    public void setItemOrder(long itemOrder) {
        this.itemOrder = itemOrder;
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
     * Reserved for the {@link ItemOrderManager}. Currently does nothing.
     * @param secondaryFieldID the new value of the secondary field.
     * @throws IllegalCallerException if the caller is not the ItemOrderManager.
     */
    public void setItemOrderSecondaryFieldID(long secondaryFieldID) {
        if (!StackWalker.getInstance(RETAIN_CLASS_REFERENCE).getCallerClass().getName().equals("org.beanmaker.v2.runtime.ItemOrderManager"))
            throw new IllegalCallerException("Only org.beanmaker.v2.runtime.ItemOrderManager should call updateRecordForItemOrder()");

        // TODO: implement operations ?!?
    }

    /**
     * Saves the bean after a change of its item order. Reserved for the {@link ItemOrderManager}.
     * @param transaction the transaction of the move.
     * @throws IllegalCallerException if the caller is not the ItemOrderManager.
     */
    public void updateRecordForItemOrder(DbTransaction transaction) {
        if (!StackWalker.getInstance(RETAIN_CLASS_REFERENCE).getCallerClass().getName().equals("org.beanmaker.v2.runtime.ItemOrderManager"))
            throw new IllegalCallerException("Only org.beanmaker.v2.runtime.ItemOrderManager should call updateRecordForItemOrder()");

        updateDB(transaction);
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
