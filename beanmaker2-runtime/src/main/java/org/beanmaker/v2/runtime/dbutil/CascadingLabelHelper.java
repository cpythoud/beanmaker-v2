package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbExecutor;

import org.beanmaker.v2.runtime.DbBeanLanguage;

import org.beanmaker.v2.util.Strings;


/**
 * A {@link LabelHelper} that falls back on other languages when a label has no text in the requested language:
 * first the bare language (without region code), then the default language, then a default value.
 * @see CascadingLabelHelperParameters
 */
public class CascadingLabelHelper extends LabelHelper {

    /**
     * Creates a helper whose auto labels start with {@code XXX-}.
     * @param labelTable the name of the label table.
     * @param labelDataTable the name of the label data table.
     */
    public CascadingLabelHelper(String labelTable, String labelDataTable) {
        super(labelTable, labelDataTable);
    }

    /**
     * Returns the text of a label in a language, or in the bare language, or in the default language of the
     * parameters, or the default value of the parameters, whichever is found first. An empty text counts as missing.
     * The parameters of the text are then replaced.
     * @param dbExecutor the database access or transaction.
     * @param id the ID of the label.
     * @param language the language.
     * @param parameters the default language, the default value and the parameters of the text.
     * @return the text.
     * @throws NullPointerException if no text is found and there is no default value.
     */
    public String getCascading(
            DbExecutor dbExecutor,
            long id,
            DbBeanLanguage language,
            CascadingLabelHelperParameters parameters)
    {
        if (parameters.hasMapBasedParameters()) {
            return processParameters(
                    processResult(
                            getLabelText(dbExecutor, id, language, parameters),
                            id,
                            language
                    ),
                    parameters.getParameterMap()
            );
        }

        return processParameters(
                processResult(
                        getLabelText(dbExecutor, id, language, parameters),
                        id,
                        language
                ),
                parameters.getParameterList()
        );
    }

    private String getLabelText(
            DbExecutor dbExecutor,
            long id,
            DbBeanLanguage language,
            CascadingLabelHelperParameters parameters)
    {
        String labelText = dbExecutor.processQuery(
                labelDataQuery,
                setProcessingParameters(id, language),
                getResult());

        if (Strings.isEmpty(labelText)) {
            if (!language.isBareLanguage()) {
                labelText = dbExecutor.processQuery(
                        labelDataQuery,
                        setProcessingParameters(id, language.getBareLanguage()),
                        getResult());
            }
            if (Strings.isEmpty(labelText)) {
                var defaultLanguage = parameters.getDefaultLanguage();
                if (!language.isDefaultLanguage() && defaultLanguage != null) {
                    labelText = dbExecutor.processQuery(
                            labelDataQuery,
                            setProcessingParameters(id, defaultLanguage),
                            getResult());
                }
                if (Strings.isEmpty(labelText)) {
                    labelText = parameters.getDefaultValue();
                }
            }
        }

        return labelText;
    }

    /**
     * Checks whether a label has a text in a language or in its bare language.
     * @param dbExecutor the database access or transaction.
     * @param id the ID of the label.
     * @param dbBeanLanguage the language.
     * @return true if a text exists.
     */
    public boolean hasCascadingDataFor(DbExecutor dbExecutor, long id, DbBeanLanguage dbBeanLanguage) {
        return hasCascadingDataFor(dbExecutor, id, dbBeanLanguage, null);
    }

    /**
     * Checks whether a label has a text in a language, its bare language or a default language. Unlike
     * {@link #getCascading(DbExecutor, long, DbBeanLanguage, CascadingLabelHelperParameters)}, an empty text counts as
     * present.
     * @param dbExecutor the database access or transaction.
     * @param id the ID of the label.
     * @param language the language.
     * @param defaultLanguage the default language, or null for none.
     * @return true if a text exists.
     */
    public boolean hasCascadingDataFor(
            DbExecutor dbExecutor,
            long id,
            DbBeanLanguage language,
            DbBeanLanguage defaultLanguage)
    {
        return dbExecutor.processQuery(
                labelDataQuery,
                setProcessingParameters(id, language),
                rs -> {
                    if (rs.next())
                        return true;
                    if (language.isBareLanguage()) {
                        if (!language.isDefaultLanguage() && defaultLanguage != null)
                            return hasCascadingDataFor(dbExecutor, id, defaultLanguage);
                        return false;
                    }
                    return hasCascadingDataFor(dbExecutor, id, language.getBareLanguage(), defaultLanguage);
                }
        );
    }

    /*public boolean hasCascadingDataFor(DbTransaction transaction, long id, DbBeanLanguage dbBeanLanguage) {
        return transaction.processQuery(
                labelDataQuery,
                setProcessingParameters(id, dbBeanLanguage),
                rs -> {
                    if (rs.next())
                        return true;
                    if (dbBeanLanguage.isBareLanguage())
                        return false;
                    return hasDataFor(transaction, id, dbBeanLanguage.getBareLanguage());
                }
        );
    }*/

    /**
     * Returns the text of a label, identified by its name, with the fallbacks of
     * {@link #getCascading(DbExecutor, long, DbBeanLanguage, CascadingLabelHelperParameters)}.
     * @param dbExecutor the database access or transaction.
     * @param name the name of the label.
     * @param dbBeanLanguage the language.
     * @param parameters the default language, the default value and the parameters of the text.
     * @return the text.
     * @throws IllegalArgumentException if there is no label with this name.
     * @throws NullPointerException if no text is found and there is no default value.
     */
    public String getCascading(
            DbExecutor dbExecutor,
            String name,
            DbBeanLanguage dbBeanLanguage,
            CascadingLabelHelperParameters parameters)
    {
        return getCascading(dbExecutor, getLabelID(dbExecutor, name), dbBeanLanguage, parameters);
    }

    /*public String getCascading(
            DbTransaction transaction,
            String name,
            DbBeanLanguage dbBeanLanguage,
            CascadingLabelHelperParameters parameters)
    {
        return getCascading(transaction, getLabelID(transaction, name), dbBeanLanguage, parameters);
    }*/

}
