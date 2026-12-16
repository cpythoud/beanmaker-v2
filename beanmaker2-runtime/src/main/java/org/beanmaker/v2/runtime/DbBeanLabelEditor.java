package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

/**
 * A label being edited. New texts are kept in a memory cache ({@link #updateLater(DbBeanLanguage, String)}) and
 * written to the database when the label is saved, usually in the transaction that saves the bean that owns it.
 * The application provides the implementation, through its generated {@code LabelManager} class.
 */
public interface DbBeanLabelEditor extends DbBeanLabel {

    /**
     * Loads a label from the database.
     * @param id the ID of the label.
     */
    void setId(long id);
    /**
     * Loads a label from the database, inside a transaction.
     * @param id the ID of the label.
     * @param transaction the transaction.
     */
    void setId(long id, DbTransaction transaction);

    /**
     * Copies the texts of the label from the database into the cache.
     */
    void cacheLabelsFromDB();
    /**
     * Copies the texts of the label from the database into the cache, inside a transaction.
     * @param transaction the transaction.
     */
    void cacheLabelsFromDB(DbTransaction transaction);
    /**
     * Empties the cache of texts.
     */
    void clearCache();
    /**
     * {@return true if the cache contains texts}
     */
    boolean cachedValuesExist();

    /**
     * Sets the text of the label in a language, in the cache only.
     * @param dbBeanLanguage the language.
     * @param text the text.
     */
    void updateLater(DbBeanLanguage dbBeanLanguage, String text);

    /**
     * Saves the label and its cached texts, creating the label if it does not exist yet.
     * @param transaction the transaction, which is not committed.
     * @return the ID of the label.
     */
    long updateDB(DbTransaction transaction);
    /**
     * Writes the cached texts of an existing label to the database, replacing its texts.
     * @param transaction the transaction, which is not committed.
     */
    void commitTextsToDatabase(DbTransaction transaction);

    /**
     * Clears the cached texts, but keeps the ID of the label.
     */
    void reset();
    /**
     * Clears the cached texts and sets the ID of the label to 0.
     */
    void fullReset();

    /**
     * {@return a new label editor, not in the database, with the same texts}
     */
    DbBeanLabelEditor duplicateContent();
    /**
     * Checks whether the label has the same texts as another label.
     * @param label the other label.
     * @return true if the texts are identical.
     */
    boolean isContentIdenticalTo(DbBeanLabel label);

}
