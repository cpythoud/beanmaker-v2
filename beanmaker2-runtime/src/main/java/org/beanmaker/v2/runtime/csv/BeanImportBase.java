package org.beanmaker.v2.runtime.csv;

import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.runtime.DbBeanEditor;
import org.beanmaker.v2.runtime.dbutil.Transactions;

import org.beanmaker.v2.util.DecimalValue;
import org.beanmaker.v2.util.DecimalValueParser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

import java.util.HashMap;
import java.util.Map;

/**
 * The base class of the generated CSV import classes. The file is parsed when the object is created; each record
 * is then loaded into a single editor of the bean (a new bean if its {@code id} column is empty, an existing one
 * otherwise), filled by {@link #setFields(DataEntry)}, and saved if the validator accepts it.
 * <p>
 * By default, the column of each field has the name of the field; subclasses can change the mapping in
 * {@link #getFieldToHeaderMap()}. A missing column is always an error, including the {@code id} column.
 */
public abstract class BeanImportBase implements DbBeanCsvImport {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final DataFile dataFile;
    private final DataEntries dataEntries;
    private final Map<String, String> fieldToHeaderMap;
    private final DbBeanEditor editor;
    private final Map<String, Boolean> booleanMappings;

    private boolean booleanLenientParsing = false;

    private DbTransaction dbTransaction;

    /**
     * Parses a CSV file and prepares the import.
     * @param dataFile the file.
     * @param editorClass the class of the editor of the bean, which must have a public no-argument constructor.
     * @param fields the names of the fields, which are also the default column names.
     * @throws RuntimeException if the file cannot be parsed or the editor cannot be created.
     */
    public BeanImportBase(DataFile dataFile, Class<?> editorClass, String... fields) {
        this.dataFile = dataFile;
        dataEntries = dataFile.parseFile();
        fieldToHeaderMap = createDefaultFieldToHeaderMap(fields);
        editor = createEditor(editorClass);
        booleanMappings = DataValidator.getDefaultBooleanValues();
    }

    private Map<String, String> createDefaultFieldToHeaderMap(String... fields) {
        var map = new HashMap<String, String>();
        for (String field: fields)
            map.put(field, field);
        return map;
    }

    private DbBeanEditor createEditor(Class<?> editorClass) {
        DbBeanEditor editor;
        try {
            var constructor = editorClass.getConstructor();
            editor = (DbBeanEditor) constructor.newInstance();
            logger.trace("Created editor for database operations");
        } catch (InvocationTargetException | NoSuchMethodException | InstantiationException | IllegalAccessException e) {
            logger.error("Failed to create editor", e);
            throw new RuntimeException(e);
        }
        return editor;
    }

    /**
     * {@return the CSV file}
     */
    protected DataFile getDataFile() {
        return dataFile;
    }

    /**
     * {@return the records of the file}
     */
    protected DataEntries getDataEntries() {
        return dataEntries;
    }

    /**
     * {@return the mapping of field names to column names, which can be modified}
     */
    protected Map<String, String> getFieldToHeaderMap() {
        return fieldToHeaderMap;
    }

    /**
     * {@return the editor used to save the records}
     */
    protected DbBeanEditor getEditor() {
        return editor;
    }

    /**
     * {@return the transaction of the current import, or null before the first import}
     */
    protected DbTransaction getDbTransaction() {
        return dbTransaction;
    }

    /**
     * {@return the mapping of texts to boolean values, which can be modified; see
     * DataValidator.getDefaultBooleanValues()}
     */
    protected Map<String, Boolean> getBooleanMappings() {
        return booleanMappings;
    }

    /**
     * {@return true if texts that are not in the boolean mappings are read as false instead of causing an error}
     */
    public boolean isBooleanParsingLenient() {
        return booleanLenientParsing;
    }

    /**
     * Sets whether texts that are not in the boolean mappings are read as false instead of causing an error.
     * @param booleanLenientParsing true for lenient parsing; false by default.
     */
    public void setBooleanLenientParsing(boolean booleanLenientParsing) {
        this.booleanLenientParsing = booleanLenientParsing;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void importData(DbTransaction dbTransaction) {
        importData(dbTransaction, DataValidator.ALWAYS_TRUST);
    }

    /**
     * {@inheritDoc}
     * <p>
     * For each record: {@link #setupEditor(DataEntry)}, {@link #setFields(DataEntry)}, then, if the validator accepts
     * the record, the bean is saved and {@link #executeExtraUpdateActions(long, DataEntry, DbTransaction)} is called.
     * The line number of a record that causes an exception is logged.
     */
    @Override
    public void importData(DbTransaction dbTransaction, DataValidator validator) {
        this.dbTransaction = dbTransaction;
        Transactions.wrap(
                transaction -> {
                    for (var dataEntry: dataEntries) {
                        logger.trace("Recording data at line: {}", dataEntry.getLineNumber());
                        try {
                            setupEditor(dataEntry);
                            setFields(dataEntry);
                            if (validator.validate(editor, dataEntry)) {
                                long id = editor.updateDB(transaction);
                                executeExtraUpdateActions(id, dataEntry, transaction);
                            }
                        } catch (Exception ex) {
                            logger.error("Exception thrown at line: {}", dataEntry.getLineNumber());
                            throw ex;
                        }
                    }
                },
                dbTransaction
        );
    }

    /**
     * Prepares the editor for a record: resets it for a new bean, or loads the existing bean.
     * @param dataEntry the record.
     */
    protected void setupEditor(DataEntry dataEntry) {
        long id = retrieveId(dataEntry);
        if (id == 0)
            editor.fullReset();
        else
            editor.setId(id, dbTransaction);
    }

    /**
     * Returns the ID of the bean of a record, read from the column of the {@code id} field. Can be overridden to find
     * the bean in another way, or to always return 0 if the file has no such column and only contains new beans.
     * @param dataEntry the record.
     * @return the ID, or 0 for a new bean, if the text is empty.
     * @throws IllegalArgumentException if the column does not exist or the value is not a number.
     */
    protected long retrieveId(DataEntry dataEntry) {
        return getIdBean(dataEntry, "id");
    }

    /**
     * Copies the values of a record into the editor. Implemented by generated code.
     * @param dataEntry the record.
     */
    protected abstract void setFields(DataEntry dataEntry);

    /**
     * Hook called after a record is saved. Does nothing by default.
     * @param id the ID of the saved bean.
     * @param dataEntry the record.
     * @param transaction the transaction.
     */
    protected void executeExtraUpdateActions(long id, DataEntry dataEntry, DbTransaction transaction) { }

    /**
     * Returns the text of a field in a record.
     * @param dataEntry the record.
     * @param field the name of the field.
     * @return the text, or null if it is empty.
     * @throws IllegalArgumentException if the column of the field does not exist.
     */
    protected String getStringValue(DataEntry dataEntry, String field) {
        return dataEntry.getStringValue(fieldToHeaderMap.get(field));
    }

    /**
     * Returns the ID in a field of a record that identifies or references a bean, a label or a file.
     * @param dataEntry the record.
     * @param field the name of the field.
     * @return the ID, or 0 if the text is empty.
     * @throws IllegalArgumentException if the column does not exist or the value is not a number.
     */
    protected long getIdBean(DataEntry dataEntry, String field) {
        return dataEntry.getBeanId(fieldToHeaderMap.get(field));
    }

    /**
     * Returns the item order in a field of a record.
     * @param dataEntry the record.
     * @param field the name of the field.
     * @return the item order, or 0 if the text is empty. Generated code does not set the item order in that case.
     * @throws IllegalArgumentException if the column does not exist or the value is not a number.
     */
    protected long getItemOrder(DataEntry dataEntry, String field) {
        return dataEntry.getItemOrder(fieldToHeaderMap.get(field));
    }

    /**
     * Returns the value of a field of a record as a Long. Meant for actual integer values: use
     * {@link #getIdBean(DataEntry, String)} for the IDs of beans, labels and files, and
     * {@link #getItemOrder(DataEntry, String)} for item orders.
     * @param dataEntry the record.
     * @param field the name of the field.
     * @return the value, or null if the text is empty.
     * @throws IllegalArgumentException if the column does not exist or the value is not a number.
     */
    protected Long getLongValue(DataEntry dataEntry, String field) {
        return dataEntry.getLongValue(fieldToHeaderMap.get(field));
    }

    /**
     * Returns the value of a field of a record as a Boolean, using the boolean mappings.
     * @param dataEntry the record.
     * @param field the name of the field.
     * @return the value, or null if the text is empty.
     * @throws IllegalArgumentException if the column does not exist, or if the text is not in the mappings and the
     *         parsing is not lenient.
     */
    protected Boolean getBooleanValue(DataEntry dataEntry, String field) {
        return dataEntry.getBooleanValue(fieldToHeaderMap.get(field), booleanMappings, booleanLenientParsing);
    }

    /**
     * Returns the value of a field of a record as an Integer.
     * @param dataEntry the record.
     * @param field the name of the field.
     * @return the value, or null if the text is empty.
     * @throws IllegalArgumentException if the column does not exist or the value is not a number.
     */
    protected Integer getIntegerValue(DataEntry dataEntry, String field) {
        return dataEntry.getIntegerValue(fieldToHeaderMap.get(field));
    }

    /**
     * Returns the value of a field of a record as a decimal value.
     * @param dataEntry the record.
     * @param field the name of the field.
     * @param parser parses the text.
     * @return the value, or null if the text is empty.
     * @throws IllegalArgumentException if the column does not exist or the value cannot be parsed.
     */
    protected DecimalValue getDecimalValue(DataEntry dataEntry, String field, DecimalValueParser parser) {
        return dataEntry.getDecimalValue(fieldToHeaderMap.get(field), parser);
    }

    /**
     * Returns the value of a field of a record as a date. Not implemented yet.
     * @param dataEntry the record.
     * @param field the name of the field.
     * @return never returns.
     * @throws UnsupportedOperationException always.
     */
    protected Date getDateValue(DataEntry dataEntry, String field) {
        return dataEntry.getDateValue(fieldToHeaderMap.get(field));
    }

    /**
     * Returns the value of a field of a record as a time. Not implemented yet.
     * @param dataEntry the record.
     * @param field the name of the field.
     * @return never returns.
     * @throws UnsupportedOperationException always.
     */
    protected Time getTimeValue(DataEntry dataEntry, String field) {
        return dataEntry.getTimeValue(fieldToHeaderMap.get(field));
    }

    /**
     * Returns the value of a field of a record as a timestamp. Not implemented yet.
     * @param dataEntry the record.
     * @param field the name of the field.
     * @return never returns.
     * @throws UnsupportedOperationException always.
     */
    protected Timestamp getTimestampValue(DataEntry dataEntry, String field) {
        return dataEntry.getTimestampValue(fieldToHeaderMap.get(field));
    }

}
