package org.beanmaker.v2.runtime;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/**
 * Common part of {@link ErrorMessage} and {@link WarningMessage}: a message about a field of a bean, or about the
 * bean as a whole.
 * <p>
 * Use this type for code that handles errors and warnings in the same way. It cannot be instantiated or extended
 * directly: a message is always an error or a warning.
 */
public class PlatformMessage {

    /**
     * The field name and field label of a message that is not about a particular field.
     */
    public static final String GLOBAL_MESSAGE_MARKER = "__GLOBAL__";

    private final long beanId;
    private final String fieldName;
    private final String fieldLabel;
    private final String message;

    PlatformMessage(long beanId, String fieldName, String fieldLabel, String message) {
        this.beanId = beanId;
        this.fieldName = fieldName;
        this.fieldLabel = fieldLabel;
        this.message = message;
    }

    PlatformMessage(long beanId, String message) {
        this(beanId, GLOBAL_MESSAGE_MARKER, GLOBAL_MESSAGE_MARKER, message);
    }

    /**
     * {@return the ID of the bean the message is about}
     */
    public long getBeanId() {
        return beanId;
    }

    /**
     * {@return the name of the field the message is about, or GLOBAL_MESSAGE_MARKER}
     */
    public String getFieldName() {
        return fieldName;
    }

    /**
     * {@return the label of the field the message is about, or GLOBAL_MESSAGE_MARKER}
     */
    public String getFieldLabel() {
        return fieldLabel;
    }

    /**
     * {@return the text of the message}
     */
    public String getMessage() {
        return message;
    }

    /**
     * Converts the message to a JSON object. The values are not escaped.
     * @return the JSON object, as a string.
     * @deprecated Use {@link #toJsonObject()}, which escapes the values correctly.
     */
    @Deprecated
    public String toJson() {
        return "{ \"idBean\": %d, \"fieldName\": \"%s\", \"fieldLabel\": \"%s\", \"message\": \"%s\" }"
                .formatted(beanId, fieldName, fieldLabel, message);
    }

    /**
     * Converts the message to a JSON object with the members {@code idBean}, {@code fieldName}, {@code fieldLabel}
     * and {@code message}.
     * @return the JSON object.
     */
    public JSONObject toJsonObject() {
        return new JSONObject()
                .put("idBean", beanId)
                .put("fieldName", fieldName)
                .put("fieldLabel", fieldLabel)
                .put("message", message);
    }

    @Override
    public String toString() {
        return "%s{beanId=%d, fieldName='%s', fieldLabel='%s', message='%s'}"
                .formatted(getClass().getName(), beanId, fieldName, fieldLabel, message);
    }

    /**
     * Converts a list of messages to a string, one message per line, for debugging.
     * @param messages the messages.
     * @param <M> the type of the messages.
     * @return the messages, each followed by a new line.
     */
    public static <M extends PlatformMessage> String toStrings(List<M> messages) {
        var buf = new StringBuilder();

        for (M message : messages)
            buf.append(message).append("\n");

        return buf.toString();
    }

    /**
     * Converts a list of messages to a JSON member, whose name is jsonKey and whose value is an array of messages.
     * The values are not escaped.
     * @param messages the messages, must not be empty.
     * @param jsonKey the name of the JSON member.
     * @param <T> the type of the messages.
     * @return the JSON member.
     * @throws IllegalArgumentException if the list is empty.
     * @deprecated Use {@link #toJsonArray(List)}, which escapes the values correctly.
     */
    @Deprecated
    public static <T extends PlatformMessage> String toJson(List<T> messages, String jsonKey) {
        if (messages.isEmpty())
            throw new IllegalArgumentException("List of messages is empty.");

        StringBuilder buf = new StringBuilder();

        buf.append("\"").append(jsonKey).append("\": [ ");

        for (T message : messages) {
            buf.append(message.toJson()).append(", ");
        }

        buf.delete(buf.length() - 2, buf.length()); // Remove the trailing comma and space
        buf.append(" ]");

        return buf.toString();
    }

    /**
     * Converts a list of messages to a JSON array of objects (see {@link #toJsonObject()}).
     * @param messages the messages, must not be empty.
     * @param <T> the type of the messages.
     * @return the JSON array.
     * @throws IllegalArgumentException if the list is empty.
     */
    public static <T extends PlatformMessage> JSONArray toJsonArray(List<T> messages) {
        if (messages.isEmpty())
            throw new IllegalArgumentException("List of messages is empty.");

        var jsonArray = new JSONArray();

        for (T message: messages)
            jsonArray.put(message.toJsonObject());

        return jsonArray;
    }

}
