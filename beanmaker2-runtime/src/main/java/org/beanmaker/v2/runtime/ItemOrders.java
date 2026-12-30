package org.beanmaker.v2.runtime;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Functions on lists of beans that have an {@code item_order} field.
 */
public final class ItemOrders {

    private ItemOrders() { }

    /**
     * Returns the beans whose item order is between two values, inclusive. If first is greater than last, the range is
     * read in reverse order.
     * @param firstItemOrder the item order of the first bean of the range.
     * @param lastItemOrder the item order of the last bean of the range.
     * @param itemInventory the beans, sorted by ascending item order, without duplicate item orders.
     * @param <B> the type of the beans.
     * @return the beans in the range, in ascending order, or in descending order if firstItemOrder is greater than
     *         lastItemOrder.
     * @throws IllegalArgumentException if itemInventory is not sorted by strictly ascending item order.
     */
    public static <B extends DbBeanWithItemOrder> List<B> getRange(
            long firstItemOrder,
            long lastItemOrder,
            List<B> itemInventory)
    {
        boolean reversed = firstItemOrder > lastItemOrder;

        List<B> items = new ArrayList<B>(itemInventory);
        if (reversed)
            Collections.reverse(items);

        long currentItemOrder;
        if (reversed)
            currentItemOrder = Long.MAX_VALUE;
        else
            currentItemOrder = 0;

        List<B> itemsInRange = new ArrayList<B>();
        for (B item: items) {
            if (reversed) {
                if (currentItemOrder <= item.getItemOrder())
                    throw new IllegalArgumentException("Item list is not properly ordered");
            } else {
                if (currentItemOrder >= item.getItemOrder())
                    throw new IllegalArgumentException("Item list is not properly ordered");
            }
            currentItemOrder = item.getItemOrder();

            if (currentItemOrder >= firstItemOrder && currentItemOrder <= lastItemOrder)
                itemsInRange.add(item);
        }

        return itemsInRange;
    }

    /**
     * Returns the beans between two beans, inclusive.
     * @param firstItem the first bean of the range.
     * @param lastItem the last bean of the range.
     * @param itemInventory the beans, sorted by ascending item order, without duplicate item orders.
     * @param <B> the type of the beans.
     * @return the beans in the range.
     * @throws IllegalArgumentException if itemInventory is not sorted by strictly ascending item order.
     * @see #getRange(long, long, List)
     */
    public static <B extends DbBeanWithItemOrder> List<B> getRange(
            B firstItem,
            B lastItem,
            List<B> itemInventory)
    {
        return getRange(firstItem.getItemOrder(), lastItem.getItemOrder(), itemInventory);
    }

    /**
     * Sorts beans by item order. Only beans whose item order is global, not relative to a secondary field, can be
     * sorted this way.
     * @param beans the beans.
     * @param <B> the type of the beans.
     * @return a new list of the beans, sorted by ascending item order.
     * @throws IllegalArgumentException if the item order of the beans is relative to a secondary field.
     */
    public static <B extends DbBeanWithItemOrder> List<B> globalSort(Collection<B> beans) {
        var sortedBeans = new ArrayList<>(beans);
        if (!sortedBeans.isEmpty() && sortedBeans.get(0).isItemOrderLinkedToSecondaryField())
            throw new IllegalArgumentException("Beans with a secondary field cannot be sorted by this function");
        sortedBeans.sort(Comparator.comparingLong(DbBeanWithItemOrder::getItemOrder));
        return sortedBeans;
    }

}
