package org.beanmaker.v2.runtime;

import org.beanmaker.v2.util.MimeTypes;
import org.beanmaker.v2.util.Strings;

import org.json.JSONArray;
import org.json.JSONObject;

import javax.servlet.ServletException;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The base class of Beanmaker servlets: treats GET and POST requests identically (both call
 * {@link #processRequest(HttpServletRequest, HttpServletResponse)}), and provides helpers to read request
 * parameters, build JSON responses, process forms, change item orders and send files.
 * <p>
 * JSON responses always contain a {@code status} member: {@code "ok"}, {@code "errors"} or {@code "no session"}.
 * @see OperationsBaseServlet
 */
public abstract class BeanMakerBaseServlet extends HttpServlet {

    private static final List<String> BOOLEAN_TRUE_VALUES = List.of("true", "yes", "on");
    private static final List<String> BOOLEAN_FALSE_VALUES = List.of("false", "no", "off");

    /**
     * The operations of the Beanmaker client-server protocol, selected by the request parameter
     * {@code beanmaker_operation}.
     * @see OperationsBaseServlet#processRequest(HttpServletRequest, HttpServletResponse)
     */
    public enum Operation {
        /**
         * {@code get}: returns the HTML form of a bean.
         */
        GET_FORM(1, "get"),
        /**
         * {@code submit}: processes a submitted form and returns a JSON status.
         */
        SUBMIT_FORM(2, "submit"),
        /**
         * {@code delete}: deletes a bean and returns a JSON status.
         */
        DELETE_BEAN(3, "delete"),
        /**
         * {@code order}: moves a bean in its item order and returns a JSON status.
         */
        CHANGE_ORDER(4, "order"),
        /**
         * {@code display_table}: returns the summary and the HTML code of a table.
         */
        DISPLAY_TABLE(5,"display_table"),
        /**
         * {@code buttons}: returns the buttons of a form, when they are displayed outside the form.
         */
        GET_FORM_BUTTONS(6, "buttons"),
        /**
         * {@code new_version}: creates a new version of a versioned bean and returns a JSON status.
         */
        NEW_VERSION(7, "new_version");

        private final int index;
        private final String paramValue;

        Operation(int index, String paramValue) {
            this.index = index;
            this.paramValue = paramValue;
        }

        /**
         * {@return the number of the operation, from 1}
         */
        public int getIndex() {
            return index;
        }

        private static final Map<String, Operation> OPERATION_MAP = initOperationMap();

        private static Map<String, Operation> initOperationMap() {
            Map<String, Operation> map = new LinkedHashMap<>();
            for (Operation operation: values())
                map.put(operation.paramValue, operation);
            return map;
        }

        /**
         * Reads the operation of a request, from its parameter {@code beanmaker_operation}.
         * @param requestParameters the parameters of the request.
         * @return the operation.
         * @throws ServletException if the parameter is missing or its value is unknown.
         */
        public static Operation from(HttpRequestParameters requestParameters) throws ServletException {
            String paramValue = requestParameters.getValue("beanmaker_operation");
            if (paramValue == null)
                throw new ServletException("Missing beanmaker_operation parameter");

            Operation operation = OPERATION_MAP.get(paramValue);
            if (operation == null)
                throw new ServletException("Unknown operation: " + paramValue);

            return operation;
        }
    }

    /**
     * Processes a GET request like a POST request.
     * @param request the request.
     * @param response the response.
     * @throws ServletException if the request cannot be processed.
     * @throws IOException if the response cannot be written.
     */
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    /**
     * Processes a POST request with {@link #processRequest(HttpServletRequest, HttpServletResponse)}.
     * @param request the request.
     * @param response the response.
     * @throws ServletException if the request cannot be processed.
     * @throws IOException if the response cannot be written.
     */
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Processes a request, GET or POST.
     * @param request the request.
     * @param response the response.
     * @throws ServletException if the request cannot be processed.
     * @throws IOException if the response cannot be written.
     */
    abstract protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException;

    /**
     * {@return the path, on disk, of the root of the web application}
     */
    protected String getRootPath() {
        return getServletContext().getRealPath("/");
    }

    /**
     * Converts error messages into a JSON object {@code {"ok": false, "errors": [...]}}. Note that this object has no
     * {@code status} member, unlike the other responses.
     * @param errorMessages the error messages.
     * @return the JSON object, as a string.
     */
    protected String getErrorsInJson(List<ErrorMessage> errorMessages) {
        var jsonObject = new JSONObject().put("ok", false);

        var jsonArray = new JSONArray();
        for (var errorMessage: errorMessages)
            jsonArray.put(errorMessage.toJsonObject());

        jsonObject.put("errors", jsonArray);
        return jsonObject.toString();
    }

    /**
     * Reads the ID or SID of a bean from a request parameter.
     * @param requestParameters the parameters of the request.
     * @param parameterName the name of the parameter.
     * @return the ID or SID, or null if the parameter is missing.
     */
    protected String getBeanIdOrSid(HttpRequestParameters requestParameters, String parameterName) {
        return requestParameters.getValue(parameterName);
    }

    /**
     * Reads the ID or SID of a bean from a request parameter.
     * @param request the request.
     * @param parameterName the name of the parameter.
     * @return the ID or SID.
     * @throws NullPointerException if the parameter is missing.
     */
    protected String getBeanIdOrSid(HttpServletRequest request, String parameterName) {
        return Objects.requireNonNull(request.getParameter(parameterName), "Missing ID or SID");
    }

    /**
     * Reads the ID of a bean from a request parameter.
     * @param request the request.
     * @param parameterName the name of the parameter.
     * @return the ID, or 0 if the parameter is missing or is not a number.
     */
    protected long getBeanId(HttpServletRequest request, String parameterName) {
        return Strings.getLongVal(request.getParameter(parameterName));
    }

    /**
     * Creates a JSON object that only contains a status.
     * @param status the status.
     * @return {@code {"status": status}}, as a string.
     */
    protected String getJsonSimpleStatus(String status) {
        return getJsonStatusObject(status).toString();
    }

    /**
     * Creates a JSON object with a status, to which other members can be added.
     * @param status the status.
     * @return the JSON object.
     */
    protected JSONObject getJsonStatusObject(String status) {
        return new JSONObject().put("status", status);
    }

    /**
     * {@return the JSON object {"status": "ok"}, as a string}
     */
    protected String getJsonOk() {
        return getJsonSimpleStatus("ok");
    }

    /**
     * {@return the JSON object {"status": "no session"}, as a string, sent when the session has expired}
     */
    protected String getJsonNoSession() {
        return getJsonSimpleStatus("no session");
    }

    /**
     * {@return the start of a JSON error response}
     * @deprecated Use {@link #getJsonStatusObject(String)}, which builds valid JSON.
     */
    @Deprecated
    protected String getStartJsonErrors() {
        return "{ \"status\": \"errors\", ";
    }

    /**
     * {@return the start of a JSON "ok" response}
     * @deprecated Use {@link #getJsonStatusObject(String)}, which builds valid JSON.
     */
    @Deprecated
    protected String getStartJsonOk() {
        return "{ \"status\": \"ok\", ";
    }

    /**
     * The name of a submitted form and the ID of its bean.
     * @param name the name of the form, or null if there is none.
     * @param id the ID of the bean; 0 for a new bean or if there is no form.
     * @deprecated See {@link #getSubmittedFormAndId(HttpServletRequest)}. Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected record NameIDPair(String name, long id) { }

    /**
     * Finds the hidden field {@code submitted<Form>} of a request. Does not support beans identified by a SID.
     * @param request the request.
     * @return the name of the form and the ID of its bean.
     * @throws ServletException if the request contains more than one such field, or if its value is not a number (for
     *                          example a SID).
     * @deprecated Use {@link #getBeanIdOrSid(HttpServletRequest, String)}, which supports SIDs, with the name of the
     *             field. Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected NameIDPair getSubmittedFormAndId(HttpServletRequest request) throws ServletException {
        String form = null;
        long id = 0;

        int count = 0;
        Enumeration<String> params = request.getParameterNames();
        while (params.hasMoreElements()) {
            String param = params.nextElement();
            if (param.startsWith("submitted")) {
                ++count;
                form = param.substring(9);
                // ! A SID must not be converted to 0, which means "new bean": the submitted bean would be duplicated.
                id = getExpectedLongParameter(request, param);
            }
        }

        if (count > 1)
            throw new ServletException("More than one submittedXXX parameter.");

        return new NameIDPair(form, id);
    }

    /**
     * Processes a submitted form: copies the submitted values into the view, validates them and saves them.
     * @param request the request.
     * @param htmlView the view of the bean.
     * @return {@code {"status": "ok"}}, or {@code {"status": "errors", "errors": [...]}} if the data is not valid.
     * @see OperationsBaseServlet#processBean(HttpRequestParameters, DbBeanHTMLViewInterface)
     */
    protected String processBean(HttpServletRequest request, DbBeanHTMLViewInterface htmlView) {
        htmlView.setAllFields(request);

        if (htmlView.isDataOK()) {
            htmlView.updateDB();
            return getJsonOk();
        }

        return getJsonStatusObject("errors")
                .put("errors", ErrorMessage.toJsonArray(htmlView.getErrorMessages()))
                .toString();
    }

    /**
     * The name of a bean and its ID, read from a request.
     * @param beanName the name of the bean.
     * @param id the ID of the bean.
     */
    protected record BeanIDPair(String beanName, long id) { }

    /**
     * Reads the name of a bean and its ID from the request parameters {@code bean} and {@code id}.
     * @param request the request.
     * @return the name and the ID.
     * @throws ServletException if a parameter is missing, or if the ID is 0 or not a number.
     */
    protected BeanIDPair getBeanAndId(HttpServletRequest request) throws ServletException {
        String beanName = getBeanName(request);

        long id = getBeanId(request, "id");
        if (id == 0)
            throw new ServletException("Missing id parameter or id == 0");

        return new BeanIDPair(beanName, id);
    }

    /**
     * The name of a bean and its code, read from a request.
     * @param beanName the name of the bean.
     * @param code the code of the bean.
     */
    protected record BeanCodePair(String beanName, String code) { }

    /**
     * Reads the name of a bean and its code from the request parameters {@code bean} and {@code id}.
     * @param request the request.
     * @return the name and the code.
     * @throws ServletException if a parameter is missing.
     */
    protected BeanCodePair getBeanAndCode(HttpServletRequest request) throws ServletException {
        String beanName = getBeanName(request);

        String code = request.getParameter("id");
        if (code == null)
            throw new ServletException("Missing id parameter");

        return new BeanCodePair(beanName, code);
    }

    private String getBeanName(HttpServletRequest request) throws ServletException {
        String beanName = request.getParameter("bean");
        if (beanName == null)
            throw new ServletException("Missing bean parameter.");

        return beanName;
    }

    /**
     * Deletes a bean.
     * @param bean the editor of the bean.
     * @return {@code {"status": "ok"}}.
     * @throws IllegalStateException if the bean cannot be deleted (see {@link DbBeanEditor#delete()}).
     */
    protected String deleteBean(DbBeanEditor bean) {
        bean.delete();
        return getJsonOk();
    }

    /**
     * Sets the response headers that prevent the browser from caching the response.
     * @param response the response.
     */
    protected void disableCaching(HttpServletResponse response) {
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    /**
     * Reads the request parameter {@code direction} as a number, for {@link #singleStepItemOrderChangeFor}.
     * @param request the request.
     * @return the direction, 0 if it is not a number.
     * @throws ServletException if the parameter is missing.
     * @deprecated Use {@link #getChangeOrderDirection(HttpRequestParameters)}. Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected int getItemOrderDirectionChangeParameter(HttpServletRequest request) throws ServletException {
        String direction = request.getParameter("direction");

        if (direction == null)
            throw new ServletException("Missing direction parameter");

        return Strings.getIntVal(direction);
    }

    /**
     * Moves a bean one position up if direction is positive, one position down if it is negative.
     * @param beanEditor the editor of the bean.
     * @param direction the direction, not 0.
     * @return {@code {"status": "ok"}}.
     * @throws IllegalArgumentException if direction is 0.
     * @deprecated Use {@link #changeOrder(DbBeanEditorWithItemOrder, ChangeOrderDirection, BasicItemOrderOperations)}
     *             with AFTER or BEFORE. Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    protected String singleStepItemOrderChangeFor(DbBeanEditorWithItemOrder beanEditor, int direction) {
        if (direction == 0)
            throw new IllegalArgumentException(
                    "Illegal direction parameter value: must be a non zero positive or negative integer.");

        if (direction > 0)
            beanEditor.itemOrderMoveUp();
        else
            beanEditor.itemOrderMoveDown();

        return getJsonOk();
    }

    /**
     * Returns the HTML code of an empty error message container with the CSS class {@code error-message-container}.
     * @param idContainer the HTML ID of the container, not escaped.
     * @return the HTML code.
     */
    protected String getErrorMessageContainerHtml(String idContainer) {
        return getErrorMessageContainerHtml(idContainer, "error-message-container");
    }

    /**
     * Returns the HTML code of an empty error message container.
     * @param idContainer the HTML ID of the container, not escaped.
     * @param cssClass the CSS class of the container, not escaped.
     * @return the HTML code.
     */
    protected String getErrorMessageContainerHtml(String idContainer, String cssClass) {
        return "<div id='" + idContainer + "' class='" + cssClass + "'></div>";
    }

    /**
     * Reads the request parameter {@code direction}: up, down, after or before, in any case.
     * @param requestParameters the parameters of the request.
     * @return the direction.
     * @throws ServletException if the parameter is missing.
     * @throws IllegalArgumentException if the value is not a direction.
     */
    protected ChangeOrderDirection getChangeOrderDirection(HttpRequestParameters requestParameters) throws ServletException {
        return getChangeOrderDirection(requestParameters, "direction");
    }

    /**
     * Reads a direction from a request parameter: up, down, after or before, in any case.
     * @param requestParameters the parameters of the request.
     * @param parameterName the name of the parameter.
     * @return the direction.
     * @throws ServletException if the parameter is missing.
     * @throws IllegalArgumentException if the value is not a direction.
     */
    protected ChangeOrderDirection getChangeOrderDirection(
            HttpRequestParameters requestParameters,
            String parameterName
    ) throws ServletException
    {
        String direction = requestParameters.getValue(parameterName);
        if (direction == null)
            throw new ServletException("Missing direction parameter");

        return ChangeOrderDirection.valueOf(direction.toUpperCase());
    }

    /**
     * Moves a bean in its item order.
     * @param bean the editor of the bean.
     * @param direction the move.
     * @param companion the bean next to which it is moved, for AFTER and BEFORE; can be null for UP and DOWN.
     * @return {@code {"status": "ok"}}.
     */
    @SuppressWarnings("removal")  // * UP and DOWN are still supported until they are removed
    protected String changeOrder(
            DbBeanEditorWithItemOrder bean,
            ChangeOrderDirection direction,
            BasicItemOrderOperations companion)
    {
        switch (direction) {
            case UP -> bean.itemOrderMoveUp();
            case DOWN -> bean.itemOrderMoveDown();
            case AFTER -> bean.itemOrderMoveAfter(companion);
            case BEFORE -> bean.itemOrderMoveBefore(companion);
            default -> throw new AssertionError("New/unchecked Direction ?");
        }

        return getJsonOk();
    }

    /**
     * @deprecated Local orderings of tables are no longer supported and will be removed in a future version.
     */
    @Deprecated(since = "2.5")
    @SuppressWarnings("removal")
    protected void changeLocalOrder(
            long itemOrder,
            ChangeOrderDirection direction,
            long companionItemOrder,
            TableLocalOrderContext context,
            String orderingTable)
    {
        switch (direction) {
            case UP -> TableLocalOrderUtil.itemOrderMoveUp(itemOrder, context, orderingTable);
            case DOWN -> TableLocalOrderUtil.itemOrderMoveDown(itemOrder, context, orderingTable);
            case AFTER -> TableLocalOrderUtil.itemOrderMoveAfter(itemOrder, companionItemOrder, context, orderingTable);
            case BEFORE -> TableLocalOrderUtil.itemOrderMoveBefore(itemOrder, companionItemOrder, context, orderingTable);
            default -> throw new AssertionError("New/unchecked Direction ?");
        }
    }

    /**
     * Sends a file to the browser as an attachment, with its original name.
     * @param dbBeanFile the file.
     * @param response the response.
     * @throws IOException if the file cannot be read or sent.
     */
    protected void writeFileToServletOutputStream(
            DbBeanFile dbBeanFile,
            HttpServletResponse response
    ) throws IOException
    {
        writeFileToServletOutputStream(dbBeanFile.getFile(), dbBeanFile.getFilename(), response);
    }

    /**
     * Sends a file to the browser as an attachment.
     * @param file the file.
     * @param response the response.
     * @throws IOException if the file cannot be read or sent.
     */
    protected void writeFileToServletOutputStream(File file, HttpServletResponse response) throws IOException {
        writeFileToServletOutputStream(file, file.getName(), response);
    }

    /**
     * Sends a file to the browser as an attachment: sets its MIME type (from the filename), its length and the
     * {@code Content-Disposition} header, then writes it and closes the output stream.
     * @param file the file.
     * @param filename the name of the file proposed to the user, inserted in the header without escaping.
     * @param response the response.
     * @throws IOException if the file cannot be read or sent.
     */
    protected void writeFileToServletOutputStream(
            File file,
            String filename,
            HttpServletResponse response
    ) throws IOException
    {
        response.setContentType(MimeTypes.getType(filename));
        response.setContentLength((int) file.length());
        response.setHeader(
                "Content-Disposition",
                String.format("attachment; filename=\"%s\"", filename));

        FileInputStream inputStream = new FileInputStream(file);
        OutputStream outputStream = response.getOutputStream();

        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = inputStream.read(buffer)) != -1)
            outputStream.write(buffer, 0, bytesRead);

        inputStream.close();
        outputStream.close();
    }

    /**
     * Loads a bean, whose ID is a request parameter, into an editor.
     * @param newBean the editor.
     * @param request the request.
     * @param idParameterName the name of the parameter.
     * @param <B> the type of the editor.
     * @return the editor.
     * @throws ServletException if the parameter is missing, 0 or not a number.
     */
    protected <B extends DbBeanEditor> B getBean(
            B newBean,
            HttpServletRequest request,
            String idParameterName
    ) throws ServletException
    {
        String idStr = request.getParameter(idParameterName);
        if (idStr == null)
            throw new ServletException("Missing parameter: " + idParameterName);
        long id = Strings.getLongVal(idStr);
        if (id == 0)
            throw new ServletException("Invalid parameter: " + idParameterName + " = " + idStr);

        newBean.setId(id);
        return newBean;
    }

    /**
     * Reads the operation of a request.
     * @param requestParameters the parameters of the request.
     * @return the operation.
     * @throws ServletException if the parameter {@code beanmaker_operation} is missing or unknown.
     */
    protected Operation getOperation(HttpRequestParameters requestParameters) throws ServletException {
        return Operation.from(requestParameters);
    }

    /**
     * Reads a required request parameter.
     * @param request the request.
     * @param parameterName the name of the parameter.
     * @return the value.
     * @throws ServletException if the parameter is missing.
     */
    protected String getExpectedStringParameter(HttpServletRequest request, String parameterName) throws ServletException {
        String value = request.getParameter(parameterName);
        if (value == null)
            throw new ServletException("Missing request parameter: " + parameterName);

        return value;
    }

    /**
     * Reads a required request parameter as an int.
     * @param request the request.
     * @param parameterName the name of the parameter.
     * @return the value.
     * @throws ServletException if the parameter is missing or is not an int.
     */
    protected int getExpectedIntegerParameter(HttpServletRequest request, String parameterName) throws ServletException {
        try {
            return Integer.parseInt(getExpectedStringParameter(request, parameterName));
        } catch (NumberFormatException nex) {
            throw new ServletException(nex);
        }
    }

    /**
     * Reads a required request parameter as a long.
     * @param request the request.
     * @param parameterName the name of the parameter.
     * @return the value.
     * @throws ServletException if the parameter is missing or is not a long.
     */
    protected long getExpectedLongParameter(HttpServletRequest request, String parameterName) throws ServletException {
        try {
            return Long.parseLong(getExpectedStringParameter(request, parameterName));
        } catch (NumberFormatException nex) {
            throw new ServletException(nex);
        }
    }

    /**
     * Reads a required request parameter as a boolean: true, yes or on; false, no or off (lower case).
     * @param request the request.
     * @param parameterName the name of the parameter.
     * @return the value.
     * @throws ServletException if the parameter is missing or is not a boolean.
     */
    protected boolean getExpectedBooleanParameter(HttpServletRequest request, String parameterName) throws ServletException {
        String value = getExpectedStringParameter(request, parameterName);
        if (BOOLEAN_TRUE_VALUES.contains(value))
            return true;
        if (BOOLEAN_FALSE_VALUES.contains(value))
            return false;
        throw new ServletException("Value cannot be interpreted as boolean: " + value);
    }

    /**
     * Reads a bean stored in the session.
     * @param attributeName the name of the session attribute.
     * @param session the session.
     * @param <B> the type of the bean, not checked.
     * @return the bean.
     * @throws ServletException if the attribute is missing.
     */
    @SuppressWarnings("unchecked")
    protected <B extends DbBeanInterface> B getSessionBean(String attributeName, HttpSession session) throws ServletException {
        Object attribute = session.getAttribute(attributeName);
        if (attribute == null)
            throw new ServletException("No attribute " + attributeName + " in session");

        return (B) attribute;
    }

    /**
     * {@return the size above which uploaded files are written to disk, in bytes; override it to change the default}
     */
    protected int getUploadedFileSizeThreshold() {
        return HttpRequestParameters.DEFAULT_UPLOADED_FILE_SIZE_THRESHOLD;
    }

    /**
     * Returns the full URL of a request, with its query string.
     * @param request the request.
     * @return the URL.
     */
    public static String getFullUrl(HttpServletRequest request) {
        StringBuffer url = request.getRequestURL();
        String query = request.getQueryString();

        if (query != null)
            url.append("?").append(query);

        return url.toString();
    }

}
