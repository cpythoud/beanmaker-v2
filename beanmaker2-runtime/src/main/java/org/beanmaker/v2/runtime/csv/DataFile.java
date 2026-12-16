package org.beanmaker.v2.runtime.csv;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.DuplicateHeaderMode;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * A CSV file to import, with its format and character set. Created with {@link Builder#create(File)}.
 * <p>
 * The default format is Excel CSV (comma-separated) with a header line, which must name every column without
 * duplicates; the default character set is UTF-8.
 */
public class DataFile {

    // ! CSVFormat is not immutable. For that reason, the format is duplicated in all Builder functions
    // ! and not just referenced.
    // * Default separator is the comma (,)
    private static final CSVFormat DEFAULT_FORMAT =
            CSVFormat.Builder.create(CSVFormat.EXCEL)
                    .setAllowMissingColumnNames(false)
                    .setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW)
                    .setHeader()
                    .build();

    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    /**
     * Builds a {@link DataFile}.
     */
    public static class Builder {
        private final File file;
        private CSVFormat csvFormat;
        private Charset charset;

        private  Builder(File file) {
            this.file = file;
        }

        /**
         * Starts building a data file.
         * @param file the file.
         * @return the builder.
         * @throws IllegalArgumentException if the file does not exist or is not a regular file.
         */
        public static Builder create(File file) {
            if (!file.exists())
                throw new IllegalArgumentException("File does not exist: " + file.getAbsolutePath());
            if (!file.isFile())
                throw new IllegalArgumentException("Not a regular file: " + file.getAbsolutePath());

            return new Builder(file);
        }

        /**
         * Starts building a data file.
         * @param path the path of the file.
         * @return the builder.
         * @throws IllegalArgumentException if the file does not exist or is not a regular file.
         */
        public static Builder create(Path path) {
            return create(path.toFile());
        }

        /**
         * Starts building a data file.
         * @param filename the name of the file.
         * @return the builder.
         * @throws IllegalArgumentException if the file does not exist or is not a regular file.
         */
        public static Builder create(String filename) {
            return create(Path.of(filename));
        }

        /**
         * Sets the CSV format, which replaces the default format. The format must read the header line, so that values
         * can be found by column name.
         * @param csvFormat the format.
         * @return this builder.
         */
        public Builder setFormat(CSVFormat csvFormat) {
            this.csvFormat = csvFormat;
            return this;
        }

        /**
         * Sets the delimiter of the format: the default format, or the format set before.
         * @param delimiter the delimiter, for example ";".
         * @return this builder.
         */
        public Builder setDelimiter(String delimiter) {
            CSVFormat.Builder formatBuilder;
            if (csvFormat == null)
                formatBuilder = CSVFormat.Builder.create(DEFAULT_FORMAT);
            else
                formatBuilder = CSVFormat.Builder.create(csvFormat);

            csvFormat = formatBuilder.setDelimiter(delimiter).build();
            return this;
        }

        /**
         * Sets the character set of the file.
         * @param charset the character set.
         * @return this builder.
         */
        public Builder setCharset(Charset charset) {
            this.charset = charset;
            return this;
        }

        /**
         * {@return the data file}
         */
        public DataFile build() {
            return new DataFile(
                    file,
                    csvFormat == null ? CSVFormat.Builder.create(DEFAULT_FORMAT).build() : csvFormat,
                    charset == null ? DEFAULT_CHARSET : charset
            );
        }
    }

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final File file;
    private final CSVFormat csvFormat;
    private final Charset charset;

    private DataFile(File file, CSVFormat csvFormat, Charset charset) {
        this.file = file;
        this.csvFormat = csvFormat;
        this.charset = charset;
    }

    /**
     * Reads all the records of the file.
     * @return the records.
     * @throws RuntimeException if the file cannot be read or parsed; the message gives the line number.
     */
    public DataEntries parseFile() {
        long lineNumber = 0;
        List<String> headers;
        var dataEntries = new ArrayList<DataEntry>();

        try (var parser = CSVParser.parse(file, charset, csvFormat)) {
            headers = new ArrayList<>(parser.getHeaderNames());
            logger.info("CSV parsed headers: {}", headers);
            logger.trace("Creating data entries");
            for (var record: parser) {
                lineNumber = parser.getCurrentLineNumber();
                logger.trace("Processing line: {}", lineNumber);
                var data = new HashMap<String, String>();
                for (String header: headers)
                    data.put(header, record.get(header));
                dataEntries.add(new DataEntry(lineNumber, data));
            }
        } catch (Throwable throwable) {
            logger.error("Exception at line number: {}", lineNumber, throwable);
            throw new RuntimeException("Exception at line number: " + lineNumber, throwable);
        }

        return new DataEntries(lineNumber, headers, dataEntries);
    }

    /**
     * {@return the file}
     */
    public File getFile() {
        return file;
    }

    /**
     * {@return a copy of the CSV format}
     */
    public CSVFormat getCsvFormat() {
        return CSVFormat.Builder.create(csvFormat).build();  // * because CSVFormat is mutable
    }

    /**
     * {@return the character set}
     */
    public Charset getCharset() {
        return charset;
    }

}
