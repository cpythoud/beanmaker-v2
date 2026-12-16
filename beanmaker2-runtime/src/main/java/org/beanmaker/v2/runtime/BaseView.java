package org.beanmaker.v2.runtime;

/**
 * The base class of the views of a bean: holds the {@link DbBeanLocalization} that provides the labels in the
 * current language.
 */
public class BaseView {

    /**
     * The localization of the bean.
     */
    protected DbBeanLocalization dbBeanLocalization;

    /**
     * Creates a view.
     * @param dbBeanLocalization the localization of the bean.
     */
    public BaseView(DbBeanLocalization dbBeanLocalization) {
        this.dbBeanLocalization = dbBeanLocalization;
    }

    /**
     * Sets the current language.
     * @param language the language.
     */
    public void setLanguage(DbBeanLanguage language) {
        dbBeanLocalization.setLanguage(language);
    }

}
