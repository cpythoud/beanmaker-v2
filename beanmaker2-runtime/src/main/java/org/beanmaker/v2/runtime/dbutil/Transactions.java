package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbTransaction;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Runs functions inside a transaction that is committed at the end, or rolled back if the function throws.
 */
public final class Transactions {

    private Transactions() { }

    /**
     * Runs a function inside a transaction. The transaction is committed if the function completes normally; if it
     * throws, the transaction is rolled back and the exception is rethrown (unchecked exceptions and errors as is,
     * anything else wrapped in a RuntimeException).
     * @param transactedFunction the function.
     * @param transaction the transaction.
     */
    public static void wrap(Consumer<DbTransaction> transactedFunction, DbTransaction transaction) {
        wrap(transactedFunction, transaction, null);
    }

    /**
     * Runs a function inside a transaction. The transaction is committed if the function completes normally and
     * rolled back if it throws. After a rollback, the exception is passed to errorProcessor if one is provided;
     * otherwise it is rethrown (unchecked exceptions and errors as is, anything else wrapped in a RuntimeException).
     * @param transactedFunction the function.
     * @param transaction the transaction.
     * @param errorProcessor processes the exception after a rollback, or null to rethrow it.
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

    /**
     * Runs a function inside a transaction and returns its result. The transaction is committed if the function
     * completes normally; if it throws, the transaction is rolled back and the exception is rethrown.
     * @param transactedFunction the function.
     * @param transaction the transaction.
     * @param <T> the type of the result.
     * @return the result of the function.
     */
    public static <T> T extract(
            Function<DbTransaction, T> transactedFunction,
            DbTransaction transaction)
    {
        return extract(transactedFunction, transaction, null);
    }

    /**
     * Same as {@link #wrap(Consumer, DbTransaction, Consumer)}, but returns the result of the function.
     * @param transactedFunction the function.
     * @param transaction the transaction.
     * @param errorProcessor processes the exception after a rollback, or null to rethrow it.
     * @param <T> the type of the result.
     * @return the result of the function, or null if it threw and errorProcessor processed the exception.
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
