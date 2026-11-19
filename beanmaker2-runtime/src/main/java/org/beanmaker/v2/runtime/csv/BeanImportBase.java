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

public abstract class BeanImportBase implements DbBeanCsvImport {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final DataFile dataFile;
    private final DataEntries dataEntries;
    private final Map<String, String> fieldToHeaderMap;
    private final DbBeanEditor editor;
    private final Map<String, Boolean> booleanMappings;

    private boolean booleanLenientParsing = false;

    private DbTransaction dbTransaction;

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

    protected DataFile getDataFile() {
        return dataFile;
    }

    protected DataEntries getDataEntries() {
        return dataEntries;
    }

    protected Map<String, String> getFieldToHeaderMap() {
        return fieldToHeaderMap;
    }

    protected DbBeanEditor getEditor() {
        return editor;
    }

    protected DbTransaction getDbTransaction() {
        return dbTransaction;
    }

    protected Map<String, Boolean> getBooleanMappings() {
        return booleanMappings;
    }

    public boolean isBooleanParsingLenient() {
        return booleanLenientParsing;
    }

    public void setBooleanLenientParsing(boolean booleanLenientParsing) {
        this.booleanLenientParsing = booleanLenientParsing;
    }

    @Override
    public void importData(DbTransaction dbTransaction) {
        importData(dbTransaction, DataValidator.ALWAYS_TRUST);
    }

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

    protected void setupEditor(DataEntry dataEntry) {
        long id = retrieveId(dataEntry);
        if (id == 0)
            editor.fullReset();
        else
            editor.setId(id, dbTransaction);
    }

    protected long retrieveId(DataEntry dataEntry) {
        return dataEntry.getBeanId("id");
    }

    protected abstract void setFields(DataEntry dataEntry);

    protected void executeExtraUpdateActions(long id, DataEntry dataEntry, DbTransaction transaction) { }

    protected String getStringValue(DataEntry dataEntry, String field) {
        return dataEntry.getStringValue(fieldToHeaderMap.get(field));
    }

    protected long getIdBean(DataEntry dataEntry, String field) {
        return dataEntry.getBeanId(fieldToHeaderMap.get(field));
    }

    protected Long getLongValue(DataEntry dataEntry, String field) {
        return dataEntry.getLongValue(fieldToHeaderMap.get(field));
    }

    protected Boolean getBooleanValue(DataEntry dataEntry, String field) {
        return dataEntry.getBooleanValue(fieldToHeaderMap.get(field), booleanMappings, booleanLenientParsing);
    }

    protected Integer getIntegerValue(DataEntry dataEntry, String field) {
        return dataEntry.getIntegerValue(fieldToHeaderMap.get(field));
    }

    protected DecimalValue getDecimalValue(DataEntry dataEntry, String field, DecimalValueParser parser) {
        return dataEntry.getDecimalValue(fieldToHeaderMap.get(field), parser);
    }

    protected Date getDateValue(DataEntry dataEntry, String field) {
        return dataEntry.getDateValue(fieldToHeaderMap.get(field));
    }

    protected Time getTimeValue(DataEntry dataEntry, String field) {
        return dataEntry.getTimeValue(fieldToHeaderMap.get(field));
    }

    protected Timestamp getTimestampValue(DataEntry dataEntry, String field) {
        return dataEntry.getTimestampValue(fieldToHeaderMap.get(field));
    }

}
