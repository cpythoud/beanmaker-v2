package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.Db;
import org.beanmaker.v2.database.sql.DbAccess;
import org.beanmaker.v2.database.sql.DbExecutor;
import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.runtime.dbutil.Transactions;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// TODO: this class needs to be refactor to eliminate the direct use of sql.Db
/**
 * Manages the {@code item_order} field of a table: the queries that read and shift item orders, and the moves
 * of a bean within its order.
 * <p>
 * The item order is global (one order for the whole table), or relative to a secondary field: a bean reference,
 * such as the order of the lines of an invoice, which is relative to the invoice. Records whose secondary field is
 * NULL form an order of their own. Item orders start at 1 and have no gaps. The {@code item_order} field must not
 * have a unique index, alone or combined with the secondary field: orders are temporarily duplicated during a move.
 * <p>
 * Each bean with an {@code item_order} field has one manager, returned by
 * {@link DbBeanParameters#getItemOrderManager()}. The moves run in transactions of their own, which they
 * commit, or roll back if an exception is thrown.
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

    private String getShiftItemOrdersBetweenQuery(int shift, long secondaryFieldID) {
        String baseQuery = "UPDATE " + table + " SET item_order=item_order" + (shift < 0 ? "-1" : "+1")
                + " WHERE item_order > ? AND item_order < ?";
        if (secondaryField == null)
            return baseQuery;

        return baseQuery + " AND " + secondaryField + (secondaryFieldID == 0 ? " IS NULL" : "=?");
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
        Transactions.wrap(transaction -> {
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
        }, new DbTransaction(db));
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

    private void shiftItemOrdersBetween(
            DbTransaction transaction,
            int shift,
            long lowerBound,
            long upperBound,
            long secondaryFieldID)
    {
        transaction.processUpdate(
                getShiftItemOrdersBetweenQuery(shift, secondaryFieldID),
                stat -> {
                    stat.setLong(1, lowerBound);
                    stat.setLong(2, upperBound);
                    if (secondaryFieldID != 0)
                        stat.setLong(3, secondaryFieldID);
                });
    }

    /**
     * The position of a record, as stored in the database.
     * @param itemOrder the item order.
     * @param secondaryFieldID the value of the secondary field, 0 if it is NULL or if there is no secondary field.
     */
    record Position(long itemOrder, long secondaryFieldID) { }

    /**
     * Reads the position of a record.
     * @param transaction the transaction to use.
     * @param id the ID of the record.
     * @return the position, empty if there is no such record.
     * @throws IllegalArgumentException if the ID is 0 (the bean is not saved).
     */
    Optional<Position> getPosition(DbTransaction transaction, long id) {
        checkSaved(id);

        return transaction.processQuery(
                "SELECT item_order" + (secondaryField == null ? "" : ", " + secondaryField)
                        + " FROM " + table + " WHERE id=?",
                stat -> stat.setLong(1, id),
                rs -> {
                    if (rs.next())
                        return Optional.of(new Position(rs.getLong(1), secondaryField == null ? 0 : rs.getLong(2)));

                    return Optional.empty();
                });
    }

    /**
     * Closes the gap left by a deleted record: decreases by one the item orders above its own, in the same order.
     * @param transaction the transaction to use; it is not committed.
     * @param position the position of the record before its deletion.
     */
    void closeGap(DbTransaction transaction, Position position) {
        if (secondaryField == null)
            updateItemOrdersAbove(getUpdateItemOrdersAboveQuery(), transaction, position.itemOrder());
        else if (position.secondaryFieldID() == 0)
            updateItemOrdersAbove(
                    getUpdateItemOrdersAboveQueryWithNullSecondaryField(),
                    transaction,
                    position.itemOrder()
            );
        else
            updateItemOrdersAbove(
                    getUpdateItemOrdersAboveQuery(),
                    transaction,
                    position.itemOrder(),
                    position.secondaryFieldID()
            );
    }

    private void checkSaved(long id) {
        if (id == 0)
            throw new IllegalArgumentException(
                    "Item Order operations not allowed on beans that have not been saved to the database");
    }

    // * Bean & BeanEditor function implementations

    /**
     * Checks whether a bean is the first in its order.
     * @param itemOrderEntity the bean.
     * @return true if its item order is 1.
     * @throws IllegalArgumentException if the bean is not saved (its ID is 0).
     */
    public boolean isFirstInItemOrder(BasicItemOrderOperations itemOrderEntity) {
        checkSaved(itemOrderEntity.getId());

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
        checkSaved(itemOrderEntity.getId());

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
     * @deprecated Use {@link #itemOrderMoveBefore(DbBeanEditorWithItemOrder, BasicItemOrderOperations, Db)}. Moves by one
     *             position are no longer supported and will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    public void itemOrderMoveUp(DbBeanEditorWithItemOrder editor, Db db) {
        checkSaved(editor.getId());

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
     * @deprecated Use {@link #itemOrderMoveAfter(DbBeanEditorWithItemOrder, BasicItemOrderOperations, Db)}. Moves by one
     *             position are no longer supported and will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    public void itemOrderMoveDown(DbBeanEditorWithItemOrder editor, Db db) {
        checkSaved(editor.getId());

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
     * Moves a bean just after another bean, in a transaction of its own, and shifts the beans in between. Does nothing
     * if both are the same bean.
     * <p>
     * Only the item orders are written to the database: the other changes made in the editor are not saved, and
     * neither the validation nor the update hooks of the editor are run. The positions of the beans are read from the
     * database.
     * @param editor the editor of the bean to move; its item order is updated.
     * @param otherItem the bean after which it is moved.
     * @param db the database, used to create the transaction.
     * @throws IllegalArgumentException if one of the beans is not saved or does not exist any more, or if the beans
     *                                  have different values of the secondary field.
     */
    public void itemOrderMoveAfter(DbBeanEditorWithItemOrder editor, BasicItemOrderOperations otherItem, Db db) {
        itemOrderMoveNextTo(editor, otherItem.getId(), true, db);
    }

    /**
     * Moves a bean just before another bean, in a transaction of its own, and shifts the beans in between. Does nothing
     * if both are the same bean.
     * <p>
     * Only the item orders are written to the database: the other changes made in the editor are not saved, and
     * neither the validation nor the update hooks of the editor are run. The positions of the beans are read from the
     * database.
     * @param editor the editor of the bean to move; its item order is updated.
     * @param otherItem the bean before which it is moved.
     * @param db the database, used to create the transaction.
     * @throws IllegalArgumentException if one of the beans is not saved or does not exist any more, or if the beans
     *                                  have different values of the secondary field.
     */
    public void itemOrderMoveBefore(DbBeanEditorWithItemOrder editor, BasicItemOrderOperations otherItem, Db db) {
        itemOrderMoveNextTo(editor, otherItem.getId(), false, db);
    }

    private void itemOrderMoveNextTo(DbBeanEditorWithItemOrder editor, long otherId, boolean after, Db db) {
        long id = editor.getId();
        checkSaved(id);
        checkSaved(otherId);
        if (id == otherId)
            return;

        long newItemOrder = Transactions.extract(
                transaction -> itemOrderMoveNextTo(transaction, id, otherId, after),
                new DbTransaction(db)
        );
        editor.setItemOrder(newItemOrder);
    }

    private long itemOrderMoveNextTo(DbTransaction transaction, long id, long otherId, boolean after) {
        var position = getExistingPosition(transaction, id);
        var otherPosition = getExistingPosition(transaction, otherId);
        long secondaryFieldID = position.secondaryFieldID();
        if (secondaryFieldID != otherPosition.secondaryFieldID())
            throw new IllegalArgumentException(
                    "Cannot move bean #" + id + " of table " + table + " next to bean #" + otherId
                            + ": they have different values of " + secondaryField);

        long itemOrder = position.itemOrder();
        long newItemOrder = getItemOrderNextTo(itemOrder, otherPosition.itemOrder(), after);
        if (newItemOrder == itemOrder)
            return itemOrder;

        if (newItemOrder < itemOrder)
            shiftItemOrdersBetween(transaction, 1, newItemOrder - 1, itemOrder, secondaryFieldID);
        else
            shiftItemOrdersBetween(transaction, -1, itemOrder, newItemOrder + 1, secondaryFieldID);
        setItemOrder(transaction, id, table, newItemOrder);
        return newItemOrder;
    }

    private Position getExistingPosition(DbTransaction transaction, long id) {
        return getPosition(transaction, id)
                .orElseThrow(() -> new IllegalArgumentException("No such ID #" + id + " in table " + table));
    }

    private long getItemOrderNextTo(long itemOrder, long otherItemOrder, boolean after) {
        // * Same item order: only possible if the order is inconsistent; the bean stays where it is
        if (itemOrder == otherItemOrder)
            return itemOrder;

        // * When the bean moves down, the other bean moves up by one position to fill the gap
        if (itemOrder < otherItemOrder)
            return after ? otherItemOrder : otherItemOrder - 1;

        return after ? otherItemOrder + 1 : otherItemOrder;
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
        Transactions.wrap(
                transaction -> itemOrderMove(editor, secondaryFieldID, transaction),
                new DbTransaction(db)
        );
    }

    private void itemOrderMove(DbBeanEditorWithItemOrder editor, long secondaryFieldID, DbTransaction transaction) {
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
        editor.setItemOrder(newItemOrder);
        editor.updateRecordForItemOrder(transaction);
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
