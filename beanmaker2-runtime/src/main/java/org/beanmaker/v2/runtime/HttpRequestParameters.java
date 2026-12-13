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

public class HttpRequestParameters {

    public static final int DEFAULT_UPLOADED_FILE_SIZE_THRESHOLD =
            DiskFileItemFactory.DEFAULT_SIZE_THRESHOLD;  // * 10 KB: larger uploads are buffered to disk (not a size limit)

    private final Map<String, String> parameters = new HashMap<>();
    private final Map<String, List<String>> multiValueParameters = new HashMap<>();
    private final Map<String, FileItem> files = new HashMap<>();

    private final HttpServletRequest request;
    private final boolean multipartRequest;
    private final int uploadedFileSizeThreshold;

    public HttpRequestParameters(HttpServletRequest request) {
        this(request, DEFAULT_UPLOADED_FILE_SIZE_THRESHOLD);
    }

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

    public boolean isMultipartRequest() {
        return multipartRequest;
    }

    public HttpServletRequest getRequest() {
        if (multipartRequest)
            throw new IllegalArgumentException("Cannot return multipart request. Request is consumed when processed");

        return request;
    }

    public HttpSession getSession() {
        return request.getSession();
    }

    public boolean hasParameter(String name) {
        return parameters.containsKey(name) || multiValueParameters.containsKey(name);
    }

    public String getValue(String name) {
        if (multiValueParameters.containsKey(name))
            throw new IllegalArgumentException(
                    "Attempted to access a multivalue parameter (" + name + ") as a single value");

        return parameters.get(name);
    }

    public List<String> getValues(String name) {
        if (parameters.containsKey(name))
            return Collections.singletonList(parameters.get(name));

        return multiValueParameters.get(name);
    }

    public boolean hasFiles() {
        return !files.isEmpty();
    }

    public boolean hasUploadedFile(String parameterName) {
        return files.containsKey(parameterName);
    }

    public UploadedFile getUploadedFile(String parameterName) {
        return new UploadedFile(files.get(parameterName));
    }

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
                        .append(Strings.concatWithSeparator(", ", entry.getValue()))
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

    public record SubmittedFormAndId(String form, long id) { }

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

    public void setParameter(String key, String value) {
        parameters.put(key, value);
    }

    public void setParameters(String key, List<String> values) {
        multiValueParameters.put(key, new ArrayList<>(values));
    }

    public Optional<String> getStringValue(String parameterName) {
        return Optional.ofNullable(getValue(parameterName));
    }

    public OptionalInt getIntValue(String parameterName) {
        String value = getValue(parameterName);
        if (value == null)
            return OptionalInt.empty();

        return OptionalInt.of(Integer.parseInt(value));
    }

    public OptionalLong getLongValue(String parameterName) {
        String value = getValue(parameterName);
        if (value == null)
            return OptionalLong.empty();

        return OptionalLong.of(Long.parseLong(value));
    }

    public static class UploadedFile {
        private final FileItem fileItem;

        UploadedFile(FileItem fileItem) {
            this.fileItem = fileItem;
        }

        public String getFilename() {
            return fileItem.getName();
        }

        public void writeFile(File file) throws IOException {
            try {
                fileItem.write(file);  // ! method signature actually contains throws Exception... >:-(
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        public InputStream getInputStream() throws IOException {
            return fileItem.getInputStream();
        }
    }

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
