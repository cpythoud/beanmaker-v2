package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

/**
 * A validation rule, for one field or for the whole bean.
 * @see FieldValidator
 * @see GlobalValidator
 */
@FunctionalInterface
public interface FieldValidationFunction {

    /**
     * Checks the rule.
     * @param transaction the transaction to use for database checks, can be null.
     * @return {@link FieldValidationResult#OK} or the result of a failed check.
     */
    FieldValidationResult validate(DbTransaction transaction);

}
