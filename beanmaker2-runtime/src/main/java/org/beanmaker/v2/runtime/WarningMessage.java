package org.beanmaker.v2.runtime;

import java.util.List;

/**
 * A validation warning: reported to the user without invalidating the data.
 * @see FieldValidationResult#warning(String, Object...)
 */
public class WarningMessage extends PlatformMessage {

    /**
     * Creates a warning message about a field.
     * @param beanId the ID of the bean.
     * @param fieldName the name of the field.
     * @param fieldLabel the label of the field, as displayed in the form.
     * @param message the message.
     */
    public WarningMessage(long beanId, String fieldName, String fieldLabel, String message) {
        super(beanId, fieldName, fieldLabel, message);
    }

    /**
     * Creates a warning message about the bean as a whole, not about a particular field. Its field name and field label
     * are {@link #GLOBAL_MESSAGE_MARKER}.
     * @param beanId the ID of the bean.
     * @param message the message.
     */
    public WarningMessage(long beanId, String message) {
        super(beanId, message);
    }

    /**
     * Converts a list of warning messages to a JSON member {@code "warnings": [...]}.
     * @param warningMessages the messages, must not be empty.
     * @return the JSON member.
     * @throws IllegalArgumentException if the list is empty.
     * @deprecated Use {@link #toJsonArray(List)}, which returns a {@link org.json.JSONArray}.
     */
    @Deprecated
    public static String toJson(List<WarningMessage> warningMessages) {
        return PlatformMessage.toJson(warningMessages, "warnings");
    }

}
