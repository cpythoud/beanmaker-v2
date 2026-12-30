package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.FormTag;
import org.beanmaker.v2.codegen.html.Tag;

import org.beanmaker.v2.util.HTMLText;

import javax.servlet.ServletContext;
import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;

/**
 * The base class of the HTML views of beans, extended by the generated package-wide {@code HTMLView} class and then by
 * each {@code BeanHTMLViewBase}.
 * <p>
 * A view wraps an editor and shares its {@link DbBeanLocalization}. It produces the HTML form of the bean, in a
 * fixed sequence of overridable steps (see {@code getHtmlFormTag()} in the generated code):
 * {@link #getFormStart()}, {@link #getFormElementsContainer(Tag)}, {@link #composeErrorContainer(Tag)},
 * {@link #composeHiddenSubmitField(Tag)}, one function per field, {@link #composeAdditionalHtmlFormFields(Tag)},
 * {@link #getFormButtonsContainer(Tag)}, {@link #composeButtons(Tag)} and {@link #finalizeForm(FormTag, Tag, Tag)}.
 * The elements are created by the {@link HtmlFormHelper} of the view.
 * <p>
 * It also processes a submitted form: {@code setAllFields()} copies the submitted values into the editor,
 * {@link #isDataOK()} validates them and copies the messages into the view, and {@link #updateDB()} saves them.
 */
public abstract class BaseHTMLView extends BaseEditableView implements DbBeanHTMLViewInterface {

    /**
     * The helper that creates the form elements; a {@link Bootstrap3HTMLFormHelper} by default. As this class is
     * deprecated and the default will change, each application should choose its helper: replace it in the constructor
     * of the generated {@code HTMLView} class to change the helper of the whole package.
     */
    // ? Switch to Bootstrap5HTMLFormHelper when it supports file fields and horizontal forms.
    @SuppressWarnings("deprecation")
    protected HtmlFormHelper htmlFormHelper = new Bootstrap3HTMLFormHelper();
    /**
     * The servlet context, if the view runs in a web application; null otherwise.
     */
    protected ServletContext servletContext = null;

    private final DbBeanEditor editor;

    /**
     * The name of the form, used in the HTML names and IDs; the name of the bean class by default.
     */
    protected String formName;
    /**
     * True for a horizontal form; false by default.
     */
    protected boolean horizontal = false;
    /**
     * True for a read-only form; false by default.
     */
    protected boolean readonly = false;
    /**
     * True if the buttons are displayed outside the form; false by default.
     */
    protected boolean displayButtonsSeparately = false;
    /**
     * True if the form identifies the bean by its SID instead of its ID; false by default.
     */
    protected boolean useSid = false;

    /**
     * The size above which uploaded files are written to disk instead of being kept in memory, in bytes.
     * @see HttpRequestParameters#DEFAULT_UPLOADED_FILE_SIZE_THRESHOLD
     */
    protected int uploadedFileSizeThreshold = HttpRequestParameters.DEFAULT_UPLOADED_FILE_SIZE_THRESHOLD;

    /**
     * Creates a view.
     * @param editor the editor of the bean.
     * @param dbBeanLocalization the localization of the bean, shared with the editor.
     */
    public BaseHTMLView(DbBeanEditor editor, DbBeanLocalization dbBeanLocalization) {
        super(dbBeanLocalization);
        this.editor = editor;
        formName = dbBeanLocalization.getBeanClassName();
    }

    /**
     * Sets the servlet context, needed for example to locate uploaded files.
     * @param servletContext the servlet context.
     */
    public void setServletContext(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    /**
     * Returns a request parameter with &lt;, &gt; and &amp; escaped.
     * @param request the request.
     * @param parameterName the name of the parameter.
     * @return the escaped value, or null if the parameter is missing.
     * @deprecated data values are now escaped when they are written to the HTML output (see
     * {@link AbstractHtmlFormHelper#escapeDataValue(String)} and {@link DbBeanFormatter#escapeDataValue(String)}):
     * escaping them on input as well would escape them twice. Use {@link HttpRequestParameters} instead.
     */
    @Deprecated
    protected String getParameter(ServletRequest request, String parameterName) {
        String value = request.getParameter(parameterName);
        if (value == null)
            return null;

        return HTMLText.escapeEssentialHTMLtext(value);
    }

    @Override
    public void resetId() {
        editor.resetId();
    }

    @Override
    public void setId(long id) {
        editor.setId(id);
    }

    @Override
    public void setIdOrSid(String idOrSid) {
        editor.setIdOrSid(idOrSid);
    }

    @Override
    public long getId() {
        return editor.getId();
    }

    @Override
    public String getSid() {
        return editor.getSid();
    }

    @Override
    public String getIdOrSid() {
        return editor.getIdOrSid();
    }

    /**
     * Sets the name of the form, used in the HTML names and IDs.
     * @param formName the name of the form.
     */
    public void setFormName(String formName) {
        this.formName = formName;
    }

    /**
     * Sets whether the form is horizontal (labels beside the fields).
     * @param horizontal true for a horizontal form.
     */
    public void setHorizontal(boolean horizontal) {
        this.horizontal = horizontal;
    }

    /**
     * Sets whether the form is read-only.
     * @param readonly true for a read-only form.
     */
    public void setReadonly(boolean readonly) {
        this.readonly = readonly;
    }

    /**
     * Sets whether the buttons are displayed outside the form (see {@link #getStandaloneFormButtons()}).
     * @param displayButtonsSeparately true to display the buttons separately.
     */
    public void setDisplayButtonsSeparately(boolean displayButtonsSeparately) {
        this.displayButtonsSeparately = displayButtonsSeparately;
    }

    /**
     * Sets whether the form identifies the bean by its SID instead of its ID.
     * @param useSid true to use the SID.
     */
    public void useSid(boolean useSid) {
        this.useSid = useSid;
    }

    @Override
    public String getHtmlForm() {
        return getHtmlFormTag().toString();
    }

    /**
     * Creates the {@code <form>} element, horizontal or not.
     * @return the form.
     */
    protected FormTag getFormStart() {
        String idOrSid = SidManager.zeroOrSid(useSid ? editor.getSid() : editor.getId() + "");
        if (horizontal)
            return htmlFormHelper.getHorizontalForm(formName, idOrSid);

        return htmlFormHelper.getForm(formName, idOrSid);
    }

    /**
     * Returns the container of the fields, as given by the helper.
     * @param form the form.
     * @return the container, or the form itself if there is none.
     */
    protected Tag<?> getFormElementsContainer(Tag<?> form) {
        return htmlFormHelper.getFormElementsContainer(form);
    }

    /**
     * Adds the element in which the browser displays the error messages, as given by the helper.
     * @param form the form.
     */
    protected void composeErrorContainer(Tag<?> form) {
        String idOrSid = useSid ? editor.getSid() : editor.getId() + "";
        htmlFormHelper.addErrorMessagesContainer(form, formName, SidManager.zeroOrSid(idOrSid));
    }

    /**
     * Adds the hidden field {@code submitted<Bean>}, which contains the ID or SID of the bean.
     * @param form the form.
     */
    protected void composeHiddenSubmitField(Tag<?> form) {
        String idOrSid = SidManager.zeroOrSid(useSid ? editor.getSid() : editor.getId() + "");
        form.child(htmlFormHelper.getHiddenSubmitInput(formName, idOrSid));
    }

    /**
     * Hook to add application-specific fields after the fields of the bean. Does nothing by default.
     * @param form the form, or the container of its fields.
     */
    protected void composeAdditionalHtmlFormFields(Tag<?> form) { }

    /**
     * Returns the container of the buttons, as given by the helper.
     * @param form the form.
     * @return the container, or the form itself if there is none.
     */
    protected Tag<?> getFormButtonsContainer(Tag<?> form) {
        return htmlFormHelper.getFormButtonsContainer(form);
    }

    /**
     * Adds the buttons: the submit button, then the reset button.
     * @param form the form, or the container of its buttons.
     */
    protected void composeButtons(Tag<?> form) {
        composeSubmitButton(form);
        composeResetButton(form);
    }

    /**
     * {@return the parameters of the submit button; its label is the label submit_button}
     */
    protected HFHParameters getSubmitButtonParameters() {
        HFHParameters params = new HFHParameters();
        params.setBeanName(formName);
        params.setBeanIdOrSid(useSid ? editor.getSid() : editor.getId() + "");
        params.setButtonLabel(dbBeanLocalization.getLabel("submit_button"));
        return params;
    }

    /**
     * Adds the submit button.
     * @param form the form, or the container of its buttons.
     */
    protected void composeSubmitButton(Tag<?> form) {
        form.child(htmlFormHelper.getSubmitButton(getSubmitButtonParameters()));
    }

    /**
     * Hook to add a reset button. Does nothing by default.
     * @param form the form, or the container of its buttons.
     */
    protected void composeResetButton(Tag<?> form) { }

    /**
     * Assembles a form without buttons: adds the container of the fields to the form, if it is not the form itself.
     * @param form the form.
     * @param formElementsContainer the container of the fields.
     * @return the form.
     */
    protected FormTag finalizeForm(FormTag form, Tag<?> formElementsContainer) {
        if (form != formElementsContainer)
            form.child(formElementsContainer);

        return form;
    }

    /**
     * Assembles a form: adds the containers of the fields and of the buttons to the form, if they are not the form
     * itself.
     * @param form the form.
     * @param formElementsContainer the container of the fields.
     * @param formButtonsContainer the container of the buttons.
     * @return the form.
     */
    protected FormTag finalizeForm(FormTag form, Tag<?> formElementsContainer, Tag<?> formButtonsContainer) {
        if (form != formElementsContainer)
            form.child(formElementsContainer);
        if (form != formButtonsContainer)
            form.child(formButtonsContainer);

        return form;
    }

    @Override
    public String getStandaloneFormButtons() {
        return getStandaloneFormButtonsTag().toString();
    }

    @Override
    public Tag<?> getStandaloneFormButtonsTag() {
        var buttons = getStandaloneFormButtonsContainer();
        composeButtons(buttons);
        return buttons;
    }

    /**
     * {@return the container of the buttons, when they are displayed outside the form, as given by the helper}
     */
    protected Tag<?> getStandaloneFormButtonsContainer() {
        return htmlFormHelper.getStandaloneFormButtonsContainer();
    }

    @Override
    public void setAllFields(ServletRequest request) {
        setAllFields((HttpServletRequest) request);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Uploaded files larger than {@link #uploadedFileSizeThreshold} are written to disk.
     */
    @Override
    public void setAllFields(HttpServletRequest request) {
        setAllFields(new HttpRequestParameters(request, uploadedFileSizeThreshold));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isDataOK() {
        boolean ok = editor.isDataOK();
        errorMessages.clear();
        errorMessages.addAll(editor.getErrorMessages());
        warningMessages.clear();
        warningMessages.addAll(editor.getWarningMessages());

        return ok;
    }

    @Override
    public void updateDB() {
        editor.updateDB();
    }

    @Override
    public void reset() {
        editor.reset();
    }

    @Override
    public void fullReset() {
        editor.fullReset();
    }

    @Override
    public void delete() {
        editor.delete();
    }

}
