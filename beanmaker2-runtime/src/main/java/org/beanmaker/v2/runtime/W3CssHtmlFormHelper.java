package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.ButtonTag;
import org.beanmaker.v2.codegen.html.DivTag;
import org.beanmaker.v2.codegen.html.FormElement;
import org.beanmaker.v2.codegen.html.FormTag;
import org.beanmaker.v2.codegen.html.InputTag;
import org.beanmaker.v2.codegen.html.LabelTag;
import org.beanmaker.v2.codegen.html.SelectTag;
import org.beanmaker.v2.codegen.html.Tag;
import org.beanmaker.v2.codegen.html.TextareaTag;

import org.beanmaker.v2.codegen.html.util.CssClasses;

import org.beanmaker.v2.util.Strings;

/**
 * An {@link HtmlFormHelper} for the W3.CSS framework.
 * <p>
 * Horizontal and inline forms are created like normal forms, and file fields are not implemented:
 * {@link #getFileField(HFHParameters)} throws an {@link UnsupportedOperationException}.
 */
public class W3CssHtmlFormHelper extends AbstractHtmlFormHelper {

    @Override
    @Deprecated
    public FormTag getForm(String beanName, long id) {
        return getForm(beanName, Long.toString(id));
    }

    @Override
    public FormTag getForm(String beanName, String idOrSid) {
        FormTag form = getFormTag(beanName, idOrSid);

        resetFormTypeFlags();

        return form.cssClass(getFormCssClasses(beanName, "w3-container"));
    }

    @Override
    @Deprecated
    public FormTag getHorizontalForm(String beanName, long id) {
        return getForm(beanName, id);
    }

    @Override
    @Deprecated
    public FormTag getInlineForm(String beanName, long id) {
        return getForm(beanName, id);
    }

    /**
     * Same as {@link #getForm(String, String)}: W3.CSS forms have no horizontal layout.
     * @param beanName the name of the bean.
     * @param idOrSid the ID or SID of the bean.
     * @return the form.
     */
    @Override
    public FormTag getHorizontalForm(String beanName, String idOrSid) {
        return getForm(beanName, idOrSid);
    }

    /**
     * Same as {@link #getForm(String, String)}: W3.CSS forms have no inline layout.
     * @param beanName the name of the bean.
     * @param idOrSid the ID or SID of the bean.
     * @return the form.
     */
    @Override
    public FormTag getInlineForm(String beanName, String idOrSid) {
        return getForm(beanName, idOrSid);
    }

    public DivTag getFormGroup(LabelTag label, Tag<?> field, String helpText, String extraCssClasses) {
        var formGroup = new DivTag()
                .cssClass(CssClasses.start("w3-margin-top").add(extraCssClasses).get())
                .child(label)
                .child(field);

        if (helpText != null)
            formGroup.child(getHelperBlock(helpText));

        return formGroup;
    }

    @Override
    public DivTag getCheckboxField(HFHParameters params) {
        DivTag innerPart = getCheckbox(params);  // TODO: reconsider variable name

        if (params.hasGroupExtraCssClasses())
            innerPart.changeCssClasses(
                    CssClasses.start("checkbox w3-margin-top").add(params.getGroupExtraCssClasses()).get());

        return innerPart;
    }

    @Override
    protected InputTag getCheckboxTag(HFHParameters params) {
        var checkbox = super.getCheckboxTag(params);

        if (params.hasTagExtraCssClasses())
            checkbox.changeCssClasses(CssClasses.start("w3-check w3-margin-top").add(params.getTagExtraCssClasses()).get());
        else
            checkbox.cssClass("w3-check w3-margin-top");

        return checkbox;
    }

    @Override
    public DivTag getSelectField(HFHParameters params) {
        String fieldId = getFieldId(params.getField(), params.getBeanIdOrSid(), params.isReadonly());
        LabelTag label = getLabel(params.getFieldLabel(), fieldId, params.isRequired(), params.getLabelExtraCssClasses());

        FormElement<?> formElement;
        if (params.isReadonly())
            formElement = getSelectReadOnlyFormElement(params, fieldId);
        else
            formElement = getSelectReadWriteFormElement(params, fieldId);

        if (params.isRequired() && useRequiredInHtml())
            formElement.required();
        if (params.isDisabled())
            formElement.disabled();

        return getFormGroup(label, formElement, params.getHelpText(), params.getGroupExtraCssClasses());
    }

    @Override
    protected SelectTag getSelectTag(String name, String id, String extraCssClasses) {
        return new SelectTag(name)
                .cssClass(CssClasses.start("w3-select").add(extraCssClasses).get())
                .id(id);
    }

    @Override
    protected InputTag getInputTag(
            InputTag.InputType type,
            String id,
            String name,
            String value,
            boolean readonly,
            String extraCssClasses)
    {
        return getInputTag(type, id, name, value, readonly, "w3-input w3-border", extraCssClasses);
    }

    @Override
    protected TextareaTag getTextAreaTag(String id, String name, String value, String extraCssClasses) {
        return new TextareaTag(escapeDataValue(value))
                .cssClass(CssClasses.start("w3-input w3-border").add(extraCssClasses).get())
                .id(id)
                .name(name);
    }

    /**
     * Not implemented.
     * @param params not used.
     * @return never returns.
     * @throws UnsupportedOperationException always.
     */
    @Override
    public Tag<?> getFileField(HFHParameters params) {
        throw new UnsupportedOperationException("getFileField(HFHParameters)"); // TODO: IMPLEMENT
    }

    /**
     * {@inheritDoc}
     * <p>
     * The button has the classes {@code w3-button w3-teal w3-margin-top w3-margin-bottom}, unless extraCssClasses is
     * not empty, in which case it replaces them.
     */
    @Override
    public ButtonTag getSubmitButtonTag(HFHParameters params, String extraCssClasses) {
        var actualParams = new HFHParameters(params)
                .setButtonType(ButtonTag.ButtonType.SUBMIT)
                .setFunctionName("submit")
                .setCssClasses(
                        CssClasses.start("w3-button w3-teal w3-margin-top w3-margin-bottom")
                                .add(extraCssClasses).get());

        if (!Strings.isEmpty(extraCssClasses))
            actualParams.setCssClasses(extraCssClasses);

        return getButtonTag(actualParams);
    }

}
