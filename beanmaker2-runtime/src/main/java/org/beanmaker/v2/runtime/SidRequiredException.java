package org.beanmaker.v2.runtime;

/**
 * Thrown when a numeric ID is received from the outside for a bean that requires a SID
 * ({@link DbBeanParameters#requireSid()}).
 */
public class SidRequiredException extends RuntimeException {

    /**
     * Creates the exception with a default message.
     */
    public SidRequiredException() {
        super("SID required; numeric ID is not allowed");
    }

    /**
     * Creates the exception.
     * @param message the detail message.
     */
    public SidRequiredException(String message) {
        super(message);
    }

}
