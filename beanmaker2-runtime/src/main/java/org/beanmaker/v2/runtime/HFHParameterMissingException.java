package org.beanmaker.v2.runtime;

/**
 * Thrown by the getters of {@link HFHParameters} when a parameter that has no default value is read before it has
 * been set.
 */
public class HFHParameterMissingException extends IllegalArgumentException {

    /**
     * Creates the exception.
     * @param parameter the name of the missing parameter.
     */
    public HFHParameterMissingException(String parameter) {
        super("Parameter '" + parameter + "' cannot be retrieved without having been set first.");
    }
}
