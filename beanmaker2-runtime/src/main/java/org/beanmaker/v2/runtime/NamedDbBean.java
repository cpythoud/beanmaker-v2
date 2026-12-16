package org.beanmaker.v2.runtime;

/**
 * A bean with a name in a single language.
 * @see Names
 */
public interface NamedDbBean extends DbBeanInterface {

    /**
     * {@return the name of the bean}
     */
    String getDisplayName();

}
