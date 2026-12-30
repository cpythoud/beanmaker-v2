package org.beanmaker.v2.runtime;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("deprecation")  // * Still the default helper of BaseHTMLView
class Bootstrap3HTMLFormHelperTest {

    private static String getFileField(String currentFile) {
        var params = new HFHParameters().setField("idFile").setBeanIdOrSid("1").setFieldLabel("File");
        if (currentFile != null)
            params.setCurrentFile(currentFile);
        // * Ignore the white space that the HTML generator adds around texts
        return new Bootstrap3HTMLFormHelper().getFileField(params).toString()
                .replaceAll(">\\s+", ">")
                .replaceAll("\\s+<", "<");
    }

    @Test
    void currentFilenameIsEscaped() {
        String html = getFileField("<img src=x onerror=alert(1)>.png");

        assertFalse(html.contains("<img"), html);
        assertTrue(html.contains(">&lt;img src=x onerror=alert(1)&gt;.png</span>"), html);
    }

    @Test
    void ordinaryFilename() {
        String html = getFileField("report 2026.pdf");
        assertTrue(html.contains(">report 2026.pdf</span>"), html);
    }

    @Test
    void noCurrentFile() {
        String html = getFileField(null);
        assertTrue(html.contains(">(no file)</span>"), html);
    }

}
