package org.beanmaker.v2.runtime;

import org.beanmaker.v2.util.Strings;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Functions to extract IDs from parameter names, and to convert between collections of beans, sets of IDs and
 * strings of IDs.
 * <p>
 * A parameter name that contains an ID ends with it, after a separator: {@code delete_42}, {@code item_3_17}.
 */
public final class Ids {

    private Ids() { }

    /**
     * Returns the part of a parameter name after its last underscore.
     * @param parameterName the parameter name.
     * @return the last part of the name.
     * @throws IllegalArgumentException if the name contains no underscore.
     */
    public static String getCodeFromParameterName(String parameterName) {
        return getCodeFromParameterName(parameterName, "_");
    }

    /**
     * Returns the last part of a parameter name.
     * @param parameterName the parameter name.
     * @param separatorRegex the separator, as a regular expression (a dot must be written {@code "\\."}).
     * @return the last part of the name.
     * @throws IllegalArgumentException if the name contains no separator.
     */
    public static String getCodeFromParameterName(String parameterName, String separatorRegex) {
        String[] elements = parameterName.split(separatorRegex);
        if (elements.length < 2)
            throw new IllegalArgumentException("Could not separate id/code from name based on regex: "
                    + separatorRegex);

        return elements[elements.length - 1];
    }

    /**
     * Returns the ID at the end of a parameter name, after its last underscore.
     * @param parameterName the parameter name.
     * @return the ID.
     * @throws IllegalArgumentException if the name contains no underscore.
     * @throws NumberFormatException if the last part of the name is not a number.
     */
    public static long getIdFromParameterName(String parameterName) {
        return Long.parseLong(getCodeFromParameterName(parameterName));
    }

    /**
     * Returns the ID at the end of a parameter name.
     * @param parameterName the parameter name.
     * @param separatorRegex the separator, as a regular expression.
     * @return the ID.
     * @throws IllegalArgumentException if the name contains no separator.
     * @throws NumberFormatException if the last part of the name is not a number.
     */
    public static long getIdFromParameterName(String parameterName, String separatorRegex) {
        return Long.parseLong(getCodeFromParameterName(parameterName, separatorRegex));
    }

    /**
     * Returns the ID or SID at the end of a parameter name, after its last underscore.
     * @param parameterName the parameter name.
     * @return the ID or SID.
     * @throws IllegalArgumentException if the name contains no underscore.
     */
    public static String getIdOrSidFromParameterName(String parameterName) {
        return getCodeFromParameterName(parameterName);
    }

    /**
     * Returns the ID or SID at the end of a parameter name.
     * @param parameterName the parameter name.
     * @param separatorRegex the separator, as a regular expression.
     * @return the ID or SID.
     * @throws IllegalArgumentException if the name contains no separator.
     */
    public static String getIdOrSidFromParameterName(String parameterName, String separatorRegex) {
        return getCodeFromParameterName(parameterName, separatorRegex);
    }

    /**
     * Returns the protection code at the end of a parameter name, after its last underscore.
     * @param parameterName the parameter name.
     * @return the protection code.
     * @deprecated Protection codes are replaced by SIDs: use {@link #getIdOrSidFromParameterName(String)}.
     */
    @Deprecated
    public static String getProtectionCodeFromParameterName(String parameterName) {
        return getCodeFromParameterName(parameterName);
    }

    /**
     * Returns the protection code at the end of a parameter name.
     * @param parameterName the parameter name.
     * @param separatorRegex the separator, as a regular expression.
     * @return the protection code.
     * @deprecated Protection codes are replaced by SIDs: use {@link #getIdOrSidFromParameterName(String, String)}.
     */
    @Deprecated
    public static String getProtectionCodeFromParameterName(String parameterName, String separatorRegex) {
        return getCodeFromParameterName(parameterName, separatorRegex);
    }

    /**
     * Returns the IDs of a collection of beans.
     * @param beans the beans.
     * @param <T> the type of the beans.
     * @return a new set of IDs.
     */
    public static <T extends DbBeanInterface> Set<Long> getIdSet(Collection<T> beans) {
        return getIdSet(beans, new HashSet<>());
    }

    /**
     * Adds the IDs of a collection of beans to a set.
     * @param beans the beans.
     * @param set the set to which the IDs are added.
     * @param <T> the type of the beans.
     * @return the set.
     */
    public static <T extends DbBeanInterface> Set<Long> getIdSet(Collection<T> beans, Set<Long> set) {
        for (DbBeanInterface bean: beans)
            set.add(bean.getId());

        return set;
    }

    /**
     * Returns the IDs of a collection of beans as a string, in ascending order and without duplicates.
     * @param beans the beans.
     * @param separator the separator between IDs.
     * @param <T> the type of the beans.
     * @return the IDs, for example {@code 3,7,12}.
     */
    public static <T extends DbBeanInterface> String getAggregatedIdString(
            Collection<T> beans,
            String separator)
    {
        var ids = new ArrayList<>(getIdSet(beans));

        Collections.sort(ids);

        return ids.stream().map(String::valueOf).collect(Collectors.joining(separator));
    }

    /**
     * Reads a set of IDs from a string, the reverse of {@link #getAggregatedIdString(Collection, String)}. A value that
     * is not a strictly positive number is invalid: it is skipped in lenient mode, and causes an exception otherwise.
     * @param aggregatedIds the IDs in a string.
     * @param separator the separator, as a regular expression.
     * @param lenient true to skip invalid values and accept a string without IDs.
     * @return the set of IDs.
     * @throws IllegalArgumentException if a value is invalid, or if there is no ID, and lenient is false.
     */
    public static Set<Long> getIdSet(String aggregatedIds, String separator, boolean lenient) {
        var set = new HashSet<Long>();

        int index = 0;
        for (String val: aggregatedIds.split(separator)) {
            ++index;
            long id = Strings.getLongVal(val);
            if (id <= 0) {
                if (!lenient)
                    throw new IllegalArgumentException("Invalid value for id @pos #" + index + ", val = " + val);
            } else {
                set.add(id);
            }
        }

        if (set.isEmpty() && !lenient)
            throw new IllegalArgumentException("No id to extract");

        return set;
    }

}
