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

    public String getHtmlFormAction() {
        return htmlFormAction;
    }

    public void setHtmlFormAction(String htmlFormAction) {
        this.htmlFormAction = htmlFormAction;
    }

    public String getDefaultEncoding() {
        return defaultEncoding;
    }

    public void setDefaultEncoding(String defaultEncoding) {
        this.defaultEncoding = defaultEncoding;
    }

    @Override
    public void setInline(boolean inline) {
        super.setInline(inline);
        if (inline)
            setHorizontal(false);
        else
            inlineWithoutLabels = false;
    }

    public void setInlineWithoutLabels(boolean inlineWithoutLabels) {
        this.inlineWithoutLabels = inlineWithoutLabels;
        if (inlineWithoutLabels) {
            setHorizontal(false);
            setInline(true);
        }
    }

    public boolean isInlineWithoutLabels() {
        return inlineWithoutLabels;
    }

    @Override
    public void setHorizontal(boolean horizontal) {
        super.setHorizontal(horizontal);
        if (horizontal) {
            setInline(false);
            inlineWithoutLabels = false;
        }
    }

    private static final List<String> BOOTSTRAP_SIZES = List.of("xs", "sm", "md", "lg");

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

    public String getHorizontalSizeShift() {
        return horizontalSizeShift;
    }

    public int getHorizontalLabelWidth() {
        return horizontalLabelWidth;
    }

    public int getHorizontalFieldWidth() {
        return horizontalFieldWidth;
    }

    public void setUploadButtonLabel(String uploadButtonLabel) {
        this.uploadButtonLabel = uploadButtonLabel;
    }

    public void setUploadButtonCssClasses(String uploadButtonCssClasses) {
        this.uploadButtonCssClasses = uploadButtonCssClasses;
    }

    public void setUseRequiredInHtml(boolean useRequiredInHtml) {
        useRequiredInHtml(useRequiredInHtml);
    }

    public void setUploadNoFileLabel(String uploadNoFileLabel) {
        this.uploadNoFileLabel = uploadNoFileLabel;
    }

    public void setUploadFilenameDisplayCssClasses(String uploadFilenameDisplayCssClasses) {
        this.uploadFilenameDisplayCssClasses = uploadFilenameDisplayCssClasses;
    }

    public void setUploadRemoveFileLabel(String uploadRemoveFileLabel) {
        this.uploadRemoveFileLabel = uploadRemoveFileLabel;
    }

    public void setUploadRemoveFileCssClasses(String uploadRemoveFileCssClasses) {
        this.uploadRemoveFileCssClasses = uploadRemoveFileCssClasses;
    }

    public void setUploadRemoveFileTitle(String uploadRemoveFileTitle) {
        this.uploadRemoveFileTitle = uploadRemoveFileTitle;
    }

    public String getUploadButtonLabel() {
        return uploadButtonLabel;
    }

    public String getUploadButtonCssClasses() {
        return uploadButtonCssClasses;
    }

    public String getUploadNoFileLabel() {
        return uploadNoFileLabel;
    }

    public String getUploadFilenameDisplayCssClasses() {
        return uploadFilenameDisplayCssClasses;
    }

    public String getUploadRemoveFileLabel() {
        return uploadRemoveFileLabel;
    }

    public String getUploadRemoveFileCssClasses() {
        return uploadRemoveFileCssClasses;
    }

    public String getUploadRemoveFileTitle() {
        return uploadRemoveFileTitle;
    }

    public void setDisplayROFilesAsLinks(boolean displayROFilesAsLinks) {
        this.displayROFilesAsLinks = displayROFilesAsLinks;
    }

    public boolean isDisplayROFilesAsLinks() {
        return displayROFilesAsLinks;
    }

    @Override
    protected void resetFormTypeFlags() {
        super.resetFormTypeFlags();
        inlineWithoutLabels = false;
    }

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

    @Deprecated
    public FormTag getInlineFormWithoutLabels(String beanName, long id) {
        return getInlineFormWithoutLabels(beanName, Long.toString(id));
    }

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

    protected LabelTag getLabel(String fieldLabel, boolean required) {
        return getLabel(fieldLabel, null, required);
    }

    protected LabelTag getLabel(String fieldLabel, String fieldId, boolean required) {
        return getLabel(fieldLabel, fieldId, required, null);
    }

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

    protected String getHorizontalLabelClasses() {
        return getHorizontalLabelClass() + " control-label";
    }

    public String getHorizontalLabelClass() {
        return "col-" + horizontalSizeShift + "-" + horizontalLabelWidth;
    }

    public String getHorizontalFieldClass() {
        return "col-" + horizontalSizeShift + "-" + horizontalFieldWidth;
    }

    @Override
    public ButtonTag getSubmitButtonTag(HFHParameters params) {
        return getSubmitButtonTag(params, null);
    }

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
                new SpanTag(params.hasCurrentFile() ? params.getCurrentFile() : uploadNoFileLabel)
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

    public DivTag getTextLabelField(HFHParameters params) {
        String fieldId = getFieldId(params.getField(), params.getBeanIdOrSid(), params.isReadonly());

        return getFormGroup(
                getLabel(params.getFieldLabel(), fieldId, params.isRequired()),
                getTextLabelTag(fieldId, params.getValue()));
    }

    public DivTag getTextLabelField(HFHParameters params, Tag<?> adHocRepresentation) {
        String fieldId = getFieldId(params.getField(), params.getBeanIdOrSid(), params.isReadonly());

        return getFormGroup(
                getLabel(params.getFieldLabel(), fieldId, params.isRequired()),
                adHocRepresentation.id(fieldId));
    }

    protected Tag<?> getTextLabelTag(String id, String value) {
        return new SpanTag(value).cssClass("form-control").id(id);
    }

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
