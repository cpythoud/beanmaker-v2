package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.runtime.dbutil.Transactions;

import java.util.Collections;
import java.util.List;

/**
 * The base class of all editors: implements the editing lifecycle once for all generated {@code BeanEditorBase}
 * classes.
 * <p>
 * Most operations exist in two versions. The version without a {@link DbTransaction} argument is final; it runs
 * the operation in a transaction of its own (writes) or without a transaction (reads). The version with a
 * transaction runs inside the caller's transaction and never commits it; a {@code null} transaction means "no
 * transaction" where reading is concerned.
 * <p>
 * Programmers customize an editor by overriding the empty hook methods in the generated {@code BeanEditor} class:
 * {@link #preCreateExtraDbActions(DbTransaction)}, {@link #createExtraDbActions(DbTransaction, long)},
 * {@link #preUpdateExtraDbActions(DbTransaction)}, {@link #updateExtraDbActions(DbTransaction)},
 * {@link #preDeleteExtraDbActions(DbTransaction)}, {@link #deleteExtraDbActions(DbTransaction)} and
 * {@link #extraDuplicatingActions(DbTransaction, BeanDuplicator, DbBeanEditorInterface)}. They all run in the
 * transaction of the operation.
 */
public abstract class DbBeanEditor implements DbBeanEditorInterface {

    /**
     * The parameters of the bean.
     */
    protected final DbBeanParameters dbBeanParameters;
    /**
     * The localization of the bean, which resolves labels and collects the error and warning messages.
     */
    protected final DbBeanLocalization dbBeanLocalization;

    /**
     * The ID of the bean, 0 for a new bean.
     */
    protected long id = 0;

    /**
     * Creates an editor for a new bean.
     * @param parameters the parameters of the bean.
     */
    protected DbBeanEditor(DbBeanParameters parameters) {
        dbBeanParameters = parameters;
        dbBeanLocalization = parameters.getLocalization();
    }

    /**
     * {@inheritDoc}
     */
    public final void setId(long id) {
        setId(id, null);
    }

    /**
     * {@inheritDoc}
     */
    public abstract void setId(long id,  DbTransaction transaction);

    /**
     * Loads the data of an existing bean into the editor.
     * @param idOrSid the ID or the SID of the bean.
     */
    public void setIdOrSid(String idOrSid) {
        setIdOrSid(idOrSid, null);
    }

    /**
     * Loads the data of an existing bean into the editor, inside a transaction.
     * @param idOrSid the ID or the SID of the bean.
     * @param transaction the transaction used to read the bean.
     */
    public abstract void setIdOrSid(String idOrSid,  DbTransaction transaction);

    /**
     * {@inheritDoc}
     */
    public void resetId() {
        id = 0;
    }

    /**
     * Reloads the data of the bean from the database, discarding the changes made in the editor.
     * @throws IllegalArgumentException if the bean is new (its ID is 0).
     */
    protected void refreshFromDataBase() {
        if (id == 0)
            throw new IllegalArgumentException("Cannot refresh bean not yet committed to database");

        setId(id);
    }

    /**
     * {@return the ID of the bean, 0 for a new bean}
     */
    public long getId() {
        return id;
    }

    /**
     * {@inheritDoc}
     * @see org.beanmaker.v2.runtime.dbutil.Transactions#wrap(java.util.function.Consumer, DbTransaction)
     */
    public final void updateDB() {
        Transactions.wrap(
                this::updateDB,
                createDBTransaction()
        );
    }

    /**
     * {@inheritDoc}
     * @throws IllegalStateException if the ID is negative.
     */
    public long updateDB(DbTransaction transaction) {
        preUpdateConversions(transaction);

        if (id == 0) {
            initBeanVersioning();
            id = createRecord(transaction);
            return id;
        }

        if (id > 0) {
            updateRecord(transaction);
            return id;
        }

        throw new IllegalStateException("id < 0");
    }

    /**
     * Initializes the versioning fields of a new bean, just before its record is created. Does nothing by default;
     * overridden in versioned beans.
     */
    protected void initBeanVersioning() { }

    /**
     * Inserts the record of a new bean. Implemented by generated code.
     * @param transaction the transaction to use.
     * @return the ID of the new record.
     */
    protected abstract long createRecord(DbTransaction transaction);

    /**
     * Updates the record of an existing bean. Implemented by generated code.
     * @param transaction the transaction to use.
     */
    protected abstract void updateRecord(DbTransaction transaction);

    /**
     * {@inheritDoc}
     */
    public final void preUpdateConversions() {
        preUpdateConversions(null);
    }

    /**
     * Validates the data before it is written to the database. Generated code overrides this function to also convert
     * the string versions of the fields into their typed values.
     * @param transaction the transaction used by the validation, can be null.
     * @throws IllegalArgumentException if the data is not valid; the message lists the errors.
     */
    protected void preUpdateConversions(DbTransaction transaction) {
        if (!isDataOK(transaction))
            throw new IllegalArgumentException(ErrorMessage.toStrings(getErrorMessages()));
    }

    /**
     * {@inheritDoc}
     */
    public final boolean isDataOK() {
        return isDataOK(null);
    }

    /**
     * Validates the data: every field, then, if all fields are valid, the global validation functions. Implemented by
     * generated code.
     * @param transaction the transaction used by the validation, can be null.
     * @return true if the data can be written to the database.
     * @see FieldValidator
     * @see GlobalValidator
     */
    protected abstract boolean isDataOK(DbTransaction transaction);

    /**
     * Returns the validation functions that involve more than one field. Override this function to add such rules.
     * @return the global validation functions, an empty list by default.
     */
    protected List<FieldValidationFunction> getDbBeanGlobalValidationFunctions() {
        return Collections.emptyList();
    }

    /**
     * {@inheritDoc}
     */
    public List<ErrorMessage> getErrorMessages() {
        return dbBeanLocalization.getErrorMessages();
    }

    /**
     * {@return the warning messages produced by the last validation}
     */
    public List<WarningMessage> getWarningMessages() {
        return dbBeanLocalization.getWarningMessages();
    }

    /**
     * {@inheritDoc}
     */
    public final void reset() {
        reset(null);
    }

    /**
     * {@inheritDoc}
     */
    public abstract void reset(DbTransaction transaction);

    /**
     * {@inheritDoc}
     */
    public void fullReset() {
        reset();
        id = 0;
    }

    /**
     * {@inheritDoc}
     * <p>
     * After the deletion, the editor is reset ({@link #fullReset()}). If an exception is thrown, the transaction is
     * rolled back and the editor is not reset.
     */
    public final void delete() {
        Transactions.wrap(
                this::delete,
                createDBTransaction()
        );
        fullReset();
    }

    /**
     * Deletes the bean inside the caller's transaction, which is not committed. Runs, in order:
     * {@link #checkReferenced(DbTransaction)}, {@link #checkVersionedBean()},
     * {@link #preDeleteExtraDbActions(DbTransaction)}, the deletion of the record,
     * {@link #deleteLabels(DbTransaction)} and {@link #deleteExtraDbActions(DbTransaction)}. The editor is not reset.
     * @param transaction the transaction to use.
     * @throws IllegalStateException if the bean is referenced, or if it is a versioned bean that is not the latest
     *                               version.
     */
    public void delete(DbTransaction transaction) {
        checkReferenced(transaction);
        checkVersionedBean();
        preDeleteExtraDbActions(transaction);
        transaction.processUpdate(
                "DELETE FROM " + dbBeanParameters.getDatabaseTableName() + " WHERE id=?",
                stat -> stat.setLong(1, id)
        );
        deleteLabels(transaction);
        deleteExtraDbActions(transaction);
    }

    /**
     * Checks that the bean is not referenced by other data, as described by
     * {@link DbBeanParameters#getDatabaseReferences()}.
     * @param transaction the transaction to use.
     * @throws IllegalStateException if the bean is referenced.
     */
    protected void checkReferenced(DbTransaction transaction) {
        if (dbBeanParameters.isReferenced(this, transaction))
            throw new IllegalStateException("Bean cannot be deleted because it is referenced in other data sets");
    }

    /**
     * Checks that a versioned bean is its latest version; does nothing for other beans.
     * @throws IllegalStateException if the bean is versioned and is not the latest version.
     */
    protected void checkVersionedBean() {
        if (this instanceof VersionedBean versionedBean && !versionedBean.isLatestVersionedBean())
            throw new IllegalStateException("Only latest version of versioned bean can be deleted");
    }

    /**
     * Hook called before the record is deleted. Does nothing by default.
     * @param transaction the transaction of the deletion.
     */
    protected void preDeleteExtraDbActions(DbTransaction transaction) { }

    /**
     * Deletes the labels of the label fields of the bean, after its record is deleted. Does nothing by default;
     * overridden by generated code when the bean has label fields.
     * @param transaction the transaction of the deletion.
     */
    protected void deleteLabels(DbTransaction transaction) { }

    /**
     * Hook called after the record and its labels are deleted. Does nothing by default.
     * @param transaction the transaction of the deletion.
     */
    protected void deleteExtraDbActions(DbTransaction transaction) { }

    /**
     * Hook called before the record of a new bean is inserted. Does nothing by default.
     * @param transaction the transaction of the creation.
     */
    protected void preCreateExtraDbActions(DbTransaction transaction) { }

    /**
     * Hook called after the record of a new bean is inserted. Does nothing by default.
     * @param transaction the transaction of the creation.
     * @param id the ID of the new record.
     */
    protected void createExtraDbActions(DbTransaction transaction, long id) { }

    /**
     * Hook called before the record of an existing bean is updated. Does nothing by default.
     * @param transaction the transaction of the update.
     */
    protected void preUpdateExtraDbActions(DbTransaction transaction) { }

    /**
     * Hook called after the record of an existing bean is updated. Does nothing by default.
     * @param transaction the transaction of the update.
     */
    protected void updateExtraDbActions(DbTransaction transaction) { }

    /**
     * {@inheritDoc}
     */
    public void setCurrentDbBeanLanguage(DbBeanLanguage language) {
        dbBeanLocalization.setLanguage(language);
    }

    /**
     * {@return a new transaction on the database of the bean}
     */
    protected abstract DbTransaction createDBTransaction();

    /**
     * Hook called when the bean is duplicated, after the fields have been copied into the new editor. Override it to
     * duplicate referenced beans, for example with {@link BeanDuplicator#duplicateBean(DbBeanEditorInterface)}. If
     * this function saves the new editor, {@link VersionedBeanEditor#initializeNewVersion} does not save it again.
     * Does nothing by default.
     * @param transaction the transaction of the duplication.
     * @param duplicator the duplicator used for the fields.
     * @param editor the new editor.
     */
    protected void extraDuplicatingActions(
            DbTransaction transaction,
            BeanDuplicator duplicator,
            DbBeanEditorInterface editor
    ) { }

    /**
     * {@return a new SID for a new bean}
     * @see SidManager#createSid()
     */
    protected String createSid() {
        return SidManager.createSid();
    }

}
