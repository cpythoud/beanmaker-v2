package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbExecutor;
import org.beanmaker.v2.database.sql.DbQueryRetrieveData;
import org.beanmaker.v2.database.sql.DbQuerySetup;
import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.runtime.DbBeanLabel;
import org.beanmaker.v2.runtime.DbBeanLabelEditor;
import org.beanmaker.v2.runtime.DbBeanLanguage;

import org.beanmaker.v2.util.Dates;
import org.beanmaker.v2.util.Strings;

import org.json.JSONObject;

import rodeo.password.pgencheck.PasswordMaker;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import java.util.function.Function;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static rodeo.password.pgencheck.CharacterGroups.DIGITS;
import static rodeo.password.pgencheck.CharacterGroups.LOWER_CASE;
import static rodeo.password.pgencheck.CharacterGroups.UPPER_CASE;

/**
 * Implements the SQL operations on the label tables, to help the application implement its generated
 * {@code LabelManager} class: reading texts, creating, updating, duplicating and deleting labels, and exporting
 * labels to JavaScript.
 * <p>
 * The label table has the fields {@code id} and {@code name}; the label data table has the fields
 * {@code id_label}, {@code id_language} and {@code data}. Labels created for <i>Label</i> fields get a generated
 * unique name that starts with a prefix ({@code XXX-} by default): these are the <em>auto labels</em>.
 * <p>
 * Texts can contain parameters: {@code #1} to {@code #9} are replaced by positional parameters, and
 * {@code ${name}} by named parameters.
 * @see CascadingLabelHelper
 */
public class LabelHelper {

    private static final String DEFAULT_AUTO_LABEL_NAME_PREFIX = "XXX-";

    private static final Pattern POSITIONAL_PARAMETER = Pattern.compile("#([1-9])");

    private static final PasswordMaker LABEL_CODE_EXTRA_CHARS = PasswordMaker
            .factory()
            .addCharGroup(LOWER_CASE, 1)
            .addCharGroup(UPPER_CASE, 1)
            .addCharGroup(DIGITS, 1)
            .setLength(6)
            .create();

    private final String labelTable;
    private final String labelDataTable;
    private final String labelAutoNamePrefix;

    final String labelDataQuery;
    private final String idFromNameQuery;
    private final String idCheckQuery;
    private final String deleteUpdate;
    private final String autoLabelDeleteUpdate;

    /**
     * Creates a helper whose auto labels start with {@code XXX-}.
     * @param labelTable the name of the label table.
     * @param labelDataTable the name of the label data table.
     */
    public LabelHelper(String labelTable, String labelDataTable) {
        this(labelTable, labelDataTable, DEFAULT_AUTO_LABEL_NAME_PREFIX);
    }

    /**
     * Creates a helper.
     * @param labelTable the name of the label table.
     * @param labelDataTable the name of the label data table.
     * @param labelAutoNamePrefix the prefix of the names of auto labels.
     */
    public LabelHelper(String labelTable, String labelDataTable, String labelAutoNamePrefix) {
        this.labelTable = labelTable;
        this.labelDataTable = labelDataTable;
        this.labelAutoNamePrefix = labelAutoNamePrefix;

        labelDataQuery   = "SELECT `data` FROM " + labelDataTable + " WHERE id_label=? AND id_language=?";
        idFromNameQuery  = "SELECT id FROM " + labelTable + " WHERE `name`=?";
        idCheckQuery     = "SELECT id FROM " + labelTable + " WHERE id=?";
        deleteUpdate     = "DELETE FROM " + labelTable + " WHERE id=?";
        autoLabelDeleteUpdate = "DELETE FROM " + labelTable + " WHERE id=? AND `name` LIKE ?";
    }

    /**
     * Returns the text of a label in a language, with positional parameters replaced.
     * @param dbExecutor the database access or transaction.
     * @param id the ID of the label.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     * @throws NullPointerException if the label has no text in the language.
     * @throws IllegalArgumentException if there are more than 9 parameters.
     */
    public String get(DbExecutor dbExecutor, long id, DbBeanLanguage dbBeanLanguage, Object... parameters) {
        if (parameters == null || parameters.length == 0)
            return get(dbExecutor, id, dbBeanLanguage, Collections.emptyList());

        return get(dbExecutor, id, dbBeanLanguage, Arrays.asList(parameters));
    }

    /**
     * Returns the text of a label in a language, with positional parameters replaced.
     * @param dbExecutor the database access or transaction.
     * @param id the ID of the label.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     * @throws NullPointerException if the label has no text in the language.
     * @throws IllegalArgumentException if there are more than 9 parameters.
     */
    public String get(DbExecutor dbExecutor, long id, DbBeanLanguage dbBeanLanguage, List<Object> parameters) {
        return processParameters(
                processResult(
                        dbExecutor.processQuery(
                                labelDataQuery,
                                setProcessingParameters(id, dbBeanLanguage),
                                getResult()),
                        id,
                        dbBeanLanguage
                ),
                parameters
        );
    }

    /**
     * Replaces positional parameters in a text.
     * @param text the text.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text with the parameters replaced.
     * @throws IllegalArgumentException if there are more than 9 parameters.
     */
    public String processParameters(String text, Object... parameters) {
        if (parameters == null || parameters.length == 0)
            return text;

        return processParameters(text, Arrays.asList(parameters));
    }

    /**
     * Replaces positional parameters in a text: {@code #1} by the first value, {@code #2} by the second, and so on.
     * The values are converted with {@code toString()} and inserted as is: a {@code #1} to {@code #9} inside a value is
     * not replaced. Parameters without a value are left untouched.
     * @param text the text, can be null.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text with the parameters replaced, or null if text is null.
     * @throws IllegalArgumentException if there are more than 9 parameters.
     */
    public String processParameters(String text, List<Object> parameters) {
        if (text == null)
            return null;
        if (parameters.isEmpty())
            return text;

        if (parameters.size() > 9)
            throw new IllegalArgumentException("Too many parameters: " + parameters.size() + ", max = 9.");

        // * Single pass, so that the inserted values are not searched for parameters
        return POSITIONAL_PARAMETER.matcher(text).replaceAll(match -> {
            int index = Integer.parseInt(match.group(1));
            String replacement = index <= parameters.size() ? parameters.get(index - 1).toString() : match.group();
            return Matcher.quoteReplacement(replacement);
        });
    }

    String processResult(String result, long id, DbBeanLanguage dbBeanLanguage) {
        return Objects.requireNonNull(
                result,
                "No data for label #" + id + " & language: " + dbBeanLanguage.getCapIso()
        );
    }

    DbQuerySetup setProcessingParameters(long id, DbBeanLanguage dbBeanLanguage) {
        return stat -> {
            stat.setLong(1, id);
            stat.setLong(2, dbBeanLanguage.getId());
        };
    }

    DbQueryRetrieveData<String> getResult() {
        return rs -> {
            if (rs.next())
                return rs.getString(1);

            return null;
        };
    }

    /**
     * Returns the text of a label in a language, with named parameters replaced.
     * @param dbExecutor the database access or transaction.
     * @param id the ID of the label.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters, by name.
     * @return the text.
     * @throws NullPointerException if the label has no text in the language.
     */
    public String get(DbExecutor dbExecutor, long id, DbBeanLanguage dbBeanLanguage, Map<String, Object> parameters) {
        return processParameters(
                processResult(
                        dbExecutor.processQuery(
                                labelDataQuery,
                                setProcessingParameters(id, dbBeanLanguage),
                                getResult()),
                        id,
                        dbBeanLanguage
                ),
                parameters
        );
    }

    /**
     * Replaces named parameters {@code ${name}} in a text.
     * @param text the text, can be null.
     * @param parameters the values of the parameters, by name.
     * @return the text with the parameters replaced, or null if text is null.
     * @see Strings#replaceWithParameters(String, Map)
     */
    public String processParameters(String text, Map<String, Object> parameters) {
        if (text == null)
            return null;
        if (parameters.isEmpty())
            return text;

        return Strings.replaceWithParameters(text, parameters);
    }

    /**
     * Checks whether a label has a text in a language.
     * @param dbExecutor the database access or transaction.
     * @param id the ID of the label.
     * @param dbBeanLanguage the language.
     * @return true if it has a text.
     */
    public boolean hasDataFor(DbExecutor dbExecutor, long id, DbBeanLanguage dbBeanLanguage) {
        return dbExecutor.processQuery(
                labelDataQuery,
                setProcessingParameters(id, dbBeanLanguage),
                ResultSet::next
        );
    }

    /**
     * Checks whether a label exists.
     * @param dbExecutor the database access or transaction.
     * @param id the ID of the label.
     * @return true if it exists.
     */
    public boolean isIdOK(DbExecutor dbExecutor, long id) {
        return dbExecutor.processQuery(
                idCheckQuery,
                stat -> stat.setLong(1, id),
                ResultSet::next
        );
    }

    /**
     * Checks whether a label with a name exists.
     * @param dbExecutor the database access or transaction.
     * @param name the name of the label.
     * @return true if it exists.
     */
    public boolean isNameOK(DbExecutor dbExecutor, String name) {
        return dbExecutor.processQuery(
                idFromNameQuery,
                stat -> stat.setString(1, name),
                ResultSet::next
        );
    }

    /**
     * Returns the text of a label, identified by its name, in a language, with positional parameters replaced.
     * @param dbExecutor the database access or transaction.
     * @param name the name of the label.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     * @throws IllegalArgumentException if there is no label with this name, or more than 9 parameters.
     * @throws NullPointerException if the label has no text in the language.
     */
    public String get(DbExecutor dbExecutor, String name, DbBeanLanguage dbBeanLanguage, Object... parameters) {
        return get(dbExecutor, getLabelID(dbExecutor, name), dbBeanLanguage, parameters);
    }

    /**
     * Returns the text of a label, identified by its name, in a language, with positional parameters replaced.
     * @param dbExecutor the database access or transaction.
     * @param name the name of the label.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters #1 to #9.
     * @return the text.
     * @throws IllegalArgumentException if there is no label with this name, or more than 9 parameters.
     * @throws NullPointerException if the label has no text in the language.
     */
    public String get(DbExecutor dbExecutor, String name, DbBeanLanguage dbBeanLanguage, List<Object> parameters) {
        return get(dbExecutor, getLabelID(dbExecutor, name), dbBeanLanguage, parameters);
    }

    /**
     * Returns the text of a label, identified by its name, in a language, with named parameters replaced.
     * @param dbExecutor the database access or transaction.
     * @param name the name of the label.
     * @param dbBeanLanguage the language.
     * @param parameters the values of the parameters, by name.
     * @return the text.
     * @throws IllegalArgumentException if there is no label with this name.
     * @throws NullPointerException if the label has no text in the language.
     */
    public String get(DbExecutor dbExecutor, String name, DbBeanLanguage dbBeanLanguage, Map<String, Object> parameters) {
        return get(dbExecutor, getLabelID(dbExecutor, name), dbBeanLanguage, parameters);
    }

    /**
     * Returns the ID of a label.
     * @param dbExecutor the database access or transaction.
     * @param name the name of the label.
     * @return the ID.
     * @throws IllegalArgumentException if there is no label with this name.
     */
    public long getLabelID(DbExecutor dbExecutor, String name) {
        return dbExecutor.processQuery(
                idFromNameQuery,
                stat -> stat.setString(1, name),
                getIdOrThrow(name)
        );
    }

    private DbQueryRetrieveData<Long> getIdOrThrow(String name) {
        return rs -> {
            if (rs.next())
                return rs.getLong(1);

            throw new IllegalArgumentException("No label with name: " + name);
        };
    }

    /**
     * Inserts texts of a label. Texts that already exist are not replaced: use
     * {@link #updateTextValues(DbTransaction, long, Map)} for that.
     * @param transaction the transaction, which is not committed.
     * @param label the label.
     * @param values the texts, by language.
     */
    public void updateValues(DbTransaction transaction, DbBeanLabel label, Map<DbBeanLanguage, String> values) {
        for (var value: values.entrySet())
            transaction.processUpdate(
                    "INSERT INTO " + labelDataTable + " (id_label, id_language, data) VALUES (?, ?, ?)",
                    stat -> {
                        stat.setLong(1, label.getId());
                        stat.setLong(2, value.getKey().getId());
                        stat.setString(3, value.getValue());
                    }
            );
    }

    /**
     * Creates an auto label with its texts.
     * @param transaction the transaction, which is not committed.
     * @param values the texts, by language.
     * @return the ID of the new label.
     */
    public long createLabel(DbTransaction transaction, Map<DbBeanLanguage, String> values) {
        long id = transaction.createRecord(
                "INSERT INTO " + labelTable + " (name) VALUES (?)",
                stat -> stat.setString(1, createUniqueLabelName())
        );
        for (var value: values.entrySet()) {
            transaction.processUpdate(
                    "INSERT INTO " + labelDataTable + " (id_label, id_language, data) VALUES (?, ?, ?)",
                    stat -> {
                        stat.setLong(1, id);
                        stat.setLong(2, value.getKey().getId());
                        stat.setString(3, value.getValue());
                    }
            );
        }
        return id;
    }

    /**
     * Sets the text of a label in one language, updating it if it exists and inserting it otherwise.
     * @param dbExecutor the database access or transaction.
     * @param label the label.
     * @param language the language.
     * @param value the text.
     */
    public void quickUpdate(DbExecutor dbExecutor, DbBeanLabel label, DbBeanLanguage language, String value) {
        int count = dbExecutor.processUpdate(
                "UPDATE " + labelDataTable + " SET data=? WHERE id_label=? AND id_language=?",
                stat -> {
                    stat.setString(1, value);
                    stat.setLong(2, label.getId());
                    stat.setLong(3, language.getId());
                }
        );

        if (count == 0)
            dbExecutor.processUpdate(
                    "INSERT INTO " + labelDataTable + " (id_label, id_language, data) VALUES (?, ?, ?)",
                    stat -> {
                        stat.setLong(1, label.getId());
                        stat.setLong(2, language.getId());
                        stat.setString(3, value);
                    }
            );
    }

    /**
     * Creates an auto label with a text in one language.
     * @param transaction the transaction, which is not committed.
     * @param language the language.
     * @param value the text.
     * @return the ID of the new label.
     */
    public long quickCreate(DbTransaction transaction, DbBeanLanguage language, String value) {
        long id = transaction.createRecord(
                "INSERT INTO " + labelTable + " (name) VALUES (?)",
                stat -> stat.setString(1, createUniqueLabelName())
        );
        transaction.processUpdate(
                "INSERT INTO " + labelDataTable + " (id_label, id_language, data) VALUES (?, ?, ?)",
                stat -> {
                    stat.setLong(1, id);
                    stat.setLong(2, language.getId());
                    stat.setString(3, value);
                }
        );
        return id;
    }

    /**
     * {@return a new auto label name: the prefix, a timestamp and six random characters}
     */
    public String createUniqueLabelName() {
        return labelAutoNamePrefix + Dates.getMeaningfulTimeStamp() + "-" + LABEL_CODE_EXTRA_CHARS.create();
    }

    /**
     * Creates an auto label with the same texts as another label.
     * @param transaction the transaction, which is not committed.
     * @param label the label to copy.
     * @param languages the languages whose texts are copied.
     * @return the ID of the copy.
     */
    public long duplicate(DbTransaction transaction, DbBeanLabel label, List<DbBeanLanguage> languages) {
        return createLabel(transaction, extractContent(label, languages));
    }

    /**
     * Returns the texts of a label.
     * @param label the label.
     * @param languages the languages whose texts are returned.
     * @return the texts, by language, for the languages in which the label has a text.
     */
    public Map<DbBeanLanguage, String> extractContent(DbBeanLabel label, List<DbBeanLanguage> languages) {
        var map = new HashMap<DbBeanLanguage, String>();
        for (var language: languages) {
            if (label.hasDataFor(language))
                map.put(language, label.get(language));
        }
        return map;
    }

    /**
     * Copies the texts of a label from the database into a cache.
     * @param dbExecutor the database access or transaction.
     * @param labelEditor the editor of the label, which must be in the database.
     * @param languages the languages whose texts are copied.
     * @param cache the cache, emptied first.
     * @throws IllegalArgumentException if the label is not in the database.
     */
    public void cacheLabelsFromDB(
            DbExecutor dbExecutor,
            DbBeanLabelEditor labelEditor,
            List<DbBeanLanguage> languages,
            Map<DbBeanLanguage,String> cache)
    {
        if (labelEditor.getId() == 0)
            throw new IllegalArgumentException("Cannot cache labels for a record not yet in the database.");

        cache.clear();

        dbExecutor.processQueries(
                labelDataQuery,
                stat -> {
                    updateCache(stat, labelEditor, languages, cache);
                });
    }

    private void updateCache(
            PreparedStatement stat,
            DbBeanLabelEditor labelEditor,
            List<DbBeanLanguage> languages,
            Map<DbBeanLanguage,String> cache)
            throws SQLException
    {
        stat.setLong(1, labelEditor.getId());
        for (var language: languages) {
            stat.setLong(2, language.getId());
            ResultSet rs = stat.executeQuery();
            if (rs.next())
                cache.put(language, rs.getString(1));
        }
    }

    /**
     * Replaces all the texts of a label.
     * @param transaction the transaction, which is not committed.
     * @param idLabel the ID of the label.
     * @param values the new texts, by language.
     */
    public void updateTextValues(DbTransaction transaction, long idLabel, Map<DbBeanLanguage, String> values) {
        transaction.processUpdate(
                "DELETE FROM " + labelDataTable + " WHERE id_label=?",
                stat -> stat.setLong(1, idLabel)
        );

        if (!values.isEmpty()) {
            transaction.processUpdates(
                    "INSERT INTO " + labelDataTable + " (id_label, id_language, `data`) VALUES (?, ?, ?)",
                    stat -> {
                        stat.setLong(1, idLabel);
                        for (var language : values.keySet()) {
                            stat.setLong(2, language.getId());
                            stat.setString(3, values.get(language));
                            stat.executeUpdate();
                        }
                    }
            );
        }
    }

    private static final String UNIQUE_LABEL_TEST_REQUEST = """
            SELECT %s.id_label FROM %s
            INNER JOIN %s ON %s.id_label=%s.%s
            WHERE id_language=? AND %s.id_label <> ? AND `data`=?""";

    /**
     * Checks whether another record of a table already has a label field with the same text in a language, to
     * validate unique <i>Label</i> fields.
     * @param dbExecutor the database access or transaction.
     * @param table the table.
     * @param field the label field of the table.
     * @param idLabel the ID of the label being checked, which is ignored.
     * @param language the language.
     * @param text the text.
     * @return true if another label of the field has this text.
     */
    public boolean labelExistsInContext(
            DbExecutor dbExecutor,
            String table,
            String field,
            long idLabel,
            DbBeanLanguage language,
            String text)
    {
        return dbExecutor.processQuery(
                UNIQUE_LABEL_TEST_REQUEST.formatted(
                        labelDataTable,
                        table,
                        labelDataTable,
                        labelDataTable,
                        table,
                        field,
                        labelDataTable
                ),
                stat -> {
                    stat.setLong(1, language.getId());
                    stat.setLong(2, idLabel);
                    stat.setString(3, text);
                },
                ResultSet::next
        );
    }

    /**
     * Deletes a label.
     * @param dbExecutor the database access or transaction.
     * @param id the ID of the label.
     */
    public void deleteLabel(DbExecutor dbExecutor, long id) {
        dbExecutor.processUpdate(deleteUpdate, stat -> stat.setLong(1, id));
    }

    /**
     * Deletes a label, only if it is an auto label.
     * @param dbExecutor the database access or transaction.
     * @param id the ID of the label.
     */
    public void deleteAutoLabel(DbExecutor dbExecutor, long id) {
        dbExecutor.processUpdate(
                autoLabelDeleteUpdate,
                stat -> {
                    stat.setLong(1, id);
                    stat.setString(2, labelAutoNamePrefix + "%");
                }
        );
    }

    /**
     * Creates JavaScript code that assigns the texts of labels to a variable: an object whose keys are the label
     * names, and whose values are objects of texts by ISO code. Names and texts are escaped as JavaScript strings
     * (quotes, backslashes, line breaks…), and the code can be included in a {@code <script>} element. They are not
     * escaped for HTML.
     * @param objectName the name of the variable.
     * @param languages the languages.
     * @param labels the labels.
     * @return the JavaScript code.
     * @throws IllegalArgumentException if objectName is null or empty, or if a list is empty.
     */
    public static String getJavascriptLabelMap(
            String objectName,
            List<DbBeanLanguage> languages,
            List<DbBeanLabel> labels)
    {
        if (objectName == null || objectName.isEmpty())
            throw new IllegalArgumentException("Javascript object name cannot be null or empty");
        if (languages.isEmpty())
            throw new IllegalArgumentException("Language list cannot be empty");
        if (labels.isEmpty())
            throw new IllegalArgumentException("Label list cannot be empty");

        var javascript = new StringBuilder();
        javascript.append(objectName).append(" = \n{");

        for (var label: labels) {
            javascript.append("\n    ").append(JSONObject.quote(label.getName())).append(" : {");
            for (var language: languages) {
                javascript.append("\n        ").append(JSONObject.quote(language.getIso())).append(" : ")
                        .append(JSONObject.quote(label.get(language))).append(",");
            }
            javascript.deleteCharAt(javascript.length() - 1);
            javascript.append("\n    },");
        }
        javascript.deleteCharAt(javascript.length() - 1);

        javascript.append("\n};");
        return javascript.toString();
    }

    /**
     * Creates JavaScript code that assigns the texts of labels to a variable.
     * @param objectName the name of the variable.
     * @param languages the languages.
     * @param nameToLabel returns a label from its name.
     * @param labelNames the names of the labels.
     * @return the JavaScript code.
     * @throws IllegalArgumentException if objectName is null or empty, or if a list is empty.
     * @see #getJavascriptLabelMap(String, List, List)
     */
    public static String getJavascriptLabelMap(
            String objectName,
            List<DbBeanLanguage> languages,
            Function<String, DbBeanLabel> nameToLabel,
            List<String> labelNames)
    {
        return getJavascriptLabelMap(objectName, languages, labelNames.stream().map(nameToLabel).toList());
    }

    /**
     * Creates JavaScript code that assigns the texts of labels to a variable.
     * @param objectName the name of the variable.
     * @param languages the languages.
     * @param nameToLabel returns a label from its name.
     * @param labelNames the names of the labels.
     * @return the JavaScript code.
     * @throws IllegalArgumentException if objectName is null or empty, or if a list is empty.
     * @see #getJavascriptLabelMap(String, List, List)
     */
    public static String getJavascriptLabelMap(
            String objectName,
            List<DbBeanLanguage> languages,
            Function<String, DbBeanLabel> nameToLabel,
            String... labelNames)
    {
        return getJavascriptLabelMap(objectName, languages, nameToLabel, Arrays.asList(labelNames));
    }

}
