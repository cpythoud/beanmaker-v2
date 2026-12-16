package org.beanmaker.v2.runtime;

/**
 * A bean whose name depends on the language.
 * @see Names
 */
public interface MultiLingualNamedDbBean extends DbBeanInterface {

    /**
     * Returns the name of the bean.
     * @param dbBeanLanguage the language of the name.
     * @return the name.
     */
    String getDisplayName(DbBeanLanguage dbBeanLanguage);

}
