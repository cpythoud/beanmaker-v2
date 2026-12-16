package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbExecutor;
import org.beanmaker.v2.database.sql.DbQuerySetup;

import org.beanmaker.v2.runtime.DbBeanInterface;

import java.sql.ResultSet;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;

/**
 * Functions for association tables, which pair the IDs of two beans in two fields.
 * <p>
 * Table and field names are inserted into the SQL as is: they must not come from user input.
 */
public final class Associations {

    private Associations() { }

    /**
     * Checks whether a bean appears in an association table.
     * @param pairingTable the association table.
     * @param field the field that contains the ID of the bean.
     * @param idBean the ID of the bean.
     * @param dbExecutor the database access or transaction.
     * @return true if at least one row contains the ID.
     */
    public static boolean hasItem(String pairingTable, String field, long idBean, DbExecutor dbExecutor) {
        return dbExecutor.processQuery(
                "SELECT " + field + " FROM " + pairingTable + " WHERE " + field + "=?",
                stat -> stat.setLong(1, idBean),
                ResultSet::next
        );
    }

    /**
     * Counts the rows of an association table that contain the ID of a bean.
     * @param pairingTable the association table.
     * @param field the field that contains the ID of the bean.
     * @param idBean the ID of the bean.
     * @param dbExecutor the database access or transaction.
     * @return the number of rows.
     */
    public static int getItemCount(String pairingTable, String field, long idBean, DbExecutor dbExecutor) {
        return dbExecutor.processQuery(
                "SELECT COUNT(" + field + ") FROM " + pairingTable + " WHERE " + field + "=?",
                stat -> stat.setLong(1, idBean),
                rs -> {
                    rs.next();
                    return rs.getInt(1);
                }
        );
    }

    /**
     * Checks whether two beans are paired in an association table.
     * @param pairingTable the association table.
     * @param field1 the field of the first bean.
     * @param field2 the field of the second bean.
     * @param idBean1 the ID of the first bean.
     * @param idBean2 the ID of the second bean.
     * @param dbExecutor the database access or transaction.
     * @return true if the pair exists.
     */
    public static boolean arePaired(
            String pairingTable,
            String field1,
            String field2,
            long idBean1,
            long idBean2,
            DbExecutor dbExecutor)
    {
        return dbExecutor.processQuery(
                "SELECT " + field1 + " FROM " + pairingTable + " WHERE " + field1 + "=? AND " + field2 + "=?",
                stat -> {
                    stat.setLong(1, idBean1);
                    stat.setLong(2, idBean2);
                },
                ResultSet::next
        );
    }

    /**
     * Checks whether two beans are paired in an association table.
     * @param pairingTable the association table.
     * @param field1 the field of the first bean.
     * @param field2 the field of the second bean.
     * @param bean1 the first bean.
     * @param bean2 the second bean.
     * @param dbExecutor the database access or transaction.
     * @return true if the pair exists.
     */
    public static boolean arePaired(
            String pairingTable,
            String field1,
            String field2,
            DbBeanInterface bean1,
            DbBeanInterface bean2,
            DbExecutor dbExecutor)
    {
        return arePaired(pairingTable, field1, field2, bean1.getId(), bean2.getId(), dbExecutor);
    }

    private static String getAssociationQuery(String table, String field1, String field2) {
        return "REPLACE INTO " + table + " (" + field1 + ", " + field2 + ") VALUES (?, ?)";
    }

    /**
     * Pairs two beans in an association table, with a {@code REPLACE INTO} statement (MySQL), so that an existing
     * pair does not cause an error if the table has a unique key on the two fields.
     * @param table the association table.
     * @param field1 the field of the first bean.
     * @param field2 the field of the second bean.
     * @param id1 the ID of the first bean.
     * @param id2 the ID of the second bean.
     * @param dbExecutor the database access or transaction.
     */
    public static void createAssociation(
            String table,
            String field1,
            String field2,
            long id1,
            long id2,
            DbExecutor dbExecutor)
    {
        dbExecutor.processUpdate(
                getAssociationQuery(table, field1, field2),
                stat -> {
                    stat.setLong(1, id1);
                    stat.setLong(2, id2);
                }
        );
    }

    /**
     * Pairs two beans in an association table.
     * @param table the association table.
     * @param field1 the field of the first bean.
     * @param field2 the field of the second bean.
     * @param bean1 the first bean.
     * @param bean2 the second bean.
     * @param dbExecutor the database access or transaction.
     * @see #createAssociation(String, String, String, long, long, DbExecutor)
     */
    public static void createAssociation(
            String table,
            String field1,
            String field2,
            DbBeanInterface bean1,
            DbBeanInterface bean2,
            DbExecutor dbExecutor)
    {
        createAssociation(table, field1, field2, bean1.getId(), bean2.getId(), dbExecutor);
    }

    private static String getDissociationQuery(String table, String field1, String field2) {
        return "DELETE FROM " + table + " WHERE " + field1 + "=? AND " + field2 + "=?";
    }

    /**
     * Removes the pair of two beans from an association table.
     * @param table the association table.
     * @param field1 the field of the first bean.
     * @param field2 the field of the second bean.
     * @param id1 the ID of the first bean.
     * @param id2 the ID of the second bean.
     * @param dbExecutor the database access or transaction.
     */
    public static void removeAssociation(
            String table,
            String field1,
            String field2,
            long id1,
            long id2,
            DbExecutor dbExecutor)
    {
        dbExecutor.processUpdate(
                getDissociationQuery(table, field1, field2),
                stat -> {
                    stat.setLong(1, id1);
                    stat.setLong(2, id2);
                }
        );
    }

    /**
     * Removes the pair of two beans from an association table.
     * @param table the association table.
     * @param field1 the field of the first bean.
     * @param field2 the field of the second bean.
     * @param bean1 the first bean.
     * @param bean2 the second bean.
     * @param dbExecutor the database access or transaction.
     */
    public static void removeAssociation(
            String table,
            String field1,
            String field2,
            DbBeanInterface bean1,
            DbBeanInterface bean2,
            DbExecutor dbExecutor)
    {
        removeAssociation(table, field1, field2, bean1.getId(), bean2.getId(), dbExecutor);
    }

    /**
     * Checks whether a bean appears in an association table.
     * @param table the association table.
     * @param field the field that contains the ID of the bean.
     * @param id the ID of the bean.
     * @param dbExecutor the database access or transaction.
     * @return true if at least one row contains the ID.
     */
    public static boolean associationExists(String table, String field, long id, DbExecutor dbExecutor) {
        return dbExecutor.processQuery(
                "SELECT " + field + " FROM " + table + " WHERE " + field + "=?",
                stat -> stat.setLong(1, id),
                ResultSet::next
        );
    }

    /**
     * Checks whether a bean appears in an association table.
     * @param table the association table.
     * @param field the field that contains the ID of the bean.
     * @param bean the bean.
     * @param dbExecutor the database access or transaction.
     * @return true if at least one row contains the ID of the bean.
     */
    public static boolean associationExists(String table, String field, DbBeanInterface bean, DbExecutor dbExecutor) {
        return associationExists(table, field, bean.getId(), dbExecutor);
    }

    /**
     * Returns the bean of a table that references another bean.
     * @param table the table of the returned bean.
     * @param referenceIdField the field of the table that references the other bean.
     * @param referencedBean the referenced bean.
     * @param returnedBean any instance of the class of the returned bean: only its class is used.
     * @param dbExecutor the database access or transaction.
     * @param <T> the type of the referenced bean.
     * @param <A> the type of the returned bean.
     * @return the bean, or an empty Optional if there is none.
     * @throws IllegalStateException if several records reference the bean.
     */
    public static <T extends DbBeanInterface, A extends DbBeanInterface> Optional<A> getAssociatedBean(
            String table,
            String referenceIdField,
            T referencedBean,
            A returnedBean,
            DbExecutor dbExecutor)
    {
        return getAssociatedBean(table, referenceIdField, referencedBean.getId(), returnedBean, dbExecutor);
    }

    /**
     * Returns the bean of a table that references another bean.
     * @param table the table of the returned bean.
     * @param referenceIdField the field of the table that references the other bean.
     * @param idReferencedBean the ID of the referenced bean.
     * @param returnedBean any instance of the class of the returned bean: only its class is used.
     * @param dbExecutor the database access or transaction.
     * @param <A> the type of the returned bean.
     * @return the bean, or an empty Optional if there is none.
     * @throws IllegalStateException if several records reference the bean.
     */
    public static <A extends DbBeanInterface> Optional<A> getAssociatedBean(
            String table,
            String referenceIdField,
            long idReferencedBean,
            A returnedBean,
            DbExecutor dbExecutor)
    {
        return getAssociatedBean(
                "SELECT id FROM " + table + " WHERE " + referenceIdField + "=?",
                stat -> stat.setLong(1, idReferencedBean),
                returnedBean,
                dbExecutor
        );
    }

    /**
     * Returns the bean selected by a query.
     * @param query the query, whose first column is the ID of the bean.
     * @param querySetup sets the parameters of the query.
     * @param returnedBean any instance of the class of the returned bean: only its class is used.
     * @param dbExecutor the database access or transaction.
     * @param <A> the type of the returned bean.
     * @return the bean, or an empty Optional if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static <A extends DbBeanInterface> Optional<A> getAssociatedBean(
            String query,
            DbQuerySetup querySetup,
            A returnedBean,
            DbExecutor dbExecutor)
    {
        return SingleElements.getBean(query, querySetup, returnedBean.getClass(), dbExecutor);
    }

    /**
     * Checks whether a bean appears in at least one of several association tables.
     * @param tables the association tables.
     * @param field the field that contains the ID of the bean, the same in every table.
     * @param id the ID of the bean.
     * @param dbExecutor the database access or transaction.
     * @return true if a table contains the ID.
     */
    public static boolean associationExists(Collection<String> tables, String field, long id, DbExecutor dbExecutor) {
        for (String table: tables)
            if (associationExists(table, field, id, dbExecutor))
                return true;

        return false;
    }

    /**
     * Checks whether a bean appears in at least one of several association tables.
     * @param tables the association tables.
     * @param field the field that contains the ID of the bean, the same in every table.
     * @param bean the bean.
     * @param dbExecutor the database access or transaction.
     * @return true if a table contains the ID of the bean.
     */
    public static boolean associationExists(
            Collection<String> tables,
            String field,
            DbBeanInterface bean,
            DbExecutor dbExecutor)
    {
        return associationExists(tables, field, bean.getId(), dbExecutor);
    }

    /**
     * Checks whether a bean appears in at least one of several association tables.
     * @param field the field that contains the ID of the bean, the same in every table.
     * @param id the ID of the bean.
     * @param dbExecutor the database access or transaction.
     * @param tables the association tables.
     * @return true if a table contains the ID.
     */
    public static boolean associationExists(String field, long id, DbExecutor dbExecutor, String... tables) {
        return associationExists(Arrays.asList(tables), field, id, dbExecutor);
    }

    /**
     * Checks whether a bean appears in at least one of several association tables.
     * @param field the field that contains the ID of the bean, the same in every table.
     * @param bean the bean.
     * @param dbExecutor the database access or transaction.
     * @param tables the association tables.
     * @return true if a table contains the ID of the bean.
     */
    public static boolean associationExists(String field, DbBeanInterface bean, DbExecutor dbExecutor, String... tables) {
        return associationExists(Arrays.asList(tables), field, bean.getId(), dbExecutor);
    }

}
