package org.beanmaker.v2.runtime;

import java.util.List;

/**
 * A validation error, as produced by the validation of an editor and sent to the browser in the JSON response of a
 * form submission.
 * @see FieldValidationResult
 */
public class ErrorMessage extends PlatformMessage {

	/**
	 * Creates an error message about a field.
	 * @param beanId the ID of the bean.
	 * @param fieldName the name of the field.
	 * @param fieldLabel the label of the field, as displayed in the form.
	 * @param message the message.
	 */
	public ErrorMessage(long beanId, String fieldName, String fieldLabel, String message) {
		super(beanId, fieldName, fieldLabel, message);
	}

    /**
     * Creates an error message about the bean as a whole, not about a particular field. Its field name and field label
     * are {@link #GLOBAL_MESSAGE_MARKER}.
     * @param beanId the ID of the bean.
     * @param message the message.
     */
    public ErrorMessage(long beanId, String message) {
        super(beanId, message);
    }

    /**
     * Converts a list of error messages to a JSON member {@code "errors": [...]}.
     * @param errorMessages the messages, must not be empty.
     * @return the JSON member.
     * @throws IllegalArgumentException if the list is empty.
     * @deprecated Use {@link #toJsonArray(List)}, which returns a {@link org.json.JSONArray}.
     */
    @Deprecated
    public static String toJson(List<ErrorMessage> errorMessages) {
        return PlatformMessage.toJson(errorMessages, "errors");
    }

}
