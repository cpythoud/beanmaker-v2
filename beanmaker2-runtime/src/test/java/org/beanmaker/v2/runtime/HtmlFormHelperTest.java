package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.InputTag;
import org.beanmaker.v2.codegen.html.InputTag.InputType;
import org.beanmaker.v2.codegen.html.Tag;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HtmlFormHelperTest {

    private static HFHParameters buttonParameters() {
        return new HFHParameters().setBeanName("Invoice").setBeanIdOrSid("1").setButtonLabel("Save");
    }

    // * CssClasses does not keep the order of the classes
    private static Set<String> cssClasses(Tag<?> tag) {
        return Set.of(tag.getCssClasses().split(" "));
    }

    @Test
    void bootstrap5SubmitButton() {
        var helper = new Bootstrap5HTMLFormHelper();

        assertEquals(Set.of("btn", "btn-primary"), cssClasses(helper.getSubmitButtonTag(buttonParameters())));
        assertEquals(
                Set.of("btn", "btn-primary", "extra"),
                cssClasses(helper.getSubmitButtonTag(buttonParameters(), "extra")));
    }

    @Test
    void submitButtonKeepsTheClassesOfItsParameters() {
        var helper = new Bootstrap5HTMLFormHelper();
        var params = buttonParameters().setCssClasses("own");

        assertEquals(Set.of("btn", "btn-primary", "own"), cssClasses(helper.getSubmitButtonTag(params)));
        assertEquals(
                Set.of("btn", "btn-primary", "own", "extra", "other"),
                cssClasses(helper.getSubmitButtonTag(params, "extra other")));
        assertEquals("own", params.getCssClasses());
    }

    @Test
    void w3CssSubmitButton() {
        var helper = new W3CssHtmlFormHelper();

        assertEquals(
                Set.of("w3-button", "w3-teal", "w3-margin-top", "w3-margin-bottom"),
                cssClasses(helper.getSubmitButtonTag(buttonParameters())));
        assertEquals(
                Set.of("w3-button", "w3-teal", "w3-margin-top", "w3-margin-bottom", "extra"),
                cssClasses(helper.getSubmitButtonTag(buttonParameters(), "extra")));
    }

    private static InputTag input(AbstractHtmlFormHelper helper, InputType type, boolean readonly) {
        return helper.getInputTag(type, "field_1", "field", "value", readonly);
    }

    private static void assertInput(String type, Set<String> cssClasses, InputTag input) {
        assertTrue(input.toString().contains("type=\"" + type + "\""), input.toString());
        assertEquals(cssClasses, cssClasses(input));
    }

    @ParameterizedTest
    @EnumSource(value = InputType.class, names = { "DATE", "TIME" })
    void dateAndTimeInputsWithoutSettings(InputType type) {
        var helper = new Bootstrap5HTMLFormHelper();
        String nativeType = type.name().toLowerCase();

        assertInput(nativeType, Set.of("form-control"), input(helper, type, false));
        assertInput(nativeType, Set.of("form-control"), input(helper, type, true));
    }

    @ParameterizedTest
    @EnumSource(value = InputType.class, names = { "DATE", "TIME" })
    void dateAndTimeInputsWithCustomTypeAndClass(InputType type) {
        var helper = new Bootstrap5HTMLFormHelper();
        helper.setInputTypeForDateFields(InputType.TEXT);
        helper.setCssClassForDateFields("picker");
        helper.setInputTypeForTimeFields(InputType.TEXT);
        helper.setCssClassForTimeFields("picker");

        assertInput("text", Set.of("form-control", "picker"), input(helper, type, false));
        assertInput("text", Set.of("form-control"), input(helper, type, true));
    }

}
