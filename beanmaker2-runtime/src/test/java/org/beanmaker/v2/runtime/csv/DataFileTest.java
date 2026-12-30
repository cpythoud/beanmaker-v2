package org.beanmaker.v2.runtime.csv;

import org.apache.commons.csv.CSVFormat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataFileTest {

    @TempDir
    private Path directory;

    private Path createFile(String... lines) throws IOException {
        return Files.write(directory.resolve("data.csv"), List.of(lines));
    }

    private static void assertRecord(DataFile dataFile, String code, String name) {
        var entries = dataFile.parseFile();
        assertEquals(List.of("code", "name"), entries.getHeaders());
        assertEquals(1, entries.getData().size());
        assertEquals(code, entries.getData().get(0).getStringValue("code"));
        assertEquals(name, entries.getData().get(0).getStringValue("name"));
    }

    @Test
    void defaultFormatIsCommaSeparatedUtf8WithHeader() throws IOException {
        var dataFile = DataFile.Builder.create(createFile("code,name", "A,Épinard")).build();
        assertEquals(",", dataFile.getCsvFormat().getDelimiterString());
        assertEquals(StandardCharsets.UTF_8, dataFile.getCharset());
        assertRecord(dataFile, "A", "Épinard");
    }

    @Test
    void defaultFormatRejectsDuplicateColumnNames() throws IOException {
        var dataFile = DataFile.Builder.create(createFile("code,code", "A,B")).build();
        assertThrows(RuntimeException.class, dataFile::parseFile);
    }

    @Test
    void settingTheDelimiterDoesNotChangeTheDefaultFormat() throws IOException {
        assertRecord(DataFile.Builder.create(createFile("code;name", "A;x,y")).setDelimiter(";").build(), "A", "x,y");
        assertRecord(DataFile.Builder.create(createFile("code,name", "A,x;y")).build(), "A", "x;y");
    }

    @Test
    void settingTheDelimiterKeepsTheOtherSettingsOfTheFormat() throws IOException {
        var format = CSVFormat.EXCEL.builder().setHeader().setTrim(true).get();
        assertFalse(CSVFormat.EXCEL.getTrim());

        var dataFile = DataFile.Builder.create(createFile("code;name", " A ; x "))
                .setFormat(format)
                .setDelimiter(";")
                .build();
        assertTrue(dataFile.getCsvFormat().getTrim());
        assertRecord(dataFile, "A", "x");
        assertEquals(",", format.getDelimiterString());
    }

}
