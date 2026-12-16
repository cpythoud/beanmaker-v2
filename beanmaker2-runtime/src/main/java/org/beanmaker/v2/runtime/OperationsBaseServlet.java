package org.beanmaker.v2.runtime;

import org.beanmaker.v2.util.Types;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;

/**
 * A servlet that implements the Beanmaker client-server protocol for one bean: it dispatches each request to the
 * function of its {@link Operation}. Each bean has a generated servlet that extends this class (through the generated
 * package-wide {@code BaseServlet}) and provides the factories: views, editors and the name of the table class.
 * <p>
 * The application provides the current language with {@link #getLanguage(HttpSession)}.
 */
public abstract class OperationsBaseServlet extends BeanMakerBaseServlet {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * Reads the operation from the request parameter {@code beanmaker_operation} and writes the result of its function
     * into the response: HTML for {@code get}, {@code display_table} and {@code buttons}, JSON (content type
     * {@code text/json}) for the others.
     * @param request the request.
     * @param response the response.
     * @throws ServletException if the operation is missing or unknown, or if it fails.
     * @throws IOException if the response cannot be written.
     */
    @Override
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        var requestParameters = new HttpRequestParameters(request, getUploadedFileSizeThreshold());
        switch (getOperation(requestParameters)) {
            case GET_FORM -> {
                response.setContentType("text/html; charset=UTF-8");
                response.getWriter().println(getForm(requestParameters));
            }
            case SUBMIT_FORM -> {
                response.setContentType("text/json; charset=UTF-8");
                response.getWriter().println(submitForm(requestParameters));
            }
            case DELETE_BEAN -> {
                response.setContentType("text/json; charset=UTF-8");
                response.getWriter().println(deleteBean(requestParameters));
            }
            case CHANGE_ORDER -> {
                response.setContentType("text/json; charset=UTF-8");
                response.getWriter().println(changeOrder(requestParameters));
            }
            case DISPLAY_TABLE -> {
                response.setContentType("text/html; charset=UTF-8");
                response.getWriter().println(displayTable(requestParameters));
            }
            case GET_FORM_BUTTONS -> {
                response.setContentType("text/html; charset=UTF-8");
                response.getWriter().println(getFormButtons(requestParameters));
            }
            case NEW_VERSION -> {
                response.setContentType("text/json; charset=UTF-8");
                response.getWriter().println(newVersion(requestParameters));
            }
            default ->
                    throw new AssertionError("Unidentified operation: " + getOperation(requestParameters));
        }
    }

    /**
     * Operation {@code get}: returns the form of the bean whose ID or SID is the parameter {@code id} ("0" for a new
     * bean), between {@link #getFormPrefix(HttpRequestParameters)} and {@link #getFormSuffix(HttpRequestParameters)}.
     * @param requestParameters the parameters of the request.
     * @return the HTML code.
     * @throws ServletException if the view cannot be created.
     */
    protected String getForm(HttpRequestParameters requestParameters) throws ServletException {
        return getFormPrefix(requestParameters) +
                getHTMLView(getBeanIdOrSid(requestParameters, "id"), requestParameters).getHtmlForm() +
                getFormSuffix(requestParameters);
    }

    /**
     * Returns HTML code inserted before the form.
     * @param requestParameters the parameters of the request.
     * @return an empty string by default.
     */
    protected String getFormPrefix(HttpRequestParameters requestParameters) {
        return "";
    }

    /**
     * Returns HTML code inserted after the form.
     * @param requestParameters the parameters of the request.
     * @return an empty string by default.
     */
    protected String getFormSuffix(HttpRequestParameters requestParameters) {
        return "";
    }

    /**
     * Creates the view of a bean, in the language of the session. Implemented by generated code.
     * @param idOrSid the ID or SID of the bean, "0" for a new bean.
     * @param requestParameters the parameters of the request.
     * @return the view.
     * @throws ServletException if the view cannot be created.
     */
    protected abstract DbBeanHTMLViewInterface getHTMLView(String idOrSid, HttpRequestParameters requestParameters)
            throws ServletException;

    /**
     * Returns the ID or SID of a submitted bean, from the hidden field {@code submitted<Bean>}. Implemented by
     * generated code.
     * @param requestParameters the parameters of the request.
     * @return the ID or SID.
     */
    protected abstract String getSubmitBeanIdOrSid(HttpRequestParameters requestParameters);

    /**
     * Returns the language of the current user. Implemented by the programmer in the generated class
     * {@code BaseServlet}.
     * @param session the session.
     * @return the language.
     */
    protected abstract DbBeanLanguage getLanguage(HttpSession session);

    /**
     * Operation {@code submit}: processes a submitted form.
     * @param requestParameters the parameters of the request.
     * @return the JSON response, see {@link #processBean(HttpRequestParameters, DbBeanHTMLViewInterface)}.
     * @throws ServletException if the view cannot be created.
     */
    protected String submitForm(HttpRequestParameters requestParameters) throws ServletException {
        return processBean(requestParameters, getHTMLView(getSubmitBeanIdOrSid(requestParameters), requestParameters));
    }

    /**
     * Processes a submitted form: copies the submitted values into the view, validates them and saves them.
     * @param parameters the parameters of the request.
     * @param htmlView the view of the bean.
     * @return {@code {"status": "ok", "id": idOrSid}}, with a {@code warnings} array if the validation produced
     *         warnings, or {@code {"status": "errors", "errors": [...]}} if the data is not valid.
     */
    protected String processBean(HttpRequestParameters parameters, DbBeanHTMLViewInterface htmlView) {
        htmlView.setAllFields(parameters);

        if (htmlView.isDataOK()) {
            htmlView.updateDB();
            var jsonOk = getJsonStatusObject("ok").put("id", htmlView.getIdOrSid());
            if (htmlView.hasWarnings())
                jsonOk.put("warnings", WarningMessage.toJsonArray(htmlView.getWarningMessages()));
            return jsonOk.toString();
        }

        return getJsonStatusObject("errors")
                .put("errors", ErrorMessage.toJsonArray(htmlView.getErrorMessages()))
                .toString();
    }

    /**
     * Returns the JSON response of a successful operation, with the warnings of a view.
     * @param htmlView the view.
     * @return {@code {"status": "ok"}}, with a {@code warnings} array if the view has warnings.
     */
    protected String getJsonOk(DbBeanHTMLViewInterface htmlView) {
        if (htmlView.hasWarnings())
            return getJsonStatusObject("ok")
                    .put("warnings", WarningMessage.toJsonArray(htmlView.getWarningMessages()))
                    .toString();

        return getJsonOk();
    }

    /**
     * Operation {@code delete}: deletes the bean whose ID or SID is the parameter {@code id}.
     * @param requestParameters the parameters of the request.
     * @return {@code {"status": "ok"}}.
     */
    protected String deleteBean(HttpRequestParameters requestParameters) {
        return deleteBean(getInstance(getBeanIdOrSid(requestParameters, "id")));
    }

    /**
     * Creates the editor of a bean. Implemented by generated code.
     * @param id the ID of the bean.
     * @return the editor.
     */
    protected abstract DbBeanEditor getInstance(long id);

    /**
     * Creates the editor of a bean. Implemented by generated code.
     * @param idOrSid the ID or SID of the bean.
     * @return the editor.
     */
    protected abstract DbBeanEditor getInstance(String idOrSid);

    /**
     * Operation {@code order}: moves the bean whose ID or SID is the parameter {@code id} in the direction given by the
     * parameter {@code direction}, next to the bean given by {@code companionId} for AFTER and BEFORE.
     * @param requestParameters the parameters of the request.
     * @return {@code {"status": "ok"}}.
     * @throws ServletException if the direction is missing.
     */
    protected String changeOrder(HttpRequestParameters requestParameters) throws ServletException {
        String idOrSid = getBeanIdOrSid(requestParameters, "id");

        ChangeOrderDirection direction = getChangeOrderDirection(requestParameters);
        String companionIdOrSid = requestParameters.getValue("companionId");

        return changeOrder(idOrSid, direction, companionIdOrSid, requestParameters);
    }

    /**
     * Moves a bean in its item order. Implemented by generated code, for beans with an item order.
     * @param idOrSid the ID or SID of the bean.
     * @param direction the move.
     * @param companionIdOrSid the ID or SID of the bean next to which it is moved, for AFTER and BEFORE; can be null.
     * @param requestParameters the parameters of the request.
     * @return the JSON response.
     */
    protected abstract String changeOrder(
            String idOrSid,
            ChangeOrderDirection direction,
            String companionIdOrSid,
            HttpRequestParameters requestParameters
    );

    /**
     * Operation {@code display_table}: creates the table class of the bean, initializes it, and returns its summary
     * followed by the table.
     * @param requestParameters the parameters of the request.
     * @return the HTML code.
     */
    protected String displayTable(HttpRequestParameters requestParameters) {
        var table = retrieveTable(requestParameters);
        initTable(table, requestParameters);
        return getTableSummaryInfo(table) + getTable(table);
    }

    /**
     * Creates the table, from the class name returned by {@link #getTableClass()}, in the language of the session.
     * @param requestParameters the parameters of the request.
     * @return the table.
     * @throws IllegalArgumentException if the class cannot be found or is not a MasterTableView.
     * @throws IllegalStateException if the class cannot be instantiated with a no-argument constructor.
     */
    protected MasterTableView retrieveTable(HttpRequestParameters requestParameters) {
        var table = Types.createInstanceOf(getTableClass(), MasterTableView.class);
        table.setLanguage(getLanguage(requestParameters.getSession()));
        return table;
    }

    /**
     * {@return the fully qualified name of the table class of the bean, which must have a no-argument constructor}
     */
    protected abstract String getTableClass();

    /**
     * Hook to initialize a table with the parameters of the request (filters, options...). Does nothing by default.
     * @param table the table.
     * @param requestParameters the parameters of the request.
     */
    protected void initTable(MasterTableView table, HttpRequestParameters requestParameters) { }

    /**
     * Returns the summary of a table.
     * @param table the table.
     * @return the HTML code of the summary.
     */
    protected String getTableSummaryInfo(MasterTableView table) {
        return table.getSummaryInfo();
    }

    /**
     * Returns the HTML code of a table.
     * @param table the table.
     * @return the HTML code.
     */
    protected String getTable(MasterTableView table) {
        return table.getMasterTable();
    }

    /**
     * Operation {@code buttons}: returns the buttons of the form of the bean whose ID or SID is the parameter
     * {@code id}, between {@link #getFormButtonsPrefix(HttpRequestParameters)} and
     * {@link #getFormButtonsSuffix(HttpRequestParameters)}.
     * @param requestParameters the parameters of the request.
     * @return the HTML code.
     * @throws ServletException if the view cannot be created.
     */
    protected String getFormButtons(HttpRequestParameters requestParameters) throws ServletException {
        return getFormButtonsPrefix(requestParameters) +
                getHTMLView(getBeanIdOrSid(requestParameters, "id"), requestParameters).getStandaloneFormButtons() +
                getFormButtonsSuffix(requestParameters);
    }

    /**
     * Returns HTML code inserted before the buttons.
     * @param requestParameters the parameters of the request.
     * @return an empty string by default.
     */
    protected String getFormButtonsPrefix(HttpRequestParameters requestParameters) {
        return "";
    }

    /**
     * Returns HTML code inserted after the buttons.
     * @param requestParameters the parameters of the request.
     * @return an empty string by default.
     */
    protected String getFormButtonsSuffix(HttpRequestParameters requestParameters) {
        return "";
    }

    /**
     * Operation {@code new_version}: creates a new version of the versioned bean whose ID or SID is the parameter
     * {@code id}.
     * @param requestParameters the parameters of the request.
     * @return {@code {"status": "ok", "id": idOrSid}}, with the ID or SID of the new version.
     * @throws ServletException if the bean is not versioned, is not the latest version, or does not need a new version.
     * @see VersionedBeanEditor#newVersionedEditor()
     */
    protected String newVersion(HttpRequestParameters requestParameters) throws ServletException {
        String idOrSid = getBeanIdOrSid(requestParameters, "id");

        var editor = getVersionedBeanEditor(idOrSid, requestParameters);
        if (!editor.isLatestVersionedBean())
            throw new ServletException("New version can only be created from the latest version of the bean");
        if (!editor.needsNewBeanVersion())
            throw new ServletException("Creating a new version is not required at this time");

        var newVersion = editor.newVersionedEditor();
        logger.debug("New version created: id = {}, sid = {}", newVersion.getId(), newVersion.getSid());
        return getJsonStatusObject("ok").put("id", newVersion.getIdOrSid()).toString();
    }

    /**
     * Creates the editor of a versioned bean. Generated servlets of versioned beans override this function.
     * @param idOrSid the ID or SID of the bean.
     * @param requestParameters the parameters of the request.
     * @return the editor.
     * @throws ServletException always, unless the function is overridden.
     */
    protected VersionedBeanEditor getVersionedBeanEditor(String idOrSid, HttpRequestParameters requestParameters)
            throws ServletException
    {
        throw new ServletException(
                "NEW_VERSION is not supported here: bean is not versioned or getVersionedBeanEditor() was not overridden.",
                new UnsupportedOperationException("getVersionedBeanEditor() not implemented")
        );
    }

}
