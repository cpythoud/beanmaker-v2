package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

import java.util.List;

/**
 * Validates the value of a field of an editor and records the error and warning messages in the
 * {@link DbBeanLocalization} of the bean.
 * <p>
 * The validation runs in this order:
 * <ol>
 *     <li>an empty field is valid if it is optional, and reported as missing (label suffix {@code _required}) if it
 *     is required; no other check is run;</li>
 *     <li>the validation functions are run (see {@link FieldValidationResult} for the kinds of results);</li>
 *     <li>if the field must be unique and is not, it is reported (label suffix {@code _not_unique}).</li>
 * </ol>
 * Generated editors create one validator per field, with {@link #builder()}.
 */
public class FieldValidator {

    private final DbBeanLocalization dbBeanLocalization;
    private final long id;
    private final String fieldName;
    private final String fieldLabel;
    private final boolean empty;
    private final boolean required;
    private final boolean shouldBeUnique;
    private final boolean isUnique;

    /**
     * Builds a {@link FieldValidator}. The localization, the ID, the field name and the field label are required.
     */
    public static class Builder {
        private DbBeanLocalization dbBeanLocalization = null;
        private long id = -1;
        private String fieldName = null;
        private String fieldLabel = null;
        private boolean empty = false;
        private boolean required = false;
        private boolean shouldBeUnique = false;
        private boolean isUnique = false;

        private Builder() { }

        /**
         * Sets the localization object that resolves the labels and receives the messages.
         * @param dbBeanLocalization the localization object.
         * @return this builder.
         */
        public Builder dbBeanLocalization(DbBeanLocalization dbBeanLocalization) {
            this.dbBeanLocalization = dbBeanLocalization;
            return this;
        }

        /**
         * Sets the ID of the bean, recorded in the messages.
         * @param id the ID, 0 for a new bean.
         * @return this builder.
         * @throws IllegalArgumentException if id is negative.
         */
        public Builder id(long id) {
            if (id < 0)
                throw new IllegalArgumentException("ID must be >= 0");

            this.id = id;
            return this;
        }

        /**
         * Sets the name of the field.
         * @param fieldName the name of the field.
         * @return this builder.
         */
        public Builder fieldName(String fieldName) {
            this.fieldName = fieldName;
            return this;
        }

        /**
         * Sets the label of the field, as displayed in the form.
         * @param fieldLabel the label of the field.
         * @return this builder.
         */
        public Builder fieldLabel(String fieldLabel) {
            this.fieldLabel = fieldLabel;
            return this;
        }

        /**
         * Sets whether the field is empty.
         * @param empty true if the field is empty; false by default.
         * @return this builder.
         */
        public Builder empty(boolean empty) {
            this.empty = empty;
            return this;
        }

        /**
         * Sets whether the field is required.
         * @param required true if the field is required; false by default.
         * @return this builder.
         */
        public Builder required(boolean required) {
            this.required = required;
            return this;
        }

        /**
         * Sets whether the value of the field must be unique.
         * @param shouldBeUnique true if the value must be unique; false by default.
         * @return this builder.
         */
        public Builder shouldBeUnique(boolean shouldBeUnique) {
            this.shouldBeUnique = shouldBeUnique;
            return this;
        }

        /**
         * Sets whether the value of the field is unique, as checked by the caller (for example with
         * {@link DBUtil#checkUnicity}).
         * @param isUnique true if the value is unique; false by default.
         * @return this builder.
         */
        public Builder isUnique(boolean isUnique) {
            this.isUnique = isUnique;
            return this;
        }

        /**
         * Creates the validator.
         * @return the validator.
         * @throws IllegalArgumentException if the localization, the ID, the field name or the field label is missing.
         */
        public FieldValidator build() {
            if (dbBeanLocalization == null)
                throw new IllegalArgumentException("dbBeanLocalization is missing");

            if (id < 0)
                throw new IllegalArgumentException("ID must be >= 0");

            if (fieldName == null)
                throw new IllegalArgumentException("fieldName is missing");

            if (fieldLabel == null)
                throw new IllegalArgumentException("fieldLabel is missing");

            return new FieldValidator(
                    dbBeanLocalization,
                    id,
                    fieldName,
                    fieldLabel,
                    empty,
                    required,
                    shouldBeUnique,
                    isUnique
            );
        }
    }

    /**
     * {@return a new builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    private FieldValidator(
            DbBeanLocalization dbBeanLocalization,
            long id,
            String fieldName,
            String fieldLabel,
            boolean empty,
            boolean required,
            boolean shouldBeUnique,
            boolean isUnique)
    {
        this.dbBeanLocalization = dbBeanLocalization;
        this.id = id;
        this.fieldName = fieldName;
        this.fieldLabel = fieldLabel;
        this.empty = empty;
        this.required = required;
        this.shouldBeUnique = shouldBeUnique;
        this.isUnique = isUnique;
    }

    /**
     * Validates the field and records the messages.
     * @param validationFunctions the validation functions of the field.
     * @param transaction the transaction passed to the validation functions, can be null.
     * @return true if the field is valid.
     */
    public boolean validate(
            List<FieldValidationFunction> validationFunctions,
            DbTransaction transaction)
    {
        return validate(validationFunctions, transaction, false);
    }

    /**
     * Validates the field. In short-circuit mode, the validation stops at the first error and no message is recorded,
     * not even warnings.
     * @param validationFunctions the validation functions of the field.
     * @param transaction the transaction passed to the validation functions, can be null.
     * @param shortCircuit true to stop at the first error without recording messages.
     * @return true if the field is valid.
     */
    public boolean validate(
            List<FieldValidationFunction> validationFunctions,
            DbTransaction transaction,
            boolean shortCircuit)
    {
        var emptinessEvaluation = new EmptinessEvaluation(shortCircuit);
        if (emptinessEvaluation.shouldReturn)
            return emptinessEvaluation.returnValue;

        return executeValidityChecks(validationFunctions, transaction, shortCircuit) && executeUnicityCheck(shortCircuit);
    }

    private class EmptinessEvaluation {
        boolean shouldReturn = false;
        boolean returnValue = true;

        EmptinessEvaluation(boolean shortCircuit) {
            if (empty) {
                shouldReturn = true;
                if (required) {
                    if (!shortCircuit)
                        dbBeanLocalization.addErrorMessage(id, fieldName, fieldLabel, dbBeanLocalization.getRequiredErrorMessage(fieldName));
                    returnValue = false;
                }
            }
        }
    }

    private boolean executeValidityChecks(
            List<FieldValidationFunction> validationFunctions,
            DbTransaction transaction,
            boolean shortCircuit)
    {
        boolean ok = true;
        for (var test: validationFunctions) {
            var result = test.validate(transaction);
            if (result.ok()) {
                if (result.isWarning() && !shortCircuit) {
                    dbBeanLocalization.addWarningMessage(
                            id,
                            fieldName,
                            fieldLabel,
                            dbBeanLocalization.formatMessage(result.getLabelName(), result.getLabelParameters())
                    );
                }
            } else {
                if (shortCircuit)
                    return false;

                dbBeanLocalization.addErrorMessage(
                        id,
                        fieldName,
                        fieldLabel,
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

    private boolean executeUnicityCheck(boolean shortCircuit) {
        if (shouldBeUnique && !isUnique) {
            if (!shortCircuit) {
                dbBeanLocalization.addErrorMessage(
                        id,
                        fieldName,
                        fieldLabel,
                        dbBeanLocalization.getNotUniqueErrorMessage(fieldName)
                );
            }
            return false;
        }
        return true;
    }

}
