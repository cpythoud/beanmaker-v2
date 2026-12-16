package org.beanmaker.v2.runtime;

import org.beanmaker.v2.util.Strings;

import org.beanmaker.v2.codegen.html.ButtonTag;
import org.beanmaker.v2.codegen.html.InputTag;
import org.beanmaker.v2.codegen.html.SpanTag;
import org.beanmaker.v2.codegen.html.Tag;

import org.beanmaker.v2.codegen.html.util.CssClasses;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The parameters of a form element, passed to the functions of an {@link HtmlFormHelper}.
 * <p>
 * One class holds the parameters of every kind of element (inputs, text areas, drop-down lists, check-boxes, files,
 * buttons, yes/no radio buttons, label fields, fractions), so that new parameters can be added without changing the
 * helper interface. Each helper function reads the parameters it needs. The setters return this object, so that
 * calls can be chained.
 * <p>
 * The getters of the parameters that have no default value throw an {@link HFHParameterMissingException} when the
 * parameter has not been set.
 */
public class HFHParameters {

    // Base: inputs & textareas
    private String field;
    //private long idBean = -1;
    private String beanIdOrSid;
    private String value;
    private String fieldLabel;
    private InputTag.InputType inputType;
    private boolean required;
    private boolean disabled;
    private String placeholder;
    private String helpText;
    private boolean readonly;
    private boolean autocomplete = true;
    private int maxLength = 0;

    // selects
    private String selected;
    private List<IdNamePair> selectPairs;
    private Map<String, List<IdNamePair>> optionGroupSelectPairs;
    
    // checkboxes
    private boolean checked;
    private String idNameSuffix;
    private String checkboxValue;

    // file inputs
    private String currentFile;
    private Tag<?> currentFileLink;  // for read-only forms
    
    // buttons
    private ButtonTag.ButtonType buttonType;
    private String beanName;
    private String functionName;
    private String cssClasses;
    private String buttonLabel;
    private String buttonActionSpanClass;

    // yes/no radio buttons
    private String yesLabel;
    private String noLabel;
    private String yesValue;
    private String noValue;
    private boolean radioButtonsUnchecked;

    // labels
    private boolean asTextArea;

    // numerator / denominator pairs
    private String numeratorField;
    private String denominatorField;
    private String numeratorValue;
    private String denominatorValue;
    private int fractionFieldSize = 6;  // 6ex by default

    // extra parameters
    private Map<String, String> extraParams;

    // extra CSS classes
    private String groupExtraCssClasses;
    private String labelExtraCssClasses;
    private String tagExtraCssClasses;


    /**
     * Creates an object without parameters.
     */
    public HFHParameters() { }

    /**
     * Creates a copy of another object. The lists and maps of options and the extra parameters are copied; the
     * options themselves are shared.
     * @param params the object to copy.
     */
    public HFHParameters(HFHParameters params) {
        field = params.field;
        //idBean = params.idBean;
        beanIdOrSid = params.beanIdOrSid;
        value = params.value;
        fieldLabel = params.fieldLabel;
        inputType = params.inputType;
        required = params.required;
        disabled = params.disabled;
        placeholder = params.placeholder;
        helpText = params.helpText;
        readonly = params.readonly;
        autocomplete = params.autocomplete;
        maxLength = params.maxLength;

        // selects
        selected = params.selected;
        if (params.selectPairs != null)
            selectPairs = new ArrayList<IdNamePair>(params.selectPairs);
        if (params.optionGroupSelectPairs != null) {
            optionGroupSelectPairs = new LinkedHashMap<String, List<IdNamePair>>();
            for (String optionGroupName: params.optionGroupSelectPairs.keySet())
                optionGroupSelectPairs.put(
                        optionGroupName,
                        new ArrayList<IdNamePair>(params.optionGroupSelectPairs.get(optionGroupName)));
        }

        // checkboxes
        checked = params.checked;
        idNameSuffix = params.idNameSuffix;
        checkboxValue = params.checkboxValue;

        // file inputs
        currentFile = params.currentFile;
        currentFileLink = params.currentFileLink;

        // buttons
        buttonType = params.buttonType;
        beanName = params.beanName;
        functionName = params.functionName;
        cssClasses = params.cssClasses;
        buttonLabel = params.buttonLabel;
        buttonActionSpanClass = params.buttonActionSpanClass;

        // yes/no radio buttons
        yesLabel = params.yesLabel;
        noLabel = params.noLabel;
        yesValue = params.yesValue;
        noValue = params.noValue;
        radioButtonsUnchecked = params.radioButtonsUnchecked;

        // labels
        asTextArea = params.asTextArea;

        // numerator / denominator pairs
        numeratorField = params.numeratorField;
        denominatorField = params.denominatorField;
        numeratorValue = params.numeratorValue;
        denominatorValue = params.denominatorValue;
        fractionFieldSize = params.fractionFieldSize;

        if (params.extraParams != null) {
            initExtraParamMap();
            extraParams.putAll(params.extraParams);
        }

        groupExtraCssClasses = params.groupExtraCssClasses;
        labelExtraCssClasses = params.labelExtraCssClasses;
        tagExtraCssClasses = params.tagExtraCssClasses;
    }

    private synchronized void initExtraParamMap() {
        if (extraParams == null)
            extraParams = new HashMap<String, String>();
    }

    /**
     * Sets an extra parameter, for application-specific helpers.
     * @param name the name of the parameter.
     * @param value the value.
     * @return this object.
     */
    public HFHParameters setExtra(String name, String value) {
        if (extraParams == null)
            initExtraParamMap();

        extraParams.put(name, value);

        return this;
    }

    /**
     * Returns an extra parameter.
     * @param name the name of the parameter.
     * @return the value, or null if it is not set.
     */
    public String getExtra(String name) {
        if (extraParams == null)
            return null;

        return extraParams.get(name);
    }


    /**
     * Returns the name of the field, used as the name of the HTML element and in its ID.
     * @return the name of the field.
     * @throws HFHParameterMissingException if it has not been set.
     */
    public String getField() {
        if (field == null)
            throw new HFHParameterMissingException("field");

        return field;
    }

    /**
     * Sets the name of the field, used as the name of the HTML element and in its ID.
     * @param field the name of the field.
     * @return this object.
     */
    public HFHParameters setField(String field) {
        this.field = field;

        return this;
    }

    /**
     * Returns the ID of the bean.
     * @return the ID of the bean.
     * @throws HFHParameterMissingException if it has not been set.
     * @throws IllegalStateException if the bean is identified by a SID.
     * @deprecated Use {@link #getBeanIdOrSid()}, which accepts SIDs.
     */
    @Deprecated
    public long getIdBean() {
        if (beanIdOrSid == null)
            throw new HFHParameterMissingException("idBean");

        long idBean;
        try {
            idBean = Long.parseLong(beanIdOrSid);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("SID cannot be converted to ID: " + beanIdOrSid);
        }

        return idBean;
    }

    /**
     * Sets the ID of the bean.
     * @param idBean the ID of the bean.
     * @return this object.
     * @deprecated Use {@link #setBeanIdOrSid(String)}, which accepts SIDs.
     */
    @Deprecated
    public HFHParameters setIdBean(long idBean) {
        beanIdOrSid = Long.toString(idBean);

        return this;
    }

    /**
     * Returns the ID or SID of the bean, used in the HTML IDs.
     * @return the ID or SID of the bean.
     * @throws HFHParameterMissingException if it has not been set.
     */
    public String getBeanIdOrSid() {
        if (beanIdOrSid == null)
            throw new HFHParameterMissingException("beanIdOrSid");

        return beanIdOrSid;
    }

    /**
     * Sets the ID or SID of the bean, used in the HTML IDs.
     * @param beanIdOrSid the ID or SID of the bean.
     * @return this object.
     */
    public HFHParameters setBeanIdOrSid(String beanIdOrSid) {
        this.beanIdOrSid = beanIdOrSid;

        return this;
    }

    /**
     * Returns the value of the field.
     * @return the value of the field, or an empty string if it is not set.
     */
    public String getValue() {
        if (value == null)
            return "";

        return value;
    }

    /**
     * Sets the value of the field.
     * @param value the value of the field.
     * @return this object.
     */
    public HFHParameters setValue(String value) {
        this.value = value;

        return this;
    }

    /**
     * Returns the label of the field.
     * @return the label of the field.
     * @throws HFHParameterMissingException if it has not been set.
     */
    public String getFieldLabel() {
        if (fieldLabel == null)
            throw new HFHParameterMissingException("fieldLabel");

        return fieldLabel;
    }

    /**
     * Sets the label of the field.
     * @param fieldLabel the label of the field.
     * @return this object.
     */
    public HFHParameters setFieldLabel(String fieldLabel) {
        this.fieldLabel = fieldLabel;

        return this;
    }

    /**
     * Returns the type of the input of a text field.
     * @return the type of the input of a text field.
     * @throws HFHParameterMissingException if it has not been set.
     */
    public InputTag.InputType getInputType() {
        if (inputType == null)
            throw new HFHParameterMissingException("inputType");

        return inputType;
    }

    /**
     * Sets the type of the input of a text field.
     * @param inputType the type of the input of a text field.
     * @return this object.
     */
    public HFHParameters setInputType(InputTag.InputType inputType) {
        this.inputType = inputType;

        return this;
    }

    /**
     * {@return true if the field is required; false by default}
     */
    public boolean isRequired() {
        return required;
    }

    /**
     * Sets whether the field is required.
     * @param required true if the field is required.
     * @return this object.
     */
    public HFHParameters setRequired(boolean required) {
        this.required = required;

        return this;
    }

    /**
     * {@return true if the element is disabled; false by default}
     */
    public boolean isDisabled() {
        return disabled;
    }

    /**
     * Sets whether the element is disabled.
     * @param disabled true if the element is disabled.
     * @return this object.
     */
    public HFHParameters setDisabled(boolean disabled) {
        this.disabled = disabled;

        return this;
    }

    /**
     * Returns the placeholder of the field.
     * @return the placeholder of the field, or null if it is not set.
     */
    public String getPlaceholder() {
        return placeholder;
    }

    /**
     * Sets the placeholder of the field.
     * @param placeholder the placeholder of the field.
     * @return this object.
     */
    public HFHParameters setPlaceholder(String placeholder) {
        this.placeholder = placeholder;

        return this;
    }

    /**
     * Returns the help text displayed under the field.
     * @return the help text displayed under the field, or null if it is not set.
     */
    public String getHelpText() {
        return helpText;
    }

    /**
     * Sets the help text displayed under the field.
     * @param helpText the help text displayed under the field.
     * @return this object.
     */
    public HFHParameters setHelpText(String helpText) {
        this.helpText = helpText;

        return this;
    }

    /**
     * {@return true if the help text is not empty}
     */
    public boolean hasHelpText() {
        return !Strings.isEmpty(helpText);
    }

    /**
     * {@return true if the field is read-only; false by default}
     */
    public boolean isReadonly() {
        return readonly;
    }

    /**
     * Sets whether the field is read-only.
     * @param readonly true if the field is read-only.
     * @return this object.
     */
    public HFHParameters setReadonly(boolean readonly) {
        this.readonly = readonly;
        return this;
    }

    /**
     * {@return true if the browser may autocomplete the field; true by default}
     */
    public boolean isAutocomplete() {
        return autocomplete;
    }

    /**
     * Sets whether the browser may autocomplete the field; when false, the field gets autocomplete="off".
     * @param autocomplete false to add autocomplete="off" to the field.
     * @return this object.
     */
    public HFHParameters setAutocomplete(boolean autocomplete) {
        this.autocomplete = autocomplete;

        return this;
    }

    /**
     * Returns the maximum length of the value.
     * @return the maximum length of the value; 0, meaning no limit, by default.
     */
    public int getMaxLength() {
        return maxLength;
    }

    /**
     * Sets the maximum length of the value.
     * @param maxLength the maximum length of the value.
     * @return this object.
     */
    public HFHParameters setMaxLength(int maxLength) {
        this.maxLength = maxLength;

        return this;
    }

    /**
     * Returns the ID or SID of the selected option of a drop-down list.
     * @return the ID or SID of the selected option.
     * @throws HFHParameterMissingException if it has not been set.
     */
    public String getSelected() {
        if (selected == null)
            throw new HFHParameterMissingException("selected");

        return selected;
    }

    /**
     * Sets the ID or SID of the selected option of a drop-down list.
     * @param selected the ID or SID of the selected option, "0" for none.
     * @return this object.
     */
    public HFHParameters setSelected(String selected) {
        this.selected = selected;

        return this;
    }

    /**
     * Sets the ID of the selected option of a drop-down list.
     * @param selected the ID of the selected option, 0 for none.
     * @return this object.
     */
    public HFHParameters setSelected(long selected) {
        this.selected = Long.toString(selected);

        return this;
    }

    /**
     * Returns the options of a drop-down list.
     * @return the options of a drop-down list.
     * @throws HFHParameterMissingException if it has not been set.
     */
    public List<IdNamePair> getSelectPairs() {
        if (selectPairs == null)
            throw new HFHParameterMissingException("selectPairs");

        return selectPairs;
    }

    /**
     * Sets the options of a drop-down list.
     * @param selectPairs the options of a drop-down list.
     * @return this object.
     */
    public HFHParameters setSelectPairs(List<IdNamePair> selectPairs) {
        this.selectPairs = selectPairs;

        return this;
    }

    /**
     * Returns the options of a drop-down list, by option group.
     * @return the options of a drop-down list, by option group.
     * @throws HFHParameterMissingException if it has not been set.
     */
    public Map<String, List<IdNamePair>> getOptionGroupSelectPairs() {
        if (optionGroupSelectPairs == null)
            throw new HFHParameterMissingException("optionGroupSelectPairs");

        return optionGroupSelectPairs;
    }

    /**
     * {@return true if the options of the drop-down list are in option groups}
     */
    public boolean hasOptionGroupSelectData() {
        return optionGroupSelectPairs != null;
    }

    /**
     * Sets the options of a drop-down list, by option group, in the order of the map. The options of the key
     * {@link HtmlFormHelper#SELECT_OFF_GROUP_MAP_KEY} are not in a group. Also sets the list of all the options
     * ({@link #getSelectPairs()}).
     * @param optionGroupSelectPairs the options, by option group name.
     * @return this object.
     */
    public HFHParameters setOptionGroupSelectPairs(Map<String, List<IdNamePair>> optionGroupSelectPairs) {
        this.optionGroupSelectPairs = optionGroupSelectPairs;

        selectPairs = new ArrayList<>();
        for (List<IdNamePair> idNamePairs: optionGroupSelectPairs.values())
            selectPairs.addAll(idNamePairs);

        return this;
    }

    /**
     * {@return true if a check-box is checked, or if the "yes" radio button is; false by default}
     */
    public boolean isChecked() {
        return checked;
    }

    /**
     * Sets whether a check-box is checked, or whether the "yes" radio button is.
     * @param checked true to check a check-box, or the "yes" radio button.
     * @return this object.
     */
    public HFHParameters setChecked(boolean checked) {
        this.checked = checked;

        return this;
    }

    /**
     * Returns the suffix inserted between the field name and the bean ID or SID in the HTML ID of a check-box, to
     * distinguish several check-boxes of the same field.
     * @return the suffix inserted between the field name and the bean ID or SID in the HTML ID of a check-box, to
     *         distinguish several check-boxes of the same field, or null if it is not set.
     */
    public String getIdNameSuffix() {
        return idNameSuffix;
    }

    /**
     * Sets the suffix inserted between the field name and the bean ID or SID in the HTML ID of a check-box, to
     * distinguish several check-boxes of the same field.
     * @param idNameSuffix the suffix inserted between the field name and the bean ID or SID in the HTML ID of a
     *                     check-box, to distinguish several check-boxes of the same field.
     * @return this object.
     */
    public HFHParameters setIdNameSuffix(String idNameSuffix) {
        this.idNameSuffix = idNameSuffix;

        return this;
    }

    /**
     * Returns the value of a check-box.
     * @return the value of a check-box, or null if it is not set, in which case the browser sends "on".
     */
    public String getCheckboxValue() {
        return checkboxValue;
    }

    /**
     * Sets the value of a check-box.
     * @param checkboxValue the value of a check-box.
     * @return this object.
     */
    public HFHParameters setCheckboxValue(String checkboxValue) {
        this.checkboxValue = checkboxValue;

        return this;
    }

    /**
     * Returns the name of the current file of a file field.
     * @return the name of the current file of a file field, or null if it is not set.
     */
    public String getCurrentFile() {
        return currentFile;
    }

    /**
     * Sets the name of the current file of a file field.
     * @param currentFile the name of the current file of a file field.
     * @return this object.
     */
    public HFHParameters setCurrentFile(String currentFile) {
        this.currentFile = currentFile;

        return this;
    }

    /**
     * {@return true if the name of the current file is not empty}
     */
    public boolean hasCurrentFile() {
        return !Strings.isEmpty(currentFile);
    }

    /**
     * Returns the link to the current file of a file field, displayed in read-only forms.
     * @return the link to the current file of a file field, displayed in read-only forms, or null if it is not set.
     */
    public Tag<?> getCurrentFileLink() {
        return currentFileLink;
    }

    /**
     * Sets the link to the current file of a file field, displayed in read-only forms.
     * @param currentFileLink the link to the current file of a file field, displayed in read-only forms.
     * @return this object.
     */
    public HFHParameters setCurrentFileLink(Tag<?> currentFileLink) {
        this.currentFileLink = currentFileLink;

        return this;
    }

    /**
     * {@return true if a link to the current file is set}
     */
    public boolean hasCurrentFileLink() {
        return currentFileLink != null;
    }

    /**
     * Returns the type of a button.
     * @return the type of a button.
     * @throws HFHParameterMissingException if it has not been set.
     */
    public ButtonTag.ButtonType getButtonType() {
        if (buttonType == null)
            throw new HFHParameterMissingException("buttonType");

        return buttonType;
    }

    /**
     * Sets the type of a button.
     * @param buttonType the type of a button.
     * @return this object.
     */
    public HFHParameters setButtonType(ButtonTag.ButtonType buttonType) {
        this.buttonType = buttonType;

        return this;
    }

    /**
     * Returns the name of the bean, used in the HTML ID of a button.
     * @return the name of the bean, or null if it is not set.
     */
    public String getBeanName() {
        return beanName;
    }

    /**
     * Sets the name of the bean, used in the HTML ID of a button.
     * @param beanName the name of the bean.
     * @return this object.
     */
    public HFHParameters setBeanName(String beanName) {
        this.beanName = beanName;

        return this;
    }

    /**
     * Returns the function of a button, used in its HTML ID.
     * @return the function of a button, or null if it is not set.
     */
    public String getFunctionName() {
        return functionName;
    }

    /**
     * Sets the function of a button, used in its HTML ID.
     * @param functionName the function of a button.
     * @return this object.
     */
    public HFHParameters setFunctionName(String functionName) {
        this.functionName = functionName;

        return this;
    }

    /**
     * Returns the CSS classes of a button.
     * @return the CSS classes of a button, or null if it is not set.
     */
    public String getCssClasses() {
        return cssClasses;
    }

    /**
     * Sets the CSS classes of a button.
     * @param cssClasses the CSS classes of a button.
     * @return this object.
     */
    public HFHParameters setCssClasses(String cssClasses) {
        this.cssClasses = cssClasses;

        return this;
    }

    /**
     * Returns the text of a button.
     * @return the text of a button, or null if it is not set.
     */
    public String getButtonLabel() {
        return buttonLabel;
    }

    /**
     * Sets the text of a button.
     * @param buttonLabel the text of a button.
     * @return this object.
     */
    public HFHParameters setButtonLabel(String buttonLabel) {
        this.buttonLabel = buttonLabel;

        return this;
    }

    /**
     * Returns the CSS class of an empty span inserted before the text of a button, typically for an icon.
     * @return the CSS class of an empty span inserted before the text of a button, typically for an icon, or null if it
     *         is not set.
     */
    public String getButtonActionSpanClass() {
        return buttonActionSpanClass;
    }

    /**
     * Sets the CSS class of an empty span inserted before the text of a button, typically for an icon.
     * @param buttonActionSpanClass the CSS class of an empty span inserted before the text of a button, typically for
     *                              an icon.
     * @return this object.
     */
    public HFHParameters setButtonActionSpanClass(String buttonActionSpanClass) {
        this.buttonActionSpanClass = buttonActionSpanClass;

        return this;
    }

    /**
     * {@return the span inserted before the text of a button, if its CSS class is set}
     */
    public Optional<SpanTag> getButtonActionSpan() {
        if (buttonActionSpanClass == null)
            return Optional.empty();

        return Optional.of(new SpanTag().cssClass(buttonActionSpanClass));
    }

    /**
     * Returns the label of the "yes" radio button.
     * @return the label of the "yes" radio button.
     * @throws HFHParameterMissingException if it has not been set.
     */
    public String getYesLabel() {
        if (yesLabel == null)
            throw new HFHParameterMissingException("yesLabel");

        return yesLabel;
    }

    /**
     * Sets the label of the "yes" radio button.
     * @param yesLabel the label of the "yes" radio button.
     * @return this object.
     */
    public HFHParameters setYesLabel(String yesLabel) {
        this.yesLabel = yesLabel;

        return this;
    }

    /**
     * Returns the label of the "no" radio button.
     * @return the label of the "no" radio button.
     * @throws HFHParameterMissingException if it has not been set.
     */
    public String getNoLabel() {
        if (noLabel == null)
            throw new HFHParameterMissingException("noLabel");

        return noLabel;
    }

    /**
     * Sets the label of the "no" radio button.
     * @param noLabel the label of the "no" radio button.
     * @return this object.
     */
    public HFHParameters setNoLabel(String noLabel) {
        this.noLabel = noLabel;

        return this;
    }

    /**
     * Returns the value of the "yes" radio button.
     * @return the value of the "yes" radio button, or "true" if it is not set.
     */
    public String getYesValue() {
        if (yesValue == null)
            return "true";

        return yesValue;
    }

    /**
     * Sets the value of the "yes" radio button.
     * @param yesValue the value of the "yes" radio button.
     * @return this object.
     */
    public HFHParameters setYesValue(String yesValue) {
        this.yesValue = yesValue;

        return this;
    }

    /**
     * Returns the value of the "no" radio button.
     * @return the value of the "no" radio button, or "false" if it is not set.
     */
    public String getNoValue() {
        if (noValue == null)
            return "false";

        return noValue;
    }

    /**
     * Sets the value of the "no" radio button.
     * @param noValue the value of the "no" radio button.
     * @return this object.
     */
    public HFHParameters setNoValue(String noValue) {
        this.noValue = noValue;

        return this;
    }

    /**
     * {@return true if no yes/no radio button is checked when the value is false; false by default}
     */
    public boolean areRadioButtonsUnchecked() {
        return radioButtonsUnchecked;
    }

    /**
     * Sets whether no yes/no radio button is checked when the value is false, instead of the "no" button.
     * @param radioButtonsUnchecked true to leave both radio buttons unchecked when the value is false.
     * @return this object.
     */
    public HFHParameters setRadioButtonsUnchecked(boolean radioButtonsUnchecked) {
        this.radioButtonsUnchecked = radioButtonsUnchecked;

        return this;
    }

    /**
     * Sets whether the inputs of a label field are text areas instead of text inputs.
     * @param forceTextArea true for text areas.
     * @return this object.
     */
    public HFHParameters setAsTextArea(boolean forceTextArea) {
        this.asTextArea = forceTextArea;

        return this;
    }

    /**
     * {@return true if the inputs of a label field are text areas; false by default}
     */
    public boolean isAsTextArea() {
        return asTextArea;
    }

    /**
     * Sets the name of the numerator field of a fraction.
     * @param numeratorField the name of the numerator field of a fraction.
     * @return this object.
     */
    public HFHParameters setNumeratorField(String numeratorField) {
        this.numeratorField = numeratorField;

        return this;
    }

    /**
     * Returns the name of the numerator field of a fraction.
     * @return the name of the numerator field of a fraction, or null if it is not set.
     */
    public String getNumeratorField() {
        return numeratorField;
    }

    /**
     * Sets the name of the denominator field of a fraction.
     * @param denominatorField the name of the denominator field of a fraction.
     * @return this object.
     */
    public HFHParameters setDenominatorField(String denominatorField) {
        this.denominatorField = denominatorField;

        return this;
    }

    /**
     * Returns the name of the denominator field of a fraction.
     * @return the name of the denominator field of a fraction, or null if it is not set.
     */
    public String getDenominatorField() {
        return denominatorField;
    }

    /**
     * Sets the value of the numerator of a fraction.
     * @param numeratorValue the value of the numerator of a fraction.
     * @return this object.
     */
    public HFHParameters setNumeratorValue(String numeratorValue) {
        this.numeratorValue = numeratorValue;

        return this;
    }

    /**
     * Returns the value of the numerator of a fraction.
     * @return the value of the numerator of a fraction, or null if it is not set.
     */
    public String getNumeratorValue() {
        return numeratorValue;
    }

    /**
     * Sets the value of the denominator of a fraction.
     * @param denominatorValue the value of the denominator of a fraction.
     * @return this object.
     */
    public HFHParameters setDenominatorValue(String denominatorValue) {
        this.denominatorValue = denominatorValue;

        return this;
    }

    /**
     * Returns the value of the denominator of a fraction.
     * @return the value of the denominator of a fraction, or null if it is not set.
     */
    public String getDenominatorValue() {
        return denominatorValue;
    }

    /**
     * Sets the width of the inputs of a fraction, in ex.
     * @param fractionFieldSize the width of the inputs of a fraction, in ex.
     * @return this object.
     */
    public HFHParameters setFractionFieldSize(int fractionFieldSize) {
        this.fractionFieldSize = fractionFieldSize;

        return this;
    }

    /**
     * Returns the width of the inputs of a fraction, in ex.
     * @return the width of the inputs of a fraction, in ex; 6 by default.
     */
    public int getFractionFieldSize() {
        return fractionFieldSize;
    }

    /**
     * Returns a copy of these parameters for the numerator input of a fraction: its field and value are the numerator
     * field and value.
     * @return the parameters of the numerator.
     * @throws IllegalStateException if the value of the numerator or of the denominator is not set.
     */
    public HFHParameters getNumeratorParameters() {
        if (numeratorValue == null || denominatorValue == null)
            throw new IllegalStateException("No data available for numerator or denominator");

        HFHParameters numeratorParameters = new HFHParameters(this);
        numeratorParameters.field = numeratorField;
        numeratorParameters.value = numeratorValue;
        return numeratorParameters;
    }

    /**
     * Returns a copy of these parameters for the denominator input of a fraction: its field and value are the
     * denominator field and value.
     * @return the parameters of the denominator.
     * @throws IllegalStateException if the value of the numerator or of the denominator is not set.
     */
    public HFHParameters getDenominatorParameters() {
        if (numeratorValue == null || denominatorValue == null)
            throw new IllegalStateException("No data available for numerator or denominator");

        HFHParameters denominatorParameters = new HFHParameters(this);
        denominatorParameters.field = denominatorField;
        denominatorParameters.value = denominatorValue;
        return denominatorParameters;
    }

    /**
     * Returns the extra CSS classes of the group that contains the label and the field.
     * @return the extra CSS classes of the group that contains the label and the field, or null if it is not set.
     */
    public String getGroupExtraCssClasses() {
        return groupExtraCssClasses;
    }

    /**
     * Sets the extra CSS classes of the group that contains the label and the field.
     * @param groupExtraCssClasses the extra CSS classes of the group that contains the label and the field.
     * @return this object.
     */
    public HFHParameters setGroupExtraCssClasses(String groupExtraCssClasses) {
        this.groupExtraCssClasses = groupExtraCssClasses;

        return this;
    }

    /**
     * {@return true if extra CSS classes are set for the group}
     */
    public boolean hasGroupExtraCssClasses() {
        return !Strings.isEmpty(groupExtraCssClasses);
    }

    /**
     * Adds the extra CSS classes of the group to other classes.
     * @param cssClasses the other classes, can be null.
     * @return the classes, separated by spaces.
     */
    public String mergeGroupExtraCssClasses(String cssClasses) {
        return CssClasses.start(cssClasses).add(getGroupExtraCssClasses()).get();
    }

    /**
     * Returns the extra CSS classes of the label.
     * @return the extra CSS classes of the label, or null if it is not set.
     */
    public String getLabelExtraCssClasses() {
        return labelExtraCssClasses;
    }

    /**
     * Sets the extra CSS classes of the label.
     * @param labelExtraCssClasses the extra CSS classes of the label.
     * @return this object.
     */
    public HFHParameters setLabelExtraCssClasses(String labelExtraCssClasses) {
        this.labelExtraCssClasses = labelExtraCssClasses;

        return this;
    }

    /**
     * {@return true if extra CSS classes are set for the label}
     */
    public boolean hasLabelExtraCssClasses() {
        return !Strings.isEmpty(labelExtraCssClasses);
    }

    /**
     * Adds the extra CSS classes of the label to other classes.
     * @param cssClasses the other classes, can be null.
     * @return the classes, separated by spaces.
     */
    public String mergeLabelExtraCssClasses(String cssClasses) {
        return CssClasses.start(cssClasses).add(getLabelExtraCssClasses()).get();
    }

    /**
     * Returns the extra CSS classes of the HTML element of the field.
     * @return the extra CSS classes of the HTML element of the field, or null if it is not set.
     */
    public String getTagExtraCssClasses() {
        return tagExtraCssClasses;
    }

    /**
     * Sets the extra CSS classes of the HTML element of the field.
     * @param tagExtraCssClasses the extra CSS classes of the HTML element of the field.
     * @return this object.
     */
    public HFHParameters setTagExtraCssClasses(String tagExtraCssClasses) {
        this.tagExtraCssClasses = tagExtraCssClasses;

        return this;
    }

    /**
     * {@return true if extra CSS classes are set for the element of the field}
     */
    public boolean hasTagExtraCssClasses() {
        return !Strings.isEmpty(tagExtraCssClasses);
    }

    /**
     * Adds the extra CSS classes of the element of the field to other classes.
     * @param cssClasses the other classes, can be null.
     * @return the classes, separated by spaces.
     */
    public String mergeTagExtraCssClasses(String cssClasses) {
        return CssClasses.start(cssClasses).add(getTagExtraCssClasses()).get();
    }

}
