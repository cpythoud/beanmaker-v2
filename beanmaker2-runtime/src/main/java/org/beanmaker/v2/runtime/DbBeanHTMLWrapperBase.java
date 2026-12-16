package org.beanmaker.v2.runtime;

/**
 * The base class of the generated {@code BeanHTMLWrapperBase} classes, which expose a bean and its form to JSP pages
 * through JavaBean-style setters and getters.
 * <p>
 * A page sets the language and the bean (with {@code setId()}, {@code setSid()} or {@code setIdOrSid()}), then
 * reads properties such as {@link #getForm()} or {@link #getDisplayName()}.
 */
public abstract class DbBeanHTMLWrapperBase {

    private DbBeanInterface bean;
    private DbBeanLanguage language;

    /**
     * Sets the bean of the wrapper; called by the generated setters.
     * @param bean the bean.
     */
    protected void setBean(DbBeanInterface bean) {
        this.bean = bean;
    }

    /**
     * Sets the language.
     * @param language the language.
     */
    public void setLanguage(DbBeanLanguage language) {
        this.language = language;
    }

    /**
     * Sets the bean, from its ID.
     * @param id the ID of the bean.
     */
    public abstract void setId(long id);

    /**
     * Sets the bean, from its SID.
     * @param sid the SID of the bean.
     * @throws UnsupportedOperationException if the bean has no SID, which is the default.
     */
    public void setSid(String sid) {
        throw new UnsupportedOperationException("No SID field in bean");
    }

    /**
     * Sets the bean, from its ID or SID. The default implementation only accepts IDs; generated wrappers of beans that
     * use SIDs override it.
     * @param idOrSid the ID or SID of the bean.
     * @throws NumberFormatException if idOrSid is not a number and the function is not overridden.
     */
    public void setIdOrSid(String idOrSid) {
        setId(Long.parseLong(idOrSid));
    }

    /**
     * Sets the bean, from its code.
     * @param code the code of the bean.
     * @throws UnsupportedOperationException if the bean cannot be identified by a code, which is the default.
     */
    public void setCode(String code) {
        throw new UnsupportedOperationException("Bean identification through code is unsupported");
    }

    /**
     * Returns the bean.
     * @return the bean.
     * @throws IllegalStateException if no bean is set.
     */
    protected DbBeanInterface getBean() {
        checkBean();
        return bean;
    }

    /**
     * Returns the language.
     * @return the language.
     * @throws IllegalStateException if no language is set.
     */
    public DbBeanLanguage getLanguage() {
        checkLanguage();
        return language;
    }

    /**
     * {@return the ID of the bean, or 0 if no bean is set}
     */
    public long getId() {
        if (bean == null)
            return 0;

        return bean.getId();
    }

    /**
     * Returns the SID of the bean.
     * @return the SID.
     * @throws UnsupportedOperationException if the bean has no SID, which is the default.
     */
    public String getSid() {
        throw new UnsupportedOperationException("No SID field in bean");
    }

    /**
     * {@return the ID of the bean, as a string; overridden by generated wrappers of beans that use SIDs}
     */
    public String getIdOrSid() {
        return Long.toString(getId());
    }

    /**
     * Returns the SID of the bean if it uses SIDs, its ID otherwise.
     * @param parameters the parameters of the bean.
     * @return the SID or the ID.
     */
    protected String getIdOrSid(DbBeanParameters parameters) {
        if (parameters.useSids())
            return getSid();

        return Long.toString(getId());
    }

    /**
     * {@return true if no bean is set}
     */
    protected boolean noBeanYet() {
        return bean == null;
    }

    /**
     * Checks that a bean is set.
     * @throws IllegalStateException if no bean is set.
     */
    protected void checkBean() {
        if (bean == null)
            throw new IllegalStateException("No bean set");
    }

    /**
     * Checks that a language is set.
     * @throws IllegalStateException if no language is set.
     */
    protected void checkLanguage() {
        if (language == null)
            throw new IllegalStateException("No language set");
    }

    /**
     * Checks that a bean and a language are set.
     * @throws IllegalStateException if no bean or no language is set.
     */
    protected void checkParameters() {
        checkBean();
        checkLanguage();
    }

    /**
     * {@return the HTML view of the bean}
     */
    protected abstract DbBeanHTMLViewInterface getHtmlView();

    /**
     * {@return the HTML code of the form of the bean}
     */
    public String getForm() {
        return getHtmlView().getHtmlForm();
    }

    /**
     * Returns the name of the bean, in the language of the wrapper, not escaped.
     * @return the name.
     * @throws IllegalStateException if no bean or no language is set.
     */
    public String getDisplayName() {
        checkParameters();
        return getBean().getNameForIdNamePairsAndTitles(language);
    }

    /**
     * Removes the bean from the wrapper.
     */
    public void resetBean() {
        bean = null;
    }

}
