package org.beanmaker.v2.runtime.util;

import org.beanmaker.v2.runtime.DbBeanLanguage;
import org.beanmaker.v2.runtime.DbBeanLocalization;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Language-aware formatting functions.
 */
public final class Languages {

    private static final DateTimeFormatter MONTH_NAMES = DateTimeFormatter.ofPattern("MMMM");

    private Languages() { }

    /**
     * Returns the name of a month in a language, for example "janvier".
     * @param language the language.
     * @param month the month, from 1 to 12.
     * @return the name of the month, as formatted by Java for the locale of the language.
     * @throws java.time.DateTimeException if month is not between 1 and 12.
     */
    public static String getMonthName(DbBeanLanguage language, int month) {
        return MONTH_NAMES.withLocale(language.getLocale()).format(LocalDate.of(2000, month, 1));
    }

    /**
     * Returns the name of a month in the current language of a localization.
     * @param localization gives the language.
     * @param month the month, from 1 to 12.
     * @return the name of the month.
     * @throws java.time.DateTimeException if month is not between 1 and 12.
     */
    public static String getMonthName(DbBeanLocalization localization, int month) {
        return getMonthName(localization.getLanguage(), month);
    }

}
