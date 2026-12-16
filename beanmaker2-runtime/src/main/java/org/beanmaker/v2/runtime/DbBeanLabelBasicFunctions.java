package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.util.Strings;

import java.util.List;
import java.util.Optional;

/**
 * The label functions that the runtime needs, implemented by the application in its generated
 * {@code LabelManager} class and passed to every {@link DbBeanLocalization}.
 * <p>
 * It also resolves the names of user interface labels: a name is looked for as {@code <prefix>_<name>}, then as a
 * global label {@code global_<name>}, then as a generic label chosen by the end of the name
 * ({@code generic_required} for any name that ends with {@code _required}). The protected functions can be
 * overridden to change this behavior.
 * <p>
 * A missing label, or a missing text in the requested language, produces a {@code MISSING LABEL(S)} or
 * {@code MISSING LANGUAGE} message instead of the text when the functions are lenient (the default), and an
 * {@link IllegalArgumentException} otherwise.
 */
public abstract class DbBeanLabelBasicFunctions {

    /**
     * Returns the text of a user interface label. The label {@code <prefix>_<labelName>} is used if it exists or if
     * global labels are not looked for; otherwise the generic label matching labelName is used if the global label
     * does not exist and generic labels are looked for; otherwise the global label is used.
     * @param prefix the prefix of the bean-specific label.
     * @param labelName the name of the label, without prefix.
     * @param language the language.
     * @return the text, or an error message if the label is missing and the functions are lenient.
     * @throws IllegalArgumentException if the label or its text is missing and the functions are not lenient.
     */
    public String get(String prefix, String labelName, DbBeanLanguage language) {
        String fullName = prefix + "_" + labelName;
        if (isNameOK(fullName) || !lookForGlobalLabel())
            return get(fullName, language);

        String globalName = getGlobalName(labelName);
        if (!isNameOK(globalName) && lookForGenericLabel()) {
            String genericLabelName = getGenericLabels().findMatch(labelName).orElse(null);
            if (genericLabelName != null)
                return get(getGenericName(genericLabelName), language, fullName, globalName);
        }

        return get(globalName, language, fullName);
    }

    /**
     * Returns the text of a user interface label, with positional parameters replaced. The label is chosen as in
     * {@link #get(String, String, DbBeanLanguage)}.
     * @param prefix the prefix of the bean-specific label.
     * @param labelName the name of the label, without prefix.
     * @param language the language.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text, or an error message if the label is missing and the functions are lenient.
     * @throws IllegalArgumentException if the label or its text is missing and the functions are not lenient.
     */
    public String get(String prefix, String labelName, DbBeanLanguage language, List<Object> parameters) {
        String fullName = prefix + "_" + labelName;
        if (isNameOK(fullName) || !lookForGlobalLabel())
            return get(fullName, language, parameters);

        String globalName = getGlobalName(labelName);
        if (!isNameOK(globalName) && lookForGenericLabel()) {
            String genericLabelName = getGenericLabels().findMatch(labelName).orElse(null);
            if (genericLabelName != null)
                return get(getGenericName(genericLabelName), language, parameters, fullName, globalName);
        }

        return get(getGlobalName(labelName), language, parameters, fullName);
    }

    /**
     * Returns a label.
     * @param id the ID of the label.
     * @return the label.
     */
    public abstract DbBeanLabel getLabel(long id);

    /**
     * Returns a label, read inside a transaction.
     * @param id the ID of the label.
     * @param transaction the transaction.
     * @return the label.
     */
    public abstract DbBeanLabel getLabel(long id, DbTransaction transaction);

    /**
     * Returns a label from its name.
     * @param labelName the name of the label.
     * @return the label, or an empty Optional if there is no label with this name.
     */
    public abstract Optional<DbBeanLabel> getPossibleLabel(String labelName);

    /**
     * Checks whether a label exists.
     * @param labelName the name of the label.
     * @return true if there is a label with this name.
     */
    public abstract boolean isNameOK(String labelName);

    /**
     * {@return the default language of the application}
     */
    public abstract DbBeanLanguage getDefaultLanguage();

    /**
     * Creates a copy of a label, with a new auto label name.
     * @param label the label to copy.
     * @param transaction the transaction, which is not committed.
     * @return the ID of the copy.
     */
    public abstract long duplicateLabel(DbBeanLabel label, DbTransaction transaction);

    /**
     * {@return true (the default) to return an error message instead of the text of a missing label, false to throw an
     * IllegalArgumentException}
     */
    protected boolean lenient() {
        return true;
    }

    /**
     * {@return true (the default) to look for global and generic labels when a bean-specific label does not exist}
     */
    protected boolean lookForGlobalLabel() {
        return true;
    }

    /**
     * {@return true (the default) to look for generic labels when a global label does not exist}
     */
    protected boolean lookForGenericLabel() {
        return true;
    }

    /**
     * {@return true to read texts with DbBeanLabel.getSafeValue() instead of DbBeanLabel.get(); false by default}
     */
    protected boolean fallbackToDefaultLanguage() {
        return false;
    }

    /**
     * {@return the prefix of global labels, "global" by default; an empty prefix means no prefix}
     */
    protected String globalPrefix() {
        return "global";
    }

    /**
     * {@return the prefix of generic labels, "generic" by default; an empty prefix means no prefix}
     */
    protected String genericPrefix() {
        return "generic";
    }

    /**
     * {@return the start of the message returned for a missing label: "MISSING LABEL(S): " by default}
     */
    protected String missingLabelErrorPrefix() {
        return "MISSING LABEL(S): ";
    }

    /**
     * {@return the start of the message returned for a missing text: "MISSING LANGUAGE: " by default}
     */
    protected String missingLanguageErrorPrefix() {
        return "MISSING LANGUAGE: ";
    }

    /**
     * {@return the mapping of label names to generic labels: DefaultGenericDbBeanLabels by default}
     */
    protected GenericDbBeanLabels getGenericLabels() {
        return DefaultGenericDbBeanLabels.getInstance();
    }

    private String retrieveText(DbBeanLabel label, DbBeanLanguage language) {
        if (fallbackToDefaultLanguage())
            return label.getSafeValue(language);
        return label.get(language);
    }

    private String retrieveText(DbBeanLabel label, DbBeanLanguage language, List<Object> parameters) {
        if (fallbackToDefaultLanguage())
            return label.getSafeValue(language, parameters);
        return label.get(language, parameters);
    }

    /**
     * Returns the text of a label.
     * @param labelName the full name of the label.
     * @param language the language.
     * @return the text, or an error message if the label is missing and the functions are lenient.
     * @throws IllegalArgumentException if the label or its text is missing and the functions are not lenient.
     */
    protected String get(String labelName, DbBeanLanguage language) {
        return processContent(
                getPossibleLabel(labelName).map(label -> retrieveText(label, language)).orElse(null),
                labelName,
                language,
                null,
                null,
                null
        );
    }

    /**
     * Returns the text of a label, with positional parameters replaced.
     * @param labelName the full name of the label.
     * @param language the language.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text, or an error message if the label is missing and the functions are lenient.
     * @throws IllegalArgumentException if the label or its text is missing and the functions are not lenient.
     */
    protected String get(String labelName, DbBeanLanguage language, List<Object> parameters) {
        return processContent(
                getPossibleLabel(labelName).map(label -> retrieveText(label, language, parameters)).orElse(null),
                labelName,
                language,
                null,
                null,
                parameters
        );
    }

    /**
     * Returns the text of a global label; the error message also names the bean-specific label.
     * @param labelName the full name of the label.
     * @param language the language.
     * @param fullyQualifiedLabel the name of the bean-specific label that was not found.
     * @return the text, or an error message if the label is missing and the functions are lenient.
     * @throws IllegalArgumentException if the label or its text is missing and the functions are not lenient.
     */
    protected String get(String labelName, DbBeanLanguage language, String fullyQualifiedLabel) {
        return processContent(
                getPossibleLabel(labelName).map(label -> retrieveText(label, language)).orElse(null),
                labelName,
                language,
                fullyQualifiedLabel,
                null,
                null
        );
    }

    /**
     * Returns the text of a global label, with positional parameters replaced; the error message also names the
     * bean-specific label.
     * @param labelName the full name of the label.
     * @param language the language.
     * @param parameters the values of the parameters #1 to #9.
     * @param fullyQualifiedLabel the name of the bean-specific label that was not found.
     * @return the text, or an error message if the label is missing and the functions are lenient.
     * @throws IllegalArgumentException if the label or its text is missing and the functions are not lenient.
     */
    protected String get(String labelName, DbBeanLanguage language, List<Object> parameters, String fullyQualifiedLabel) {
        return processContent(
                getPossibleLabel(labelName).map(label -> retrieveText(label, language, parameters)).orElse(null),
                labelName,
                language,
                fullyQualifiedLabel,
                null,
                parameters
        );
    }

    /**
     * Returns the text of a generic label; the error message also names the bean-specific and global labels.
     * @param labelName the full name of the label.
     * @param language the language.
     * @param fullyQualifiedLabel the name of the bean-specific label that was not found.
     * @param globalLabelName the name of the global label that was not found.
     * @return the text, or an error message if the label is missing and the functions are lenient.
     * @throws IllegalArgumentException if the label or its text is missing and the functions are not lenient.
     */
    protected String get(String labelName, DbBeanLanguage language, String fullyQualifiedLabel, String globalLabelName) {
        return processContent(
                getPossibleLabel(labelName).map(label -> retrieveText(label, language)).orElse(null),
                labelName,
                language,
                fullyQualifiedLabel,
                globalLabelName,
                null
        );
    }

    /**
     * Returns the text of a generic label, with positional parameters replaced; the error message also names the
     * bean-specific and global labels.
     * @param labelName the full name of the label.
     * @param language the language.
     * @param parameters the values of the parameters #1 to #9.
     * @param fullyQualifiedLabel the name of the bean-specific label that was not found.
     * @param globalLabelName the name of the global label that was not found.
     * @return the text, or an error message if the label is missing and the functions are lenient.
     * @throws IllegalArgumentException if the label or its text is missing and the functions are not lenient.
     */
    protected String get(String labelName, DbBeanLanguage language, List<Object> parameters, String fullyQualifiedLabel, String globalLabelName) {
        return processContent(
                getPossibleLabel(labelName).map(label -> retrieveText(label, language, parameters)).orElse(null),
                labelName,
                language,
                fullyQualifiedLabel,
                globalLabelName,
                parameters
        );
    }

    private String processContent(
            String content,
            String labelName,
            DbBeanLanguage language,
            String fullyQualifiedLabel,
            String globalLabelName,
            List<Object> parameters)
    {
        if (content == null) {
            String formattedParameters = formatDebugParameterList(parameters);
            String errorMessage =
                    missingLabelErrorPrefix()
                            + (fullyQualifiedLabel == null ? "" : fullyQualifiedLabel + ", ")
                            + (globalLabelName == null ? "" : globalLabelName + ", ")
                            + labelName
                            + (formattedParameters == null ? "" : formattedParameters);
            if (lenient())
                return errorMessage;
            throw new IllegalArgumentException(errorMessage);
        }
        if (Strings.isEmpty(content)) {
            String formattedParameters = formatDebugParameterList(parameters);
            String errorMessage = missingLanguageErrorPrefix() + labelName + " (" + language.getCapIso() + ")"
                    + (formattedParameters == null ? "" : formattedParameters);
            if (lenient())
                return errorMessage;
            throw new IllegalArgumentException(errorMessage);
        }
        return content;
    }

    private String formatDebugParameterList(List<Object> parameters) {
        if (parameters == null || parameters.isEmpty())
            return null;

        StringBuilder formattedParameters = new StringBuilder();
        formattedParameters.append(", Params =");
        for (Object parameter: parameters)
            formattedParameters.append(" [").append(parameter.toString()).append("]");
        return formattedParameters.toString();
    }

    private String getGlobalName(String labelName) {
        if (Strings.isEmpty(globalPrefix()))
            return labelName;

        return globalPrefix() + "_" + labelName;
    }

    private String getGenericName(String labelName) {
        if (Strings.isEmpty(genericPrefix()))
            return labelName;

        return genericPrefix() + "_" + labelName;
    }

}
