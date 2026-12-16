package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbExecutor;
import org.beanmaker.v2.database.sql.DbQuery;
import org.beanmaker.v2.database.sql.DbQuerySetup;
import org.beanmaker.v2.database.sql.DbTransaction;
import org.beanmaker.v2.database.sql.SecureQuery;

import org.beanmaker.v2.runtime.DbBeanEditorInterface;
import org.beanmaker.v2.runtime.DbBeanInterface;

import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.Optional;

/**
 * Functions that read a single bean, editor or ID from a query whose first column is an ID.
 * <p>
 * The query must return at most one row: no row (or an ID of 0) gives an empty result, more than one row an
 * {@link IllegalStateException}. When the {@link DbExecutor} is a {@link DbTransaction}, beans and editors are
 * loaded inside it.
 */
public final class SingleElements {

    private SingleElements() { }

    /**
     * Returns the bean selected by a query.
     * @param query the query.
     * @param querySetup sets the parameters of the query.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param dbExecutor the database access or transaction.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static <B extends DbBeanInterface> Optional<B> getBean(
            String query,
            DbQuerySetup querySetup,
            Class<? extends DbBeanInterface> beanClass,
            DbExecutor dbExecutor)
    {
        return Optional.ofNullable(
                dbExecutor.processQuery(
                        query,
                        querySetup,
                        rs -> {
                            return getSingleBean(beanClass, rs, dbExecutor);
                        }
                )
        );
    }

    /**
     * Returns the bean selected by a query without parameters.
     * @param query the query.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param dbExecutor the database access or transaction.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static <B extends DbBeanInterface> Optional<B> getBean(
            String query,
            Class<? extends DbBeanInterface> beanClass,
            DbExecutor dbExecutor)
    {
        return getBean(DbQuery.of(query), beanClass, dbExecutor);
    }

    /**
     * Returns the bean selected by a secure query.
     * @param query the query.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param dbExecutor the database access or transaction.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static <B extends DbBeanInterface> Optional<B> getBean(
            SecureQuery query,
            Class<? extends DbBeanInterface> beanClass,
            DbExecutor dbExecutor)
    {
        return getBean(DbQuery.of(query), beanClass, dbExecutor);
    }

    /**
     * Returns the bean selected by a query.
     * @param query the query, with its parameters.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param dbExecutor the database access or transaction.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static <B extends DbBeanInterface> Optional<B> getBean(
            DbQuery query,
            Class<? extends DbBeanInterface> beanClass,
            DbExecutor dbExecutor)
    {
        return Optional.ofNullable(
                dbExecutor.processQuery(
                        query,
                        rs -> {
                            return getSingleBean(beanClass, rs, dbExecutor);
                        }
                )
        );
    }

    private static <B extends DbBeanInterface> B getSingleBean(
            Class<? extends DbBeanInterface> beanClass,
            ResultSet rs,
            DbExecutor dbExecutor)
            throws SQLException
    {
        long id = getSingleID(rs);
        if (id == 0)
            return null;

        if (dbExecutor instanceof DbTransaction transaction)
            return Beans.createBean(beanClass, id, transaction);

        return Beans.createBean(beanClass, id);
    }

    /**
     * Loads the bean selected by a query into an editor.
     * @param query the query.
     * @param querySetup sets the parameters of the query.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param dbExecutor the database access or transaction.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getEditor(
            String query,
            DbQuerySetup querySetup,
            E returnedEditor,
            DbExecutor dbExecutor)
    {
        return getEditor(DbQuery.of(query), querySetup, returnedEditor, dbExecutor);
    }

    /**
     * Loads the bean selected by a secure query into an editor.
     * @param query the query.
     * @param querySetup sets the parameters of the query.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param dbExecutor the database access or transaction.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getEditor(
            SecureQuery query,
            DbQuerySetup querySetup,
            E returnedEditor,
            DbExecutor dbExecutor)
    {
        return getEditor(DbQuery.of(query), querySetup, returnedEditor, dbExecutor);
    }

    /**
     * Loads the bean selected by a query into an editor.
     * @param query the query.
     * @param querySetup sets the parameters of the query.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param dbExecutor the database access or transaction.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getEditor(
            DbQuery query,
            DbQuerySetup querySetup,
            E returnedEditor,
            DbExecutor dbExecutor)
    {
        return Optional.ofNullable(
                dbExecutor.processQuery(
                        query,
                        querySetup,
                        rs -> {
                            return getSingleEditor(returnedEditor, rs, dbExecutor);
                        }
                )
        );
    }

    private static <E extends DbBeanEditorInterface> E getSingleEditor(
            E returnedEditor,
            ResultSet rs,
            DbExecutor dbExecutor
    ) throws SQLException
    {
        long id = getSingleID(rs);
        if (id == 0)
            return null;

        if (dbExecutor instanceof DbTransaction transaction)
            returnedEditor.setId(id, transaction);
        else
            returnedEditor.setId(id);

        return returnedEditor;
    }

    private static long getSingleID(ResultSet rs) throws SQLException {
        long id = 0;
        int count = 0;
        while (rs.next()) {
            id = rs.getLong(1);
            ++count;
        }

        if (count > 1)
            throw new IllegalStateException("Too many results: " + count);

        return id;
    }

    /**
     * Returns the ID selected by a query.
     * @param query the query.
     * @param querySetup sets the parameters of the query.
     * @param dbExecutor the database access or transaction.
     * @return the ID, or 0 if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static long getID(String query, DbQuerySetup querySetup, DbExecutor dbExecutor) {
        return getID(DbQuery.of(query), querySetup, dbExecutor);
    }

    /**
     * Returns the ID selected by a secure query.
     * @param query the query.
     * @param querySetup sets the parameters of the query.
     * @param dbExecutor the database access or transaction.
     * @return the ID, or 0 if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static long getID(SecureQuery query, DbQuerySetup querySetup, DbExecutor dbExecutor) {
        return getID(DbQuery.of(query), querySetup, dbExecutor);
    }

    /**
     * Returns the ID selected by a query.
     * @param query the query.
     * @param querySetup sets the parameters of the query.
     * @param dbExecutor the database access or transaction.
     * @return the ID, or 0 if the query returns no row.
     * @throws IllegalStateException if the query returns more than one row.
     */
    public static long getID(DbQuery query, DbQuerySetup querySetup, DbExecutor dbExecutor) {
        return dbExecutor.processQuery(
                query,
                querySetup,
                SingleElements::getSingleID
        );
    }
    
}
