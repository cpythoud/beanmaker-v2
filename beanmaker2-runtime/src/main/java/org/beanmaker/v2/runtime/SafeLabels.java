package org.beanmaker.v2.runtime;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Returns the text of the label of a {@link DbBeanMultilingual} bean in a language, or a fallback text instead of
 * failing if the bean has no label or no text in that language.
 * <p>
 * The {@code get()} functions fall back on an alternative value ("[MISSING LABEL]" by default); the
 * {@code getFromCode()} functions fall back on the code of the bean, in square brackets. Subclasses can override
 * {@link #getAlternativeValue(DbBeanMultilingual, DbBeanLanguage, String, List)} and
 * {@link #formatCode(DbBeanMultilingual, DbBeanLanguage, List)} to compute other fallback texts.
 */
public class SafeLabels {

    private static final String DEFAULT_ALTERNATIVE_VALUE = "[MISSING LABEL]";

    private final String defaultAlternativeValue;

    /**
     * Creates an instance whose default alternative value is "[MISSING LABEL]".
     */
    public SafeLabels() {
        this(DEFAULT_ALTERNATIVE_VALUE);
    }

    /**
     * Creates an instance.
     * @param defaultAlternativeValue the default alternative value.
     */
    public SafeLabels(String defaultAlternativeValue) {
        this.defaultAlternativeValue = defaultAlternativeValue;
    }

    /**
     * Returns the text of the label of a bean, or the default alternative value.
     * @param bean the bean, can be null.
     * @param language the language, can be null.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     */
    public String get(DbBeanMultilingual bean, DbBeanLanguage language, Object... parameters) {
        return get(bean, language, defaultAlternativeValue, parameters);
    }

    /**
     * Returns the text of the label of a bean, or the default alternative value.
     * @param bean the bean, can be null.
     * @param language the language, can be null.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     */
    public String get(DbBeanMultilingual bean, DbBeanLanguage language, List<Object> parameters) {
        return get(bean, language, defaultAlternativeValue, parameters);
    }

    /**
     * Returns the text of the label of a bean, or an alternative value.
     * @param bean the bean, can be null.
     * @param language the language, can be null.
     * @param alternativeValue the value returned if there is no text.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     */
    public String get(DbBeanMultilingual bean, DbBeanLanguage language, String alternativeValue, Object... parameters) {
        if (parameters == null || parameters.length == 0)
            return get(bean, language, alternativeValue, Collections.emptyList());

        return get(bean, language, alternativeValue, Arrays.asList(parameters));
    }

    /**
     * Returns the text of the label of a bean, or an alternative value if the bean or the language is null, if the
     * bean has no label, or if the label has no text in the language.
     * @param bean the bean, can be null.
     * @param language the language, can be null.
     * @param alternativeValue the value returned if there is no text.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text, or the result of
     *         {@link #getAlternativeValue(DbBeanMultilingual, DbBeanLanguage, String, List)}.
     */
    public String get(
            DbBeanMultilingual bean,
            DbBeanLanguage language,
            String alternativeValue,
            List<Object> parameters)
    {
        if (bean == null || language == null)
            return getAlternativeValue(bean, language, alternativeValue, parameters);
        if (bean.getIdLabel() == 0)
            return getAlternativeValue(bean, language, alternativeValue, parameters);

        var label = bean.getLabel();
        if (label.hasDataFor(language))
            return label.get(language, parameters);
        return getAlternativeValue(bean, language, alternativeValue, parameters);
    }

    /**
     * Returns the fallback text when a bean has no text.
     * @param bean the bean, can be null.
     * @param language the language, can be null.
     * @param alternativeValue the alternative value.
     * @param parameters the values of the parameters.
     * @return alternativeValue by default.
     */
    protected String getAlternativeValue(
            DbBeanMultilingual bean,
            DbBeanLanguage language,
            String alternativeValue,
            List<Object> parameters)
    {
        return alternativeValue;
    }

    /**
     * Returns the text of the label of a bean, or its code in square brackets.
     * @param bean the bean, can be null.
     * @param language the language, can be null.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     */
    public String getFromCode(DbBeanMultilingual bean, DbBeanLanguage language, Object... parameters) {
        if (parameters == null || parameters.length == 0)
            return getFromCode(bean, language, Collections.emptyList());

        return getFromCode(bean, language, Arrays.asList(parameters));
    }

    /**
     * Returns the text of the label of a bean, or its code in square brackets if the language is null, if the bean has
     * no label, or if the label has no text in the language.
     * @param bean the bean, can be null.
     * @param language the language, can be null.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text, or the result of {@link #formatCode(DbBeanMultilingual, DbBeanLanguage, List)}.
     */
    public String getFromCode(DbBeanMultilingual bean, DbBeanLanguage language, List<Object> parameters) {
        if (bean == null || language == null)
            return formatCode(bean, language, parameters);
        if (bean.getIdLabel() == 0)
            return formatCode(bean, language, parameters);

        var label = bean.getLabel();
        if (label.hasDataFor(language))
            return label.get(language, parameters);
        return formatCode(bean, language, parameters);
    }

    /**
     * Returns the fallback text based on the code of a bean.
     * @param bean the bean, can be null.
     * @param language the language, can be null.
     * @param parameters the values of the parameters.
     * @return the code of the bean in square brackets, or the default alternative value if the bean is null.
     */
    protected String formatCode(
            DbBeanMultilingual bean,
            DbBeanLanguage language,
            List<Object> parameters)
    {
        if (bean == null)
            return getAlternativeValue(null, language, defaultAlternativeValue, parameters);

        return "[" + bean.getCode() + "]";
    }

}
