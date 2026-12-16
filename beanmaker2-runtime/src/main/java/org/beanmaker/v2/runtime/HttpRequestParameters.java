package org.beanmaker.v2.runtime;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import org.beanmaker.v2.util.Strings;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.OptionalLong;

/**
 * The parameters of an HTTP request, with the same access to normal and multipart requests, and access to the
 * uploaded files of multipart requests (through Apache Commons FileUpload).
 * <p>
 * The request is read when the object is created. A parameter has a single value or several values; a single value
 * is read with {@link #getValue(String)} and several with {@link #getValues(String)}.
 * <p>
 * In a multipart request, form fields with an empty value and file inputs without a file are ignored: they are
 * not recorded at all. In a normal request, empty values are recorded.
 */
public class HttpRequestParameters {

    /**
     * The default size above which uploaded files are written to the temporary directory of the servlet context instead
     * of being kept in memory: 10 KB. It is not a size limit.
     */
    public static final int DEFAULT_UPLOADED_FILE_SIZE_THRESHOLD =
            DiskFileItemFactory.DEFAULT_SIZE_THRESHOLD;  // * 10 KB: larger uploads are buffered to disk (not a size limit)

    private final Map<String, String> parameters = new HashMap<>();
    private final Map<String, List<String>> multiValueParameters = new HashMap<>();
    private final Map<String, FileItem> files = new HashMap<>();

    private final HttpServletRequest request;
    private final boolean multipartRequest;
    private final int uploadedFileSizeThreshold;

    /**
     * Reads the parameters of a request.
     * @param request the request.
     * @throws RuntimeException if a multipart request cannot be parsed.
     */
    public HttpRequestParameters(HttpServletRequest request) {
        this(request, DEFAULT_UPLOADED_FILE_SIZE_THRESHOLD);
    }

    /**
     * Reads the parameters of a request.
     * @param request the request.
     * @param uploadedFileSizeThreshold the size above which uploaded files are written to disk, in bytes.
     * @throws RuntimeException if a multipart request cannot be parsed.
     */
    public HttpRequestParameters(HttpServletRequest request, int uploadedFileSizeThreshold) {
        this.request = request;
        multipartRequest = ServletFileUpload.isMultipartContent(request);
        this.uploadedFileSizeThreshold = uploadedFileSizeThreshold;

        if (multipartRequest) {
            for (FileItem item: parseRequest(request)) {
                if (item.isFormField())
                    recordParameter(item);
                else
                    recordFile(item);
            }
        } else {
            for (var entry: request.getParameterMap().entrySet()) {
                String[] vals = entry.getValue();
                if (vals.length == 1)
                    parameters.put(entry.getKey(), vals[0]);
                else
                    multiValueParameters.put(entry.getKey(), Arrays.asList(vals));
            }
        }
    }

    private List<FileItem> parseRequest(HttpServletRequest request) {
        DiskFileItemFactory factory = new DiskFileItemFactory();

        File repository = (File) request.getServletContext().getAttribute("javax.servlet.context.tempdir");
        factory.setRepository(repository);
        factory.setSizeThreshold(uploadedFileSizeThreshold);

        ServletFileUpload upload = new ServletFileUpload(factory);

        List<FileItem> items;
        try {
            items = upload.parseRequest(request);
        } catch (FileUploadException fuex) {
            throw new RuntimeException(fuex);
        }

        return items;
    }

    private void recordParameter(FileItem item) {
        String value;
        try {
            value = item.getString("UTF-8");
        } catch (UnsupportedEncodingException ueex) {
            throw new RuntimeException(ueex);
        }
        if (Strings.isEmpty(value))
            return;

        String name  = item.getFieldName();

        if (multiValueParameters.containsKey(name)) {
            multiValueParameters.get(name).add(value);
            return;
        }

        if (parameters.containsKey(name)) {
            List<String> values = new ArrayList<String>();
            values.add(parameters.get(name));
            values.add(value);

            parameters.remove(name);
            multiValueParameters.put(name, values);

            return;
        }

        parameters.put(name, value);
    }

    private void recordFile(FileItem item) {
        if (Strings.isEmpty(item.getName()))
            return;

        files.put(item.getFieldName(), item);
    }

    /**
     * {@return true if the request is a multipart request}
     */
    public boolean isMultipartRequest() {
        return multipartRequest;
    }

    /**
     * Returns the request.
     * @return the request.
     * @throws IllegalArgumentException if the request is a multipart request, which has been consumed.
     */
    public HttpServletRequest getRequest() {
        if (multipartRequest)
            throw new IllegalArgumentException("Cannot return multipart request. Request is consumed when processed");

        return request;
    }

    /**
     * {@return the session of the request, created if needed}
     */
    public HttpSession getSession() {
        return request.getSession();
    }

    /**
     * Checks whether the request has a parameter.
     * @param name the name of the parameter.
     * @return true if the parameter has one or several values.
     */
    public boolean hasParameter(String name) {
        return parameters.containsKey(name) || multiValueParameters.containsKey(name);
    }

    /**
     * Returns the value of a single-value parameter.
     * @param name the name of the parameter.
     * @return the value, or null if the parameter is missing.
     * @throws IllegalArgumentException if the parameter has several values.
     */
    public String getValue(String name) {
        if (multiValueParameters.containsKey(name))
            throw new IllegalArgumentException(
                    "Attempted to access a multivalue parameter (" + name + ") as a single value");

        return parameters.get(name);
    }

    /**
     * Returns the values of a parameter.
     * @param name the name of the parameter.
     * @return the values, or null if the parameter is missing.
     */
    public List<String> getValues(String name) {
        if (parameters.containsKey(name))
            return Collections.singletonList(parameters.get(name));

        return multiValueParameters.get(name);
    }

    /**
     * {@return true if the request contains at least one uploaded file}
     */
    public boolean hasFiles() {
        return !files.isEmpty();
    }

    /**
     * Checks whether a file was uploaded with a file input.
     * @param parameterName the name of the file input.
     * @return true if a file was uploaded.
     */
    public boolean hasUploadedFile(String parameterName) {
        return files.containsKey(parameterName);
    }

    /**
     * Returns a file uploaded with a file input. Check first with {@link #hasUploadedFile(String)}: for an input
     * without
     * file, the returned object cannot be used.
     * @param parameterName the name of the file input.
     * @return the uploaded file.
     */
    public UploadedFile getUploadedFile(String parameterName) {
        return new UploadedFile(files.get(parameterName));
    }

    /**
     * {@return a description of the request and all its parameters and files, for debugging}
     */
    public String getDebugInfo() {
        StringBuilder buf = new StringBuilder();

        if (multipartRequest)
            buf.append("MULTIPART REQUEST\n-----------------\n\n");
        else
            buf.append("STANDARD REQUEST\n----------------\n\n");

        if (!parameters.isEmpty()) {
            buf.append("SINGLE VALUE PARAMETERS:\n\n");
            for (Map.Entry<String, String> entry: parameters.entrySet())
                buf.append(entry.getKey())
                        .append(" = ")
                        .append(entry.getValue())
                        .append("\n");
            buf.append("\n");
        }

        if (!multiValueParameters.isEmpty()) {
            buf.append("MULTI VALUE PARAMETERS:\n\n");
            for (Map.Entry<String, List<String>> entry: multiValueParameters.entrySet())
                buf.append(entry.getKey())
                        .append(" = ")
                        .append(String.join(", ", entry.getValue()))
                        .append("\n");
            buf.append("\n");
        }

        if (!files.isEmpty()) {
            buf.append("FILES:\n\n");
            for (Map.Entry<String, FileItem> entry: files.entrySet())
                buf.append(entry.getKey())
                        .append(" = ")
                        .append(entry.getValue().getName())
                        .append("\n");
            buf.append("\n");
        }

        return buf.toString();
    }

    /**
     * The name of a submitted form and the ID of its bean, from the hidden field {@code submitted<Form>}.
     * @param form the name of the form, or null if there is no such field.
     * @param id the ID of the bean; 0 for a new bean, if there is no such field, or if the bean is identified by a SID.
     */
    public record SubmittedFormAndId(String form, long id) { }

    /**
     * Finds the hidden field {@code submitted<Form>} of the request.
     * @return the name of the form and the ID of the bean.
     * @throws IllegalArgumentException if the request contains more than one such field.
     */
    public SubmittedFormAndId getSubmittedFormAndId() {
        String form = null;
        long id = 0;

        boolean foundFormName = false;

        for (String param: parameters.keySet())
            if (param.startsWith("submitted")) {
                if (foundFormName)
                    throw new IllegalArgumentException("More than one submittedXXX parameter in request");

                form = param.substring(9);
                id = Strings.getLongVal(parameters.get(param));
                foundFormName = true;
            }

        return new SubmittedFormAndId(form, id);
    }

    /**
     * Sets the value of a single-value parameter, for example to complete or correct a submitted form before it is
     * processed.
     * @param key the name of the parameter.
     * @param value the value.
     */
    public void setParameter(String key, String value) {
        parameters.put(key, value);
    }

    /**
     * Sets the values of a multi-value parameter.
     * @param key the name of the parameter.
     * @param values the values, copied.
     */
    public void setParameters(String key, List<String> values) {
        multiValueParameters.put(key, new ArrayList<>(values));
    }

    /**
     * Returns the value of a single-value parameter.
     * @param parameterName the name of the parameter.
     * @return the value, or an empty optional if the parameter is missing.
     * @throws IllegalArgumentException if the parameter has several values.
     */
    public Optional<String> getStringValue(String parameterName) {
        return Optional.ofNullable(getValue(parameterName));
    }

    /**
     * Returns the value of a single-value parameter as an int.
     * @param parameterName the name of the parameter.
     * @return the value, or an empty optional if the parameter is missing.
     * @throws IllegalArgumentException if the parameter has several values.
     * @throws NumberFormatException if the value is not an int.
     */
    public OptionalInt getIntValue(String parameterName) {
        String value = getValue(parameterName);
        if (value == null)
            return OptionalInt.empty();

        return OptionalInt.of(Integer.parseInt(value));
    }

    /**
     * Returns the value of a single-value parameter as a long.
     * @param parameterName the name of the parameter.
     * @return the value, or an empty optional if the parameter is missing.
     * @throws IllegalArgumentException if the parameter has several values.
     * @throws NumberFormatException if the value is not a long.
     */
    public OptionalLong getLongValue(String parameterName) {
        String value = getValue(parameterName);
        if (value == null)
            return OptionalLong.empty();

        return OptionalLong.of(Long.parseLong(value));
    }

    /**
     * A file uploaded with a multipart request.
     */
    public static class UploadedFile {
        private final FileItem fileItem;

        UploadedFile(FileItem fileItem) {
            this.fileItem = fileItem;
        }

        /**
         * {@return the name of the file, as sent by the browser}
         */
        public String getFilename() {
            return fileItem.getName();
        }

        /**
         * Writes the file.
         * @param file the destination.
         * @throws IOException if the file cannot be written.
         */
        public void writeFile(File file) throws IOException {
            try {
                fileItem.write(file);  // ! method signature actually contains throws Exception... >:-(
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        /**
         * Returns the content of the file.
         * @return a stream on the content of the file; the caller must close it.
         * @throws IOException if the content cannot be read.
         */
        public InputStream getInputStream() throws IOException {
            return fileItem.getInputStream();
        }
    }

    /**
     * Returns the single-value parameters whose name is a prefix followed by an ID, such as {@code price_12}.
     * @param parameterNamePrefix the prefix, including any separator.
     * @return the values, by ID; parameters whose name does not end with a strictly positive number are ignored.
     */
    public Map<Long, String> getPrefixedValues(String parameterNamePrefix) {
        var values = new HashMap<Long, String>();
        for (var entry: parameters.entrySet()) {
            if (entry.getKey().startsWith(parameterNamePrefix)) {
                long id = Strings.getLongVal(entry.getKey().substring(parameterNamePrefix.length()));
                if (id > 0)
                    values.put(id, entry.getValue());
            }
        }
        return values;
    }

}
