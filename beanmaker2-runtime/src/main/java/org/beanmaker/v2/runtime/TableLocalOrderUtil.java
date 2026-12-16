package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbQueryRetrieveData;
import org.beanmaker.v2.database.sql.DbQuerySetup;
import org.beanmaker.v2.database.sql.DbTransaction;
import org.beanmaker.v2.database.sql.DbUpdates;

import org.beanmaker.v2.util.Sets;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Manages <em>local</em> orderings of beans, stored in a separate table, one ordering per context.
 *
 * @deprecated Local orderings of tables are no longer supported and will be removed in a future version.
 */
@Deprecated(since = "2.5")
public class TableLocalOrderUtil {

    public static  <B extends DbBeanInterface> List<B> getBeansInOrder(
            Collection<B> beans,
            TableLocalOrderContext context,
            String orderingTable)
    {
        DbTransaction transaction = context.getDBTransaction();

        Set<Long> currentlyOrderedIds = getOrderedIds(transaction, orderingTable, context.getId());
        Set<Long> idToBeOrdered = Ids.getIdSet(beans, new LinkedHashSet<Long>());
        clearItemOrders(
                transaction,
                orderingTable,
                context.getId(),
                Sets.difference(currentlyOrderedIds, idToBeOrdered));
        addItemOrders(
                transaction,
                orderingTable,
                context.getId(),
                Sets.difference(idToBeOrdered, currentlyOrderedIds, new LinkedHashSet<Long>()));
        removeHolesInItemOrderList(transaction, orderingTable, context.getId());

        Set<Long> orderedIds = getOrderedIds(transaction, orderingTable, context.getId());
        transaction.commit();

        return getSortedBeans(beans, orderedIds);
    }

    private static LinkedHashSet<Long> getOrderedIds(
            DbTransaction transaction,
            String orderingTable,
            long idContext)
    {
        return transaction.processQuery(
                "SELECT id_bean FROM " + orderingTable + " WHERE id_context=? ORDER BY item_order",
                new DbQuerySetup() {
                    @Override
                    public void setupPreparedStatement(PreparedStatement stat) throws SQLException {
                        stat.setLong(1, idContext);
                    }
                },
                new DbQueryRetrieveData<LinkedHashSet<Long>>() {
                    @Override
                    public LinkedHashSet<Long> processResultSet(ResultSet rs) throws SQLException {
                        LinkedHashSet<Long> ids = new LinkedHashSet<Long>();

                        while (rs.next())
                            ids.add(rs.getLong(1));

                        return ids;
                    }
                }
        );
    }

    private static void clearItemOrders(
            DbTransaction transaction,
            String orderingTable,
            long idContext,
            Set<Long> ids)
    {
        transaction.processUpdates(
                "DELETE FROM " + orderingTable + " WHERE id_context=? AND id_bean=?",
                new DbUpdates() {
                    @Override
                    public void execute(PreparedStatement stat) throws SQLException {
                        stat.setLong(1, idContext);
                        for (long idBean : ids) {
                            stat.setLong(2, idBean);
                            stat.executeUpdate();
                        }
                    }
                }
        );
    }

    private static void addItemOrders(
            DbTransaction transaction,
            String orderingTable,
            long idContext,
            Set<Long> ids)
    {
        long lastItemOrder = getLastItemOrder(transaction, orderingTable, idContext);

        transaction.processUpdates(
                "INSERT INTO " + orderingTable + " (id_context, id_bean, item_order) " +
                        "VALUES (?, ?, ?)",
                new DbUpdates() {
                    @Override
                    public void execute(PreparedStatement stat) throws SQLException {
                        long itemOrder = lastItemOrder;
                        for (long idBean : ids) {
                            stat.setLong(1, idContext);
                            stat.setLong(2, idBean);
                            stat.setLong(3, ++itemOrder);
                            stat.executeUpdate();
                        }
                    }
                }
        );
    }

    private static long getLastItemOrder(
            DbTransaction transaction,
            String orderingTable,
            long idContext)
    {
        return transaction.processQuery(
                "SELECT MAX(item_order) FROM " + orderingTable + " WHERE id_context=?",
                new DbQuerySetup() {
                    @Override
                    public void setupPreparedStatement(PreparedStatement stat) throws SQLException {
                        stat.setLong(1, idContext);
                    }
                },
                new DbQueryRetrieveData<Long>() {
                    @Override
                    public Long processResultSet(ResultSet rs) throws SQLException {
                        if (rs.next())
                            return rs.getLong(1);

                        return 0L;
                    }
                }
        );
    }

    private static void removeHolesInItemOrderList(
            DbTransaction transaction,
             String orderingTable,
            long idContext)
    {
        TreeMap<Long, Long> itemOrderMap = getOldNewItemOrderMap(transaction, orderingTable, idContext);

        transaction.processUpdates(
                "UPDATE " + orderingTable + " SET item_order=? " +
                        "WHERE id_context=? AND item_order=?",
                new DbUpdates() {
                    @Override
                    public void execute(PreparedStatement stat) throws SQLException {
                        stat.setLong(2, idContext);
                        for (long oldItemOrder: itemOrderMap.keySet()) {
                            long newItemOrder = itemOrderMap.get(oldItemOrder);
                            if (newItemOrder != oldItemOrder) {
                                stat.setLong(1, newItemOrder);
                                stat.setLong(3, oldItemOrder);
                                stat.executeUpdate();
                            }
                        }
                    }
                }
        );
    }

    private static TreeMap<Long, Long> getOldNewItemOrderMap(
            DbTransaction transaction,
            String orderingTable,
            long idContext)
    {
        return transaction.processQuery(
                "SELECT item_order FROM " + orderingTable +
                        " WHERE id_context=? ORDER BY item_order",
                new DbQuerySetup() {
                    @Override
                    public void setupPreparedStatement(PreparedStatement stat) throws SQLException {
                        stat.setLong(1, idContext);
                    }
                },
                new DbQueryRetrieveData<TreeMap<Long, Long>>() {
                    @Override
                    public TreeMap<Long, Long> processResultSet(ResultSet rs) throws SQLException {
                        TreeMap<Long, Long> itemOrderMap = new TreeMap<Long, Long>();

                        long index = 0;
                        while (rs.next())
                            itemOrderMap.put(rs.getLong(1), ++index);

                        return itemOrderMap;
                    }
                }
        );
    }


    private static  <B extends DbBeanInterface> List<B> getSortedBeans(
            Collection<B> beans,
            Set<Long> orderedIds)
    {
        Map<Long, B> idMap = new HashMap<Long, B>();
        for (B bean: beans)
            idMap.put(bean.getId(), bean);

        List<B> sortedBeans = new ArrayList<B>();
        for (long id: orderedIds)
            sortedBeans.add(idMap.get(id));

        return sortedBeans;
    }

    private static boolean isFirstItemOrder(
            DbTransaction transaction,
            long idBean,
            TableLocalOrderContext context,
            String orderingTable)
    {
        return transaction.processQuery(
                "SELECT id_bean FROM " + orderingTable +
                        " WHERE id_context=? AND id_bean=? AND item_order=1",
                new DbQuerySetup() {
                    @Override
                    public void setupPreparedStatement(PreparedStatement stat) throws SQLException {
                        stat.setLong(1, context.getId());
                        stat.setLong(2, idBean);
                    }
                },
                new DbQueryRetrieveData<Boolean>() {
                    @Override
                    public Boolean processResultSet(ResultSet rs) throws SQLException {
                        return rs.next();
                    }
                }
        );
    }


    public static void itemOrderMoveUp(
            long itemOrder,
            TableLocalOrderContext context,
            String orderingTable)
    {
        DbTransaction transaction = context.getDBTransaction();
        if (itemOrder < 1)
            throw new IllegalArgumentException("item order < 1");

        long lastItemOrder = getLastItemOrder(transaction, orderingTable, context.getId());
        if (itemOrder >= lastItemOrder)
            throw new IndexOutOfBoundsException("item order >= max = " + lastItemOrder);

        doItemOrderMoveAfter(transaction, itemOrder, itemOrder + 1, context, orderingTable);

        transaction.commit();
    }

    public static void itemOrderMoveDown(
            long itemOrder,
            TableLocalOrderContext context,
            String orderingTable)
    {
        DbTransaction transaction = context.getDBTransaction();
        if (itemOrder < 2)
            throw new IllegalArgumentException("item order < 2");

        long lastItemOrder = getLastItemOrder(transaction, orderingTable, context.getId());
        if (itemOrder > lastItemOrder)
            throw new IndexOutOfBoundsException("item order > max = " + lastItemOrder);

        doItemOrderMoveAfter(transaction, itemOrder, itemOrder - 2, context, orderingTable);

        transaction.commit();
    }

    public static void itemOrderMoveAfter(
            long itemOrder,
            long companionItemOrder,
            TableLocalOrderContext context,
            String orderingTable)
    {
        DbTransaction transaction = context.getDBTransaction();
        checkItemOrderValues(transaction, itemOrder, companionItemOrder, context, orderingTable);
        doItemOrderMoveAfter(transaction, itemOrder, companionItemOrder, context, orderingTable);
        transaction.commit();
    }

    private static void checkItemOrderValues(
            DbTransaction transaction,
            long itemOrder,
            long companionItemOrder,
            TableLocalOrderContext context,
            String orderingTable)
    {
        if (itemOrder < 1)
            throw new IllegalArgumentException("item order < 1");
        if (companionItemOrder < 1)
            throw new IllegalArgumentException("companion item order < 1");


        long lastItemOrder = getLastItemOrder(transaction, orderingTable, context.getId());
        if (itemOrder > lastItemOrder)
            throw new IndexOutOfBoundsException("item order > max = " + lastItemOrder);
        if (companionItemOrder > lastItemOrder)
            throw new IndexOutOfBoundsException("companion item order > max = " + lastItemOrder);

        if (itemOrder == companionItemOrder)
            throw new IllegalArgumentException("item order = companion item order / no move to be performed");
    }

    private static void doItemOrderMoveAfter(
            DbTransaction transaction,
            long itemOrder,
            long companionItemOrder,
            TableLocalOrderContext context,
            String orderingTable)
    {
        if (itemOrder > companionItemOrder)
            itemOrderMoveAfterUp(transaction, itemOrder, companionItemOrder, context, orderingTable);
        else
            itemOrderMoveAfterDown(transaction, itemOrder, companionItemOrder, context, orderingTable);
    }

    private static void itemOrderMoveAfterUp(
            DbTransaction transaction,
            long itemOrder,
            long companionItemOrder,
            TableLocalOrderContext context,
            String orderingTable)
    {
        changeItemOrderValue(transaction, itemOrder, context, orderingTable, 0L);
        incrementItemOrderValues(transaction, companionItemOrder, itemOrder, context, orderingTable);
        changeItemOrderValue(transaction, 0L, context, orderingTable, companionItemOrder + 1);
    }

    private static void itemOrderMoveAfterDown(
            DbTransaction transaction,
            long itemOrder,
            long companionItemOrder,
            TableLocalOrderContext context,
            String orderingTable)
    {
        changeItemOrderValue(transaction, itemOrder, context, orderingTable, 0L);
        decrementItemOrderValues(transaction, itemOrder, companionItemOrder, context, orderingTable);
        changeItemOrderValue(transaction, 0L, context, orderingTable, companionItemOrder);
    }

    private static void changeItemOrderValue(
            DbTransaction transaction,
            long itemOrder,
            TableLocalOrderContext context,
            String orderingTable,
            long value)
    {
        transaction.processUpdate(
                "UPDATE " + orderingTable + " SET item_order=? WHERE id_context=? AND item_order=?",
                new DbQuerySetup() {
                    @Override
                    public void setupPreparedStatement(PreparedStatement stat) throws SQLException {
                        stat.setLong(1, value);
                        stat.setLong(2, context.getId());
                        stat.setLong(3, itemOrder);
                    }
                }
        );
    }

    private static void incrementItemOrderValues(
            DbTransaction transaction,
            long lowBound,
            long highBound,
            TableLocalOrderContext context,
            String orderingTable)
    {
        transaction.processUpdate(
                "UPDATE " + orderingTable + " SET item_order=item_order + 1 " +
                        "WHERE id_context=? AND item_order > ? AND item_order < ?",
                new DbQuerySetup() {
                    @Override
                    public void setupPreparedStatement(PreparedStatement stat) throws SQLException {
                        stat.setLong(1, context.getId());
                        stat.setLong(2, lowBound);
                        stat.setLong(3, highBound);
                    }
                }
        );
    }

    private static void decrementItemOrderValues(
            DbTransaction transaction,
            long lowBound,
            long highBound,
            TableLocalOrderContext context,
            String orderingTable)
    {
        transaction.processUpdate(
                "UPDATE " + orderingTable + " SET item_order=item_order - 1 " +
                        "WHERE id_context=? AND item_order > ? AND item_order <= ?",
                new DbQuerySetup() {
                    @Override
                    public void setupPreparedStatement(PreparedStatement stat) throws SQLException {
                        stat.setLong(1, context.getId());
                        stat.setLong(2, lowBound);
                        stat.setLong(3, highBound);
                    }
                }
        );
    }

    public static void itemOrderMoveBefore(
            long itemOrder,
            long companionItemOrder,
            TableLocalOrderContext context,
            String orderingTable)
    {
        DbTransaction transaction = context.getDBTransaction();
        checkItemOrderValues(transaction, itemOrder, companionItemOrder, context, orderingTable);

        if (companionItemOrder == 1)
            itemOrderMoveToFirstPlace(transaction, itemOrder, context, orderingTable);
        else
            doItemOrderMoveAfter(transaction, itemOrder, companionItemOrder - 1, context, orderingTable);

        transaction.commit();
    }

    private static void itemOrderMoveToFirstPlace(
            DbTransaction transaction,
            long itemOrder,
            TableLocalOrderContext context,
            String orderingTable)
    {
        changeItemOrderValue(transaction, itemOrder, context, orderingTable, 0L);
        incrementItemOrderValues(transaction, itemOrder, context, orderingTable);
    }

    private static void incrementItemOrderValues(
            DbTransaction transaction,
            long highBound,
            TableLocalOrderContext context,
            String orderingTable)
    {
        transaction.processUpdate(
                "UPDATE " + orderingTable + " SET item_order=item_order + 1 " +
                        "WHERE id_context=? AND item_order < ?",
                new DbQuerySetup() {
                    @Override
                    public void setupPreparedStatement(PreparedStatement stat) throws SQLException {
                        stat.setLong(1, context.getId());
                        stat.setLong(2, highBound);
                    }
                }
        );
    }

}
