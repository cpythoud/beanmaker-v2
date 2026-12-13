package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbTransaction;

import java.util.function.Consumer;
import java.util.function.Function;

public final class Transactions {

    private Transactions() { }

    public static void wrap(Consumer<DbTransaction> transactedFunction, DbTransaction transaction) {
        wrap(transactedFunction, transaction, null);
    }

    /**
     * Runs a function inside a transaction. The transaction is committed if the function completes normally and
     * rolled back if it throws. After a rollback, the exception is passed to errorProcessor if one is provided;
     * otherwise it is rethrown (unchecked exceptions and errors as is, anything else wrapped in a RuntimeException).
     */
    public static void wrap(
            Consumer<DbTransaction> transactedFunction,
            DbTransaction transaction,
            Consumer<Throwable> errorProcessor)
    {
        try {
            transactedFunction.accept(transaction);
        } catch (Throwable t) {
            rollbackAndProcessError(t, transaction, errorProcessor);
            return;
        }

        transaction.commit();
    }

    public static <T> T extract(
            Function<DbTransaction, T> transactedFunction,
            DbTransaction transaction)
    {
        return extract(transactedFunction, transaction, null);
    }

    /**
     * Same as {@link #wrap(Consumer, DbTransaction, Consumer)}, but returns the function's result. Returns null
     * if the function threw and errorProcessor handled the exception.
     */
    public static <T> T extract(
            Function<DbTransaction, T> transactedFunction,
            DbTransaction transaction,
            Consumer<Throwable> errorProcessor)
    {
        T result;
        try {
            result = transactedFunction.apply(transaction);
        } catch (Throwable t) {
            rollbackAndProcessError(t, transaction, errorProcessor);
            return null;
        }

        transaction.commit();
        return result;
    }

    private static void rollbackAndProcessError(
            Throwable t,
            DbTransaction transaction,
            Consumer<Throwable> errorProcessor)
    {
        // ! rollback() closes the connection: the transaction must not be committed afterward
        transaction.rollback();

        if (errorProcessor != null) {
            errorProcessor.accept(t);
            return;
        }

        if (t instanceof RuntimeException runtimeException)
            throw runtimeException;
        if (t instanceof Error error)
            throw error;
        throw new RuntimeException(t);
    }

}
