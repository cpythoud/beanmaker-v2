package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.LiTag;
import org.beanmaker.v2.codegen.html.UlTag;

import java.util.List;

/**
 * Small HTML helpers for lists of named beans.
 */
public final class HtmlHelper {

    private HtmlHelper() { }

    /**
     * Creates an HTML list of the names of beans. The names are not escaped.
     * @param beans the beans, not empty.
     * @param <B> the type of the beans.
     * @return the list.
     * @throws IllegalArgumentException if the list of beans is empty.
     */
    public static <B extends NamedDbBean> UlTag getList(List<B> beans) {
        if (beans.isEmpty())
            throw new IllegalArgumentException("Cannot create HTML list from empty list of beans");

        var list = new UlTag();

        for (B bean: beans)
            list.child(new LiTag(bean.getDisplayName()));

        return list;
    }

    /**
     * Creates an HTML list of the names of beans in a language. The names are not escaped.
     * @param beans the beans, not empty.
     * @param dbBeanLanguage the language of the names.
     * @param <B> the type of the beans.
     * @return the list.
     * @throws IllegalArgumentException if the list of beans is empty.
     */
    public static <B extends MultiLingualNamedDbBean> UlTag getList(
            List<B> beans,
            DbBeanLanguage dbBeanLanguage)
    {
        if (beans.isEmpty())
            throw new IllegalArgumentException("Cannot create HTML list from empty list of beans");

        var list = new UlTag();

        for (B bean: beans)
            list.child(new LiTag(bean.getDisplayName(dbBeanLanguage)));

        return list;
    }

    /**
     * Converts null to 0.
     * @param intValue the value, can be null.
     * @return the value, or 0 if it is null.
     */
    public static int nullToZeroConversion(Integer intValue) {
        if (intValue == null)
            return 0;

        return intValue;
    }

    /**
     * Converts null to 0.
     * @param longValue the value, can be null.
     * @return the value, or 0 if it is null.
     */
    public static long nullToZeroConversion(Long longValue) {
        if (longValue == null)
            return 0L;

        return longValue;
    }

}
