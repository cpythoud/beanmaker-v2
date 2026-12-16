package org.beanmaker.v2.runtime.csv;

import org.beanmaker.v2.database.sql.DbTransaction;

/**
 * Imports the records of a CSV file into the table of a bean. Implemented by the generated
 * {@code BeanCsvImportBase} classes, through {@link BeanImportBase}.
 */
public interface DbBeanCsvImport {

    /**
     * Imports all the records, without validation.
     * @param dbTransaction the transaction, committed at the end, or rolled back if an exception occurs.
     */
    void importData(DbTransaction dbTransaction);

    /**
     * Imports the records accepted by a validator.
     * @param dbTransaction the transaction, committed at the end, or rolled back if an exception occurs.
     * @param validator decides, record by record, whether it is saved.
     */
    void importData(DbTransaction dbTransaction, DataValidator validator);

}
