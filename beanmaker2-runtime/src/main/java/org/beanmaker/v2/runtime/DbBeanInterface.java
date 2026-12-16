package org.beanmaker.v2.runtime;

/**
 * Implemented by every read-only bean (the generated {@code BeanBase} classes).
 * <p>
 * Many runtime functions are generic on this interface, so that they work on all the beans of an application.
 */
public interface DbBeanInterface extends CodeBasedReference {

    /**
     * Returns the name of the bean, as used in drop-down lists ({@link IdNamePair}) and in titles.
     * @param language the language in which the name is wanted, for beans whose name is multilingual.
     * @return the name of the bean.
     */
    String getNameForIdNamePairsAndTitles(DbBeanLanguage language);

}
