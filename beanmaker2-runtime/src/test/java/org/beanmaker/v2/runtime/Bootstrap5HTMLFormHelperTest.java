package org.beanmaker.v2.runtime;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class Bootstrap5HTMLFormHelperTest {

    private static HFHParameters getSelectParameters() {
        return new HFHParameters()
                .setField("country")
                .setBeanIdOrSid("1")
                .setFieldLabel("Country")
                .setSelectPairs(List.of(new IdNamePair("1", "Switzerland")))
                .setSelected("1");
    }

    @Test
    void selectWithoutExtraCssClasses() {
        String html = new Bootstrap5HTMLFormHelper().getSelectField(getSelectParameters()).toString();
        assertTrue(html.contains("class=\"form-select\""), html);
    }

    @Test
    void selectWithExtraCssClasses() {
        String html = new Bootstrap5HTMLFormHelper()
                .getSelectField(getSelectParameters().setTagExtraCssClasses("extra"))
                .toString();
        // * CssClasses does not keep the order of the classes
        assertTrue(
                html.contains("class=\"form-select extra\"") || html.contains("class=\"extra form-select\""),
                html);
    }

}
