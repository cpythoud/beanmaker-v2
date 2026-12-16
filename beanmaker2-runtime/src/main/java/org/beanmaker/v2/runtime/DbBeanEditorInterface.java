package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

import java.util.List;

/**
 * Implemented by every editor, through {@link DbBeanEditor}.
 * <p>
 * An editor holds the mutable data of a bean, validates it and writes it to the database. An ID of 0 means that the
 * editor holds a new bean, that will be created by the next call to {@link #updateDB()}.
 */
public interface DbBeanEditorInterface extends CodeBasedReference {

    /**
     * Loads the data of an existing bean into the editor.
     * @param id the ID of the bean.
     */
    void setId(long id);
    /**
     * Loads the data of an existing bean into the editor, inside a transaction.
     * @param id the ID of the bean.
     * @param transaction the transaction used to read the bean.
     */
    void setId(long id,  DbTransaction transaction);
    /**
     * Sets the ID to 0, without changing the other fields, so that the next update creates a new record.
     */
    void resetId();

    /**
     * Validates the data, then creates the record if the ID is 0 or updates it otherwise, in a transaction of its own,
     * which is committed.
     * @throws IllegalArgumentException if the data is not valid; the message lists the errors.
     */
    void updateDB();
    /**
     * Validates the data, then creates the record if the ID is 0 or updates it otherwise, inside the caller's
     * transaction, which is not committed.
     * @param transaction the transaction to use.
     * @return the ID of the bean.
     * @throws IllegalArgumentException if the data is not valid; the message lists the errors.
     */
    long updateDB(DbTransaction transaction);

    /**
     * Validates the data and converts the string versions of the fields (as set by HTML forms) into their typed values.
     * Called by {@link #updateDB(DbTransaction)} before the data is written to the database.
     * @throws IllegalArgumentException if the data is not valid; the message lists the errors.
     */
    void preUpdateConversions();
    /**
     * Validates the data. The error messages are then available from {@link #getErrorMessages()}.
     * @return true if the data can be written to the database.
     */
    boolean isDataOK();
    /**
     * {@return the error messages produced by the last validation}
     */
    List<ErrorMessage> getErrorMessages();

    /**
     * Clears all the fields, except the ID.
     */
    void reset();
    /**
     * Clears all the fields, except the ID, inside a transaction (needed to reset label fields).
     * @param transaction the transaction to use.
     */
    void reset(DbTransaction transaction);
    /**
     * Clears all the fields and sets the ID to 0.
     */
    void fullReset();

    /**
     * Deletes the bean from the database, in a transaction of its own, after checking that it is not referenced
     * elsewhere.
     * @throws IllegalStateException if the bean is referenced, or if it is a versioned bean that is not the latest
     *                               version.
     */
    void delete();

    /**
     * Sets the language used for labels and error messages.
     * @param language the current language.
     */
    void setCurrentDbBeanLanguage(DbBeanLanguage language);

    /**
     * Sets the code of the bean.
     * @param code the code.
     * @throws UnsupportedOperationException if the bean has no code field, which is the default.
     */
    default void setCode(String code) {
        throw new UnsupportedOperationException("bean doesn't contain a code field");
    }

    /**
     * Creates a new editor holding a copy of the data of this editor, with an ID of 0.
     * @param transaction the transaction used to duplicate labels and files.
     * @return the new editor.
     * @see BeanDuplicator
     */
    DbBeanEditorInterface duplicate(DbTransaction transaction);

}
