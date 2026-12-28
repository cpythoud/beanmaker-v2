package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.runtime.DbBeanLabel;
import org.beanmaker.v2.runtime.DbBeanLanguage;

import org.json.JSONObject;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LabelHelperTest {

    private record TestLanguage(long getId, String getIso) implements DbBeanLanguage {

        @Override
        public String getName() {
            return getIso;
        }

        @Override
        public String getNameForIdNamePairsAndTitles(DbBeanLanguage language) {
            return getIso;
        }
    }

    private record TestLabel(String getName, Map<DbBeanLanguage, String> texts) implements DbBeanLabel {

        @Override
        public long getId() {
            return 1;
        }

        @Override
        public String get(DbBeanLanguage language) {
            return texts.get(language);
        }

        @Override
        public String get(DbBeanLanguage language, Object... parameters) {
            return get(language);
        }

        @Override
        public String get(DbBeanLanguage language, List<Object> parameters) {
            return get(language);
        }

        @Override
        public String get(DbBeanLanguage language, Map<String, Object> parameters) {
            return get(language);
        }

        @Override
        public boolean hasDataFor(DbBeanLanguage language) {
            return texts.containsKey(language);
        }

        @Override
        public String getSafeValue(DbBeanLanguage language) {
            return get(language);
        }

        @Override
        public String getSafeValue(DbBeanLanguage language, Object... parameters) {
            return get(language);
        }

        @Override
        public String getSafeValue(DbBeanLanguage language, List<Object> parameters) {
            return get(language);
        }

        @Override
        public String getSafeValue(DbBeanLanguage language, Map<String, Object> parameters) {
            return get(language);
        }
    }

    private static final DbBeanLanguage EN = new TestLanguage(1, "en");
    private static final DbBeanLanguage FR = new TestLanguage(2, "fr");

    private final LabelHelper labelHelper = new LabelHelper("labels", "label_data");

    @Test
    void positionalParameters() {
        assertEquals("b, a, b", labelHelper.processParameters("#2, #1, #2", "a", "b"));
        assertEquals("5 of #2", labelHelper.processParameters("#1 of #2", 5));
        assertEquals("a0 #0", labelHelper.processParameters("#10 #0", "a"));
        assertEquals("#1", labelHelper.processParameters("#1"));
        assertNull(labelHelper.processParameters(null, "a"));
        assertThrows(
                IllegalArgumentException.class,
                () -> labelHelper.processParameters("#1", Collections.nCopies(10, "a")));
    }

    @Test
    void positionalParameterValuesAreInsertedAsIs() {
        assertEquals("Cost: $100", labelHelper.processParameters("Cost: #1", "$100"));
        assertEquals("C:\\temp\\$1", labelHelper.processParameters("#1", "C:\\temp\\$1"));
        assertEquals("#2 b", labelHelper.processParameters("#1 #2", "#2", "b"));
    }

    @Test
    void javascriptLabelMapFormat() {
        assertEquals(
                """
                labels =\s
                {
                    "yes" : {
                        "en" : "Yes",
                        "fr" : "Oui"
                    },
                    "no" : {
                        "en" : "No",
                        "fr" : "Non"
                    }
                };""",
                LabelHelper.getJavascriptLabelMap(
                        "labels",
                        List.of(EN, FR),
                        List.of(
                                new TestLabel("yes", Map.of(EN, "Yes", FR, "Oui")),
                                new TestLabel("no", Map.of(EN, "No", FR, "Non")))));
    }

    @Test
    void javascriptLabelMapIsEscaped() {
        String name = "a \"name\"";
        String text = "Say \"hi\" \\ it's\r\na\ttab </script> \u2028 é";

        String javascript = LabelHelper.getJavascriptLabelMap(
                "labels", List.of(EN), List.of(new TestLabel(name, Map.of(EN, text))));

        assertFalse(javascript.contains("</script>"));
        assertFalse(javascript.contains("\u2028"));
        assertTrue(javascript.startsWith("labels = \n{"));
        var json = new JSONObject(javascript.substring(javascript.indexOf('{'), javascript.length() - 1));
        assertEquals(text, json.getJSONObject(name).getString("en"));
    }

}
