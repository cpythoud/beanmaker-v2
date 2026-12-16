package org.beanmaker.v2.runtime;

import java.util.List;
import java.util.Map;

/**
 * A label: a text in several languages, stored in the label tables of the application. The application provides
 * the implementation, through its generated {@code LabelManager} class.
 * <p>
 * Texts can contain parameters: {@code #1} to {@code #9} for positional parameters, {@code ${name}} for named
 * parameters (see {@link org.beanmaker.v2.runtime.dbutil.LabelHelper}).
 * <p>
 * The {@code get()} functions return the text in a language; what they do when the text is missing depends on the
 * implementation (the {@link org.beanmaker.v2.runtime.dbutil.LabelHelper} implementation throws an exception). The
 * {@code getSafeValue()} functions are meant to fall back on another language, such as the bare language or the
 * default language (see {@link org.beanmaker.v2.runtime.dbutil.CascadingLabelHelper}).
 */
public interface DbBeanLabel {

    /**
     * {@return the ID of the label, 0 if it is not in the database yet}
     */
    long getId();
    /**
     * {@return the unique name of the label}
     */
    String getName();

    /**
     * Returns the text of the label in a language.
     * @param dbBeanLanguage the language.
     * @return the text.
     */
    String get(DbBeanLanguage dbBeanLanguage);
    /**
     * Returns the text of the label in a language, with positional parameters replaced.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     */
    String get(DbBeanLanguage dbBeanLanguage, Object... parameters);
    /**
     * Returns the text of the label in a language, with positional parameters replaced.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     */
    String get(DbBeanLanguage dbBeanLanguage, List<Object> parameters);
    /**
     * Returns the text of the label in a language, with named parameters replaced.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters, by name.
     * @return the text.
     */
    String get(DbBeanLanguage dbBeanLanguage, Map<String, Object> parameters);

    /**
     * Checks whether the label has a text in a language.
     * @param dbBeanLanguage the language.
     * @return true if it has a text.
     */
    boolean hasDataFor(DbBeanLanguage dbBeanLanguage);

    /**
     * Returns the text of the label in a language, or a fallback text if there is none.
     * @param dbBeanLanguage the language.
     * @return the text.
     */
    String getSafeValue(DbBeanLanguage dbBeanLanguage);
    /**
     * Returns the text of the label in a language, or a fallback text if there is none, with positional parameters
     * replaced.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     */
    String getSafeValue(DbBeanLanguage dbBeanLanguage, Object... parameters);
    /**
     * Returns the text of the label in a language, or a fallback text if there is none, with positional parameters
     * replaced.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     */
    String getSafeValue(DbBeanLanguage dbBeanLanguage, List<Object> parameters);
    /**
     * Returns the text of the label in a language, or a fallback text if there is none, with named parameters
     * replaced.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters, by name.
     * @return the text.
     */
    String getSafeValue(DbBeanLanguage dbBeanLanguage, Map<String, Object> parameters);

}
