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

public abstract class BeanMakerBaseServlet extends HttpServlet {

    private static final List<String> BOOLEAN_TRUE_VALUES = List.of("true", "yes", "on");
    private static final List<String> BOOLEAN_FALSE_VALUES = List.of("false", "no", "off");

    public enum Operation {
        GET_FORM(1, "get"),
        SUBMIT_FORM(2, "submit"),
        DELETE_BEAN(3, "delete"),
        CHANGE_ORDER(4, "order"),
        DISPLAY_TABLE(5,"display_table"),
        GET_FORM_BUTTONS(6, "buttons"),
        NEW_VERSION(7, "new_version");

        private final int index;
        private final String paramValue;

        Operation(int index, String paramValue) {
            this.index = index;
            this.paramValue = paramValue;
        }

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

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }

    abstract protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException;

    protected String getRootPath() {
        return getServletContext().getRealPath("/");
    }

    protected String getErrorsInJson(List<ErrorMessage> errorMessages) {
        var jsonObject = new JSONObject().put("ok", false);

        var jsonArray = new JSONArray();
        for (var errorMessage: errorMessages)
            jsonArray.put(errorMessage.toJsonObject());

        jsonObject.put("errors", jsonArray);
        return jsonObject.toString();
    }

    protected String getBeanIdOrSid(HttpRequestParameters requestParameters, String parameterName) {
        return requestParameters.getValue(parameterName);
    }

    protected String getBeanIdOrSid(HttpServletRequest request, String parameterName) {
        return Objects.requireNonNull(request.getParameter(parameterName), "Missing ID or SID");
    }

    protected long getBeanId(HttpServletRequest request, String parameterName) {
        return Strings.getLongVal(request.getParameter(parameterName));
    }

    protected String getJsonSimpleStatus(String status) {
        return getJsonStatusObject(status).toString();
    }

    protected JSONObject getJsonStatusObject(String status) {
        return new JSONObject().put("status", status);
    }

    protected String getJsonOk() {
        return getJsonSimpleStatus("ok");
    }

    protected String getJsonNoSession() {
        return getJsonSimpleStatus("no session");
    }

    @Deprecated
    protected String getStartJsonErrors() {
        return "{ \"status\": \"errors\", ";
    }

    @Deprecated
    protected String getStartJsonOk() {
        return "{ \"status\": \"ok\", ";
    }

    protected record NameIDPair(String name, long id) { }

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
                id = Strings.getLongVal(request.getParameter(param));
            }
        }

        if (count > 1)
            throw new ServletException("More than one submittedXXX parameter.");

        return new NameIDPair(form, id);
    }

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

    protected record BeanIDPair(String beanName, long id) { }

    protected BeanIDPair getBeanAndId(HttpServletRequest request) throws ServletException {
        String beanName = getBeanName(request);

        long id = getBeanId(request, "id");
        if (id == 0)
            throw new ServletException("Missing id parameter or id == 0");

        return new BeanIDPair(beanName, id);
    }

    protected record BeanCodePair(String beanName, String code) { }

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

    protected String deleteBean(DbBeanEditor bean) {
        bean.delete();
        return getJsonOk();
    }

    protected void disableCaching(HttpServletResponse response) {
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    protected int getItemOrderDirectionChangeParameter(HttpServletRequest request) throws ServletException {
        String direction = request.getParameter("direction");

        if (direction == null)
            throw new ServletException("Missing direction parameter");

        return Strings.getIntVal(direction);
    }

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

    protected String getErrorMessageContainerHtml(String idContainer) {
        return getErrorMessageContainerHtml(idContainer, "error-message-container");
    }

    protected String getErrorMessageContainerHtml(String idContainer, String cssClass) {
        return "<div id='" + idContainer + "' class='" + cssClass + "'></div>";
    }

    protected ChangeOrderDirection getChangeOrderDirection(HttpRequestParameters requestParameters) throws ServletException {
        return getChangeOrderDirection(requestParameters, "direction");
    }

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

    protected void writeFileToServletOutputStream(
            DbBeanFile dbBeanFile,
            HttpServletResponse response
    ) throws IOException
    {
        writeFileToServletOutputStream(dbBeanFile.getFile(), dbBeanFile.getFilename(), response);
    }

    protected void writeFileToServletOutputStream(File file, HttpServletResponse response) throws IOException {
        writeFileToServletOutputStream(file, file.getName(), response);
    }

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

    protected Operation getOperation(HttpRequestParameters requestParameters) throws ServletException {
        return Operation.from(requestParameters);
    }

    protected String getExpectedStringParameter(HttpServletRequest request, String parameterName) throws ServletException {
        String value = request.getParameter(parameterName);
        if (value == null)
            throw new ServletException("Missing request parameter: " + parameterName);

        return value;
    }

    protected int getExpectedIntegerParameter(HttpServletRequest request, String parameterName) throws ServletException {
        try {
            return Integer.parseInt(getExpectedStringParameter(request, parameterName));
        } catch (NumberFormatException nex) {
            throw new ServletException(nex);
        }
    }

    protected long getExpectedLongParameter(HttpServletRequest request, String parameterName) throws ServletException {
        try {
            return Long.parseLong(getExpectedStringParameter(request, parameterName));
        } catch (NumberFormatException nex) {
            throw new ServletException(nex);
        }
    }

    protected boolean getExpectedBooleanParameter(HttpServletRequest request, String parameterName) throws ServletException {
        String value = getExpectedStringParameter(request, parameterName);
        if (BOOLEAN_TRUE_VALUES.contains(value))
            return true;
        if (BOOLEAN_FALSE_VALUES.contains(value))
            return false;
        throw new ServletException("Value cannot be interpreted as boolean: " + value);
    }

    @SuppressWarnings("unchecked")
    protected <B extends DbBeanInterface> B getSessionBean(String attributeName, HttpSession session) throws ServletException {
        Object attribute = session.getAttribute(attributeName);
        if (attribute == null)
            throw new ServletException("No attribute " + attributeName + " in session");

        return (B) attribute;
    }

    protected int getUploadedFileSizeThreshold() {
        return HttpRequestParameters.DEFAULT_UPLOADED_FILE_SIZE_THRESHOLD;
    }

    public static String getFullUrl(HttpServletRequest request) {
        StringBuffer url = request.getRequestURL();
        String query = request.getQueryString();

        if (query != null)
            url.append("?").append(query);

        return url.toString();
    }

}
