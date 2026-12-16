package org.beanmaker.v2.runtime;

import java.text.Collator;

import java.util.Comparator;

/**
 * Compares beans by their name in a language ({@link DbBeanInterface#getNameForIdNamePairsAndTitles(DbBeanLanguage)}),
 * with the collation rules of the language.
 * @param <T> the type of the beans.
 */
public class MultilingualComparator<T extends DbBeanInterface> implements Comparator<T> {

    private final DbBeanLanguage dbBeanLanguage;
    private final Collator collator;

    /**
     * Creates a comparator.
     * @param dbBeanLanguage the language of the names.
     */
    public MultilingualComparator(DbBeanLanguage dbBeanLanguage) {
        this.dbBeanLanguage = dbBeanLanguage;
        collator = Collator.getInstance(dbBeanLanguage.getLocale());
    }

    /**
     * Compares two beans by name.
     * @param bean1 the first bean.
     * @param bean2 the second bean.
     * @return a negative number, 0 or a positive number if the name of bean1 is before, equal to or after the name
     *         of bean2.
     */
    @Override
    public int compare(T bean1, T bean2) {
        return collator.compare(
                bean1.getNameForIdNamePairsAndTitles(dbBeanLanguage),
                bean2.getNameForIdNamePairsAndTitles(dbBeanLanguage));
    }

}
