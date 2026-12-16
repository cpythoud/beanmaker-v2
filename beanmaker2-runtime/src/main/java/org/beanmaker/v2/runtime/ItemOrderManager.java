package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.Db;
import org.beanmaker.v2.database.sql.DbAccess;
import org.beanmaker.v2.database.sql.DbExecutor;
import org.beanmaker.v2.database.sql.DbTransaction;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

// TODO: this class needs to be refactor to eliminate the direct use of sql.Db
/**
 * Manages the {@code item_order} field of a table: the queries that read and shift item orders, and the moves
 * of a bean within its order.
 * <p>
 * The item order is global (one order for the whole table), or relative to a secondary field: a bean reference,
 * such as the order of the lines of an invoice, which is relative to the invoice. Records whose secondary field is
 * NULL form an order of their own. Item orders start at 1 and have no gaps.
 * <p>
 * Each bean with an {@code item_order} field has one manager, returned by
 * {@link DbBeanParameters#getItemOrderManager()}. The moves run in transactions of their own, which they commit.
 * @see DbBeanEditorWithItemOrder
 * @see org.beanmaker.v2.runtime.dbutil.ItemOrderFixer
 */
public class ItemOrderManager {

    private final String table;
    private final String secondaryField;

    /**
     * Creates a manager for a table with a global item order.
     * @param table the name of the table.
     */
    public ItemOrderManager(String table) {
        this(table, null);
    }

    /**
     * Creates a manager for a table whose item order is relative to a secondary field.
     * @param table the name of the table.
     * @param secondaryField the name of the secondary field, or null for a global item order.
     */
    public ItemOrderManager(String table, String secondaryField) {
        this.table = table;
        this.secondaryField = secondaryField;
    }

    // * Queries

    /**
     * {@return the query that reads the highest item order; with a secondary field, it has one parameter, its value}
     */
    public String getItemOrderMaxQuery() {
        String baseQuery = "SELECT MAX(item_order) FROM " + table;
        if (secondaryField == null)
            return baseQuery;

        return baseQuery + " WHERE " + secondaryField + "=?";
    }

    /**
     * {@return the query that reads the highest item order of the records whose secondary field is NULL}
     */
    public String getItemOrderMaxQueryWithNullSecondaryField() {
        return "SELECT MAX(item_order) FROM " + table + " WHERE " + secondaryField + " IS NULL";
    }

    private String getIdFromItemOrderQuery() {
        String baseQuery = "SELECT id FROM " + table + " WHERE item_order=?";
        if (secondaryField == null)
            return baseQuery;

        return baseQuery + " AND " + secondaryField + "=?";
    }

    /**
     * {@return the query that decreases by one the item orders above a threshold (first parameter); with a secondary
     * field, the second parameter is its value}
     */
    public String getUpdateItemOrdersAboveQuery() {
        String baseQuery = "UPDATE " + table + " SET item_order=item_order-1 WHERE item_order > ?";
        if (secondaryField == null)
            return baseQuery;

        return baseQuery + " AND " + secondaryField + "=?";
    }

    /**
     * {@return the query that decreases by one the item orders above a threshold, for the records whose secondary field
     * is NULL}
     */
    public String getUpdateItemOrdersAboveQueryWithNullSecondaryField() {
        return "UPDATE " + table + " SET item_order=item_order-1 WHERE item_order > ? AND "
                + secondaryField + " IS NULL";
    }

    private String getDecreaseItemOrderBetweenQuery() {
        String baseQuery = "UPDATE " + table + " SET item_order=item_order-1 WHERE item_order > ? AND item_order < ?";
        if (secondaryField == null)
            return baseQuery;

        return baseQuery + " AND " + secondaryField + "=?";
    }

    private String getDecreaseItemOrderBetweenQueryWithNullSecondaryField() {
        return "UPDATE " + table + " SET item_order=item_order-1 WHERE item_order > ? AND item_order < ? AND "
                + secondaryField + " IS NULL";
    }

    private String getIncreaseItemOrderBetweenQuery() {
        String baseQuery = "UPDATE " + table + " SET item_order=item_order+1 WHERE item_order > ? AND item_order < ?";
        if (secondaryField == null)
            return baseQuery;

        return baseQuery + " AND " + secondaryField + "=?";
    }

    private String getIncreaseItemOrderBetweenQueryWithNullSecondaryField() {
        return "UPDATE " + table + " SET item_order=item_order+1 WHERE item_order > ? AND item_order < ? AND "
                + secondaryField + " IS NULL";
    }

    private String getPushItemOrdersUpQuery() {
        return "UPDATE " + table + " SET item_order=item_order+1 WHERE item_order > ? AND " + secondaryField + "=?";
    }

    private String getPushItemOrdersUpQueryWithNullSecondaryField() {
        return "UPDATE " + table + " SET item_order=item_order+1 WHERE item_order > ? AND "
                + secondaryField + " IS NULL";
    }

    private String getPushItemOrdersDownQuery() {
        return "UPDATE " + table + " SET item_order=item_order-1 WHERE item_order > ? AND " + secondaryField + "=?";
    }

    private String getPushItemOrdersDownQueryWithNullSecondaryField() {
        return "UPDATE " + table + " SET item_order=item_order-1 WHERE item_order > ? AND "
                + secondaryField + " IS NULL";
    }

    // * Database operations

    /**
     * Reads the highest item order.
     * @param dbExecutor the database access or transaction to use.
     * @param query one of the {@code getItemOrderMaxQuery...()} queries.
     * @param parameters the parameters of the query.
     * @return the highest item order, 0 if there is no record.
     */
    public long getMaxItemOrder(DbExecutor dbExecutor, String query, long... parameters) {
        return dbExecutor.processQuery(
                query,
                stat -> setupParameters(stat, 1, toList(parameters)),
                rs -> {
                    rs.next();
                    return rs.getLong(1);
                });
    }

    private void setupParameters(PreparedStatement stat, int startIndex, List<Long> parameters) throws SQLException {
        int index = startIndex - 1;
        for (long parameter: parameters)
            stat.setLong(++index, parameter);
    }

    private List<Long> toList(long... parameters) {
        var list = new ArrayList<Long>();
        for (long parameter: parameters)
            list.add(parameter);
        return list;
    }

    private long getItemOrderSwapValue(long itemOrder, boolean moveUp) {
        if (moveUp)
            return itemOrder - 1;

        return itemOrder + 1;
    }

    private void itemOrderMoveUp(Db db, DbBeanEditorWithItemOrder editor) {
        itemOrderMove(db, editor, null, true);
    }

    private void itemOrderMove(
            Db db,
            DbBeanEditorWithItemOrder editor,
            List<Long> parameters,
            boolean moveUp)
    {
        DbTransaction transaction = new DbTransaction(db);

        long swapPositionWithBeanId = transaction.processQuery(
                getIdFromItemOrderQuery(),
                stat -> {
                    stat.setLong(1, getItemOrderSwapValue(editor.getItemOrder(), moveUp));
                    if (parameters != null)
                        setupParameters(stat, 2, parameters);
                },
                rs -> {
                    if (rs.next())
                        return rs.getLong(1);

                    throw new IllegalArgumentException("No such item order # "
                            + composeIdForException(editor.getId(), parameters)
                            + ". Cannot effect change.  Please check database integrity.");
                });

        if (moveUp) {
            incItemOrder(transaction, swapPositionWithBeanId, table);
            decItemOrder(transaction, editor.getId(), table);
        } else {
            decItemOrder(transaction, swapPositionWithBeanId, table);
            incItemOrder(transaction, editor.getId(), table);
        }

        transaction.commit();
    }

    private String composeIdForException(long id, List<Long> parameters) {
        if (parameters == null)
            return "[" + id + "]";

        StringBuilder buf = new StringBuilder();
        buf.append("[").append(id).append(", ");
        for (long parameter: parameters)
            buf.append(parameter).append(", ");
        buf.delete(buf.length() - 2, buf.length());
        buf.append("]");

        return buf.toString();
    }

    private void incItemOrder(DbTransaction transaction, long id, String table) {
        setItemOrder(transaction, id, table, getItemOrder(transaction, id, table) + 1);
    }

    private void decItemOrder(DbTransaction transaction, long id, String table) {
        setItemOrder(transaction, id, table, getItemOrder(transaction, id, table) - 1);
    }

    private long getItemOrder(DbTransaction transaction, long id, String table) {
        return transaction.processQuery(
                "SELECT item_order FROM " + table + " WHERE id=?",
                stat ->  stat.setLong(1, id),
                rs -> {
                    if (rs.next())
                        return rs.getLong(1);

                    throw new IllegalArgumentException("No such ID #" + id);
                });
    }

    private void setItemOrder(DbTransaction transaction, long id, String table, long itemOrder) {
        transaction.processUpdate(
                "UPDATE " + table + " SET item_order=? WHERE id=?",
                stat -> {
                    stat.setLong(1, itemOrder);
                    stat.setLong(2, id);
                });
    }

    private void itemOrderMoveUp(Db db, DbBeanEditorWithItemOrder editor, long... parameters) {
        itemOrderMove(db, editor, toList(parameters), true);
    }

    private void itemOrderMoveDown(Db db, DbBeanEditorWithItemOrder editor) {
        itemOrderMove(db, editor, null, false);
    }

    private void itemOrderMoveDown(Db db, DbBeanEditorWithItemOrder editor, long... parameters) {
        itemOrderMove(db, editor, toList(parameters), false);
    }

    /**
     * Runs a query that shifts the item orders above a threshold, such as {@link #getUpdateItemOrdersAboveQuery()}.
     * @param query the query.
     * @param transaction the transaction to use; it is not committed.
     * @param threshold the threshold, first parameter of the query.
     * @param parameters the other parameters of the query.
     */
    public void updateItemOrdersAbove(String query, DbTransaction transaction, long threshold, long... parameters) {
        transaction.processUpdate(
                query,
                stat -> {
                    stat.setLong(1, threshold);
                    if (parameters.length > 0) {
                        int index = 1;
                        for (long parameter: parameters)
                            stat.setLong(++index, parameter);
                    }
                });
    }

    private void updateItemOrdersInBetween(
            String query,
            DbTransaction transaction,
            long lowerBound,
            long upperBound,
            long... parameters)
    {
        transaction.processUpdate(
                query,
                stat -> {
                    stat.setLong(1, lowerBound);
                    stat.setLong(2, upperBound);
                    if (parameters.length > 0) {
                        int index = 2;
                        for (long parameter: parameters)
                            stat.setLong(++index, parameter);
                    }
                });
    }

    // * Bean & BeanEditor function implementations

    /**
     * Checks whether a bean is the first in its order.
     * @param itemOrderEntity the bean.
     * @return true if its item order is 1.
     * @throws IllegalArgumentException if the bean is not saved (its ID is 0).
     */
    public boolean isFirstInItemOrder(BasicItemOrderOperations itemOrderEntity) {
        if (itemOrderEntity.getId() == 0)
            throw new IllegalArgumentException(
                    "Item Order operations not allowed on beans that have not been saved to the database");

        return itemOrderEntity.getItemOrder() == 1;
    }

    /**
     * Checks whether a bean is the last in its order.
     * @param itemOrderEntity the bean.
     * @param dbExecutor the database access or transaction used to read the highest item order.
     * @return true if its item order is the highest of its order.
     * @throws IllegalArgumentException if the bean is not saved (its ID is 0).
     */
    public boolean isLastInItemOrder(BasicItemOrderOperations itemOrderEntity, DbExecutor dbExecutor) {
        if (itemOrderEntity.getId() == 0)
            throw new IllegalArgumentException(
                    "Item Order operations not allowed on beans that have not been saved to the database");

        if (secondaryField == null)
            return itemOrderEntity.getItemOrder() == getMaxItemOrder(dbExecutor, getItemOrderMaxQuery());

        if (itemOrderEntity.getItemOrderSecondaryFieldID() == 0) {
            return itemOrderEntity.getItemOrder() ==
                    getMaxItemOrder(dbExecutor, getItemOrderMaxQueryWithNullSecondaryField());

        }
        return itemOrderEntity.getItemOrder() ==
                getMaxItemOrder(dbExecutor, getItemOrderMaxQuery(), itemOrderEntity.getItemOrderSecondaryFieldID());
    }

    /**
     * Swaps a bean with the previous one, in a transaction of its own, and updates the item order of the editor.
     * @param editor the editor of the bean.
     * @param db the database, used to create the transaction.
     * @throws IllegalArgumentException if the bean is not saved, if it is already the first, or if the previous item
     *                                  order cannot be found (the order is inconsistent).
     */
    public void itemOrderMoveUp(DbBeanEditorWithItemOrder editor, Db db) {
        if (editor.getId() == 0)
            throw new IllegalArgumentException(
                    "Item Order operations not allowed on beans that have not been saved to the database");

        if (isFirstInItemOrder(editor))
            throw new IllegalArgumentException("Cannot move Item Order above position 1 which it currently occupies");

        if (secondaryField == null)
            itemOrderMoveUp(db, editor);
        else {
            if (editor.getItemOrderSecondaryFieldID() > 0)
                itemOrderMoveUp(db, editor, editor.getItemOrderSecondaryFieldID());
            else
                itemOrderMoveUp(db, editor);
        }

        editor.setItemOrder(editor.getItemOrder() - 1);
    }

    /**
     * Swaps a bean with the next one, in a transaction of its own, and updates the item order of the editor.
     * @param editor the editor of the bean.
     * @param db the database, used to create the transaction.
     * @throws IllegalArgumentException if the bean is not saved, if it is already the last, or if the next item order
     *                                  cannot be found (the order is inconsistent).
     */
    public void itemOrderMoveDown(DbBeanEditorWithItemOrder editor, Db db) {
        if (editor.getId() == 0)
            throw new IllegalArgumentException(
                    "Item Order operations not allowed on beans that have not been saved to the database");

        if (isLastInItemOrder(editor, new DbAccess(db)))
            throw new IllegalArgumentException("Cannot move Item Order below max position: " + editor.getItemOrder());

        if (secondaryField == null)
            itemOrderMoveDown(db, editor);
        else {
            if (editor.getItemOrderSecondaryFieldID() > 0)
                itemOrderMoveDown(db, editor, editor.getItemOrderSecondaryFieldID());
            else
                itemOrderMoveDown(db, editor);
        }

        editor.setItemOrder(editor.getItemOrder() + 1);
    }

    /**
     * Moves a bean just after another bean, in a transaction of its own, and shifts the beans in between.
     * @param editor the editor of the bean to move.
     * @param otherItem the bean after which it is moved.
     * @param db the database, used to create the transaction.
     */
    public void itemOrderMoveAfter(DbBeanEditorWithItemOrder editor, BasicItemOrderOperations otherItem, Db db) {
        if (secondaryField == null) {
            if (editor.getItemOrder() > otherItem.getItemOrder())
                itemOrderMove(
                        editor,
                        otherItem.getItemOrder() + 1,
                        getIncreaseItemOrderBetweenQuery(),
                        otherItem.getItemOrder(),
                        editor.getItemOrder(),
                        db
                );
            else
                itemOrderMove(
                        editor,
                        otherItem.getItemOrder(),
                        getDecreaseItemOrderBetweenQuery(),
                        editor.getItemOrder(),
                        otherItem.getItemOrder() + 1,
                        db
                );
        } else {
            if (editor.getItemOrderSecondaryFieldID() == otherItem.getItemOrderSecondaryFieldID()) {
                if (editor.getItemOrder() > otherItem.getItemOrder()) {
                    if (editor.getItemOrderSecondaryFieldID() == 0)
                        itemOrderMove(
                                editor,
                                otherItem.getItemOrder() + 1,
                                getIncreaseItemOrderBetweenQueryWithNullSecondaryField(),
                                otherItem.getItemOrder(),
                                editor.getItemOrder(),
                                db
                        );
                    else
                        itemOrderMove(
                                editor,
                                otherItem.getItemOrder() + 1,
                                getIncreaseItemOrderBetweenQuery(),
                                otherItem.getItemOrder(),
                                editor.getItemOrder(),
                                db,
                                editor.getItemOrderSecondaryFieldID()
                        );
                } else
                if (editor.getItemOrderSecondaryFieldID() == 0)
                    itemOrderMove(
                            editor,
                            otherItem.getItemOrder(),
                            getDecreaseItemOrderBetweenQueryWithNullSecondaryField(),
                            editor.getItemOrder(),
                            otherItem.getItemOrder() + 1,
                            db
                    );
                else
                    itemOrderMove(
                            editor,
                            otherItem.getItemOrder(),
                            getDecreaseItemOrderBetweenQuery(),
                            editor.getItemOrder(),
                            otherItem.getItemOrder() + 1,
                            db,
                            editor.getItemOrderSecondaryFieldID()
                    );
            } else
                itemOrderMove(editor, otherItem.getItemOrder() + 1, otherItem, db);
        }
    }

    /**
     * Moves a bean just before another bean, in a transaction of its own, and shifts the beans in between.
     * @param editor the editor of the bean to move.
     * @param otherItem the bean before which it is moved.
     * @param db the database, used to create the transaction.
     */
    public void itemOrderMoveBefore(DbBeanEditorWithItemOrder editor, BasicItemOrderOperations otherItem, Db db) {
        if (secondaryField == null) {
            if (editor.getItemOrder() > otherItem.getItemOrder())
                itemOrderMove(
                        editor,
                        otherItem.getItemOrder(),
                        getIncreaseItemOrderBetweenQuery(),
                        otherItem.getItemOrder() - 1,
                        editor.getItemOrder(),
                        db
                );
            else
                itemOrderMove(
                        editor,
                        otherItem.getItemOrder() - 1,
                        getDecreaseItemOrderBetweenQuery(),
                        editor.getItemOrder(),
                        otherItem.getItemOrder(),
                        db
                );
        } else {
            if (editor.getItemOrderSecondaryFieldID() == otherItem.getItemOrderSecondaryFieldID()) {
                if (editor.getItemOrder() > otherItem.getItemOrder()) {
                    if (editor.getItemOrderSecondaryFieldID() == 0)
                        itemOrderMove(
                                editor,
                                otherItem.getItemOrder(),
                                getIncreaseItemOrderBetweenQueryWithNullSecondaryField(),
                                otherItem.getItemOrder() - 1,
                                editor.getItemOrder(),
                                db
                        );
                    else
                        itemOrderMove(
                                editor,
                                otherItem.getItemOrder(),
                                getIncreaseItemOrderBetweenQuery(),
                                otherItem.getItemOrder() - 1,
                                editor.getItemOrder(),
                                db,
                                editor.getItemOrderSecondaryFieldID()
                        );
                } else
                if (editor.getItemOrderSecondaryFieldID() == 0)
                    itemOrderMove(
                            editor,
                            otherItem.getItemOrder() - 1,
                            getDecreaseItemOrderBetweenQueryWithNullSecondaryField(),
                            editor.getItemOrder(),
                            otherItem.getItemOrder(),
                            db
                    );
                else
                    itemOrderMove(
                            editor,
                            otherItem.getItemOrder() - 1,
                            getDecreaseItemOrderBetweenQuery(),
                            editor.getItemOrder(),
                            otherItem.getItemOrder(),
                            db,
                            editor.getItemOrderSecondaryFieldID()
                    );
            } else
                itemOrderMove(editor, otherItem.getItemOrder(), otherItem, db);
        }
    }

    private void itemOrderMove(
            DbBeanEditorWithItemOrder editor,
            long newItemOrder,
            String query,
            long lowerBound,
            long upperBound,
            Db db,
            long... parameters)
    {
        DbTransaction transaction = new DbTransaction(db);
        updateItemOrdersInBetween(query, transaction, lowerBound, upperBound, parameters);
        itemOrderMoveCompleteTransaction(editor, newItemOrder, transaction);
    }

    private void itemOrderMove(
            DbBeanEditorWithItemOrder editor,
            long newItemOrder,
            BasicItemOrderOperations otherItem,
            Db db)
    {
        if (editor.getItemOrderSecondaryFieldID() == 0)
            itemOrderMove(
                    editor,
                    newItemOrder,
                    getPushItemOrdersUpQueryWithNullSecondaryField(),
                    newItemOrder - 1,
                    getPushItemOrdersDownQuery(),
                    otherItem,
                    db
            );
        else if (otherItem.getItemOrderSecondaryFieldID() == 0)
            itemOrderMove(
                    editor,
                    newItemOrder,
                    getPushItemOrdersUpQuery(),
                    newItemOrder - 1,
                    getPushItemOrdersDownQueryWithNullSecondaryField(),
                    otherItem,
                    db
            );
        else
            itemOrderMove(
                    editor,
                    newItemOrder,
                    getPushItemOrdersUpQuery(),
                    newItemOrder - 1,
                    getPushItemOrdersDownQuery(),
                    otherItem,
                    db
            );
    }

    private void itemOrderMove(
            DbBeanEditorWithItemOrder editor,
            long newItemOrder,
            String queryDest,
            long destLowerBound,
            String queryOrig,
            BasicItemOrderOperations item,
            Db db)
    {
        DbTransaction transaction = new DbTransaction(db);
        if (editor.getItemOrderSecondaryFieldID() == 0)
            updateItemOrdersAbove(queryDest, transaction, destLowerBound);
        else
            updateItemOrdersAbove(queryDest, transaction, destLowerBound, editor.getItemOrderSecondaryFieldID());
        if (item.getItemOrderSecondaryFieldID() == 0)
            updateItemOrdersAbove(queryOrig, transaction, editor.getItemOrder());
        else
            updateItemOrdersAbove(queryOrig, transaction, editor.getItemOrder(), editor.getItemOrderSecondaryFieldID());
        itemOrderMoveCompleteTransaction(editor, newItemOrder, transaction);
    }

    /**
     * Moves a bean to the end of the order of another value of the secondary field, in a transaction of its own, and
     * closes the gap in its previous order.
     * <p>
     * The value of the secondary field itself is not changed by this function, because
     * {@link DbBeanEditorWithItemOrder#setItemOrderSecondaryFieldID(long)} does nothing yet.
     * @param editor the editor of the bean.
     * @param secondaryFieldID the new value of the secondary field, 0 for NULL.
     * @param db the database, used to create the transaction.
     * @throws IllegalArgumentException if the bean is not saved, or if it already has this value.
     */
    public void itemOrderReassociateWith(DbBeanEditorWithItemOrder editor, long secondaryFieldID, Db db) {
        if (editor.getId() == 0)
            throw new IllegalArgumentException("Bean must be saved in Db before reassociation.");
        if (editor.getItemOrderSecondaryFieldID() == secondaryFieldID)
            throw new IllegalArgumentException("Association already exists.");

        itemOrderMove(editor, secondaryFieldID, db);
    }

    private void itemOrderMove(DbBeanEditorWithItemOrder editor, long secondaryFieldID, Db db) {
        DbTransaction transaction = new DbTransaction(db);
        long newItemOrder;
        if (secondaryFieldID == 0)
            newItemOrder = getMaxItemOrder(transaction, getItemOrderMaxQueryWithNullSecondaryField()) + 1;
        else
            newItemOrder = getMaxItemOrder(transaction, getItemOrderMaxQuery(), secondaryFieldID) + 1;
        if (editor.getItemOrderSecondaryFieldID() == 0)
            updateItemOrdersAbove(
                    getUpdateItemOrdersAboveQueryWithNullSecondaryField(),
                    transaction,
                    editor.getItemOrder()
            );
        else
            updateItemOrdersAbove(
                    getUpdateItemOrdersAboveQuery(),
                    transaction,
                    editor.getItemOrder(),
                    editor.getItemOrderSecondaryFieldID()
            );
        editor.setItemOrderSecondaryFieldID(secondaryFieldID);
        itemOrderMoveCompleteTransaction(editor, newItemOrder, transaction);
    }

    private void itemOrderMoveCompleteTransaction(
            DbBeanEditorWithItemOrder editor,
            long newItemOrder,
            DbTransaction transaction)
    {
        editor.setItemOrder(newItemOrder);
        editor.updateRecordForItemOrder(transaction);
        transaction.commit();
    }

    /**
     * Closes the gap left by a bean removed from an order relative to a secondary field: decreases by one the item
     * orders above the given one.
     * @param idSecondaryField the value of the secondary field.
     * @param itemOrder the item order of the removed bean.
     * @param transaction the transaction to use; it is not committed.
     */
    public void itemOrderRemove(
            long idSecondaryField,
            long itemOrder,
            DbTransaction transaction)
    {
        transaction.processUpdate(
                getUpdateItemOrdersAboveQuery(),
                stat -> {
                    stat.setLong(1, itemOrder);
                    stat.setLong(2, idSecondaryField);
                }
        );
    }

}
