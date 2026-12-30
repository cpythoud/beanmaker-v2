package org.beanmaker.v2.runtime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import javax.servlet.ReadListener;
import javax.servlet.ServletContext;
import javax.servlet.ServletInputStream;

import javax.servlet.http.HttpServletRequest;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import java.lang.reflect.Proxy;

import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("removal")  // * getSubmittedFormAndId() is tested until it is removed
class HttpRequestParametersTest {

    private static final String SID = "a1b2c3d4e5f6g7h8i9j0k1l2m";
    private static final String BOUNDARY = "test-boundary";

    private record Field(String name, String value) { }

    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void emptyAndBlankValuesAreKept(boolean multipart) {
        var parameters = parameters(multipart, new Field("empty", ""), new Field("blank", "  "), new Field("text", "é"));

        assertEquals(multipart, parameters.isMultipartRequest());
        assertTrue(parameters.hasParameter("empty"));
        assertEquals("", parameters.getValue("empty"));
        assertEquals("  ", parameters.getValue("blank"));
        assertEquals("é", parameters.getValue("text"));
        assertThrows(NumberFormatException.class, () -> parameters.getLongValue("empty"));
    }

    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void missingParameter(boolean multipart) {
        var parameters = parameters(multipart, new Field("text", "a"));

        assertFalse(parameters.hasParameter("missing"));
        assertNull(parameters.getValue("missing"));
        assertNull(parameters.getValues("missing"));
        assertTrue(parameters.getLongValue("missing").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void repeatedParameterKeepsEmptyValues(boolean multipart) {
        var parameters = parameters(multipart, new Field("x", "a"), new Field("x", ""), new Field("x", "b"));

        assertEquals(List.of("a", "", "b"), parameters.getValues("x"));
        assertThrows(IllegalArgumentException.class, () -> parameters.getValue("x"));
    }

    @Test
    void uploadedFile() throws IOException {
        var parameters = new HttpRequestParameters(multipartRequest(filePart("idFile", "test.txt", "content")));

        assertTrue(parameters.hasUploadedFile("idFile"));
        var file = parameters.getUploadedFile("idFile");
        assertEquals("test.txt", file.getFilename());
        try (var inputStream = file.getInputStream()) {
            assertEquals("content", new String(inputStream.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    void fileInputWithoutFileIsIgnored() {
        var parameters = new HttpRequestParameters(multipartRequest(filePart("idFile", "", "")));

        assertFalse(parameters.hasFiles());
        assertFalse(parameters.hasUploadedFile("idFile"));
        assertFalse(parameters.hasParameter("idFile"));
        assertThrows(IllegalArgumentException.class, () -> parameters.getUploadedFile("idFile"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "", "unknown" })
    void getUploadedFileRejectsInvalidNames(String name) {
        var parameters = new HttpRequestParameters(multipartRequest(filePart("idFile", "test.txt", "content")));

        assertThrows(IllegalArgumentException.class, () -> parameters.getUploadedFile(name));
    }

    @ParameterizedTest
    @ValueSource(longs = { 0, 42 })
    void submittedFormAndId(long id) {
        var field = new Field("submittedInvoice", Long.toString(id));

        assertEquals(
                new HttpRequestParameters.SubmittedFormAndId("Invoice", id),
                parameters(false, field).getSubmittedFormAndId());
    }

    @Test
    void noSubmittedForm() {
        var field = new Field("name", "a");

        assertEquals(
                new HttpRequestParameters.SubmittedFormAndId(null, 0),
                parameters(false, field).getSubmittedFormAndId());
    }

    @ParameterizedTest
    @ValueSource(strings = { SID, "" })
    void submittedFormWithoutNumericIdIsRejected(String value) {
        assertSubmittedFormRejected(new Field("submittedInvoice", value));
    }

    @Test
    void severalSubmittedFormsAreRejected() {
        assertSubmittedFormRejected(new Field("submittedInvoice", "1"), new Field("submittedClient", "2"));
    }

    private static void assertSubmittedFormRejected(Field... fields) {
        var parameters = parameters(false, fields);
        assertThrows(IllegalArgumentException.class, parameters::getSubmittedFormAndId);
    }

    private static HttpRequestParameters parameters(boolean multipart, Field... fields) {
        if (!multipart)
            return new HttpRequestParameters(normalRequest(fields));

        var parts = new ArrayList<String>();
        for (var field: fields)
            parts.add(part("name=\"" + field.name + "\"", field.value));
        return new HttpRequestParameters(multipartRequest(parts.toArray(String[]::new)));
    }

    private static String filePart(String name, String filename, String content) {
        return part("name=\"" + name + "\"; filename=\"" + filename + "\"\r\nContent-Type: text/plain", content);
    }

    private static String part(String disposition, String content) {
        return "--" + BOUNDARY + "\r\nContent-Disposition: form-data; " + disposition + "\r\n\r\n" + content + "\r\n";
    }

    private static HttpServletRequest normalRequest(Field... fields) {
        var values = new LinkedHashMap<String, List<String>>();
        for (var field: fields)
            values.computeIfAbsent(field.name, name -> new ArrayList<>()).add(field.value);

        var parameterMap = new LinkedHashMap<String, String[]>();
        values.forEach((name, list) -> parameterMap.put(name, list.toArray(String[]::new)));

        return request("application/x-www-form-urlencoded", parameterMap, new byte[0]);
    }

    private static HttpServletRequest multipartRequest(String... parts) {
        String body = String.join("", parts) + "--" + BOUNDARY + "--\r\n";
        return request(
                "multipart/form-data; boundary=" + BOUNDARY,
                Map.of(),
                body.getBytes(StandardCharsets.UTF_8));
    }

    private static HttpServletRequest request(String contentType, Map<String, String[]> parameterMap, byte[] body) {
        var servletContext = proxy(ServletContext.class, (name, argument) -> null);

        return proxy(HttpServletRequest.class, (name, argument) -> switch (name) {
            case "getMethod" -> "POST";
            case "getContentType" -> contentType;
            case "getContentLength" -> body.length;
            case "getCharacterEncoding" -> "UTF-8";
            case "getInputStream" -> inputStream(body);
            case "getServletContext" -> servletContext;
            case "getParameterMap" -> parameterMap;
            case "getHeader" -> null;
            default -> throw new UnsupportedOperationException(name);
        });
    }

    @FunctionalInterface
    private interface Answers {
        Object get(String methodName, Object firstArgument);
    }

    private static <T> T proxy(Class<T> type, Answers answers) {
        return type.cast(Proxy.newProxyInstance(
                HttpRequestParametersTest.class.getClassLoader(),
                new Class<?>[] { type },
                (proxy, method, arguments) ->
                        answers.get(method.getName(), arguments == null ? null : arguments[0])));
    }

    private static ServletInputStream inputStream(byte[] content) {
        var stream = new ByteArrayInputStream(content);
        return new ServletInputStream() {
            @Override
            public int read() {
                return stream.read();
            }

            @Override
            public boolean isFinished() {
                return stream.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) { }
        };
    }

}
