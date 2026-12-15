/**
 * Utility classes used by the code generator, the runtime and Beanmaker applications: string, date and file
 * helpers, decimal values, validation of user input, and a few others.
 */
@SuppressWarnings("module")
module org.beanmaker.v2.util {
    requires java.sql;
    requires java.naming;
    requires java.net.http;
    requires tools.jackson.databind;

    exports org.beanmaker.v2.util;
    exports org.beanmaker.v2.util.testing;
}
