package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HTMLTextTest {

    @Test
    void escaping() {
        assertEquals("&lt;a href=&quot;x&quot;&gt;O&#039;Hara &amp; Co&#092;&lt;/a&gt;",
                HTMLText.escapeHTMLtext("<a href=\"x\">O'Hara & Co\\</a>"));
        assertEquals("&lt;b&gt;\"Tom\" &amp; 'Jerry'&lt;/b&gt;",
                HTMLText.escapeEssentialHTMLtext("<b>\"Tom\" & 'Jerry'</b>"));
        assertEquals("", HTMLText.escapeHTMLtext(""));
        assertEquals("cr&egrave;me &Agrave; &ccedil;a", HTMLText.escapeAccents("crème À ça"));
    }

    @Test
    void linefeed2br() {
        assertEquals("a<br/>b<br/>c", HTMLText.linefeed2br("a\nb\r\nc"));
        assertEquals("a<br/><br/>", HTMLText.linefeed2br("a\n\n"));
        assertEquals("abc", HTMLText.linefeed2br("abc"));
        assertEquals("", HTMLText.linefeed2br(""));
    }

}
