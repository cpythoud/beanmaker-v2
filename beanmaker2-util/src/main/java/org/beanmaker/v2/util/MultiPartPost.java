package org.beanmaker.v2.util;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLConnection;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import java.nio.file.Files;

/**
 * Sends an HTTP POST request with a {@code multipart/form-data} body, such as a form with file uploads.
 * <p>
 * Usage: create the MultiPartPost (the connection is opened at once), add the form parameters and files in
 * order, call {@link #sendRequest()} to finish the body and get the response code, then {@link #close()}
 * (try-with-resources). Names and values are not escaped: they must not contain double quotes or line breaks.
 * <p>
 * For new code, consider {@link java.net.http.HttpClient}.
 */
public final class MultiPartPost implements Closeable {

    private static final String CRLF = "\r\n"; // * line separator required by multipart/form-data
    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    private final URLConnection connection;
    private final String boundary;
    private final Charset charset;
    private final OutputStream output;
    private final OutputStreamWriter outputStreamWriter;
    private final PrintWriter writer;

    /**
     * Opens a connection to a URL, using UTF-8 for text and a boundary based on the current time.
     * @param url the HTTP(S) URL to post to.
     * @throws IOException if the connection cannot be opened.
     */
    public MultiPartPost(String url) throws IOException {
        this(url, DEFAULT_CHARSET, getDefaultBoundary());
    }

    /**
     * @return a boundary made of the current time in hexadecimal.
     */
    public static String getDefaultBoundary() {
        return Long.toHexString(System.currentTimeMillis());
    }

    /**
     * Opens a connection to a URL.
     * @param url the HTTP(S) URL to post to.
     * @param charset used to encode text parameters and text files.
     * @throws IOException if the connection cannot be opened.
     */
    public MultiPartPost(String url, Charset charset) throws IOException {
        this(url, charset, getDefaultBoundary());
    }

    /**
     * Opens a connection to a URL, using UTF-8 for text.
     * @param url the HTTP(S) URL to post to.
     * @param boundary separating the parts; must not appear in the content.
     * @throws IOException if the connection cannot be opened.
     */
    public MultiPartPost(String url, String boundary) throws IOException {
        this(url, DEFAULT_CHARSET, boundary);
    }

    /**
     * Opens a connection to a URL.
     * @param url the HTTP(S) URL to post to.
     * @param charset used to encode text parameters and text files.
     * @param boundary separating the parts; must not appear in the content.
     * @throws IOException if the connection cannot be opened.
     */
    public MultiPartPost(String url, Charset charset, String boundary) throws IOException {
        this(url, charset, boundary, null);
    }

    /**
     * Opens a connection to a URL.
     * @param url the HTTP(S) URL to post to.
     * @param charset used to encode text parameters and text files.
     * @param boundary separating the parts; must not appear in the content.
     * @param cookie value of the Cookie header to send, or {@code null} for none.
     * @throws IOException if the connection cannot be opened.
     */
    public MultiPartPost(String url, Charset charset, String boundary, String cookie) throws IOException {
        connection = URI.create(url).toURL().openConnection();
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        if (cookie != null)
            connection.setRequestProperty("Cookie", cookie);

        this.charset = charset;
        this.boundary = boundary;

        output = connection.getOutputStream();
        outputStreamWriter = new OutputStreamWriter(output, charset);
        writer = new PrintWriter(outputStreamWriter, true);
    }

    /**
     * Adds a text parameter.
     * @param name of the parameter.
     * @param value of the parameter.
     */
    public void addFormParameter(String name, String value) {
        writer.append("--").append(boundary).append(CRLF);
        writer.append("Content-Disposition: form-data; name=\"").append(name).append("\"").append(CRLF);
        writer.append("Content-Type: text/plain; charset=").append(charset.name()).append(CRLF);
        writer.append(CRLF).append(value).append(CRLF);
    }

    /**
     * Adds a text parameter, whose value is obtained with {@code toString()}.
     * @param name of the parameter.
     * @param value of the parameter.
     */
    public void addFormParameter(String name, Object value) {
        addFormParameter(name, value.toString());
    }

    /**
     * Adds a numeric parameter.
     * @param name of the parameter.
     * @param value of the parameter.
     */
    public void addFormParameter(String name, long value) {
        addFormParameter(name, Long.toString(value));
    }

    /**
     * Adds a text file, sent as {@code text/plain}. The file must be encoded in the charset of this
     * MultiPartPost.
     * @param parameterName name of the parameter.
     * @param textFile file to send.
     * @throws IOException if the file cannot be read or sent.
     */
    public void addTextFile(String parameterName, File textFile) throws IOException {
        writer.append("--").append(boundary).append(CRLF);
        writer.append("Content-Disposition: form-data; name=\"").append(parameterName)
                .append("\"; filename=\"").append(textFile.getName()).append("\"").append(CRLF);
        writer.append("Content-Type: text/plain; charset=").append(charset.name()).append(CRLF);
        writer.append(CRLF).flush();
        Files.copy(textFile.toPath(), output);
        output.flush(); // ! Important before continuing with writer !
        writer.append(CRLF).flush();
    }

    /**
     * Adds a binary file, with a content type determined from its extension by {@link MimeTypes}.
     * @param parameterName name of the parameter.
     * @param binaryFile file to send.
     * @throws IOException if the file cannot be read or sent.
     */
    public void addBinaryFile(String parameterName, File binaryFile) throws IOException {
        writer.append("--").append(boundary).append(CRLF);
        writer.append("Content-Disposition: form-data; name=\"").append(parameterName)
                .append("\"; filename=\"").append(binaryFile.getName()).append("\"").append(CRLF);
        writer.append("Content-Type: ").append(MimeTypes.getType(binaryFile)).append(CRLF);
        writer.append("Content-Transfer-Encoding: binary").append(CRLF);
        writer.append(CRLF).flush();
        Files.copy(binaryFile.toPath(), output);
        output.flush(); // ! Important before continuing with writer !
        writer.append(CRLF).flush();
    }

    /**
     * Ends the body and sends the request.
     * @return the HTTP response code.
     * @throws IOException if the request fails.
     */
    public int sendRequest() throws IOException {
        // * End multipart/form-data *
        writer.append("--").append(boundary).append("--").append(CRLF).flush();

        return ((HttpURLConnection) connection).getResponseCode();
    }

    @Override
    public void close() throws IOException {
        writer.close();
        outputStreamWriter.close();
        output.close();
    }

}
