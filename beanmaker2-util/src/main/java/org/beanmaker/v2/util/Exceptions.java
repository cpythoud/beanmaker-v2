package org.beanmaker.v2.util;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * This class contains methods related to the management of java Exception.
 */
public final class Exceptions {

    private Exceptions() { }

    /**
     * Takes any exception and returns its stack trace as a String, as printed by
     * {@link Throwable#printStackTrace()} (causes included).
     * @param throwable the run time or checked exception which stack trace we are interested in
     * @return the throwable stack trace as a String
     */
    public static String getStackTrace(Throwable throwable) {
        var stringWriter = new StringWriter();
        var printWriter = new PrintWriter(stringWriter);
        throwable.printStackTrace(printWriter);
        return stringWriter.toString();
    }

}
