package org.beanmaker.v2.runtime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The result of a {@link FieldValidationFunction}.
 * <p>
 * A failed result names the label of its message, and the label parameters, which are converted to strings when the
 * result is created. There are three kinds of failed results:
 * <ul>
 *     <li>{@link #fatal(String, Object...)}: the data is invalid, and the other checks of the field are not run;</li>
 *     <li>{@link #error(String, Object...)}: the data is invalid, and the other checks are run;</li>
 *     <li>{@link #warning(String, Object...)}: the message is reported, but the data is valid.</li>
 * </ul>
 */
public class FieldValidationResult {
    
    /**
     * The result of a successful check.
     */
    public static final FieldValidationResult OK =
            new FieldValidationResult(true, false, true, null, null);

    private final boolean ok;
    private final boolean warning;
    private final boolean continueOnError;
    private final String labelName;
    private final List<Object> labelParameters;

    private FieldValidationResult(
            boolean ok,
            boolean warning,
            boolean continueOnError,
            String labelName,
            List<String> labelParameters)
    {
        this.ok = ok;
        this.warning = warning;
        this.continueOnError = continueOnError;
        this.labelName = labelName;
        this.labelParameters = labelParameters == null ? null : Collections.unmodifiableList(labelParameters);
    }

    private static FieldValidationResult create(
            boolean ok,
            boolean warning,
            boolean continueOnError,
            String labelName,
            Object... labelParameters)
    {
        return new FieldValidationResult(ok, warning, continueOnError, labelName, convertParameters(labelParameters));
    }

    private static List<String> convertParameters(Object[] labelParameters) {
        if (labelParameters == null)
            return Collections.emptyList();

        var stringParameters = new ArrayList<String>();
        for (Object parameter: labelParameters)
            stringParameters.add(parameter.toString());  // * we do not want mutable objects as parameters
        return stringParameters;
    }

    /**
     * Creates a fatal error result: the data is invalid and the other checks are not run.
     * @param labelName the name of the label of the message.
     * @param labelParameters the parameters of the label, converted to strings; must not contain null.
     * @return the result.
     */
    public static FieldValidationResult fatal(String labelName, Object... labelParameters) {
        return new FieldValidationResult(
                false,
                false,
                false,
                labelName,
                convertParameters(labelParameters)
        );
    }

    /**
     * Creates an error result: the data is invalid, but the other checks are run.
     * @param labelName the name of the label of the message.
     * @param labelParameters the parameters of the label, converted to strings; must not contain null.
     * @return the result.
     */
    public static FieldValidationResult error(String labelName, Object... labelParameters) {
        return new FieldValidationResult(
                false,
                false,
                true,
                labelName,
                convertParameters(labelParameters)
        );
    }

    /**
     * Creates a warning result: the message is reported, but the data is valid.
     * @param labelName the name of the label of the message.
     * @param labelParameters the parameters of the label, converted to strings; must not contain null.
     * @return the result.
     */
    public static FieldValidationResult warning(String labelName, Object... labelParameters) {
        return new FieldValidationResult(
                true,
                true,
                true,
                labelName,
                convertParameters(labelParameters)
        );
    }

    /**
     * {@return true if the data is valid: the result is OK or a warning}
     */
    public boolean ok() {
        return ok;
    }

    /**
     * {@return true if the result is a warning}
     */
    public boolean isWarning() {
        return warning;
    }

    /**
     * {@return false if the result is a fatal error, which stops the other checks}
     */
    public boolean continueOnError() {
        return continueOnError;
    }

    /**
     * {@return the name of the label of the message, null for OK}
     */
    public String getLabelName() {
        return labelName;
    }

    /**
     * {@return the parameters of the label, as an unmodifiable list of strings; null for OK}
     */
    public List<Object> getLabelParameters() {
        return labelParameters;
    }

}
