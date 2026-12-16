package org.beanmaker.v2.runtime.csv;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * The records of a parsed CSV file, in the order of the file.
 */
public class DataEntries implements Iterable<DataEntry> {

    private final long lineCount;
    private final List<String> headers;
    private final List<DataEntry> data;

    DataEntries(long lineCount, List<String> headers, List<DataEntry> data) {
        this.lineCount = lineCount;
        this.headers = headers;
        this.data = data;
    }

    /**
     * {@return the line number of the last record, which includes the header line; 0 if the file has no record}
     */
    public long getLineCount() {
        return lineCount;
    }

    /**
     * {@return the column names, in an unmodifiable list}
     */
    public List<String> getHeaders() {
        return Collections.unmodifiableList(headers);
    }

    /**
     * {@return the records, in an unmodifiable list}
     */
    public List<DataEntry> getData() {
        return Collections.unmodifiableList(data);
    }

    /**
     * {@return an iterator over the records}
     */
    @Override
    public Iterator<DataEntry> iterator() {
        return data.iterator();
    }

}
