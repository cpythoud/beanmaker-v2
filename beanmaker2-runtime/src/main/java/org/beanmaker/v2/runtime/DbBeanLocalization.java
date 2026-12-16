package org.beanmaker.v2.runtime;

import org.beanmaker.v2.util.Strings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The localization of a bean: its current language, the prefix of its user interface labels, and the error and
 * warning messages produced by its validation. Each bean has one, created by its parameters and shared by its
 * editor, views and tables.
 * <p>
 * A label name is resolved by {@link DbBeanLabelBasicFunctions#get(String, String, DbBeanLanguage)}: first the
 * bean-specific label {@code <prefix>_<name>}, then the global label, then a generic label.
 */
public class DbBeanLocalization {

    /**
     * Suffix of the label names of "bad format" error messages: {@code <field>_bad_format}.
     */
    public static final String BAD_FORMAT_EXT = "_bad_format";
    /**
     * Suffix of the label names of "not unique" error messages: {@code <field>_not_unique}.
     */
    public static final String NOT_UNIQUE_EXT = "_not_unique";
    /**
     * Suffix of the label names of "required field" error messages: {@code <field>_required}.
     */
    public static final String REQUIRED_EXT = "_required";
    /**
     * Suffix of the label names of "too long" error messages: {@code <field>_too_long}.
     */
    public static final String TOO_LONG_EXT = "_too_long";

    private final DbBeanLabelBasicFunctions dbBeanLabelBasicFunctions;
    private final String labelNamePrefix;
    private final String beanClassName;
    private DbBeanLanguage language;

    private final List<ErrorMessage> errorMessages = new ArrayList<>();
    private final List<WarningMessage> warningMessages = new ArrayList<>();

    /**
     * Creates a localization in the default language.
     * @param dbBeanLabelBasicFunctions the label functions of the application.
     * @param labelNamePrefix the prefix of the label names of the bean.
     * @param beanClassName the name of the bean class.
     */
    public DbBeanLocalization(DbBeanLabelBasicFunctions dbBeanLabelBasicFunctions, String labelNamePrefix, String beanClassName) {
        this(dbBeanLabelBasicFunctions, labelNamePrefix, beanClassName, dbBeanLabelBasicFunctions.getDefaultLanguage());
    }

    /**
     * Creates a localization.
     * @param dbBeanLabelBasicFunctions the label functions of the application.
     * @param labelNamePrefix the prefix of the label names of the bean.
     * @param beanClassName the name of the bean class.
     * @param language the current language.
     */
    public DbBeanLocalization(DbBeanLabelBasicFunctions dbBeanLabelBasicFunctions, String labelNamePrefix, String beanClassName, DbBeanLanguage language) {
        this.dbBeanLabelBasicFunctions = dbBeanLabelBasicFunctions;
        this.labelNamePrefix = labelNamePrefix;
        this.beanClassName = beanClassName;
        this.language = language;
    }

    /**
     * {@return the name of the bean class}
     */
    public String getBeanClassName() {
        return beanClassName;
    }

    /**
     * {@return the name of the bean class, uncapitalized}
     */
    public String getBeanVarName() {
        return Strings.uncapitalize(beanClassName);
    }

    /**
     * Sets the current language.
     * @param language the language.
     */
    public void setLanguage(DbBeanLanguage language) {
        this.language = language;
    }

    /**
     * {@return the current language}
     */
    public DbBeanLanguage getLanguage() {
        return language;
    }

    /**
     * Returns the text of a user interface label of the bean, in the current language.
     * @param coreLabelName the name of the label, without prefix.
     * @return the text.
     * @throws IllegalArgumentException if the label is missing and the label functions are not lenient.
     */
    public String getLabel(String coreLabelName) {
        return dbBeanLabelBasicFunctions.get(labelNamePrefix, coreLabelName, language);
    }

    /**
     * Returns the text of a user interface label of the bean, in the current language, with positional parameters
     * replaced.
     * @param coreLabelName the name of the label, without prefix.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     * @throws IllegalArgumentException if the label is missing and the label functions are not lenient.
     */
    public String getLabel(String coreLabelName, List<Object> parameters) {
        return dbBeanLabelBasicFunctions.get(labelNamePrefix, coreLabelName, language, parameters);
    }

    /**
     * Returns the "required field" error message of a field: the label {@code <field>_required}.
     * @param field the name of the field.
     * @return the message.
     */
    public String getRequiredErrorMessage(String field) {
        return getLabel(field + REQUIRED_EXT);
    }

    /**
     * Returns an error message.
     * @param labelName the name of the label of the message.
     * @param parameters the values of the parameters of the message, or null.
     * @return the message.
     * @deprecated Use {@link #formatMessage(String, List)}, which does the same.
     */
    @Deprecated
    public String getBadFormatErrorMessage(String labelName, List<Object> parameters) {
        return formatMessage(labelName, parameters);
    }

    /**
     * Returns the text of a label of the bean, with positional parameters replaced if there are any.
     * @param labelName the name of the label, without prefix.
     * @param parameters the values of the parameters #1 to #9, or null or empty for none.
     * @return the text.
     */
    public String formatMessage(String labelName, List<Object> parameters) {
        if (parameters == null || parameters.isEmpty())
            return getLabel(labelName);

        return getLabel(labelName, parameters);
    }

    /**
     * Returns the "not unique" error message of a field: the label {@code <field>_not_unique}.
     * @param field the name of the field.
     * @return the message.
     */
    public String getNotUniqueErrorMessage(String field) {
        return getLabel(field + NOT_UNIQUE_EXT);
    }


    /**
     * Removes all the error messages.
     */
    public void clearErrorMessages() {
        errorMessages.clear();
    }

    /**
     * Adds an error message about a field.
     * @param beanId the ID of the bean.
     * @param fieldName the name of the field.
     * @param fieldLabel the label of the field, as displayed.
     * @param message the message.
     */
    public void addErrorMessage(long beanId, String fieldName, String fieldLabel, String message) {
        errorMessages.add(new ErrorMessage(beanId, fieldName, fieldLabel, message));
    }

    /**
     * Adds an error message about the whole bean.
     * @param beanId the ID of the bean.
     * @param message the message.
     */
    public void addErrorMessage(long beanId, String message) {
        errorMessages.add(new ErrorMessage(beanId, message));
    }

    /**
     * {@return the error messages, in an unmodifiable list}
     */
    public List<ErrorMessage> getErrorMessages() {
        return Collections.unmodifiableList(errorMessages);
    }

    /**
     * Removes all the warning messages.
     */
    public void clearWarningMessages() {
        warningMessages.clear();
    }

    /**
     * Adds a warning message about a field.
     * @param beanId the ID of the bean.
     * @param fieldName the name of the field.
     * @param fieldLabel the label of the field, as displayed.
     * @param message the message.
     */
    public void addWarningMessage(long beanId, String fieldName, String fieldLabel, String message) {
        warningMessages.add(new WarningMessage(beanId, fieldName, fieldLabel, message));
    }

    /**
     * Adds a warning message about the whole bean.
     * @param beanId the ID of the bean.
     * @param message the message.
     */
    public void addWarningMessage(long beanId, String message) {
        warningMessages.add(new WarningMessage(beanId, message));
    }

    /**
     * {@return the warning messages, in an unmodifiable list}
     */
    public List<WarningMessage> getWarningMessages() {
        return Collections.unmodifiableList(warningMessages);
    }


    /**
     * Returns the locale of the current language.
     * @return the locale.
     * @throws IllegalStateException if there is no current language.
     */
    public Locale getLocale() {
        if (language == null)
            throw new IllegalStateException("No language specified (language = null), cannot retrieve Locale");

        return language.getLocale();
    }

    /**
     * Creates a localization with another label name prefix, in the default language and without messages.
     * @param labelNamePrefix the prefix.
     * @return the new localization.
     */
    public DbBeanLocalization newInstanceWithPrefix(String labelNamePrefix) {
        return newInstance(labelNamePrefix, null);
    }

    /**
     * Creates a localization with another bean class name, in the default language and without messages.
     * @param beanClassName the bean class name.
     * @return the new localization.
     */
    public DbBeanLocalization newInstanceWithBeanClassName(String beanClassName) {
        return newInstance(null, beanClassName);
    }

    /**
     * Creates a localization with the same label functions, in the default language and without messages. Note that
     * the current language is not copied.
     * @param labelNamePrefix the prefix, or null to keep the prefix of this localization.
     * @param beanClassName the bean class name, or null to keep the name of this localization.
     * @return the new localization.
     */
    public DbBeanLocalization newInstance(String labelNamePrefix, String beanClassName) {
        return new DbBeanLocalization(
                dbBeanLabelBasicFunctions,
                labelNamePrefix == null ? this.labelNamePrefix : labelNamePrefix,
                beanClassName == null ? this.beanClassName : beanClassName
        );
    }

}
