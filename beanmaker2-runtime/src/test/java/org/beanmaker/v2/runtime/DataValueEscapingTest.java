package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.InputTag;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataValueEscapingTest {

    private static final String MALICIOUS_VALUE = "\"><script>x</script>&";
    private static final String ESCAPED_VALUE = "&quot;&gt;&lt;script&gt;x&lt;/script&gt;&amp;";

    private static HFHParameters getParameters(InputTag.InputType inputType) {
        return new HFHParameters()
                .setField("name")
                .setBeanIdOrSid("1")
                .setFieldLabel("<b>Name</b>")
                .setInputType(inputType)
                .setValue(MALICIOUS_VALUE);
    }

    @Test
    void textFieldValueIsEscaped() {
        String html = new Bootstrap5HTMLFormHelper().getTextField(getParameters(InputTag.InputType.TEXT)).toString();
        assertTrue(html.contains("value=\"" + ESCAPED_VALUE + "\""), html);
        assertFalse(html.contains("<script>"), html);
        // * labels are programmer-supplied and are not escaped
        assertTrue(html.contains("<b>Name</b>"), html);
    }

    @Test
    void textAreaValueIsEscaped() {
        String html =
                new Bootstrap5HTMLFormHelper().getTextAreaField(getParameters(InputTag.InputType.TEXT)).toString();
        assertTrue(html.contains(ESCAPED_VALUE), html);
        assertFalse(html.contains("<script>"), html);
    }

    @Test
    void escapingCanBeDisabled() {
        var helper = new Bootstrap5HTMLFormHelper() {
            @Override
            protected String escapeDataValue(String value) {
                return value;
            }
        };
        String html = helper.getTextAreaField(getParameters(InputTag.InputType.TEXT)).toString();
        assertTrue(html.contains("<script>"), html);
    }

    @Test
    void formatterEscapesStrings() {
        var formatter = new DbBeanFormatter() { };
        assertEquals(ESCAPED_VALUE, formatter.formatString(MALICIOUS_VALUE));
        assertNull(formatter.escapeDataValue(null));
    }

}
