package org.beanmaker.v2.runtime;

import java.util.Map;
import java.util.Optional;

/**
 * Maps the names of user interface labels to generic labels, by the end of their name, so that one label can
 * provide the same text (such as "required field") for many fields.
 * @see DbBeanLabelBasicFunctions#getGenericLabels()
 */
public interface GenericDbBeanLabels {

    /**
     * Finds the generic label of a label name in a map of name endings. If several endings match, which one is used
     * depends on the iteration order of the map.
     * @param labelNameEndingsMap the generic label names (without prefix), by name ending.
     * @param labelName the name of the label.
     * @return the name of the generic label, without prefix, or an empty Optional if no ending matches.
     */
    static Optional<String> findMatch(Map<String, String> labelNameEndingsMap, String labelName) {
        for (String ending: labelNameEndingsMap.keySet())
            if (labelName.endsWith(ending))
                return Optional.of(labelNameEndingsMap.get(ending));

        return Optional.empty();
    }

    /**
     * Finds the generic label of a label name.
     * @param labelName the name of the label.
     * @return the name of the generic label, without prefix, or an empty Optional if there is none.
     */
    Optional<String> findMatch(String labelName);

}
