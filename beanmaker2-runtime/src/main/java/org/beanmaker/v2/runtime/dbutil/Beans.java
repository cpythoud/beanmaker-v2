package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.runtime.DbBeanEditor;
import org.beanmaker.v2.runtime.DbBeanInterface;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Creates beans and editors by reflection, from their class and ID.
 * <p>
 * Any exception thrown while looking for the constructor or by the constructor itself is wrapped in a
 * {@link RuntimeException}.
 */
public final class Beans {

    private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
    private static final MethodType CONSTRUCTOR = MethodType.methodType(void.class);
    private static final MethodType ID_CONSTRUCTOR = MethodType.methodType(void.class, long.class);
    private static final MethodType TRANSACTION_CONSTRUCTOR =
            MethodType.methodType(void.class, long.class, DbTransaction.class);

    private Beans() { }

    /**
     * Creates a bean with its constructor (long).
     * @param beanClass the class of the bean.
     * @param id the ID of the bean.
     * @param <B> the type of the bean.
     * @return the bean, or null if id is 0.
     * @throws IllegalArgumentException if id is negative.
     */
    @SuppressWarnings("unchecked")
    public static <B extends DbBeanInterface> B createBean(Class<? extends DbBeanInterface> beanClass, long id) {
        if (id < 0)
            throw new IllegalArgumentException("id < 0, must be positive or 0");
        if (id == 0)
            return null;

        try {
            MethodHandle constructorHandle = LOOKUP.findConstructor(beanClass, ID_CONSTRUCTOR);
            return (B) constructorHandle.invokeWithArguments(id);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Creates a bean with its constructor (long, DbTransaction).
     * @param beanClass the class of the bean.
     * @param id the ID of the bean.
     * @param transaction the transaction.
     * @param <B> the type of the bean.
     * @return the bean, or null if id is 0.
     * @throws IllegalArgumentException if id is negative.
     */
    @SuppressWarnings("unchecked")
    public static <B extends DbBeanInterface> B createBean(
            Class<? extends DbBeanInterface> beanClass,
            long id,
            DbTransaction transaction
    )
    {
        if (id < 0)
            throw new IllegalArgumentException("id < 0, must be positive or 0");
        if (id == 0)
            return null;

        try {
            MethodHandle constructorHandle = LOOKUP.findConstructor(beanClass, TRANSACTION_CONSTRUCTOR);
            return (B) constructorHandle.invokeWithArguments(id, transaction);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Creates a new editor with its no-argument constructor.
     * @param beanClass the class of the editor.
     * @param <E> the type of the editor.
     * @return the editor.
     */
    @SuppressWarnings("unchecked")
    public static <E extends DbBeanEditor> E createEditor(Class<? extends DbBeanEditor> beanClass) {
        try {
            MethodHandle constructorHandle = LOOKUP.findConstructor(beanClass, CONSTRUCTOR);
            return (E) constructorHandle.invoke();
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Creates an editor on an existing bean with its constructor (long).
     * @param beanClass the class of the editor.
     * @param id the ID of the bean.
     * @param <E> the type of the editor.
     * @return the editor, or null if id is 0.
     * @throws IllegalArgumentException if id is negative.
     */
    @SuppressWarnings("unchecked")
    public static <E extends DbBeanEditor> E createEditor(Class<? extends DbBeanEditor> beanClass, long id) {
        if (id < 0)
            throw new IllegalArgumentException("id < 0, must be positive or 0");
        if (id == 0)
            return null;

        try {
            MethodHandle constructorHandle = LOOKUP.findConstructor(beanClass, ID_CONSTRUCTOR);
            return (E) constructorHandle.invokeWithArguments(id);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Creates an editor on an existing bean with its constructor (long, DbTransaction).
     * @param beanClass the class of the editor.
     * @param id the ID of the bean.
     * @param transaction the transaction.
     * @param <E> the type of the editor.
     * @return the editor, or null if id is 0.
     * @throws IllegalArgumentException if id is negative.
     */
    @SuppressWarnings("unchecked")
    public static <E extends DbBeanEditor> E createEditor(
            Class<? extends DbBeanEditor> beanClass,
            long id,
            DbTransaction transaction
    )
    {
        if (id < 0)
            throw new IllegalArgumentException("id < 0, must be positive or 0");
        if (id == 0)
            return null;

        try {
            MethodHandle constructorHandle = LOOKUP.findConstructor(beanClass, TRANSACTION_CONSTRUCTOR);
            return (E) constructorHandle.invokeWithArguments(id, transaction);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

}
