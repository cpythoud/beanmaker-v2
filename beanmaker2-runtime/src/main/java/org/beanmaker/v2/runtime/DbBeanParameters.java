package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbExecutor;
import org.beanmaker.v2.database.sql.DbTransaction;

import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The metadata of a bean, as needed by the runtime: table, fields, localization, ordering, references, SIDs and
 * versioning.
 * <p>
 * Each bean has a {@code BeanParameters} singleton that implements this interface. Its generated superinterface,
 * {@code BeanParametersBase}, provides default methods that return the values deduced from the table. The programmer
 * customizes the behavior of the bean by overriding them in {@code BeanParameters}.
 */
public interface DbBeanParameters {

    /**
     * {@return a new localization object for the bean, in the default language}
     */
    DbBeanLocalization getLocalization();

    /**
     * Creates a new localization object for the bean.
     * @param language the language of the labels and messages.
     * @return the localization object.
     */
    DbBeanLocalization getLocalization(DbBeanLanguage language);

    /**
     * Returns the object that manages the {@code item_order} field of the bean.
     * @return the item order manager.
     * @throws UnsupportedOperationException if the bean has no {@code item_order} field, which is the default.
     */
    default ItemOrderManager getItemOrderManager() {
        throw new UnsupportedOperationException();
    }

    /**
     * {@return the name of the table of the bean}
     */
    String getDatabaseTableName();

    /**
     * {@return the fields of the table, separated by commas, in the order used by all SELECT statements}
     */
    String getDatabaseFieldList();

    /**
     * {@return the fields of the table, in the order used by all SELECT statements}
     */
    List<String> getDatabaseFields();

    /**
     * Returns the name of the database view that contains the latest version of each bean, {@code versioned_<table>}
     * by default in generated code.
     * @return the name of the view.
     * @throws UnsupportedOperationException if the bean is not versioned, which is the default.
     */
    default String getVersionedDatabaseViewName() {
        throw new UnsupportedOperationException("Not a versioned bean");
    }

    /**
     * Returns the fields of the versioning view, separated by commas.
     * @return the fields of the view.
     * @throws UnsupportedOperationException if the bean is not versioned, which is the default.
     */
    default String getVersionedDatabaseFieldList() {
        throw new UnsupportedOperationException("Not a versioned bean");
    }

    /**
     * Returns the fields of the versioning view.
     * @return the fields of the view.
     * @throws UnsupportedOperationException if the bean is not versioned, which is the default.
     */
    default List<String> getVersionedDatabaseFields() {
        throw new UnsupportedOperationException("Not a versioned bean");
    }

    /**
     * {@return the fields that make up the name of a bean, used to build titles}
     */
    List<String> getNamingFields();

    /**
     * {@return the fields of the default ORDER BY clause}
     */
    List<String> getOrderingFields();

    /**
     * {@return the ordering fields, separated by commas, ready to be inserted after ORDER BY}
     */
    default String getOrderByFields() {
        return String.join(", ", getOrderingFields());
    }

    /**
     * A field of a table that references the bean, checked before the bean is deleted.
     * @param table the referencing table.
     * @param field the referencing field, which contains the ID of the bean.
     */
    record DatabaseReference(String table, String field) { }

    /**
     * Creates a list of references for tables that use the same field name to reference the bean.
     * @param field the referencing field.
     * @param tables the referencing tables.
     * @return an unmodifiable list of references.
     */
    static List<DatabaseReference> createDatabaseReferenceList(String field, String... tables) {
        var list = new ArrayList<DatabaseReference>();
        for (String table: tables)
            list.add(new DatabaseReference(table, field));
        return List.copyOf(list);
    }

    /**
     * Returns the tables and fields that reference the bean. A bean that is referenced cannot be deleted. Generated
     * code
     * returns an empty list: override this function to protect the bean.
     * @return the references, an empty list by default.
     * @see #isReferenced(IdBasedReference, DbExecutor)
     */
    default List<DatabaseReference> getDatabaseReferences() {
        return Collections.emptyList();
    }

    /**
     * Returns the query that checks whether a reference exists. The query has one parameter, the ID of the bean.
     * @param reference the reference to check.
     * @return the query, by default {@code SELECT * FROM table WHERE field=?}.
     */
    default String getReferenceQuery(DatabaseReference reference) {
        return "SELECT * FROM %s WHERE %s=?".formatted(reference.table(), reference.field());
    }

    /**
     * Checks whether the bean is referenced by any of the references of {@link #getDatabaseReferences()}.
     * @param bean the bean.
     * @param dbExecutor the database access or transaction to use.
     * @return true if at least one record references the bean.
     */
    default boolean isReferenced(IdBasedReference bean, DbExecutor dbExecutor) {
        for (var reference: getDatabaseReferences()) {
            if (dbExecutor.processQuery(
                    getReferenceQuery(reference),
                    stat -> stat.setLong(1, bean.getId()),
                    ResultSet::next
            )) return true;
        }
        return false;
    }

    /**
     * Returns the object that duplicates the values of the fields when a bean is duplicated.
     * @param transaction the transaction in which the duplication happens.
     * @param labelBasicFunctions the label functions of the application, used to duplicate labels.
     * @return the duplicator, a {@link DefaultBeanDuplicator} by default.
     */
    default BeanDuplicator getBeanDuplicator(DbTransaction transaction, DbBeanLabelBasicFunctions labelBasicFunctions) {
        return new DefaultBeanDuplicator(transaction, labelBasicFunctions, this);
    }

    /**
     * {@return true if the bean is publicly identified by a SID instead of its ID; false by default}
     * @see SidManager
     */
    default boolean useSids() {
        return false;
    }

    /**
     * {@return true if a numeric ID received from the outside must be rejected with a SidRequiredException; false by
     * default}
     */
    default boolean requireSid() {
        return false;
    }

}
