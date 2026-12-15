package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilesTest {

    @Test
    void extensions() {
        assertTrue(Files.hasExtension("report.pdf"));
        assertTrue(Files.hasExtension("archive.tar.gz"));
        assertTrue(Files.hasExtension("dir/report.pdf"));
        assertFalse(Files.hasExtension("report"));
        assertFalse(Files.hasExtension(".bashrc"));
        assertFalse(Files.hasExtension("report."));
        assertFalse(Files.hasExtension("dir.d/report"));
        assertFalse(Files.hasExtension("dir.d\\report"));
        assertTrue(Files.hasExtension(new File("/tmp/x.txt")));

        assertEquals("gz", Files.getExtension("archive.tar.gz"));
        assertEquals("PDF", Files.getExtension("REPORT.PDF"));
        assertThrows(IllegalArgumentException.class, () -> Files.getExtension(".bashrc"));

        assertEquals("archive.tar", Files.removeFileExtension("archive.tar.gz"));
        assertEquals(".bashrc", Files.removeFileExtension(".bashrc"));
        assertEquals("dir.d/report", Files.removeFileExtension("dir.d/report"));

        assertTrue(Files.isFileExtensionOK("REPORT.PDF", List.of("pdf", "doc")));
        assertFalse(Files.isFileExtensionOK("report.exe", List.of("pdf", "doc")));
        assertFalse(Files.isFileExtensionOK("report", List.of("pdf")));

        assertEquals("photo.jpg", Files.replaceExtension("photo.jpeg", ".jpeg", ".jpg"));
        assertThrows(IllegalArgumentException.class, () -> Files.replaceExtension("photo.png", ".jpeg", ".jpg"));
    }

    @Test
    void duplicatedFileNames() {
        assertEquals("report (1).pdf", Files.nameForDuplicatedFile("report.pdf"));
        assertEquals("report (2).pdf", Files.nameForDuplicatedFile("report (1).pdf"));
        assertEquals(".bashrc (1)", Files.nameForDuplicatedFile(".bashrc"));
        assertEquals("archive.tar (1).gz", Files.nameForDuplicatedFile("archive.tar.gz"));
    }

    @Test
    void contentDisposition() {
        assertEquals("a.pdf", Files.getFilenameFromContentDisposition("attachment; filename=\"a.pdf\""));
        assertEquals("a.pdf", Files.getFilenameFromContentDisposition("attachment; filename=a.pdf"));
        assertEquals("a.pdf", Files.getFilenameFromContentDisposition("attachment; filename=\"a.pdf\"; size=12"));
        assertEquals(
                "naïve file.txt",
                Files.getFilenameFromContentDisposition(
                        "attachment; filename=\"naive.txt\"; filename*=UTF-8''na%C3%AFve%20file.txt"));
        assertEquals("a+b.txt", Files.getFilenameFromContentDisposition("attachment; filename*=UTF-8''a+b.txt"));
        assertNull(Files.getFilenameFromContentDisposition("inline"));
    }

    @Test
    void safeFilenames() throws IOException {
        assertEquals("passwd", Files.getSafeFilename("../../etc/passwd"));
        assertEquals("evil.txt", Files.getSafeFilename("..\\..\\evil.txt"));
        assertEquals("file.txt", Files.getSafeFilename("/download/file.txt"));
        assertThrows(IOException.class, () -> Files.getSafeFilename(".."));
        assertThrows(IOException.class, () -> Files.getSafeFilename("dir/"));
        assertThrows(IOException.class, () -> Files.getSafeFilename(""));
    }

    @Test
    void writeAndCreate(@TempDir Path directory) throws IOException {
        var file = directory.resolve("text.txt").toFile();
        Files.write("héllo", file);
        assertEquals("héllo", java.nio.file.Files.readString(file.toPath()));
        Files.write("héllo", file, "ISO-8859-1");
        assertEquals(5, java.nio.file.Files.size(file.toPath()));

        Files.createEmptyFile(file);
        assertEquals(0, java.nio.file.Files.size(file.toPath()));

        var detail = Files.getSingleFile(directory);
        assertEquals("text.txt", detail.fileName());
        java.nio.file.Files.writeString(directory.resolve("other.txt"), "x");
        assertThrows(IllegalStateException.class, () -> Files.getSingleFile(directory));
    }

    @Test
    void resources() {
        assertTrue(Files.readResourceFile("version-beanmaker.properties").contains("version.major"));
        assertTrue(Files.readResourceFileToList("version-beanmaker.properties").size() > 1);
        assertThrows(IllegalArgumentException.class, () -> Files.readResourceFile("no-such-resource"));
    }

}
