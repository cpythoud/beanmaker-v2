package org.beanmaker.v2.runtime.csv;

import org.beanmaker.v2.util.DecimalValue;
import org.beanmaker.v2.util.DecimalValueParser;
import org.beanmaker.v2.util.Strings;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

import java.util.Map;

/**
 * A record of a CSV file: its values by column name, and its line number for error messages.
 */
public class DataEntry {

    private final long lineNumber;
    private final Map<String, String> data;

    DataEntry(long lineNumber, Map<String, String> data) {
        this.lineNumber = lineNumber;
        this.data = data;
    }

    /**
     * {@return the line number of the record in the file}
     */
    public long getLineNumber() {
        return lineNumber;
    }

    /**
     * Returns the text of a column.
     * @param header the name of the column.
     * @return the text, or null if it is empty.
     * @throws IllegalArgumentException if the column does not exist.
     */
    public String getStringValue(String header) {
        String result = data.get(header);

        if (result == null)
            throw new IllegalArgumentException("No such column: " + header);

        if (Strings.isEmpty(result))
            return null;

        return result;
    }

    /**
     * Returns the ID of a bean in a column.
     * @param header the name of the column.
     * @return the ID, or 0 if the column does not exist.
     * @throws NumberFormatException if the value is not a number, including when it is empty.
     */
    public long getBeanId(String header) {
        String value = data.get(header);
        if (value == null)
            return 0L;

        return Long.parseLong(value);
    }

    /**
     * Returns the value of a column as a Long.
     * @param header the name of the column.
     * @return the value, or null if the column does not exist.
     * @throws IllegalArgumentException if the value is not a number, including when it is empty.
     */
    public Long getLongValue(String header) {
        String value = data.get(header);
        if (value == null)
            return null;

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Cannot convert value [" + value + "] to Long @line #" + lineNumber, e);
        }
    }

    /**
     * Returns the value of a column as a Boolean. The texts are compared to the mappings with their case.
     * @param header the name of the column.
     * @param booleanMappings the boolean values, by text.
     * @param lenientParsing true to read texts that are not in the mappings as false.
     * @return the value, or null if the text is empty.
     * @throws IllegalArgumentException if the column does not exist, or if the text is not in the mappings and the
     *         parsing is not lenient.
     */
    public Boolean getBooleanValue(String header, Map<String, Boolean> booleanMappings, boolean lenientParsing) {
        String value = getStringValue(header);
        if (value == null)
            return null;

        Boolean result = booleanMappings.get(value);
        if (result == null && !lenientParsing)
            throw new IllegalArgumentException("Cannot convert value [" + value + "] to Boolean @line #" + lineNumber);

        return result != null ? result : false;
    }

    /**
     * Returns the value of a column as an Integer.
     * @param header the name of the column.
     * @return the value, or null if the text is empty.
     * @throws IllegalArgumentException if the column does not exist or the value is not a number.
     */
    public Integer getIntegerValue(String header) {
        String value = getStringValue(header);
        if (value == null)
            return null;

        try {
            return Integer.parseInt(getStringValue(header));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Cannot convert value [" + value + "] to Integer @line #" + lineNumber, e);
        }
    }

    /**
     * Returns the value of a column as a decimal value.
     * @param header the name of the column.
     * @param parser parses the text.
     * @return the value, or null if the text is empty.
     * @throws IllegalArgumentException if the column does not exist or the value cannot be parsed.
     */
    public DecimalValue getDecimalValue(String header, DecimalValueParser parser) {
        String value = getStringValue(header);
        if (value == null)
            return null;

        try {
            return parser.parse(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Cannot convert value [" + value + "] to DecimalValue @line #" + lineNumber, e);
        }
    }

    // TODO: code other data types (numeric, bean reference, etc.)

    /**
     * Returns the value of a column as a date. Not implemented yet.
     * @param header the name of the column.
     * @return never returns.
     * @throws UnsupportedOperationException always.
     */
    public Date getDateValue(String header) {
        throw new UnsupportedOperationException("Parsing date values not implemented yet.");
    }

    /**
     * Returns the value of a column as a time. Not implemented yet.
     * @param header the name of the column.
     * @return never returns.
     * @throws UnsupportedOperationException always.
     */
    public Time getTimeValue(String header) {
        throw new UnsupportedOperationException("Parsing time values not implemented yet.");
    }

    /**
     * Returns the value of a column as a timestamp. Not implemented yet.
     * @param header the name of the column.
     * @return never returns.
     * @throws UnsupportedOperationException always.
     */
    public Timestamp getTimestampValue(String header) {
        throw new UnsupportedOperationException("Parsing timestamp values not implemented yet.");
    }

    /**
     * {@return the line number and the values of the record, for debugging}
     */
    @Override
    public String toString() {
        return "DataEntry{" +
                "lineNumber = " + lineNumber +
                ", data = " + dataToString() +
                '}';
    }

    private String dataToString() {
        if (data.isEmpty())
            return "[ ]";

        var content = new StringBuilder();
        content.append("[ ");
        for (var entry: data.entrySet())
            content.append("\"").append(entry.getKey()).append("\": \"").append(entry.getValue()).append("\", ");
        content.delete(content.length() - 2, content.length());
        content.append(" ]");

        return content.toString();
    }

}
