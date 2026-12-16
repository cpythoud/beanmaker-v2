package org.beanmaker.v2.runtime;

/**
 * An object that provides a language, for example an object of the application that knows the language of the
 * current user.
 */
public interface DbBeanLanguageProvider {

    /**
     * {@return the language}
     */
    DbBeanLanguage getProvidedDbBeanLanguage();

}
