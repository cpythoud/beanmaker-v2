package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

import java.util.List;

/**
 * Runs the validation functions that involve more than one field of a bean (global validation).
 * <p>
 * Generated editors run it after the validation of each field, with the functions returned by
 * {@code getDbBeanGlobalValidationFunctions()}.
 */
public class GlobalValidator {

    private final DbBeanLocalization dbBeanLocalization;
    private final long id;

    /**
     * Creates a global validator.
     * @param dbBeanLocalization receives the error and warning messages.
     * @param id the ID of the bean, recorded in the messages.
     */
    public GlobalValidator(DbBeanLocalization dbBeanLocalization, long id) {
        this.dbBeanLocalization = dbBeanLocalization;
        this.id = id;
    }

    /**
     * Runs the validation functions in order. A warning is recorded and the validation goes on. An error is recorded
     * and the validation goes on, but the result is false. A fatal error is recorded and stops the validation.
     * @param validationFunctions the validation functions.
     * @param transaction the transaction passed to the validation functions, can be null.
     * @return true if no function returned an error.
     */
    public boolean validate(
            List<FieldValidationFunction> validationFunctions,
            DbTransaction transaction)
    {
        boolean ok = true;
        for (var test: validationFunctions) {
            var result = test.validate(transaction);
            if (result.ok()) {
                if (result.isWarning()) {
                    dbBeanLocalization.addWarningMessage(
                            id,
                            dbBeanLocalization.formatMessage(result.getLabelName(), result.getLabelParameters())
                    );
                }
            } else {
                dbBeanLocalization.addErrorMessage(
                        id,
                        dbBeanLocalization.formatMessage(result.getLabelName(), result.getLabelParameters())
                );
                if (result.continueOnError())
                    ok = false;
                else
                    return false;
            }
        }
        return ok;
    }

}
