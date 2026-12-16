package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.FormTag;
import org.beanmaker.v2.codegen.html.Tag;

import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * A view that displays a bean in an HTML form, and processes the submitted form.
 * @see BaseHTMLView
 */
public interface DbBeanHTMLViewInterface extends DbBeanViewInterface {

    /**
     * {@return the error messages of the last validation}
     */
    List<ErrorMessage> getErrorMessages();
    /**
     * {@return the warning messages of the last validation}
     */
    List<WarningMessage> getWarningMessages();

    /**
     * {@return true if the last validation produced warnings}
     */
    default boolean hasWarnings() {
        return !getWarningMessages().isEmpty();
    }

    /**
     * {@return the HTML code of the form}
     */
    String getHtmlForm();

    /**
     * {@return the form, as a tag that can still be modified before it is rendered}
     */
    FormTag getHtmlFormTag();

    /**
     * {@return the HTML code of the buttons of the form, when they are displayed outside the form}
     */
    String getStandaloneFormButtons();

    /**
     * {@return the buttons of the form, when they are displayed outside the form}
     */
    Tag<?> getStandaloneFormButtonsTag();

    /**
     * Copies the values of a submitted form into the editor.
     * @param request the request that contains the submitted values.
     */
    void setAllFields(ServletRequest request);

    /**
     * Copies the values of a submitted form into the editor.
     * @param request the request that contains the submitted values.
     */
    void setAllFields(HttpServletRequest request);

    /**
     * Copies the values of a submitted form into the editor.
     * @param parameters the submitted values.
     */
    void setAllFields(HttpRequestParameters parameters);

    /**
     * Validates the data of the editor and copies the error and warning messages into the view.
     * @return true if the data can be written to the database.
     */
    boolean isDataOK();

    /**
     * Writes the data of the editor to the database.
     */
    void updateDB();

    /**
     * Clears all the fields of the editor, except the ID.
     */
    void reset();

    /**
     * Clears all the fields of the editor and sets the ID to 0.
     */
    void fullReset();

    /**
     * Deletes the bean.
     */
    void delete();

}
