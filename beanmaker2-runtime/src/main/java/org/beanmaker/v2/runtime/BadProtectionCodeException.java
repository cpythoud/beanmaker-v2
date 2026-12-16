package org.beanmaker.v2.runtime;

/**
 * Thrown by {@link DbBeanProtectedIdManager} when a protection code is missing or wrong.
 * <p>
 * Protection codes are an older mechanism, replaced by SIDs: see {@link SidManager}.
 */
public class BadProtectionCodeException extends RuntimeException {

    /**
     * Creates the exception for a bean that has no protection code.
     * @param bean the bean.
     */
    public BadProtectionCodeException(DbBeanWithProtectedIdInterface bean) {
        super("Missing protection code for bean " + bean.getClass().getName() + " #" + bean.getId());
    }

    /**
     * Creates the exception for a code that does not match the protection code of a bean.
     * @param bean the bean.
     * @param code the code received, can be null.
     */
    public BadProtectionCodeException(DbBeanWithProtectedIdInterface bean, final String code) {
        super("Bad protection code passed for bean " + bean.getClass().getName()
                + " #" + bean.getId()
                + (code == null ? "" : " (code = " + code + ")"));
    }

    /**
     * Creates the exception.
     * @param message the detail message.
     */
    public BadProtectionCodeException(String message) {
        super(message);
    }

}
