package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MimeTypesTest {

    @Test
    void types() {
        assertEquals("application/pdf", MimeTypes.getType("report.pdf"));
        assertEquals("application/pdf", MimeTypes.getType("REPORT.PDF"));
        assertEquals("image/webp", MimeTypes.getType(new File("photo.webp")));
        assertEquals("image/svg+xml", MimeTypes.getType("drawing.svg"));
        assertEquals("application/octet-stream", MimeTypes.getType("noextension"));
        assertEquals("application/octet-stream", MimeTypes.getType("file.unknownext"));
    }

    @Test
    void customMap() {
        var map = MimeTypes.getTypeMapCopy();
        map.put("custom", "application/x-custom");
        assertEquals("application/x-custom", MimeTypes.getType("file.CUSTOM", map));
        assertEquals("application/octet-stream", MimeTypes.getType("file.custom"));
    }

}
