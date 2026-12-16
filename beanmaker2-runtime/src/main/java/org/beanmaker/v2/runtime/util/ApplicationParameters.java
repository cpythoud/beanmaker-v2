package org.beanmaker.v2.runtime.util;

import org.beanmaker.v2.runtime.HtmlFormHelper;
import org.beanmaker.v2.util.Types;

import java.util.List;
import java.util.Map;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The application-wide parameters, a singleton initialized once when the application starts, for example from a
 * {@code ServletContextListener} with values read from a configuration file.
 * <p>
 * Values are stored as objects and can be read as strings, booleans or numbers. Reading a parameter before
 * {@link #initialize(Map)} has been called throws an {@link IllegalStateException}.
 */
public enum ApplicationParameters {
    /**
     * The single instance.
     */
    INSTANCE;

    private static final List<String> BOOLEAN_TRUE_VALUES = List.of("true", "yes", "on", "1");
    private static final List<String> BOOLEAN_FALSE_VALUES = List.of("false", "no", "off", "0");

    /**
     * The name of the parameter that gives the fully qualified class name of the {@link HtmlFormHelper} of the
     * application, used by {@link #getHtmlFormHelper()}.
     */
    public static final String HTML_HELPER_CLASS_NAME_PARAMETER = "htmlHelperClassName";

    private final ConcurrentHashMap<String, Object> parameters = new ConcurrentHashMap<>();
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    /**
     * Initializes the parameters. Can only be called once.
     * @param initialParameters the parameters, by name; null values are not allowed.
     * @throws IllegalStateException if the parameters are already initialized.
     */
    public void initialize(Map<String, Object> initialParameters) {
        if (!initialized.compareAndSet(false, true)) {
            throw new IllegalStateException("ApplicationParameters already initialized");
        }
        parameters.putAll(initialParameters);
    }

    /**
     * Returns the value of a parameter.
     * @param key the name of the parameter.
     * @return the value, or null if the parameter does not exist.
     * @throws IllegalStateException if the parameters are not initialized.
     */
    public Object get(String key) {
        ensureInitialized();
        return parameters.get(key);
    }

    /**
     * Checks whether a parameter exists.
     * @param key the name of the parameter.
     * @return true if it exists.
     * @throws IllegalStateException if the parameters are not initialized.
     */
    public boolean hasParameter(String key) {
        ensureInitialized();
        return parameters.containsKey(key);
    }

    /**
     * Returns the value of a parameter as a string.
     * @param key the name of the parameter.
     * @return the value, converted with {@code toString()}, or null if the parameter does not exist.
     * @throws IllegalStateException if the parameters are not initialized.
     */
    public String getAsString(String key) {
        ensureInitialized();
        Object value = parameters.get(key);
        return value == null ? null : value.toString();
    }

    /**
     * Returns the value of a parameter as a boolean: true, yes, on or 1; false, no, off or 0 (lower case).
     * @param key the name of the parameter.
     * @return the value.
     * @throws IllegalStateException if the parameters are not initialized or the parameter does not exist.
     * @throws IllegalArgumentException if the value is not a boolean.
     */
    public boolean getAsBoolean(String key) {
        ensureExisting(key);
        String value = getAsString(key);

        if (BOOLEAN_TRUE_VALUES.contains(value))
            return true;
        if (BOOLEAN_FALSE_VALUES.contains(value))
            return false;

        throw new IllegalArgumentException("Invalid boolean value: " + value);
    }

    /**
     * Returns the value of a parameter as an int.
     * @param key the name of the parameter.
     * @return the value.
     * @throws IllegalStateException if the parameters are not initialized or the parameter does not exist.
     * @throws NumberFormatException if the value is not an int.
     */
    public int getAsInt(String key) {
        ensureExisting(key);
        return Integer.parseInt(getAsString(key));
    }

    /**
     * Returns the value of a parameter as a long.
     * @param key the name of the parameter.
     * @return the value.
     * @throws IllegalStateException if the parameters are not initialized or the parameter does not exist.
     * @throws NumberFormatException if the value is not a long.
     */
    public long getAsLong(String key) {
        ensureExisting(key);
        return Long.parseLong(getAsString(key));
    }

    /**
     * Returns the value of a parameter as an ID, for example the ID of a record that the application needs.
     * @param key the name of the parameter.
     * @return the ID.
     * @throws IllegalStateException if the parameters are not initialized or the parameter does not exist.
     * @throws NumberFormatException if the value is not a number.
     */
    public long getId(String key) {
        return getAsLong(key);
    }

    private void ensureInitialized() {
        if (!initialized.get()) {
            throw new IllegalStateException("ApplicationParameters not initialized");
        }
    }

    private void ensureExisting(String key) {
        ensureInitialized();
        if (!parameters.containsKey(key))
            throw new IllegalStateException("No value specified for key: " + key);
    }

    /**
     * Creates the HTML form helper of the application, from the class name in the parameter
     * {@value #HTML_HELPER_CLASS_NAME_PARAMETER}. A new instance is created at each call.
     * @return the HTML form helper.
     * @throws IllegalStateException if the parameters are not initialized or the parameter does not exist, or if the
     *         class cannot be instantiated.
     * @throws IllegalArgumentException if the class cannot be found or is not an HtmlFormHelper.
     */
    public HtmlFormHelper getHtmlFormHelper() {
        ensureInitialized();
        String className = getAsString(HTML_HELPER_CLASS_NAME_PARAMETER);
        if (className == null)
            throw new IllegalStateException("No HTML helper class name specified");

        return Types.createInstanceOf(className, HtmlFormHelper.class);
    }

}
