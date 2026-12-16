package org.beanmaker.v2.runtime.csv;

import org.beanmaker.v2.runtime.DbBeanEditor;

import java.util.HashMap;
import java.util.Map;

/**
 * Decides whether a record of a CSV import is saved, after its values have been copied into the editor.
 */
@FunctionalInterface
public interface DataValidator {

    /**
     * Accepts every record.
     */
    DataValidator ALWAYS_TRUST = (editor, dataEntry) -> true;
    /**
     * Accepts the records whose editor passes its validation ({@link DbBeanEditor#isDataOK()}); the others are
     * skipped silently.
     */
    DataValidator BASIC_TEST = (editor, dataEntry) -> editor.isDataOK();

    /**
     * {@return a new map of the default boolean texts: true, 1 and yes for true; false, 0 and no for false}
     */
    static Map<String, Boolean> getDefaultBooleanValues() {
        var map = new HashMap<String, Boolean>();
        map.put("true", true);
        map.put("false", false);
        map.put("1", true);
        map.put("0", false);
        map.put("yes", true);
        map.put("no", false);
        return map;
    }

    /**
     * Checks a record.
     * @param editor the editor, filled with the values of the record.
     * @param dataEntry the record.
     * @return true to save the record.
     */
    boolean validate(DbBeanEditor editor, DataEntry dataEntry);

}
