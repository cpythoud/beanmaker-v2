package org.beanmaker.v2.util;

import java.util.HashSet;
import java.util.Set;

/**
 * Set operations that leave their arguments untouched. Each operation has a variant that fills a Set provided by
 * the caller, to choose its implementation (for example a {@link java.util.LinkedHashSet} to keep the iteration
 * order of the first Set).
 */
public final class Sets {

    private Sets() { }

    /**
     * Returns the intersection of two Sets.
     * @param set1 first Set.
     * @param set2 second Set.
     * @param <T> type of the Set elements.
     * @return a new HashSet containing the elements present in both Sets.
     */
    public static <T> Set<T> intersection(Set<T> set1, Set<T> set2) {
        return intersection(set1, set2, new HashSet<>());
    }

    /**
     * Adds the intersection of two Sets to a third Set.
     * @param set1 first Set.
     * @param set2 second Set.
     * @param intersection the Set to which the elements present in both Sets are added; normally empty.
     * @param <T> type of the Set elements.
     * @return {@code intersection}.
     */
    public static <T> Set<T> intersection(Set<T> set1, Set<T> set2, Set<T> intersection) {
        intersection.addAll(set1);
        intersection.retainAll(set2);
        return intersection;
    }

    /**
     * Returns the difference of two Sets.
     * @param set1 first Set.
     * @param set2 second Set.
     * @param <T> type of the Set elements.
     * @return a new HashSet containing the elements of {@code set1} that are not in {@code set2}.
     */
    public static <T> Set<T> difference(Set<T> set1, Set<T> set2) {
        return difference(set1, set2, new HashSet<>());
    }

    /**
     * Adds the difference of two Sets to a third Set.
     * @param set1 first Set.
     * @param set2 second Set.
     * @param difference the Set to which the elements of {@code set1} that are not in {@code set2} are added;
     *                   normally empty.
     * @param <T> type of the Set elements.
     * @return {@code difference}.
     */
    public static <T> Set<T> difference(Set<T> set1, Set<T> set2, Set<T> difference) {
        difference.addAll(set1);
        difference.removeAll(set2);
        return difference;
    }

    /**
     * Returns the union of two Sets.
     * @param set1 first Set.
     * @param set2 second Set.
     * @param <T> type of the Set elements.
     * @return a new HashSet containing the elements of both Sets.
     */
    public static <T> Set<T> union(Set<T> set1, Set<T> set2) {
        return union(set1, set2, new HashSet<>());
    }

    /**
     * Adds the union of two Sets to a third Set.
     * @param set1 first Set.
     * @param set2 second Set.
     * @param union the Set to which the elements of both Sets are added.
     * @param <T> type of the Set elements.
     * @return {@code union}.
     */
    public static <T> Set<T> union(Set<T> set1, Set<T> set2, Set<T> union) {
        union.addAll(set1);
        union.addAll(set2);
        return union;
    }

}
