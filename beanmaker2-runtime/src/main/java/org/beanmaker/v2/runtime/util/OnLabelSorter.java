package org.beanmaker.v2.runtime.util;

import org.beanmaker.v2.runtime.DbBeanInterface;
import org.beanmaker.v2.runtime.DbBeanLanguage;
import org.beanmaker.v2.runtime.DbBeanLocalization;

import java.text.Collator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Sorts beans by a text, with the collation rules of a language. Null texts come first.
 * @param <B> the type of the beans.
 */
public class OnLabelSorter<B extends DbBeanInterface> {

    private final List<Item> items = new ArrayList<>();

    private class Item {
        private final String label;
        private final B bean;

        private Item(String label, B bean) {
            this.label = label;
            this.bean = bean;
        }
    }

    /**
     * Sorts beans by their name in the current language of a localization.
     * @param beans the beans, which are not modified.
     * @param localization gives the language.
     * @param <B> the type of the beans.
     * @return a new sorted list.
     */
    public static <B extends DbBeanInterface> List<B> sort(List<B> beans, DbBeanLocalization localization) {
        return sort(beans, localization.getLanguage());
    }

    /**
     * Sorts beans by their name in a language ({@link DbBeanInterface#getNameForIdNamePairsAndTitles(DbBeanLanguage)}).
     * @param beans the beans, which are not modified.
     * @param language the language.
     * @param <B> the type of the beans.
     * @return a new sorted list.
     */
    public static <B extends DbBeanInterface> List<B> sort(List<B> beans, DbBeanLanguage language) {
        var sorter = new OnLabelSorter<B>();
        for (var bean: beans)
            sorter.add(bean.getNameForIdNamePairsAndTitles(language), bean);
        return sorter.getSortedBeans(language);
    }

    /**
     * Removes all the beans.
     */
    public void clear() {
        items.clear();
    }

    /**
     * Adds a bean, with the text by which it is sorted.
     * @param label the text, can be null.
     * @param bean the bean.
     */
    public void add(String label, B bean) {
        items.add(new Item(label, bean));
    }

    /**
     * Sorts the beans with the collation rules of the current language of a localization.
     * @param localization gives the language.
     * @return a new sorted list.
     */
    public List<B> getSortedBeans(DbBeanLocalization localization) {
        return getSortedBeans(localization.getLanguage());
    }

    /**
     * Sorts the beans with the collation rules of a language.
     * @param language the language.
     * @return a new sorted list.
     */
    public List<B> getSortedBeans(DbBeanLanguage language) {
        return getSortedBeans(language.getLocale());
    }

    /**
     * Sorts the beans with the collation rules of a locale.
     * @param locale the locale, or null for the default locale of the JVM.
     * @return a new sorted list.
     */
    public List<B> getSortedBeans(Locale locale) {
        var collator = Collator.getInstance(locale != null ? locale : Locale.getDefault());

        var sortedItems = new ArrayList<>(items);
        sortedItems.sort(Comparator.comparing(
                item -> item.label,
                Comparator.nullsFirst(collator)
        ));

        var beans = new ArrayList<B>(sortedItems.size());
        for (var item : sortedItems) {
            beans.add(item.bean);
        }
        return beans;
    }

}
