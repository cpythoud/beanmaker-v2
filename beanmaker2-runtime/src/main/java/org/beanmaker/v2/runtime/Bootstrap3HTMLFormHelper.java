package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.ButtonTag;
import org.beanmaker.v2.codegen.html.CData;
import org.beanmaker.v2.codegen.html.DivTag;
import org.beanmaker.v2.codegen.html.FormElement;
import org.beanmaker.v2.codegen.html.FormTag;
import org.beanmaker.v2.codegen.html.HtmlCodeFragment;
import org.beanmaker.v2.codegen.html.InputTag;
import org.beanmaker.v2.codegen.html.LabelTag;
import org.beanmaker.v2.codegen.html.OptgroupTag;
import org.beanmaker.v2.codegen.html.SelectTag;
import org.beanmaker.v2.codegen.html.SpanTag;
import org.beanmaker.v2.codegen.html.Tag;
import org.beanmaker.v2.codegen.html.TextareaTag;
import org.beanmaker.v2.codegen.html.util.CssClasses;

import org.beanmaker.v2.util.Strings;

import java.util.List;
import java.util.Map;

/**
 * An {@link HtmlFormHelper} for Bootstrap 3, with support for inline and horizontal forms, file uploads, yes/no
 * radio buttons, text labels and fractions.
 * <p>
 * It is the historical default: {@link BaseHTMLView} still uses it when nothing else is configured.
 * <p>
 * File fields need the client-side code of {@code beanmaker.file-upload.css} and the runtime JavaScript: the file
 * input is hidden behind an upload button (a label), the name of the current file is displayed beside it, with a
 * "remove" element.
 * @deprecated Use {@link Bootstrap5HTMLFormHelper}, or another subclass of {@link AbstractHtmlFormHelper}. This class
 *             is not planned for removal yet: it is the only helper that supports file fields, horizontal forms, yes/no
 *             radio buttons, text labels and fractions.
 */
@Deprecated(since = "2.5")
public class Bootstrap3HTMLFormHelper extends AbstractHtmlFormHelper {

    private String htmlFormAction = null;

    private String defaultEncoding = null;

    private boolean inlineWithoutLabels = false;

    private String horizontalSizeShift = "sm";
    private int horizontalLabelWidth = 4;
    private int horizontalFieldWidth = 8;

    private String uploadButtonLabel = "Upload";
    private String uploadButtonCssClasses = "btn btn-default btn-sm";
    private String uploadNoFileLabel = "(no file)";
    private String uploadFilenameDisplayCssClasses = "file-display";
    private String uploadRemoveFileLabel = "";
    private String uploadRemoveFileCssClasses = "remove-file glyphicons glyphicons-remove text-danger";
    private String uploadRemoveFileTitle = "Remove file";

    private boolean displayROFilesAsLinks = false;

    /**
     * {@return the form action stored in the helper; not used to create forms}
     */
    public String getHtmlFormAction() {
        return htmlFormAction;
    }

    /**
     * Stores a form action. It is not used to create forms.
     * @param htmlFormAction the action.
     */
    public void setHtmlFormAction(String htmlFormAction) {
        this.htmlFormAction = htmlFormAction;
    }

    /**
     * {@return the encoding stored in the helper; not used to create forms}
     */
    public String getDefaultEncoding() {
        return defaultEncoding;
    }

    /**
     * Stores an encoding. It is not used to create forms.
     * @param defaultEncoding the encoding.
     */
    public void setDefaultEncoding(String defaultEncoding) {
        this.defaultEncoding = defaultEncoding;
    }

    /**
     * {@inheritDoc}
     * <p>
     * An inline form is not horizontal; leaving inline mode also leaves the "inline without labels" mode.
     */
    @Override
    public void setInline(boolean inline) {
        super.setInline(inline);
        if (inline)
            setHorizontal(false);
        else
            inlineWithoutLabels = false;
    }

    /**
     * Sets the "inline without labels" mode, which also turns inline mode on. The mode is recorded, but the elements
     * are currently created with their labels.
     * @param inlineWithoutLabels true to turn the mode on.
     */
    public void setInlineWithoutLabels(boolean inlineWithoutLabels) {
        this.inlineWithoutLabels = inlineWithoutLabels;
        if (inlineWithoutLabels) {
            setHorizontal(false);
            setInline(true);
        }
    }

    /**
     * {@return true if the helper is in "inline without labels" mode}
     */
    public boolean isInlineWithoutLabels() {
        return inlineWithoutLabels;
    }

    /**
     * {@inheritDoc}
     * <p>
     * A horizontal form is not inline.
     */
    @Override
    public void setHorizontal(boolean horizontal) {
        super.setHorizontal(horizontal);
        if (horizontal) {
            setInline(false);
            inlineWithoutLabels = false;
        }
    }

    private static final List<String> BOOTSTRAP_SIZES = List.of("xs", "sm", "md", "lg");

    /**
     * Sets the grid columns of horizontal forms and turns horizontal mode on.
     * @param horizontalSizeShift the Bootstrap size from which the label and the field are side by side: xs, sm, md or
     *                            lg; sm by default.
     * @param horizontalLabelWidth the number of columns of the labels, 4 by default.
     * @param horizontalFieldWidth the number of columns of the fields, 8 by default.
     * @throws IllegalArgumentException if the size is unknown, or if the widths are not between 0 and 12 or add up to
     *                                  more than 12.
     */
    public void setHorizontalFormParameters(
            String horizontalSizeShift,
            int horizontalLabelWidth,
            int horizontalFieldWidth)
    {
        if (!BOOTSTRAP_SIZES.contains(horizontalSizeShift))
            throw new IllegalArgumentException("Unknown Boostrap size: " + horizontalSizeShift);
        if (horizontalLabelWidth < 0 || horizontalLabelWidth > 12)
            throw new IllegalArgumentException("Illegal column index for label width: " + horizontalLabelWidth);
        if (horizontalFieldWidth < 0 || horizontalFieldWidth > 12)
            throw new IllegalArgumentException("Illegal column index for field width:" + horizontalFieldWidth);
        if (horizontalLabelWidth + horizontalFieldWidth > 12)
            throw new IllegalArgumentException(
                    "Column count for label + field is incorrect (> 12): " + horizontalLabelWidth
                            + " + " + horizontalFieldWidth
                            + " = " + (horizontalLabelWidth + horizontalFieldWidth));

        this.horizontalSizeShift = horizontalSizeShift;
        this.horizontalLabelWidth = horizontalLabelWidth;
        this.horizontalFieldWidth = horizontalFieldWidth;

        setHorizontal(true);
    }

    /**
     * {@return the Bootstrap size from which the label and the field of a horizontal form are side by side}
     */
    public String getHorizontalSizeShift() {
        return horizontalSizeShift;
    }

    /**
     * {@return the number of grid columns of the labels of a horizontal form}
     */
    public int getHorizontalLabelWidth() {
        return horizontalLabelWidth;
    }

    /**
     * {@return the number of grid columns of the fields of a horizontal form}
     */
    public int getHorizontalFieldWidth() {
        return horizontalFieldWidth;
    }

    /**
     * Sets the text of the upload button of file fields.
     * @param uploadButtonLabel the text, "Upload" by default.
     */
    public void setUploadButtonLabel(String uploadButtonLabel) {
        this.uploadButtonLabel = uploadButtonLabel;
    }

    /**
     * Sets the CSS classes of the upload button of file fields.
     * @param uploadButtonCssClasses the CSS classes, "btn btn-default btn-sm" by default.
     */
    public void setUploadButtonCssClasses(String uploadButtonCssClasses) {
        this.uploadButtonCssClasses = uploadButtonCssClasses;
    }

    /**
     * Same as {@link #useRequiredInHtml(boolean)}, with a JavaBean-style name.
     * @param useRequiredInHtml true to add the HTML attribute {@code required} to required fields.
     */
    public void setUseRequiredInHtml(boolean useRequiredInHtml) {
        useRequiredInHtml(useRequiredInHtml);
    }

    /**
     * Sets the text displayed by a file field that has no file.
     * @param uploadNoFileLabel the text, "(no file)" by default.
     */
    public void setUploadNoFileLabel(String uploadNoFileLabel) {
        this.uploadNoFileLabel = uploadNoFileLabel;
    }

    /**
     * Sets the CSS classes of the element that displays the name of the current file.
     * @param uploadFilenameDisplayCssClasses the CSS classes, "file-display" by default.
     */
    public void setUploadFilenameDisplayCssClasses(String uploadFilenameDisplayCssClasses) {
        this.uploadFilenameDisplayCssClasses = uploadFilenameDisplayCssClasses;
    }

    /**
     * Sets the text of the element that removes the current file.
     * @param uploadRemoveFileLabel the text, empty by default (an icon is used).
     */
    public void setUploadRemoveFileLabel(String uploadRemoveFileLabel) {
        this.uploadRemoveFileLabel = uploadRemoveFileLabel;
    }

    /**
     * Sets the CSS classes of the element that removes the current file.
     * @param uploadRemoveFileCssClasses the CSS classes, a Glyphicons "remove" icon by default.
     */
    public void setUploadRemoveFileCssClasses(String uploadRemoveFileCssClasses) {
        this.uploadRemoveFileCssClasses = uploadRemoveFileCssClasses;
    }

    /**
     * Sets the title (tooltip) of the element that removes the current file.
     * @param uploadRemoveFileTitle the title, "Remove file" by default.
     */
    public void setUploadRemoveFileTitle(String uploadRemoveFileTitle) {
        this.uploadRemoveFileTitle = uploadRemoveFileTitle;
    }

    /**
     * {@return the text of the upload button of file fields}
     */
    public String getUploadButtonLabel() {
        return uploadButtonLabel;
    }

    /**
     * {@return the CSS classes of the upload button of file fields}
     */
    public String getUploadButtonCssClasses() {
        return uploadButtonCssClasses;
    }

    /**
     * {@return the text displayed by a file field that has no file}
     */
    public String getUploadNoFileLabel() {
        return uploadNoFileLabel;
    }

    /**
     * {@return the CSS classes of the element that displays the name of the current file}
     */
    public String getUploadFilenameDisplayCssClasses() {
        return uploadFilenameDisplayCssClasses;
    }

    /**
     * {@return the text of the element that removes the current file}
     */
    public String getUploadRemoveFileLabel() {
        return uploadRemoveFileLabel;
    }

    /**
     * {@return the CSS classes of the element that removes the current file}
     */
    public String getUploadRemoveFileCssClasses() {
        return uploadRemoveFileCssClasses;
    }

    /**
     * {@return the title of the element that removes the current file}
     */
    public String getUploadRemoveFileTitle() {
        return uploadRemoveFileTitle;
    }

    /**
     * Sets whether the file fields of read-only forms are displayed as links to the file, when the parameters provide
     * one ({@link HFHParameters#setCurrentFileLink(org.beanmaker.v2.codegen.html.Tag)}).
     * @param displayROFilesAsLinks true to display links; false by default (read-only text inputs).
     */
    public void setDisplayROFilesAsLinks(boolean displayROFilesAsLinks) {
        this.displayROFilesAsLinks = displayROFilesAsLinks;
    }

    /**
     * {@return true if the file fields of read-only forms are displayed as links}
     */
    public boolean isDisplayROFilesAsLinks() {
        return displayROFilesAsLinks;
    }

    @Override
    protected void resetFormTypeFlags() {
        super.resetFormTypeFlags();
        inlineWithoutLabels = false;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Unlike the other functions that create forms, this deprecated function does not set the CSS classes of the form.
     */
    @Override
    @Deprecated
    public FormTag getForm(String beanName, long id) {
        return getFormTag(beanName, Long.toString(id));
    }

    @Override
    public FormTag getForm(String beanName, String idOrSid) {
        FormTag form = getFormTag(beanName, idOrSid);

        resetFormTypeFlags();

        return form.cssClass(getFormCssClasses(beanName));
    }

    @Override
    @Deprecated
    public FormTag getInlineForm(String beanName, long id) {
        return getInlineForm(beanName, Long.toString(id));
    }

    @Override
    public FormTag getInlineForm(String beanName, String idOrSid) {
        FormTag form = getFormTag(beanName, idOrSid);

        resetFormTypeFlags();
        setInline(true);

        return form.cssClass(getFormCssClasses(beanName));
    }

    /**
     * Creates the {@code <form>} element of a bean, for an inline form without labels.
     * @param beanName the name of the bean.
     * @param id the ID of the bean.
     * @return the form.
     * @deprecated Use {@link #getInlineFormWithoutLabels(String, String)}, which accepts SIDs.
     */
    @Deprecated
    public FormTag getInlineFormWithoutLabels(String beanName, long id) {
        return getInlineFormWithoutLabels(beanName, Long.toString(id));
    }

    /**
     * Creates the {@code <form>} element of a bean, for an inline form without labels, and sets the helper in that
     * mode.
     * @param beanName the name of the bean.
     * @param idOrSid the ID or SID of the bean.
     * @return the form.
     * @see #setInlineWithoutLabels(boolean)
     */
    public FormTag getInlineFormWithoutLabels(String beanName, String idOrSid) {
        FormTag form = getFormTag(beanName, idOrSid);

        resetFormTypeFlags();
        setInline(true);
        inlineWithoutLabels = true;

        return form.cssClass(getFormCssClasses(beanName));
    }

    @Override
    @Deprecated
    public FormTag getHorizontalForm(String beanName, long id) {
        return getHorizontalForm(beanName, Long.toString(id));
    }

    @Override
    public FormTag getHorizontalForm(String beanName, String idOrSid) {
        FormTag form = getFormTag(beanName, idOrSid);

        resetFormTypeFlags();
        setHorizontal(true);

        return form.cssClass(getFormCssClasses(beanName));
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
        return getInputTag(type, id, name, value, readonly, "form-control", extraCssClasses);
    }

    @Override
    public DivTag getFormGroup() {
        return new DivTag().cssClass("form-group");
    }

    @Override
    public DivTag getFormGroup(String extraCssClasses) {
        return new DivTag().cssClass(CssClasses.start("form-group").add(extraCssClasses).get());
    }

    @Override
    public DivTag getFormGroup(LabelTag label, Tag<?> field) {
        return getFormGroup(label, field, null);
    }

    @Override
    public DivTag getFormGroup(LabelTag label, Tag<?> field, String helpText) {
        return getFormGroup(label, field, helpText, null);
    }

    @Override
    public DivTag getFormGroup(LabelTag label, Tag<?> field, String helpText, String extraCssClasses) {
        DivTag formGroup =
                new DivTag().cssClass(CssClasses.start("form-group").add(extraCssClasses).get())
                        .child(label);

        if (isHorizontal()) {
            DivTag formElements =
                    new DivTag().cssClass(getHorizontalFieldClass())
                            .child(field);
            if (helpText != null)
                formElements.child(getHelperBlock(helpText));
            formGroup.child(formElements);
        } else {
            formGroup.child(field);
            if (helpText != null)
                formGroup.child(getHelperBlock(helpText));
        }

        return formGroup;
    }

    /**
     * Creates a label without {@code for} attribute.
     * @param fieldLabel the text of the label.
     * @param required true if the field is required.
     * @return the label.
     */
    protected LabelTag getLabel(String fieldLabel, boolean required) {
        return getLabel(fieldLabel, null, required);
    }

    /**
     * Creates a label.
     * @param fieldLabel the text of the label.
     * @param fieldId the HTML ID of the field, or null.
     * @param required true if the field is required.
     * @return the label.
     */
    protected LabelTag getLabel(String fieldLabel, String fieldId, boolean required) {
        return getLabel(fieldLabel, fieldId, required, null);
    }

    /**
     * {@inheritDoc}
     * <p>
     * In a horizontal form, the label also gets the grid classes of {@link #getHorizontalLabelClasses()}.
     */
    @Override
    protected LabelTag getLabel(
            String fieldLabel,
            String fieldId,
            boolean required,
            String extraCssClasses)
    {
        return super.getLabel(fieldLabel, fieldId, required, calculateLabelExtraCssClasses(extraCssClasses));
    }

    private String calculateLabelExtraCssClasses(String extraCssClasses) {
        if (Strings.isEmpty(extraCssClasses)) {
            if (isHorizontal())
                return getHorizontalLabelClasses();
            return null;
        }

        if (isHorizontal())
            return extraCssClasses + " " + getHorizontalLabelClasses();

        return extraCssClasses;
    }

    /**
     * {@return the CSS classes of the labels of a horizontal form: the grid class and control-label}
     */
    protected String getHorizontalLabelClasses() {
        return getHorizontalLabelClass() + " control-label";
    }

    /**
     * {@return the grid class of the labels of a horizontal form, such as col-sm-4}
     */
    public String getHorizontalLabelClass() {
        return "col-" + horizontalSizeShift + "-" + horizontalLabelWidth;
    }

    /**
     * {@return the grid class of the fields of a horizontal form, such as col-sm-8}
     */
    public String getHorizontalFieldClass() {
        return "col-" + horizontalSizeShift + "-" + horizontalFieldWidth;
    }

    @Override
    public ButtonTag getSubmitButtonTag(HFHParameters params) {
        return getSubmitButtonTag(params, null);
    }

    /**
     * {@inheritDoc}
     * <p>
     * The button has the classes {@code btn btn-default}, followed by extraCssClasses.
     */
    @Override
    public ButtonTag getSubmitButtonTag(HFHParameters params, String extraCssClasses) {
        return getButtonTag(
                new HFHParameters(params)
                        .setButtonType(ButtonTag.ButtonType.SUBMIT)
                        .setFunctionName("submit")
                        .setCssClasses("btn btn-default" + (extraCssClasses == null ? "" : " " + extraCssClasses)));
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
    public Tag<?> getSubmitButton(HFHParameters params) {
        ButtonTag submit = getSubmitButtonTag(params);

        if (params.isDisabled())
            submit.disabled();

        if (isHorizontal())
            return getFormGroup().child(new DivTag().cssClass(getHorizontalFieldClassesWithOffset()).child(submit));

        return submit;
    }

    /**
     * {@return the grid classes of an element without label in a horizontal form, such as col-sm-offset-4 col-sm-8}
     */
    public String getHorizontalFieldClassesWithOffset() {
        return "col-" + horizontalSizeShift
                + "-offset-" + horizontalLabelWidth
                + " col-" + horizontalSizeShift
                + "-" + horizontalFieldWidth;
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
    protected FormElement<?> getSelectReadWriteFormElement(HFHParameters params, String fieldId) {
        SelectTag select = getSelectTag(params.getField(), fieldId, params.getTagExtraCssClasses());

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

    @Override
    protected SelectTag getSelectTag(String name, String id, String extraCssClasses) {
        return new SelectTag(name)
                .cssClass(CssClasses.start("form-control").add(extraCssClasses).get())
                .id(id);
    }

    @Override
    protected TextareaTag getTextAreaTag(String id, String name, String value, String extraCssClasses) {
        return new TextareaTag(escapeDataValue(value))
                .cssClass(CssClasses.start("form-control").add(extraCssClasses).get())
                .id(id)
                .name(name);
    }

    @Override
    public DivTag getCheckboxField(HFHParameters params) {
        DivTag innerPart = getCheckbox(params);

        if (isHorizontal())
            return getFormGroup(params.getGroupExtraCssClasses())
                    .child(new DivTag().cssClass(getHorizontalFieldClassesWithOffset()).child(innerPart));

        if (params.hasGroupExtraCssClasses())
            innerPart.changeCssClasses(CssClasses.start("checkbox").add(params.getGroupExtraCssClasses()).get());

        return innerPart;
    }

    /**
     * {@inheritDoc}
     * <p>
     * In a read-only form, see {@link #getReadOnlyFileField(HFHParameters)}. Otherwise, the element contains a label,
     * an upload button, the file input, the name of the current file and an element that removes it. A required field
     * gets the {@code required} attribute only if it has no file yet.
     */
    @Override
    public DivTag getFileField(HFHParameters params) {
        if (params.isReadonly())
            return getReadOnlyFileField(params);

        String fieldId = getFieldId(params.getField(), params.getBeanIdOrSid(), params.isReadonly());
        LabelTag label = getLabel(params.getFieldLabel(), null, params.isRequired(), params.getLabelExtraCssClasses());

        LabelTag uploadButton = new LabelTag(uploadButtonLabel, fieldId).cssClass(uploadButtonCssClasses);

        InputTag input =
                getInputTag(
                        InputTag.InputType.FILE,
                        fieldId,
                        params.getField(),
                        params.getCurrentFile(),
                        params.isReadonly(),
                        params.getTagExtraCssClasses());

        SpanTag filenameDisplay =
                new SpanTag(params.hasCurrentFile() ? escapeDataValue(params.getCurrentFile()) : uploadNoFileLabel)
                        .cssClass(uploadFilenameDisplayCssClasses)
                        .id("display_" + fieldId);

        SpanTag removeFileButton =
                new SpanTag(uploadRemoveFileLabel)
                        .cssClass(uploadRemoveFileCssClasses + (params.hasCurrentFile() ? "" : " hidden"))
                        .id("remove_" + fieldId)
                        .data("fileinput", fieldId)
                        .title(uploadRemoveFileTitle);

        if (params.isRequired() && useRequiredInHtml() && !params.hasCurrentFile())
            input.required();
        if (params.isDisabled())
            input.disabled();
        if (params.isReadonly())
            input.readonly();

        return getFileFormGroup(label, uploadButton, input, filenameDisplay, removeFileButton, params.getGroupExtraCssClasses());
    }

    /**
     * Creates the file field of a read-only form: a link to the file if {@link #isDisplayROFilesAsLinks()} and the
     * parameters provide one, a read-only text input that contains the name of the file otherwise.
     * @param params the parameters of the field.
     * @return the element.
     */
    protected DivTag getReadOnlyFileField(HFHParameters params) {
        String fieldId = getFieldId(params.getField(), params.getBeanIdOrSid(), true);
        LabelTag label = getLabel(params.getFieldLabel(), null, params.isRequired(), params.getLabelExtraCssClasses());

        Tag<?> input;
        if (displayROFilesAsLinks && params.hasCurrentFileLink())
            input = params.getCurrentFileLink();
        else {
            input = getInputTag(
                    InputTag.InputType.TEXT,
                    fieldId,
                    params.getField(),
                    params.getCurrentFile(),
                    true,
                    params.getTagExtraCssClasses());
        }

        if (params.isDisabled())
            input.disabled();

        return getFormGroup(label, input, null, params.getGroupExtraCssClasses());
    }

    private DivTag getFileFormGroup(
            LabelTag label,
            LabelTag uploadButton,
            InputTag input,
            SpanTag filenameDisplay,
            SpanTag removeFileButton,
            String extraCssClasses)
    {
        DivTag formGroup =
                new DivTag()
                        .cssClass(CssClasses.start("form-group").add(extraCssClasses).get())
                        .child(label);

        if (isHorizontal()) {
            DivTag formElements =
                    new DivTag().cssClass(getHorizontalFieldClass())
                            .child(uploadButton)
                            .child(input)
                            .child(filenameDisplay)
                            .child(removeFileButton);
            formGroup.child(formElements);
        } else {
            formGroup.child(uploadButton)
                    .child(input)
                    .child(filenameDisplay)
                    .child(removeFileButton);
        }

        return formGroup;
    }

    /**
     * Creates a pair of yes/no radio buttons, with a label. The "yes" button is checked if
     * {@link HFHParameters#isChecked()}; otherwise the "no" button is, unless
     * {@link HFHParameters#areRadioButtonsUnchecked()}.
     * @param params the field, label, yes and no labels, yes and no values, and checked state.
     * @return the element.
     */
    public DivTag getBooleanRadiosField(HFHParameters params) {
        LabelTag label = getLabel(params.getFieldLabel(), null, params.isRequired(), params.getLabelExtraCssClasses());

        DivTag wrapper = new DivTag();
        wrapper.child(getBooleanRadioButton(params, true));
        wrapper.child(getBooleanRadioButton(params, false));

        return getFormGroup(label, wrapper, null, params.getGroupExtraCssClasses());
    }

    // TODO: split into 2 or more functions for clarity and separation of concerns
    private LabelTag getBooleanRadioButton(HFHParameters params, boolean positiveValue) {
        String fieldLabel;
        String fieldValue;
        if (positiveValue) {
            fieldLabel = params.getYesLabel();
            fieldValue = params.getYesValue();
        } else {
            fieldLabel = params.getNoLabel();
            fieldValue = params.getNoValue();
        }

        HtmlCodeFragment buttonInside = new HtmlCodeFragment();
        InputTag radioButton =
                new InputTag(InputTag.InputType.RADIO)
                        .name(params.getField())
                        .value(fieldValue);
        if (params.hasTagExtraCssClasses())
            radioButton.cssClass(params.getTagExtraCssClasses());
        if (params.isChecked() && positiveValue)
            radioButton.checked();
        if (!params.isChecked() && !positiveValue && !params.areRadioButtonsUnchecked())
            radioButton.checked();
        if (params.isDisabled())
            radioButton.disabled();
        if (params.isReadonly())
            radioButton.readonly()
                    .attribute("onclick", "return false;")
                    .attribute("onkeydown", "return false;");
        if (!params.isAutocomplete())
            radioButton.attribute("autocomplete", "off");
        buttonInside.addTag(radioButton);
        buttonInside.addTag(new CData("&nbsp;" + fieldLabel));

        return new LabelTag().cssClass("radio-inline").addCodeFragment(buttonInside);
    }

    /**
     * Creates a field that only displays a text, in a {@code <span class="form-control">}, with a label.
     * @param params the field, bean ID or SID, label and value (not escaped).
     * @return the element.
     */
    public DivTag getTextLabelField(HFHParameters params) {
        String fieldId = getFieldId(params.getField(), params.getBeanIdOrSid(), params.isReadonly());

        return getFormGroup(
                getLabel(params.getFieldLabel(), fieldId, params.isRequired()),
                getTextLabelTag(fieldId, params.getValue()));
    }

    /**
     * Creates a field that displays a tag provided by the caller, with a label. The tag gets the ID of the field.
     * @param params the field, bean ID or SID and label.
     * @param adHocRepresentation the tag to display.
     * @return the element.
     */
    public DivTag getTextLabelField(HFHParameters params, Tag<?> adHocRepresentation) {
        String fieldId = getFieldId(params.getField(), params.getBeanIdOrSid(), params.isReadonly());

        return getFormGroup(
                getLabel(params.getFieldLabel(), fieldId, params.isRequired()),
                adHocRepresentation.id(fieldId));
    }

    /**
     * Creates the element that displays the text of {@link #getTextLabelField(HFHParameters)}.
     * @param id the HTML ID.
     * @param value the text, not escaped.
     * @return the element.
     */
    protected Tag<?> getTextLabelTag(String id, String value) {
        return new SpanTag(value).cssClass("form-control").id(id);
    }

    /**
     * Creates a pair of number inputs separated by a slash, for a numerator and a denominator, with a label.
     * @param params the label, and the fields and values of the numerator and the denominator.
     * @return the element.
     * @throws IllegalStateException if the value of the numerator or of the denominator is missing.
     * @see HFHParameters#getNumeratorParameters()
     */
    public DivTag getFractionField(HFHParameters params) {
        LabelTag label = getLabel(params.getFieldLabel(), null, params.isRequired(), params.getLabelExtraCssClasses());

        String altCSSClasses = params.getTagExtraCssClasses() == null ? "" : params.getTagExtraCssClasses();
        HFHParameters numeratorParams = params.getNumeratorParameters();
        HFHParameters denominatorParams = params.getDenominatorParameters();
        DivTag wrapper = new DivTag();
        wrapper.child(getInputTag(
                InputTag.InputType.NUMBER,
                getFieldId(numeratorParams.getField(), numeratorParams.getBeanIdOrSid(), numeratorParams.isReadonly()),
                numeratorParams.getField(),
                numeratorParams.getValue(),
                numeratorParams.isReadonly())
                .style("width: " + numeratorParams.getFractionFieldSize() + "ex")
                .changeCssClasses(altCSSClasses));
        wrapper.child(new CData("&nbsp;/&nbsp;"));
        wrapper.child(getInputTag(
                InputTag.InputType.NUMBER,
                getFieldId(denominatorParams.getField(), denominatorParams.getBeanIdOrSid(), denominatorParams.isReadonly()),
                denominatorParams.getField(),
                denominatorParams.getValue(),
                denominatorParams.isReadonly())
                .style("width: " + denominatorParams.getFractionFieldSize() + "ex")
                .changeCssClasses(altCSSClasses));

        return getFormGroup(label, wrapper, null, params.getGroupExtraCssClasses());
    }

}
