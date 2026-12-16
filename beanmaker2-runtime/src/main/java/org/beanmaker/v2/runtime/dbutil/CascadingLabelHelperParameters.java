package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.runtime.DbBeanLanguage;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * The parameters of {@link CascadingLabelHelper#getCascading(org.beanmaker.v2.database.sql.DbExecutor, long,
 * DbBeanLanguage, CascadingLabelHelperParameters)}: the default language and the default value used as fallbacks,
 * and the parameters of the text, either positional or named. Created with {@link #builder()}.
 */
public class CascadingLabelHelperParameters {

    private final List<Object> parameterList;
    private final Map<String, Object> parameterMap;
    private final DbBeanLanguage defaultLanguage;
    private final String defaultValue;

    private CascadingLabelHelperParameters(
            List<Object> parameterList,
            Map<String, Object> parameterMap,
            DbBeanLanguage defaultLanguage,
            String defaultValue)
    {
        this.parameterList = parameterList;
        this.parameterMap = parameterMap;
        this.defaultLanguage = defaultLanguage;
        this.defaultValue = defaultValue;
    }

    /**
     * {@return a new builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * {@return the positional parameters, an empty list if there are none, or null if the parameters are named}
     */
    public List<Object> getParameterList() {
        return parameterList;
    }

    /**
     * {@return the named parameters, or null if the parameters are positional}
     */
    public Map<String, Object> getParameterMap() {
        return parameterMap;
    }

    /**
     * {@return true if the parameters are named}
     */
    public boolean hasMapBasedParameters() {
        return parameterMap != null;
    }

    /**
     * {@return the default language, or null for none}
     */
    public DbBeanLanguage getDefaultLanguage() {
        return defaultLanguage;
    }

    /**
     * {@return the default value, or null for none}
     */
    public String getDefaultValue() {
        return defaultValue;
    }

    /**
     * Builds {@link CascadingLabelHelperParameters}.
     */
    public static class Builder {
        private List<Object> parameterList;
        private Map<String, Object> parameterMap;
        private DbBeanLanguage defaultLanguage;
        private String defaultValue;

        /**
         * Sets positional parameters.
         * @param parameterList the values of the parameters #1 to #9.
         * @return this builder.
         */
        public Builder parameters(Object... parameterList) {
            return parameters(Arrays.asList(parameterList));
        }

        /**
         * Sets positional parameters.
         * @param parameterList the values of the parameters #1 to #9.
         * @return this builder.
         */
        public Builder parameters(List<Object> parameterList) {
            this.parameterList = parameterList;
            return this;
        }

        /**
         * Sets named parameters.
         * @param parameterMap the values of the parameters, by name.
         * @return this builder.
         */
        public Builder parameters(Map<String, Object> parameterMap) {
            this.parameterMap = parameterMap;
            return this;
        }

        /**
         * Sets the default language, used when the label has no text in the requested language nor in its bare
         * language.
         * @param defaultLanguage the default language.
         * @return this builder.
         */
        public Builder defaultLanguage(DbBeanLanguage defaultLanguage) {
            this.defaultLanguage = defaultLanguage;
            return this;
        }

        /**
         * Sets the default value, used when no text is found.
         * @param defaultValue the default value.
         * @return this builder.
         */
        public Builder defaultValue(String defaultValue) {
            this.defaultValue = defaultValue;
            return this;
        }

        /*public Builder defaultValue(DbBeanWithUniqueCode bean) {
            defaultValue = "[" + bean.getCode() + "]";
            return this;
        }*/

        /**
         * Creates the parameters.
         * @return the parameters.
         * @throws IllegalStateException if both positional and named parameters are set.
         */
        public CascadingLabelHelperParameters build() {
            if (parameterMap != null) {
                if (parameterList != null)
                    throw new IllegalStateException(
                            "You can only have one type of parameters (either the list or the map)");

                return new CascadingLabelHelperParameters(
                        null,
                        Collections.unmodifiableMap(parameterMap),
                        defaultLanguage,
                        defaultValue);
            }

            if (parameterList == null)
                return new CascadingLabelHelperParameters(
                        Collections.emptyList(),
                        null,
                        defaultLanguage,
                        defaultValue);

            return new CascadingLabelHelperParameters(
                    Collections.unmodifiableList(parameterList),
                    null,
                    defaultLanguage,
                    defaultValue);
        }
    }

}
