package org.beanmaker.v2.runtime;

import java.text.Collator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Functions that list and sort the names of beans.
 * @see NamedDbBean
 * @see MultiLingualNamedDbBean
 */
public final class Names {

    private Names() { }

    /**
     * Returns the names of beans, in the order of the collection.
     * @param beans the beans.
     * @param <B> the type of the beans.
     * @return the names.
     */
    public static <B extends NamedDbBean> List<String> getList(Collection<B> beans) {
        var names = new ArrayList<String>();

        for (B bean: beans)
            names.add(bean.getDisplayName());

        return names;
    }

    /**
     * Returns the names of beans, sorted in natural (Unicode) order.
     * @param beans the beans.
     * @param <B> the type of the beans.
     * @return the sorted names.
     */
    public static <B extends NamedDbBean> List<String> getSortedList(Collection<B> beans) {
        var names = getList(beans);
        Collections.sort(names);
        return names;
    }

    /**
     * Sorts beans by name, in natural (Unicode) order.
     * @param beans the beans, sorted in place.
     * @param <B> the type of the beans.
     */
    public static <B extends NamedDbBean> void sortList(List<B> beans) {
        beans.sort(Comparator.comparing(NamedDbBean::getDisplayName));
    }

    /**
     * Sorts beans by name, with the collation rules of a locale, ignoring case and accents.
     * @param beans the beans, sorted in place.
     * @param locale the locale.
     * @param <B> the type of the beans.
     */
    public static <B extends NamedDbBean> void sortList(List<B> beans, Locale locale) {
        var collator = Collator.getInstance(locale);
        collator.setStrength(Collator.PRIMARY);
        beans.sort((bean1, bean2) -> collator.compare(bean1.getDisplayName(), bean2.getDisplayName()));
    }

    /**
     * Returns the names of beans in a language, in the order of the collection.
     * @param beans the beans.
     * @param dbBeanLanguage the language of the names.
     * @param <B> the type of the beans.
     * @return the names.
     */
    public static <B extends MultiLingualNamedDbBean> List<String> getList(
            Collection<B> beans,
            DbBeanLanguage dbBeanLanguage)
    {
        var names = new ArrayList<String>();

        for (B bean: beans)
            names.add(bean.getDisplayName(dbBeanLanguage));

        return names;
    }

    /**
     * Returns the names of beans in a language, sorted in natural (Unicode) order.
     * @param beans the beans.
     * @param dbBeanLanguage the language of the names.
     * @param <B> the type of the beans.
     * @return the sorted names.
     */
    public static <B extends MultiLingualNamedDbBean> List<String> getSortedList(
            Collection<B> beans,
            DbBeanLanguage dbBeanLanguage)
    {
        List<String> names = getList(beans, dbBeanLanguage);
        Collections.sort(names);
        return names;
    }

    /**
     * Sorts beans by their name in a language, with the collation rules of the language, ignoring case and accents.
     * @param beans the beans, sorted in place.
     * @param dbBeanLanguage the language.
     * @param <B> the type of the beans.
     */
    public static <B extends MultiLingualNamedDbBean> void sortList(
            List<B> beans,
            DbBeanLanguage dbBeanLanguage)
    {
        var collator = Collator.getInstance(dbBeanLanguage.getLocale());
        collator.setStrength(Collator.PRIMARY);
        beans.sort((bean1, bean2) ->
                collator.compare(bean1.getDisplayName(dbBeanLanguage), bean2.getDisplayName(dbBeanLanguage)));
    }

    /**
     * Returns the labels of multilingual beans in a language, in the order of the collection.
     * @param beans the beans.
     * @param dbBeanLanguage the language of the labels.
     * @param <B> the type of the beans.
     * @return the labels.
     */
    public static <B extends DbBeanMultilingual> List<String> getListFromMultilingualBeans(
            Collection<B> beans,
            DbBeanLanguage dbBeanLanguage)
    {
        var names = new ArrayList<String>();

        for (B bean: beans)
            names.add(bean.getLabel(dbBeanLanguage));

        return names;
    }

    /**
     * Returns the labels of multilingual beans in a language, sorted in natural (Unicode) order.
     * @param beans the beans.
     * @param dbBeanLanguage the language of the labels.
     * @param <B> the type of the beans.
     * @return the sorted labels.
     */
    public static <B extends DbBeanMultilingual> List<String> getSortedListFromMultilingualBeans(
            Collection<B> beans,
            DbBeanLanguage dbBeanLanguage)
    {
        List<String> names = getListFromMultilingualBeans(beans, dbBeanLanguage);
        Collections.sort(names);
        return names;
    }

}
