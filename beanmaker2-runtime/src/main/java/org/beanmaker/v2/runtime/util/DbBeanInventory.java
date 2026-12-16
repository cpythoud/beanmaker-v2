package org.beanmaker.v2.runtime.util;

import org.beanmaker.v2.runtime.DbBeanInterface;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * A set of beans, without duplicates, that subclasses can return as lists ordered in various ways.
 * @param <B> the type of the beans.
 */
public abstract class DbBeanInventory<B extends DbBeanInterface> {

    /**
     * The beans.
     */
    protected final Set<B> beans = new HashSet<>();

    /**
     * Adds a bean, if it is not already in the inventory.
     * @param bean the bean.
     */
    public void add(B bean) {
        beans.add(bean);
    }

    /**
     * Adds beans that are not already in the inventory.
     * @param beans the beans.
     */
    public void addAll(Collection<B> beans) {
        this.beans.addAll(beans);
    }

    /**
     * {@return the beans, in no particular order}
     */
    public List<B> getList() {
        return new ArrayList<>(beans);
    }

    /**
     * {@return the number of beans}
     */
    public int getCount() {
        return beans.size();
    }

    /**
     * Returns the beans ordered by a key. When several beans have the same key, only one of them is kept.
     * @param ordering computes the key of a bean.
     * @param <K> the type of the key.
     * @return the ordered beans.
     */
    protected <K extends Comparable<K>> List<B> getOrderedList(Function<B, K> ordering) {
        var map = new TreeMap<K, B>();
        for (var bean: beans)
            map.put(ordering.apply(bean), bean);
        return new ArrayList<>(map.values());
    }

}
