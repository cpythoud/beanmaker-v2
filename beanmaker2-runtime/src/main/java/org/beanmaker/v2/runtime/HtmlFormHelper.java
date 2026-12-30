package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.ButtonTag;
import org.beanmaker.v2.codegen.html.DivTag;
import org.beanmaker.v2.codegen.html.FormTag;
import org.beanmaker.v2.codegen.html.InputTag;
import org.beanmaker.v2.codegen.html.Tag;

/**
 * Creates the elements of HTML forms: a strategy that decides the exact markup and CSS classes of each kind of
 * form element, so that forms match the CSS framework of an application.
 * <p>
 * A view ({@link BaseHTMLView}) describes each element with an {@link HFHParameters} object and asks its helper
 * for the corresponding tag. The helper also keeps the form-wide settings: inline, horizontal or read-only forms,
 * the extensions added to the labels of required fields, the input types used for dates, times and numbers, etc.
 * <p>
 * Ideally, each application has its own helper, usually extending {@link Bootstrap5HTMLFormHelper} or
 * {@link AbstractHtmlFormHelper}, installed once for the whole package in the constructor of the generated class
 * {@code HTMLView}.
 * @see AbstractHtmlFormHelper
 */
public interface HtmlFormHelper {

    /**
     * The key, in the map of {@link HFHParameters#setOptionGroupSelectPairs(java.util.Map)}, of the options that do not
     * belong to an option group.
     */
    String SELECT_OFF_GROUP_MAP_KEY = "__ROOT__";

    /**
     * Creates the {@code <form>} element of a bean.
     * @param beanName the name of the bean, used for the name, the ID and the CSS classes of the form.
     * @param id the ID of the bean, 0 for a new bean.
     * @return the form.
     * @deprecated Use {@link #getForm(String, String)}, which accepts SIDs.
     */
    @Deprecated
    FormTag getForm(String beanName, long id);
    /**
     * Creates the {@code <form>} element of a bean, for a horizontal form (labels beside the fields).
     * @param beanName the name of the bean, used for the name, the ID and the CSS classes of the form.
     * @param id the ID of the bean, 0 for a new bean.
     * @return the form.
     * @deprecated Use {@link #getHorizontalForm(String, String)}, which accepts SIDs.
     */
    @Deprecated
    FormTag getHorizontalForm(String beanName, long id);
    /**
     * Creates the {@code <form>} element of a bean, for an inline form (all the fields on one line).
     * @param beanName the name of the bean, used for the name, the ID and the CSS classes of the form.
     * @param id the ID of the bean, 0 for a new bean.
     * @return the form.
     * @deprecated Use {@link #getInlineForm(String, String)}, which accepts SIDs.
     */
    @Deprecated
    FormTag getInlineForm(String beanName, long id);

    /**
     * Creates the {@code <form>} element of a bean, and resets the inline and horizontal settings of the helper.
     * @param beanName the name of the bean, used for the name, the ID and the CSS classes of the form.
     * @param idOrSid the ID or SID of the bean, "0" for a new bean.
     * @return the form.
     */
    FormTag getForm(String beanName, String idOrSid);
    /**
     * Creates the {@code <form>} element of a bean, for a horizontal form (labels beside the fields), and sets the
     * helper in horizontal mode for the elements that follow.
     * @param beanName the name of the bean, used for the name, the ID and the CSS classes of the form.
     * @param idOrSid the ID or SID of the bean, "0" for a new bean.
     * @return the form.
     */
    FormTag getHorizontalForm(String beanName, String idOrSid);
    /**
     * Creates the {@code <form>} element of a bean, for an inline form (all the fields on one line), and sets the
     * helper
     * in inline mode for the elements that follow.
     * @param beanName the name of the bean, used for the name, the ID and the CSS classes of the form.
     * @param idOrSid the ID or SID of the bean, "0" for a new bean.
     * @return the form.
     */
    FormTag getInlineForm(String beanName, String idOrSid);

    /**
     * Sets whether the next elements are created for an inline form.
     * @param inline true for an inline form.
     */
    void setInline(boolean inline);
    /**
     * {@return true if the elements are created for an inline form}
     */
    boolean isInline();

    /**
     * Sets whether the next elements are created for a horizontal form.
     * @param horizontal true for a horizontal form.
     */
    void setHorizontal(boolean horizontal);
    /**
     * {@return true if the elements are created for a horizontal form}
     */
    boolean isHorizontal();

    /**
     * Sets whether the form is read-only. A read-only form has different names, IDs and CSS classes, so that it can
     * appear in the same page as an editable form of the same bean.
     * @param readonly true for a read-only form.
     */
    void setReadonly(boolean readonly);
    /**
     * {@return true if the form is read-only}
     */
    boolean isReadonly();
    /**
     * Sets the text added to the name, the ID and the main CSS class of a read-only form.
     * @param readonlyExtension the extension.
     */
    void setReadonlyExtension(String readonlyExtension);
    /**
     * {@return the text added to the name, the ID and the main CSS class of a read-only form}
     */
    String getReadonlyExtension();
    /**
     * Sets an extra CSS class for read-only forms.
     * @param readonlyFormCssClass the CSS class, or null for none.
     */
    void setReadonlyFormCssClass(String readonlyFormCssClass);
    /**
     * {@return the extra CSS class of read-only forms, or null}
     */
    String getReadonlyFormCssClass();
    /**
     * Sets the text added to the IDs of the fields of a read-only form.
     * @param readonlyPostfix the postfix.
     */
    void setReadonlyPostfix(String readonlyPostfix);
    /**
     * {@return the text added to the IDs of the fields of a read-only form}
     */
    String getReadonlyPostfix();

    /**
     * Sets extra CSS classes added to every form.
     * @param extraFormCssClasses the CSS classes, separated by spaces, or null for none.
     */
    void setExtraFormCssClasses(String extraFormCssClasses);
    /**
     * {@return the extra CSS classes added to every form, or null}
     */
    String getExtraFormCssClasses();

    /**
     * {@return true if the forms are multipart forms, as required to upload files}
     */
    boolean htmlFormMultipart();
    /**
     * Sets whether the forms are multipart forms, as required to upload files. Generated views turn it on for beans
     * that have file fields.
     * @param htmlFormMultipart true for multipart forms.
     */
    void htmlFormMultipart(boolean htmlFormMultipart);

    /**
     * {@return the text added to the labels of optional fields}
     */
    String getNotRequiredExtension();
    /**
     * Sets the text added to the labels of optional fields.
     * @param notRequiredExtension the text, empty for none.
     */
    void setNotRequiredExtension(String notRequiredExtension);
    /**
     * {@return the text added to the labels of required fields, outside read-only forms}
     */
    String getRequiredExtension();
    /**
     * Sets the text added to the labels of required fields, outside read-only forms.
     * @param requiredExtension the text.
     */
    void setRequiredExtension(String requiredExtension);
    /**
     * {@return true if required fields get the HTML attribute {@code required}}
     */
    boolean useRequiredInHtml();
    /**
     * Sets whether required fields get the HTML attribute {@code required}, which makes the browser check them.
     * @param useRequiresInHtml true to add the attribute.
     */
    void useRequiredInHtml(boolean useRequiresInHtml);

    /**
     * Sets the input type used for date fields, instead of {@code date}.
     * @param inputTypeForDateFields the input type, or null to use {@code date}.
     */
    void setInputTypeForDateFields(InputTag.InputType inputTypeForDateFields);
    /**
     * {@return the input type used for date fields, or null for the default}
     */
    InputTag.InputType getInputTypeForDateFields();
    /**
     * Sets a CSS class added to editable date fields, for example to attach a date picker.
     * @param cssClassForDateFields the CSS class, or null for none.
     */
    void setCssClassForDateFields(String cssClassForDateFields);
    /**
     * {@return the CSS class added to editable date fields, or null}
     */
    String getCssClassForDateFields();
    /**
     * Sets the input type used for time fields, instead of {@code time}.
     * @param inputTypeForTimeFields the input type, or null to use {@code time}.
     */
    void setInputTypeForTimeFields(InputTag.InputType inputTypeForTimeFields);
    /**
     * {@return the input type used for time fields, or null for the default}
     */
    InputTag.InputType getInputTypeForTimeFields();
    /**
     * Sets a CSS class added to editable time fields, for example to attach a time picker.
     * @param cssClassForTimeFields the CSS class, or null for none.
     */
    void setCssClassForTimeFields(String cssClassForTimeFields);
    /**
     * {@return the CSS class added to editable time fields, or null}
     */
    String getCssClassForTimeFields();
    /**
     * Sets the input type used for number fields, instead of {@code number}.
     * @param inputTypeForNumberFields the input type, or null to use {@code number}.
     */
    void setInputTypeForNumberFields(InputTag.InputType inputTypeForNumberFields);
    /**
     * {@return the input type used for number fields, or null for the default}
     */
    InputTag.InputType getInputTypeForNumberFields();
    /**
     * Sets a CSS class added to number fields.
     * @param cssClassForNumberFields the CSS class, or null for none.
     */
    void setCssClassForNumberFields(String cssClassForNumberFields);
    /**
     * {@return the CSS class added to number fields, or null}
     */
    String getCssClassForNumberFields();
    /**
     * Sets the CSS class of file inputs.
     * @param cssClassForFileFields the CSS class, or null or empty for none.
     */
    void setCssClassForFileFields(String cssClassForFileFields);
    /**
     * {@return the CSS class of file inputs}
     */
    String getCssClassForFileFields();

    /**
     * Creates the hidden field {@code submitted<Bean>} that identifies the submitted bean.
     * @param beanName the name of the bean.
     * @param id the ID of the bean, 0 for a new bean.
     * @return the hidden field.
     * @deprecated Use {@link #getHiddenSubmitInput(String, String)}, which accepts SIDs.
     */
    @Deprecated
    Tag<?> getHiddenSubmitInput(String beanName, long id);

    /**
     * Creates the hidden field {@code submitted<Bean>} that identifies the submitted bean.
     * @param beanName the name of the bean.
     * @param idOrSid the ID or SID of the bean, "0" for a new bean.
     * @return the hidden field.
     */
    Tag<?> getHiddenSubmitInput(String beanName, String idOrSid);

    /**
     * Creates a check-box, with its label.
     * @param params the field, bean ID or SID, label, checked state, and optional value, suffix and CSS classes.
     * @return the element, ready to be added to the form.
     */
    Tag<?> getCheckboxField(HFHParameters params);
    /**
     * Creates a drop-down list, with its label. A read-only list is rendered as a read-only text input that contains
     * the name of the selected option.
     * @param params the field, bean ID or SID, label, options ({@link HFHParameters#setSelectPairs(java.util.List)} or
     *               {@link HFHParameters#setOptionGroupSelectPairs(java.util.Map)}) and selected value.
     * @return the element, ready to be added to the form.
     */
    Tag<?> getSelectField(HFHParameters params);
    /**
     * Creates a text area, with its label.
     * @param params the field, bean ID or SID, label and value.
     * @return the element, ready to be added to the form.
     */
    Tag<?> getTextAreaField(HFHParameters params);
    /**
     * Creates a text input (or an input of another type, such as date or number), with its label.
     * @param params the field, bean ID or SID, label, input type and value.
     * @return the element, ready to be added to the form.
     */
    Tag<?> getTextField(HFHParameters params);
    /**
     * Creates the input of a label field for one language.
     * @param value the text of the label in this language.
     * @param dbBeanLanguage the language.
     * @param required true if a text is required in this language.
     * @param params the parameters of the label field.
     * @return the element, ready to be added to the form.
     * @deprecated Use {@link #getLabelFormField(String, DbBeanLanguage, boolean, HFHParameters, DbBeanLocalization)}.
     */
    @Deprecated
    Tag<?> getLabelFormField(String value, DbBeanLanguage dbBeanLanguage, boolean required, HFHParameters params);
    /**
     * Creates the input of a label field for one language: a text input, or a text area if
     * {@link HFHParameters#isAsTextArea()}. Its name is the name of the field followed by the tag of the language, and
     * its label is followed by the suffix of the language ({@link
     * DbBeanLanguage#getFieldLabelSuffix(DbBeanLocalization)}).
     * @param value the text of the label in this language.
     * @param dbBeanLanguage the language.
     * @param required true if a text is required in this language.
     * @param params the parameters of the label field.
     * @param dbBeanLocalization the localization of the form, used for the suffix.
     * @return the element, ready to be added to the form.
     */
    Tag<?> getLabelFormField(
            String value,
            DbBeanLanguage dbBeanLanguage,
            boolean required,
            HFHParameters params,
            DbBeanLocalization dbBeanLocalization
    );
    /**
     * Creates a file input, with its label, the name of the current file and a way to remove it.
     * @param params the field, bean ID or SID, label and current file.
     * @return the element, ready to be added to the form.
     * @throws UnsupportedOperationException if the helper does not support file fields.
     */
    Tag<?> getFileField(HFHParameters params);

    /**
     * Creates the submit button of a form, wrapped in a container if the form layout requires it.
     * @param params the bean name, bean ID or SID and button label.
     * @return the element, ready to be added to the form.
     */
    Tag<?> getSubmitButton(HFHParameters params);

    /**
     * Creates the submit button of a form.
     * @param params the bean name, bean ID or SID and button label.
     * @return the button.
     */
    ButtonTag getSubmitButtonTag(HFHParameters params);
    /**
     * Creates the submit button of a form.
     * @param params the bean name, bean ID or SID and button label.
     * @param extraCssClasses CSS classes added to those of the button, or null.
     * @return the button.
     */
    ButtonTag getSubmitButtonTag(HFHParameters params, String extraCssClasses);
    /**
     * Creates a button, whose ID is made of the bean name, the function name and the bean ID or SID.
     * @param params the button type, bean name, function name, bean ID or SID, label, CSS classes and optional action
     *               span class.
     * @return the button.
     */
    ButtonTag getButtonTag(HFHParameters params);

    /**
     * Creates a hidden field.
     * @param field the name of the field.
     * @param idBean the ID of the bean, used in the ID of the field.
     * @param value the value.
     * @return the hidden field.
     */
    default Tag<?> getHiddenInfo(String field, long idBean, String value) {
        return getHiddenInfo(field, Long.toString(idBean), value);
    }

    /**
     * Creates a hidden field that contains an ID.
     * @param field the name of the field.
     * @param idBean the ID of the bean, used in the ID of the field.
     * @param idOtherBean the value.
     * @return the hidden field.
     */
    default Tag<?> getHiddenInfo(String field, long idBean, long idOtherBean) {
        return getHiddenInfo(field, Long.toString(idBean), Long.toString(idOtherBean));
    }

    /**
     * Creates a hidden field that contains an ID.
     * @param field the name of the field.
     * @param beanIdOrSid the ID or SID of the bean, used in the ID of the field.
     * @param idOtherBean the value.
     * @return the hidden field.
     */
    default Tag<?> getHiddenInfo(String field, String beanIdOrSid, long idOtherBean) {
        return getHiddenInfo(field, beanIdOrSid, Long.toString(idOtherBean));
    }

    /**
     * Creates a hidden field.
     * @param field the name of the field.
     * @param beanIdOrSid the ID or SID of the bean, used in the ID of the field.
     * @param value the value, escaped.
     * @return the hidden field.
     */
    Tag<?> getHiddenInfo(String field, String beanIdOrSid, String value);

    /**
     * Returns the container of the fields of a form.
     * @param form the form.
     * @return the form itself by default, meaning no container.
     */
    default Tag<?> getFormElementsContainer(Tag<?> form) {
        return form;
    }

    /**
     * Returns the container of the buttons of a form.
     * @param form the form.
     * @return the form itself by default, meaning no container.
     */
    default Tag<?> getFormButtonsContainer(Tag<?> form) {
        return form;
    }

    /**
     * Adds the element in which the browser displays the error messages of the form. Does nothing by default.
     * @param form the form.
     * @param formName the name of the form.
     * @param idBean the ID of the bean.
     * @deprecated Use {@link #addErrorMessagesContainer(Tag, String, String)}, which accepts SIDs.
     */
    @Deprecated
    default void addErrorMessagesContainer(Tag<?> form, String formName, long idBean) { }

    /**
     * Adds the element in which the browser displays the error messages of the form. Does nothing by default.
     * @param form the form.
     * @param formName the name of the form.
     * @param beanIdOrSid the ID or SID of the bean.
     * @see #getDefaultErrorMessageContainer(String, String)
     */
    default void addErrorMessagesContainer(Tag<?> form, String formName, String beanIdOrSid) { }

    /**
     * Creates the default container of error messages: {@code <div id="error_messages_<form>_<id>"
     * class="form_error_messages">}.
     * @param formName the name of the form.
     * @param idBean the ID of the bean.
     * @return the container.
     * @deprecated Use {@link #getDefaultErrorMessageContainer(String, String)}, which accepts SIDs.
     */
    @Deprecated
    static Tag<?> getDefaultErrorMessageContainer(String formName, long idBean) {
        return new DivTag().id("error_messages_" + formName + "_" + idBean).cssClass("form_error_messages");
    }

    /**
     * Creates the default container of error messages: {@code <div id="error_messages_<form>_<idOrSid>"
     * class="form_error_messages">}.
     * @param formName the name of the form.
     * @param beanIdOrSid the ID or SID of the bean; empty or null for a new bean.
     * @return the container.
     */
    static Tag<?> getDefaultErrorMessageContainer(String formName, String beanIdOrSid) {
        return new DivTag().id("error_messages_" + formName + "_" + SidManager.zeroOrSid(beanIdOrSid))
                .cssClass("form_error_messages");
    }

    /**
     * {@return the container of the buttons of a form, when they are displayed outside the form; a div by default}
     */
    default Tag<?> getStandaloneFormButtonsContainer() {
        return new DivTag();
    }

}
