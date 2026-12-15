package org.beanmaker.v2.util;

/**
 * Measures the time elapsed since its creation, for logging the duration of long operations.
 */
public final class ExecutionTimeRecorder {

    private final long startTime;

    /**
     * Creates a recorder and starts measuring.
     */
    public ExecutionTimeRecorder() {
        startTime = System.nanoTime();
    }

    /**
     * @return the number of whole seconds elapsed since the creation of this recorder.
     */
    public long getSeconds() {
        return (System.nanoTime() - startTime) / 1_000_000_000;
    }

}
