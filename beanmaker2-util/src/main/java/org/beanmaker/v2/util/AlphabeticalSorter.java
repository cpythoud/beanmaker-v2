package org.beanmaker.v2.util;

import java.text.Collator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Sorts objects alphabetically according to the rules of a language, ignoring case and accents.
 */
public final class AlphabeticalSorter {

    private AlphabeticalSorter() { }

    /**
     * Returns the values sorted by a text extracted from each of them, using a {@link Collator} of primary strength
     * for the locale: case and accents are ignored ("é" sorts with "e"). Null texts come first. The sort is
     * stable: values with equal texts keep their relative order.
     * @param values to sort; left untouched.
     * @param locale whose collation rules are used; the default locale if {@code null}.
     * @param textExtractor gives the text to sort on for each value.
     * @param <T> the type of the values.
     * @return a new modifiable list of the sorted values.
     */
    public static <T> List<T> sort(
            Collection<T> values,
            Locale locale,
            Function<T, String> textExtractor)
    {
        var collator = Collator.getInstance(locale != null ? locale : Locale.getDefault());
        collator.setStrength(Collator.PRIMARY);

        var sortedValues = new ArrayList<>(values);
        sortedValues.sort(Comparator.comparing(
                textExtractor,
                Comparator.nullsFirst(collator)
        ));
        return sortedValues;
    }

}
