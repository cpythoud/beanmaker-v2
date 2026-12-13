package org.beanmaker.v2.codegen.html;

import org.beanmaker.v2.codegen.html.xmlbase.ValueXMLAttribute;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttributeQuoteEscapingTest {

    @Test
    void doubleQuotesAreEscaped() {
        assertEquals(" value=\"a&quot;b\"", new ValueXMLAttribute("value", "a\"b").toString());
    }

    @Test
    void singleQuotesAreEscapedOnlyWithSingleQuoteDelimiters() {
        assertEquals(" value='a&#39;b\"c'", new ValueXMLAttribute("value", "a'b\"c", true).toString());
        assertEquals(" value=\"a'b\"", new ValueXMLAttribute("value", "a'b").toString());
    }

    @Test
    void otherCharactersAreLeftAlone() {
        assertEquals(
                " href=\"?a=1&amp;b=<x>&c\"",
                new ValueXMLAttribute("href", "?a=1&amp;b=<x>&c").toString());
    }

    @Test
    void rawValueIsKept() {
        var attribute = new ValueXMLAttribute("value", "a\"b");
        assertEquals("a\"b", attribute.value);
        assertEquals(attribute.toString(), attribute.copy().toString());
    }

    @Test
    void tagRendering() {
        String html = new InputTag(InputTag.InputType.TEXT).value("\" onfocus=\"alert(1)").toString();
        assertTrue(html.contains("value=\"&quot; onfocus=&quot;alert(1)\""), html);
    }

}
