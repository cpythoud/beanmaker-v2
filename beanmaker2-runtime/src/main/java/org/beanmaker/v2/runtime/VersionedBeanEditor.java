package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.runtime.dbutil.Transactions;

/**
 * Implemented by the editors of versioned beans.
 * @see VersionedBean
 */
public interface VersionedBeanEditor extends VersionedBean {

    /**
     * Creates a new editor holding a copy of the data of this editor, with an ID of 0.
     * @param transaction the transaction used to duplicate labels, files and referenced beans.
     * @return the new editor.
     */
    DbBeanEditorInterface duplicate(DbTransaction transaction);

    /**
     * Creates and saves a new version of the bean, in a transaction of its own.
     * @return the editor of the new version.
     */
    VersionedBeanEditor newVersionedEditor();

    /**
     * Creates and saves a new version of the bean, inside the caller's transaction, which is not committed.
     * @param transaction the transaction to use.
     * @return the editor of the new version.
     */
    VersionedBeanEditor newVersionedEditor(DbTransaction transaction);

    /**
     * Creates a new version of a bean in a transaction and commits the transaction.
     * @param editor the editor of the current version.
     * @param dbTransaction the transaction to use; committed on success, rolled back if an exception is thrown.
     * @return the editor of the new version.
     * @see org.beanmaker.v2.runtime.dbutil.Transactions#wrap(java.util.function.Consumer, DbTransaction)
     */
    static VersionedBeanEditor commitNewVersion(VersionedBeanEditor editor, DbTransaction dbTransaction) {
        VersionedBeanEditor[] newEditor = { null };
        Transactions.wrap(transaction -> {
            newEditor[0] = editor.newVersionedEditor(transaction);
        }, dbTransaction);
        return newEditor[0];
    }

    /**
     * Duplicates an editor and saves the copy, unless it has already been saved during the duplication (typically
     * in {@code extraDuplicatingActions()}).
     * @param editor the editor of the current version.
     * @param transaction the transaction to use; it is not committed.
     * @return the editor of the new version.
     */
    static VersionedBeanEditor initializeNewVersion(VersionedBeanEditor editor, DbTransaction transaction) {
        var newEditor = editor.duplicate(transaction);
        // * if id != 0, updateDB() has already been called (typically in extraDuplicatingActions())
        if (newEditor.getId() == 0)
            newEditor.updateDB(transaction);
        return (VersionedBeanEditor) newEditor;
    }

}
