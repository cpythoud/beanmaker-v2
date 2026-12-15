package org.beanmaker.v2.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import java.time.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Processes is a utility class that provides methods for executing external processes and retrieving their output.
 *
 * <p>Every process started here:
 * <ul>
 *   <li>has its stdin closed, so it can never wait for input;</li>
 *   <li>has its stderr redirected (discarded by default), so a chatty process can never block
 *       on a full, unread stderr pipe;</li>
 *   <li>has its stdout drained on a separate thread, so stdout can never fill up either;</li>
 *   <li>is bounded by a timeout: on expiry it gets SIGTERM, then SIGKILL after a grace period.</li>
 * </ul>
 */
public final class Processes {

    /** Timeout used by the legacy methods that take no explicit timeout. */
    public static final Duration DEFAULT_TIMEOUT = Duration.ofMinutes(5);

    /** Time a process is given to exit after SIGTERM before it is killed with SIGKILL. */
    private static final Duration TERMINATION_GRACE = Duration.ofSeconds(15);

    private Processes() { }

    /**
     * Result of a finished external process.
     *
     * @param exitCode the process exit code
     * @param lines    the lines the process wrote to stdout
     */
    public record Result(int exitCode, List<String> lines) {
        /**
         * @return true if the exit code is 0.
         */
        public boolean success() {
            return exitCode == 0;
        }
    }

    /** Thrown when an external process does not finish within its timeout. It has been terminated. */
    public static class ProcessTimeoutException extends RuntimeException {
        /**
         * @param cmd the command that timed out.
         * @param timeout the timeout that expired.
         */
        public ProcessTimeoutException(List<String> cmd, Duration timeout) {
            super("Process did not finish within " + timeout + " and was terminated: " + String.join(" ", cmd));
        }
    }

    /**
     * Executes an external process with a timeout, discarding its stderr.
     *
     * @param cmd     the command and its arguments
     * @param timeout maximum time the process may run
     * @return exit code and stdout lines
     * @throws ProcessTimeoutException if the timeout expires (the process is terminated first)
     */
    public static Result run(List<String> cmd, Duration timeout) {
        return run(cmd, timeout, ProcessBuilder.Redirect.DISCARD);
    }

    /**
     * Executes an external process with a timeout.
     *
     * @param cmd     the command and its arguments
     * @param timeout maximum time the process may run
     * @param stderr  where to send stderr, e.g. {@code Redirect.DISCARD} or {@code Redirect.appendTo(logFile)};
     *                must not be {@code Redirect.PIPE}, since nothing would read it
     * @return exit code and stdout lines
     * @throws ProcessTimeoutException if the timeout expires (the process is terminated first)
     */
    public static Result run(List<String> cmd, Duration timeout, ProcessBuilder.Redirect stderr) {
        if (stderr == ProcessBuilder.Redirect.PIPE)
            throw new IllegalArgumentException("stderr must not be PIPE: nothing would drain it");

        var processBuilder = new ProcessBuilder(cmd);
        processBuilder.redirectError(stderr);
        Process process;
        try {
            process = processBuilder.start();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }

        closeQuietly(process.getOutputStream());

        var stdoutReader = new FutureTask<>(() -> readLines(process.getInputStream()));
        var readerThread = new Thread(stdoutReader, "process-stdout-reader");
        readerThread.setDaemon(true);
        readerThread.start();

        try {
            if (!process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                terminate(process);
                throw new ProcessTimeoutException(cmd, timeout);
            }
            // * The process has exited; stdout reaches EOF unless a grandchild still holds the pipe.
            return new Result(
                    process.exitValue(),
                    stdoutReader.get(TERMINATION_GRACE.toMillis(), TimeUnit.MILLISECONDS)
            );
        } catch (InterruptedException ex) {
            terminate(process);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while waiting for: " + String.join(" ", cmd), ex);
        } catch (ExecutionException ex) {
            var cause = ex.getCause();
            if (cause instanceof IOException ioException)
                throw new UncheckedIOException(ioException);
            throw new RuntimeException(cause);
        } catch (TimeoutException ex) {
            stdoutReader.cancel(true);
            throw new RuntimeException("Process exited but its stdout stayed open: " + String.join(" ", cmd), ex);
        }
    }

    /**
     * Executes an external process and returns the output as a string.
     * Uses {@link #DEFAULT_TIMEOUT}; stderr is discarded.
     *
     * @param cmd The list of command-line arguments to be executed. Each element represents a separate argument.
     * @return The output of the external process as a string.
     * @throws ProcessTimeoutException If the process does not finish within {@link #DEFAULT_TIMEOUT}.
     */
    public static String runExternalProcess(List<String> cmd) {
        var output = new StringBuilder();
        for (var line : run(cmd, DEFAULT_TIMEOUT).lines()) {
            output.append(line);
            output.append(System.lineSeparator());
        }
        return output.toString();
    }

    /**
     * Executes an external process and returns the output as a list of strings.
     * Uses {@link #DEFAULT_TIMEOUT}; stderr is discarded.
     *
     * @param cmd The list of command-line arguments to be executed. Each element represents a separate argument.
     * @return The output of the external process as a list of strings.
     * @throws ProcessTimeoutException If the process does not finish within {@link #DEFAULT_TIMEOUT}.
     */
    public static List<String> runExternalProcessAndReturnList(List<String> cmd) {
        return run(cmd, DEFAULT_TIMEOUT).lines();
    }

    private static List<String> readLines(InputStream stream) throws IOException {
        var lines = new ArrayList<String>();
        try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null)
                lines.add(line);
        }
        return lines;
    }

    /** SIGTERM first so the process can release locks cleanly; SIGKILL only if it ignores that. */
    private static void terminate(Process process) {
        process.destroy();
        try {
            if (!process.waitFor(TERMINATION_GRACE.toMillis(), TimeUnit.MILLISECONDS))
                process.destroyForcibly();
        } catch (InterruptedException ex) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
        }
    }

    private static void closeQuietly(java.io.Closeable closeable) {
        try {
            closeable.close();
        } catch (IOException ignored) {
            // * nothing useful to do
        }
    }

}
