package org.beanmaker.v2.util.testing;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * An {@link java.util.concurrent.ExecutorService} for unit tests that runs each task immediately in the calling
 * thread, so that code submitting tasks can be tested synchronously. {@link #awaitTermination(long, TimeUnit)}
 * returns at once and marks the service as terminated.
 */
public class MockExecutorService extends AbstractExecutorService {

    /**
     * Creates a running executor.
     */
    public MockExecutorService() { }

    private boolean shutdown = false;
    private boolean terminated = false;

    @Override
    public void execute(Runnable command) {
        command.run();
    }

    @Override
    public void shutdown() {
        shutdown = true;
    }

    @Override
    public List<Runnable> shutdownNow() {
        shutdown = true;
        return Collections.emptyList();
    }

    @Override
    public boolean isShutdown() {
        return shutdown;
    }

    @Override
    public boolean isTerminated() {
        return terminated;
    }

    @Override
    public boolean awaitTermination(long timeout, TimeUnit unit) {
        terminated = true;
        return true;
    }


}
