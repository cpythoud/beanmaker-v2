package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.ButtonTag;
import org.beanmaker.v2.codegen.html.CData;
import org.beanmaker.v2.codegen.html.DivTag;
import org.beanmaker.v2.codegen.html.FormElement;
import org.beanmaker.v2.codegen.html.FormTag;
import org.beanmaker.v2.codegen.html.InputTag;
import org.beanmaker.v2.codegen.html.LabelTag;
import org.beanmaker.v2.codegen.html.OptgroupTag;
import org.beanmaker.v2.codegen.html.OptionTag;
import org.beanmaker.v2.codegen.html.PTag;
import org.beanmaker.v2.codegen.html.SelectTag;
import org.beanmaker.v2.codegen.html.Tag;
import org.beanmaker.v2.codegen.html.TextareaTag;
import org.beanmaker.v2.codegen.html.util.CssClasses;

import org.beanmaker.v2.util.HTMLText;
import org.beanmaker.v2.util.Strings;

import java.util.List;
import java.util.Map;

/**
 * A base for {@link HtmlFormHelper} implementations: holds the form-wide settings and creates plain HTML elements,
 * without the classes of a CSS framework. Subclasses override the protected functions to add the markup and CSS
 * classes of their framework, and implement {@link #getCheckboxField(HFHParameters)},
 * {@link #getSelectField(HFHParameters)} and {@link #getFileField(HFHParameters)}.
 * <p>
 * The IDs follow fixed rules, on which the JavaScript of the runtime relies:
 * <ul>
 *     <li>form: {@code <beanName>[readonlyExtension]_<idOrSid>}, with "0" for a new bean
 *     ({@link #getHtmlId(String, String)});</li>
 *     <li>field: {@code <field>_[suffix_]<idOrSid>[readonlyPostfix]} ({@link #getFieldId(String, String, String,
 * boolean)});</li>
 *     <li>button: {@code <beanName>_<functionName>[readonlyExtension]_<idOrSid>}.</li>
 * </ul>
 * Data values (input values, text area contents, option texts) are escaped with {@link #escapeDataValue(String)};
 * labels and other texts supplied by the programmer are not.
 */
public abstract class AbstractHtmlFormHelper implements HtmlFormHelper {

    private boolean inline = false;
    private boolean horizontal = false;

    private boolean readonly = false;
    private String readonlyExtension = "-readonly";
    private String readonlyFormCssClass = null;
    private String readonlyPostfix = "-ro";

    private String extraFormCssClasses = null;

    private boolean htmlFormMultipart = false;

    private String notRequiredExtension = "";
    private String requiredExtension = " *";
    private boolean useRequiredInHtml = true;

    private InputTag.InputType inputTypeForDateFields = null;
    private String cssClassForDateFields = null;
    private InputTag.InputType inputTypeForTimeFields = null;
    private String cssClassForTimeFields = null;
    private InputTag.InputType inputTypeForNumberFields = null;
    private String cssClassForNumberFields = null;
    private String cssClassForFileFields = "file";

    /**
     * Resets the inline and horizontal settings. Called when a new form is created.
     */
    protected void resetFormTypeFlags() {
        inline = false;
        horizontal = false;
    }

    /**
     * Returns the CSS classes of a form: {@code <beanName>-form}, followed by the read-only extension for a read-only
     * form, then the read-only form class, {@code form-inline} or {@code form-horizontal}, the extra form classes and
     * the other classes.
     * @param beanName the name of the bean.
     * @param otherCssClasses other classes added at the end.
     * @return the CSS classes, separated by spaces.
     */
    protected String getFormCssClasses(String beanName, String... otherCssClasses) {
        var formCssClasses = new StringBuilder();

        formCssClasses.append(beanName).append("-form");
        if (readonly) {
            formCssClasses.append(readonlyExtension);
            if (readonlyFormCssClass != null)
                formCssClasses.append(" ").append(readonlyFormCssClass);
        }

        if (inline)
            formCssClasses.append(" form-inline");
        if (horizontal)
            formCssClasses.append(" form-horizontal");

        if (extraFormCssClasses != null)
            formCssClasses.append(" ").append(extraFormCssClasses);

        for (String otherCssClass : otherCssClasses)
            formCssClasses.append(" ").append(otherCssClass);

        return formCssClasses.toString();
    }

    /**
     * Creates a POST form, with its name and ID, and a multipart encoding if required.
     * @param beanName the name of the bean.
     * @param id the ID of the bean.
     * @return the form, without CSS classes.
     * @deprecated Use {@link #getFormTag(String, String)}, which accepts SIDs.
     */
    @Deprecated
    protected FormTag getFormTag(String beanName, long id) {
        return getFormTag(beanName, Long.toString(id));
    }

    /**
     * Creates a POST form, with its name and ID, and a multipart encoding if required.
     * @param beanName the name of the bean.
     * @param idOrSid the ID or SID of the bean.
     * @return the form, without CSS classes.
     */
    protected FormTag getFormTag(String beanName, String idOrSid) {
        FormTag form =
                new FormTag()
                        .role("form")
                        .id(getHtmlId(beanName, idOrSid))
                        .name(beanName + (readonly ? readonlyExtension : ""))
                        .method(FormTag.Method.POST);

        if (htmlFormMultipart)
            return form.enctype(FormTag.EncodingType.MULTIPART);

        return form;
    }

    /**
     * Returns the HTML ID of a form.
     * @param beanName the name of the bean.
     * @param id the ID of the bean.
     * @return the HTML ID.
     * @deprecated Use {@link #getHtmlId(String, String)}, which accepts SIDs.
     */
    @Deprecated
    protected String getHtmlId(String beanName, long id) {
        return getHtmlId(beanName, Long.toString(id));
    }

    /**
     * Returns the HTML ID of a form: {@code <beanName>[readonlyExtension]_<idOrSid>}.
     * @param beanName the name of the bean (or of the bean and a function, for buttons).
     * @param idOrSid the ID or SID of the bean; "0" if it is null or empty.
     * @return the HTML ID.
     */
    protected String getHtmlId(String beanName, String idOrSid) {
        return beanName + (readonly ? readonlyExtension : "") + "_" + SidManager.zeroOrSid(idOrSid);
    }

    @Override
    public void setInline(boolean inline) {
        this.inline = inline;
    }

    @Override
    public boolean isInline() {
        return inline;
    }

    @Override
    public void setHorizontal(boolean horizontal) {
        this.horizontal = horizontal;
    }

    @Override
    public boolean isHorizontal() {
        return horizontal;
    }

    @Override
    public void setReadonly(boolean readonly) {
        this.readonly = readonly;
    }

    @Override
    public boolean isReadonly() {
        return readonly;
    }

    @Override
    public void setReadonlyExtension(String readonlyExtension) {
        this.readonlyExtension = readonlyExtension;
    }

    @Override
    public String getReadonlyExtension() {
        return readonlyExtension;
    }

    @Override
    public void setReadonlyFormCssClass(String readonlyFormCssClass) {
        this.readonlyFormCssClass = readonlyFormCssClass;
    }

    @Override
    public String getReadonlyFormCssClass() {
        return readonlyFormCssClass;
    }

    @Override
    public void setReadonlyPostfix(String readonlyPostfix) {
        this.readonlyPostfix = readonlyPostfix;
    }

    @Override
    public String getReadonlyPostfix() {
        return readonlyPostfix;
    }

    @Override
    public void setExtraFormCssClasses(String extraFormCssClasses) {
        this.extraFormCssClasses = extraFormCssClasses;
    }

    @Override
    public String getExtraFormCssClasses() {
        return extraFormCssClasses;
    }

    @Override
    public boolean htmlFormMultipart() {
        return htmlFormMultipart;
    }

    @Override
    public void htmlFormMultipart(boolean htmlFormMultipart) {
        this.htmlFormMultipart = htmlFormMultipart;
    }

    @Override
    @Deprecated
    public Tag<?> getHiddenSubmitInput(String beanName, long id) {
        return getHiddenSubmitInput(beanName, Long.toString(id));
    }

    @Override
    public Tag<?> getHiddenSubmitInput(String beanName, String idOrSid) {
        return new InputTag(InputTag.InputType.HIDDEN).name("submitted" + beanName).value(idOrSid);
    }

    @Override
    public String getNotRequiredExtension() {
        return notRequiredExtension;
    }

    @Override
    public void setNotRequiredExtension(String notRequiredExtension) {
        this.notRequiredExtension = notRequiredExtension;
    }

    @Override
    public String getRequiredExtension() {
        return requiredExtension;
    }

    @Override
    public void setRequiredExtension(String requiredExtension) {
        this.requiredExtension = requiredExtension;
    }

    @Override
    public boolean useRequiredInHtml() {
        return useRequiredInHtml;
    }

    @Override
    public void useRequiredInHtml(boolean useRequiresInHtml) {
        this.useRequiredInHtml = useRequiresInHtml;
    }

    @Override
    public void setInputTypeForDateFields(InputTag.InputType inputTypeForDateFields) {
        this.inputTypeForDateFields = inputTypeForDateFields;
    }

    @Override
    public InputTag.InputType getInputTypeForDateFields() {
        return inputTypeForDateFields;
    }

    @Override
    public void setCssClassForDateFields(String cssClassForDateFields) {
        this.cssClassForDateFields = cssClassForDateFields;
    }

    @Override
    public String getCssClassForDateFields() {
        return cssClassForDateFields;
    }

    @Override
    public void setInputTypeForTimeFields(InputTag.InputType inputTypeForTimeFields) {
        this.inputTypeForTimeFields = inputTypeForTimeFields;
    }

    @Override
    public InputTag.InputType getInputTypeForTimeFields() {
        return inputTypeForTimeFields;
    }

    @Override
    public void setCssClassForTimeFields(String cssClassForTimeFields) {
        this.cssClassForTimeFields = cssClassForTimeFields;
    }

    @Override
    public String getCssClassForTimeFields() {
        return cssClassForTimeFields;
    }

    @Override
    public void setInputTypeForNumberFields(InputTag.InputType inputTypeForNumberFields) {
        this.inputTypeForNumberFields = inputTypeForNumberFields;
    }

    @Override
    public InputTag.InputType getInputTypeForNumberFields() {
        return inputTypeForNumberFields;
    }

    @Override
    public void setCssClassForNumberFields(String cssClassForNumberFields) {
        this.cssClassForNumberFields = cssClassForNumberFields;
    }

    @Override
    public String getCssClassForNumberFields() {
        return cssClassForNumberFields;
    }

    @Override
    public void setCssClassForFileFields(String cssClassForFileFields) {
        this.cssClassForFileFields = cssClassForFileFields;
    }

    @Override
    public String getCssClassForFileFields() {
        return cssClassForFileFields;
    }

    /**
     * Creates a check-box inside its label, in a {@code <div class="checkbox">}.
     * @param params the parameters of the check-box.
     * @return the element.
     */
    protected DivTag getCheckbox(HFHParameters params) {
        LabelTag labelTag = new LabelTag()
                .child(getCheckboxTag(params))
                .child(new CData(" " + params.getFieldLabel()));
        if (params.hasLabelExtraCssClasses())
            labelTag.cssClass(params.getLabelExtraCssClasses());

        return new DivTag()
                .cssClass("checkbox")
                .child(labelTag);
    }

    /**
     * Creates the {@code <input type="checkbox">} of a check-box.
     * @param params the parameters of the check-box.
     * @return the input.
     */
    protected InputTag getCheckboxTag(HFHParameters params) {
        InputTag checkbox =
                new InputTag(InputTag.InputType.CHECKBOX)
                        .name(params.getField())
                        .id(getFieldId(params.getField(), params.getBeanIdOrSid(), params.getIdNameSuffix(), params.isReadonly()));

        setCheckboxParameters(checkbox, params);

        return checkbox;
    }

    /**
     * Applies the parameters of a check-box to its input: CSS classes, checked, disabled, read-only (clicks and keys
     * are blocked), autocomplete and value.
     * @param checkbox the input.
     * @param params the parameters of the check-box.
     */
    protected void setCheckboxParameters(InputTag checkbox, HFHParameters params) {
        if (params.hasTagExtraCssClasses())
            checkbox.cssClass(params.getTagExtraCssClasses());
        if (params.isChecked())
            checkbox.checked();
        if (params.isDisabled())
            checkbox.disabled();
        if (params.isReadonly())
            checkbox.readonly()
                    .attribute("onclick", "return false;")
                    .attribute("onkeydown", "return false;");
        if (!params.isAutocomplete())
            checkbox.attribute("autocomplete", "off");
        if (params.getCheckboxValue() != null)
            checkbox.value(params.getCheckboxValue());
    }

    /**
     * Returns the HTML ID of a field.
     * @param field the name of the field.
     * @param idBean the ID of the bean.
     * @param readonly true for a read-only form.
     * @return the HTML ID.
     * @deprecated Use {@link #getFieldId(String, String, boolean)}, which accepts SIDs.
     */
    @Deprecated
    protected String getFieldId(String field, long idBean, boolean readonly) {
        return getFieldId(field, idBean, null, readonly);
    }

    /**
     * Returns the HTML ID of a field.
     * @param field the name of the field.
     * @param idBean the ID of the bean.
     * @param idNamePostfix inserted between the field name and the ID, or null.
     * @param readonly true for a read-only form.
     * @return the HTML ID.
     * @deprecated Use {@link #getFieldId(String, String, String, boolean)}, which accepts SIDs.
     */
    @Deprecated
    protected String getFieldId(String field, long idBean, String idNamePostfix, boolean readonly) {
        return getFieldId(field, Long.toString(idBean), idNamePostfix, readonly);
    }

    /**
     * Returns the HTML ID of a field: {@code <field>_<idOrSid>[readonlyPostfix]}.
     * @param field the name of the field.
     * @param beanIdOrSid the ID or SID of the bean.
     * @param readonly true for a read-only form.
     * @return the HTML ID.
     */
    protected String getFieldId(String field, String beanIdOrSid, boolean readonly) {
        return getFieldId(field, beanIdOrSid, null, readonly);
    }

    /**
     * Returns the HTML ID of a field: {@code <field>_[idNamePostfix_]<idOrSid>[readonlyPostfix]}.
     * @param field the name of the field.
     * @param beanIdOrSid the ID or SID of the bean.
     * @param idNamePostfix inserted between the field name and the ID, or null or empty for none.
     * @param readonly true for a read-only form.
     * @return the HTML ID.
     */
    protected String getFieldId(String field, String beanIdOrSid, String idNamePostfix, boolean readonly) {
        String readonlyIndication = readonly ? readonlyPostfix : "";

        if (Strings.isEmpty(idNamePostfix))
            return field + "_" + beanIdOrSid + readonlyIndication;

        return field + "_" + idNamePostfix + "_" + beanIdOrSid + readonlyIndication;
    }

    /**
     * Creates the label of a field, followed by the required or not-required extension.
     * @param fieldLabel the text of the label.
     * @param fieldId the HTML ID of the field, or null for a label without {@code for} attribute.
     * @param required true if the field is required.
     * @param extraCssClasses CSS classes of the label, or null.
     * @return the label.
     */
    protected LabelTag getLabel(
            String fieldLabel,
            String fieldId,
            boolean required,
            String extraCssClasses)
    {
        LabelTag label;
        if (fieldId == null)
            label = new LabelTag(getLabelText(fieldLabel, required));
        else
            label = new LabelTag(getLabelText(fieldLabel, required), fieldId);

        var cssClasses = new StringBuilder();
        if (!Strings.isEmpty(extraCssClasses)) {
            if (!cssClasses.isEmpty())
                cssClasses.append(" ");
            cssClasses.append(extraCssClasses);
        }
        if (!cssClasses.isEmpty())
            label.cssClass(cssClasses.toString());

        return label;
    }

    /**
     * Returns the text of a label, followed by the required extension for a required field outside a read-only form,
     * or by the not-required extension otherwise.
     * @param fieldLabel the text of the label.
     * @param required true if the field is required.
     * @return the text.
     */
    protected String getLabelText(String fieldLabel, boolean required) {
        if (required && !isReadonly())
            return fieldLabel + requiredExtension;

        return fieldLabel + notRequiredExtension;
    }

    /**
     * Creates the read-only representation of a drop-down list: a read-only text input that contains the name of the
     * selected option, or nothing if the selected value is "0".
     * @param params the parameters of the list.
     * @param fieldId the HTML ID of the field.
     * @return the input.
     */
    protected FormElement<?> getSelectReadOnlyFormElement(HFHParameters params, String fieldId) {
        String value = "";
        if (!params.getSelected().equals("0"))
            for (IdNamePair pair: params.getSelectPairs())
                if (pair.getIdOrSid().equals(params.getSelected()))
                    value = pair.getName();

        return getInputTag(InputTag.InputType.TEXT, fieldId, params.getField(), value, true, params.getTagExtraCssClasses())
                .readonly();
    }

    /**
     * Creates a drop-down list with its options, in option groups if
     * {@link HFHParameters#hasOptionGroupSelectData()}.
     * @param params the parameters of the list.
     * @param fieldId the HTML ID of the field.
     * @return the list.
     */
    protected FormElement<?> getSelectReadWriteFormElement(HFHParameters params, String fieldId) {
        var select = getSelectTag(params.getField(), fieldId, params.getTagExtraCssClasses());

        if (params.hasOptionGroupSelectData()) {
            Map<String, List<IdNamePair>> pairMap = params.getOptionGroupSelectPairs();
            for (String groupName: pairMap.keySet()) {
                if (groupName.equals(SELECT_OFF_GROUP_MAP_KEY))
                    addPairs(select, pairMap.get(groupName), params.getSelected());
                else {
                    OptgroupTag group = new OptgroupTag(escapeDataValue(groupName));
                    addPairs(group, pairMap.get(groupName), params.getSelected());
                    select.child(group);
                }
            }
        } else
            addPairs(select, params.getSelectPairs(), params.getSelected());

        return select;
    }

    /**
     * Adds options to a drop-down list or an option group. The option texts are escaped.
     * @param selectOrGroup the list or the option group.
     * @param pairs the options.
     * @param selected the ID or SID of the selected option.
     */
    protected void addPairs(Tag<?> selectOrGroup, List<IdNamePair> pairs, String selected) {
        for (IdNamePair pair: pairs) {
            OptionTag optionTag = new OptionTag(escapeDataValue(pair.getName()), pair.getIdOrSid());
            if (pair.isDisabled())
                optionTag.disabled();
            if (pair.getIdOrSid().equals(selected))
                optionTag.selected();
            selectOrGroup.child(optionTag);
        }
    }

    /**
     * Creates an input, without base CSS class.
     * @param type the input type.
     * @param id the HTML ID.
     * @param name the name.
     * @param value the value, escaped.
     * @param readonly true for a read-only input.
     * @return the input.
     * @see #getInputTag(InputTag.InputType, String, String, String, boolean, String, String)
     */
    protected InputTag getInputTag(
            InputTag.InputType type,
            String id,
            String name,
            String value,
            boolean readonly)
    {
        return getInputTag(type, id, name, value, readonly, null);
    }

    /**
     * Creates an input, with the base CSS class of the helper. Subclasses override this function to set their base
     * class.
     * @param type the input type.
     * @param id the HTML ID.
     * @param name the name.
     * @param value the value, escaped.
     * @param readonly true for a read-only input.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the input.
     * @see #getInputTag(InputTag.InputType, String, String, String, boolean, String, String)
     */
    protected InputTag getInputTag(
            InputTag.InputType type,
            String id,
            String name,
            String value,
            boolean readonly,
            String extraCssClasses)
    {
        return getInputTag(type, id, name, value, readonly, "", extraCssClasses);
    }

    /**
     * Creates an input. The settings of the helper apply to dates, times, numbers and files:
     * <ul>
     *     <li>a date input uses {@link #getInputTypeForDateFields()} if it is set, and gets
     *     {@link #getCssClassForDateFields()} if it is not read-only;</li>
     *     <li>a time input uses {@link #getInputTypeForTimeFields()} if it is set, and gets
     *     {@link #getCssClassForTimeFields()} if it is not read-only;</li>
     *     <li>a number input uses {@link #getInputTypeForNumberFields()} if it is set, and gets
     *     {@link #getCssClassForNumberFields()};</li>
     *     <li>a file input gets {@link #getCssClassForFileFields()} instead of the base class, and the value becomes
     * its
     *     placeholder.</li>
     * </ul>
     * The readonly parameter only selects these variants; it does not add the {@code readonly} attribute.
     * @param type the input type.
     * @param id the HTML ID.
     * @param name the name.
     * @param value the value, escaped.
     * @param readonly true for a read-only input.
     * @param baseInputCssClass the base CSS class of the helper, can be empty.
     * @param extraCssClasses extra CSS classes, or null.
     * @return the input.
     */
    protected InputTag getInputTag(
            InputTag.InputType type,
            String id,
            String name,
            String value,
            boolean readonly,
            String baseInputCssClass,
            String extraCssClasses)
    {
        if (type == InputTag.InputType.DATE)
            return new InputTag(inputTypeForDateFields == null ? type : inputTypeForDateFields)
                    .cssClass(CssClasses.start(baseInputCssClass).add(cssClassForDateFields, !readonly).add(extraCssClasses).get())
                    .id(id).name(name).value(escapeDataValue(value));

        if (type == InputTag.InputType.TIME)
            return new InputTag(inputTypeForTimeFields == null ? type : inputTypeForTimeFields)
                    .cssClass(CssClasses.start(baseInputCssClass).add(cssClassForTimeFields, !readonly).add(extraCssClasses).get())
                    .id(id).name(name).value(escapeDataValue(value));

        if (type == InputTag.InputType.NUMBER)
            return new InputTag(inputTypeForNumberFields == null ? type : inputTypeForNumberFields)
                    .cssClass(CssClasses.start(baseInputCssClass).add(cssClassForNumberFields).add(extraCssClasses).get())
                    .id(id).name(name).value(escapeDataValue(value));

        if (type == InputTag.InputType.FILE) {
            InputTag fileInput = new InputTag(InputTag.InputType.FILE);
            if (!Strings.isEmpty(cssClassForFileFields))
                fileInput.cssClass(CssClasses.start(cssClassForFileFields).add(extraCssClasses).get());
            if (!Strings.isEmpty(value))
                fileInput.placeholder(escapeDataValue(value));
            return fileInput.id(id).name(name);
        }

        return new InputTag(type)
                .cssClass(CssClasses.start(baseInputCssClass).add(extraCssClasses).get())
                .id(id)
                .name(name)
                .value(escapeDataValue(value));
    }

    /**
     * Creates an empty {@code <select>}.
     * @param name the name.
     * @param id the HTML ID.
     * @param extraCssClasses CSS classes, or null.
     * @return the select element.
     */
    protected SelectTag getSelectTag(String name, String id, String extraCssClasses) {
        return new SelectTag(name)
                .cssClass(extraCssClasses)
                .id(id);
    }

    /**
     * Creates an empty group of form elements: the container of a label and its field.
     * @return the group.
     */
    public DivTag getFormGroup() {
        return new DivTag();
    }

    /**
     * Creates an empty group of form elements.
     * @param extraCssClasses CSS classes, or null.
     * @return the group.
     */
    public DivTag getFormGroup(String extraCssClasses) {
        return new DivTag().cssClass(extraCssClasses);
    }

    /**
     * Creates a group of form elements that contains a label and its field.
     * @param label the label.
     * @param field the field.
     * @return the group.
     */
    public DivTag getFormGroup(LabelTag label, Tag<?> field) {
        return getFormGroup(label, field, null);
    }

    /**
     * Creates a group of form elements that contains a label, its field and a help text.
     * @param label the label.
     * @param field the field.
     * @param helpText the help text, or null.
     * @return the group.
     */
    public DivTag getFormGroup(LabelTag label, Tag<?> field, String helpText) {
        return getFormGroup(label, field, helpText, null);
    }

    /**
     * Creates a group of form elements that contains a label, its field and a help text.
     * @param label the label.
     * @param field the field.
     * @param helpText the help text, or null.
     * @param extraCssClasses CSS classes of the group, or null.
     * @return the group.
     */
    public DivTag getFormGroup(LabelTag label, Tag<?> field, String helpText, String extraCssClasses) {
        var formGroup = extraCssClasses == null ? new DivTag() : new DivTag().cssClass(extraCssClasses);
        formGroup.child(label);

        formGroup.child(field);
        if (helpText != null)
            formGroup.child(getHelperBlock(helpText));

        return formGroup;
    }

    /**
     * Creates the element that displays the help text of a field: {@code <p class="helpBlock">}.
     * @param helpText the help text, not escaped.
     * @return the element.
     */
    protected Tag<?> getHelperBlock(String helpText) {
        return new PTag(helpText).cssClass("helpBlock");
    }

    @Override
    public DivTag getTextAreaField(HFHParameters params) {
        String fieldId = getFieldId(params.getField(), params.getBeanIdOrSid(), params.isReadonly());
        LabelTag label = getLabel(params.getFieldLabel(), fieldId, params.isRequired(), params.getLabelExtraCssClasses());

        TextareaTag textarea = getTextAreaTag(fieldId, params.getField(), params.getValue(), params.getTagExtraCssClasses());
        if (params.isRequired() && useRequiredInHtml())
            textarea.required();
        if (params.getPlaceholder() != null)
            textarea.placeholder(params.getPlaceholder());
        if (params.isDisabled())
            textarea.disabled();
        if (params.isReadonly())
            textarea.readonly();
        if (params.getMaxLength() > 0)
            textarea.maxlength(params.getMaxLength());

        return getFormGroup(label, textarea, params.getHelpText(), params.getGroupExtraCssClasses());
    }

    /**
     * Creates a text area.
     * @param id the HTML ID.
     * @param name the name.
     * @param value the content, escaped.
     * @param extraCssClasses CSS classes, or null.
     * @return the text area.
     */
    protected TextareaTag getTextAreaTag(String id, String name, String value, String extraCssClasses) {
        var textarea = new  TextareaTag(escapeDataValue(value))
                .id(id)
                .name(name);

        if (!Strings.isEmpty(extraCssClasses))
            textarea.cssClass(extraCssClasses);

        return textarea;
    }

    @Override
    public DivTag getTextField(HFHParameters params) {
        String fieldId = getFieldId(params.getField(), params.getBeanIdOrSid(), params.isReadonly());
        LabelTag label =
                getLabel(params.getFieldLabel(), fieldId, params.isRequired(), params.getLabelExtraCssClasses());

        InputTag input =
                getInputTag(
                        params.getInputType(),
                        fieldId,
                        params.getField(),
                        params.getValue(),
                        params.isReadonly(),
                        params.getTagExtraCssClasses());

        if (params.isRequired() && useRequiredInHtml())
            input.required();
        if (params.getPlaceholder() != null)
            input.placeholder(params.getPlaceholder());
        if (params.isDisabled())
            input.disabled();
        if (params.isReadonly())
            input.readonly();
        if (!params.isAutocomplete())
            input.attribute("autocomplete", "off");
        if (params.getMaxLength() > 0)
            input.maxlength(params.getMaxLength());

        return getFormGroup(label, input, params.getHelpText(), params.getGroupExtraCssClasses());
    }

    @Override
    public DivTag getLabelFormField(
            String value,
            DbBeanLanguage dbBeanLanguage,
            boolean required,
            HFHParameters params)
    {
        HFHParameters actualParameters = new HFHParameters(params);

        actualParameters.setField(params.getField() + dbBeanLanguage.getTag());
        actualParameters.setValue(value);
        actualParameters.setFieldLabel(params.getFieldLabel()
                + " " + dbBeanLanguage.getFieldLabelSuffix(dbBeanLanguage));
        actualParameters.setRequired(required);

        if (params.isAsTextArea())
            return getTextAreaField(actualParameters);

        actualParameters.setInputType(InputTag.InputType.TEXT);
        return getTextField(actualParameters);
    }

    @Override
    public DivTag getLabelFormField(
            String value,
            DbBeanLanguage dbBeanLanguage,
            boolean required,
            HFHParameters params,
            DbBeanLocalization dbBeanLocalization)
    {
        HFHParameters actualParameters = new HFHParameters(params);

        actualParameters.setField(params.getField() + dbBeanLanguage.getTag());
        actualParameters.setValue(value);
        actualParameters.setFieldLabel(params.getFieldLabel()
                + " " + dbBeanLanguage.getFieldLabelSuffix(dbBeanLocalization));
        actualParameters.setRequired(required);

        if (params.isAsTextArea())
            return getTextAreaField(actualParameters);

        actualParameters.setInputType(InputTag.InputType.TEXT);
        return getTextField(actualParameters);
    }

    @Override
    public Tag<?> getSubmitButton(HFHParameters params) {
        ButtonTag submit = getSubmitButtonTag(params);

        if (params.isDisabled())
            submit.disabled();

        return submit;
    }

    @Override
    public ButtonTag getSubmitButtonTag(HFHParameters params) {
        return getSubmitButtonTag(params, null);
    }

    /**
     * {@inheritDoc}
     * <p>
     * In this implementation, the button has the CSS classes of the parameters, if any, and extraCssClasses.
     */
    @Override
    public ButtonTag getSubmitButtonTag(HFHParameters params, String extraCssClasses) {
        var actualParams = new HFHParameters(params)
                .setButtonType(ButtonTag.ButtonType.SUBMIT)
                .setFunctionName("submit");

        if (!Strings.isEmpty(extraCssClasses))
            actualParams.setCssClasses(CssClasses.start(params.getCssClasses()).add(extraCssClasses).get());

        return getButtonTag(actualParams);
    }

    @Override
    public ButtonTag getButtonTag(HFHParameters params) {
        var button = new ButtonTag(params.getButtonType())
                .id(getHtmlId(params.getBeanName() + "_" + params.getFunctionName(), params.getBeanIdOrSid()))
                .cssClass(params.getCssClasses());

        params.getButtonActionSpan().ifPresent(button::child);
        button.child(new CData(params.getButtonLabel()));

        return button;
    }

    @Override
    public Tag<?> getHiddenInfo(String field, String beanIdOrSid, String value) {
        return new InputTag(InputTag.InputType.HIDDEN)
                .name(field)
                .id(getFieldId(field, beanIdOrSid, false))
                .value(escapeDataValue(value));
    }

    /**
     * Escapes a data value (typically a bean field value) before it is inserted in the generated HTML, as an
     * attribute value (input values, hidden fields), a textarea body or an option text. Labels, placeholders
     * and other texts supplied by the programmer are not passed through this function.
     * <p>
     * The default implementation escapes &amp;, &lt;, &gt;, " and ' (see {@link HTMLText#escapeHTMLtext(String)}).
     * Override it to change or disable the escaping policy.
     * @param value to be escaped, can be null.
     * @return the escaped value, or null if value is null.
     */
    protected String escapeDataValue(String value) {
        if (value == null)
            return null;

        return HTMLText.escapeHTMLtext(value);
    }

}
