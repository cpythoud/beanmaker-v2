package org.beanmaker.v2.runtime;

/**
 * Thrown by the per-package classes generated once by Beanmaker (such as LabelManager or LocalFileManager) until
 * the programmer implements their functions.
 */
public class MissingImplementationException extends RuntimeException {

    /**
     * Creates the exception.
     * @param origin the name of the function that must be implemented.
     */
    public MissingImplementationException(String origin) {
        super("Missing implementation for: " + origin);
    }

}
