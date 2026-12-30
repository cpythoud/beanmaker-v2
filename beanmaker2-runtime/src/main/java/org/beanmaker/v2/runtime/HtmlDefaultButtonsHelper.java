package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.DivTag;

import java.util.ResourceBundle;

/**
 * Creates the default buttons of dialogs, with texts taken from a {@link ResourceBundle}.
 * @deprecated Leftover of Beanmaker V1, which nothing in the library uses. The buttons of a form are created by its
 * view, with texts from labels: see {@link BaseHTMLView#composeButtons(org.beanmaker.v2.codegen.html.Tag)} and
 * {@link BaseHTMLView#getStandaloneFormButtons()}. Will be removed in a future version.
 */
@Deprecated(since = "2.5", forRemoval = true)
public interface HtmlDefaultButtonsHelper {

    /**
     * Creates the default buttons of a dialog that contains a form.
     * @param htmlFormHelper the helper of the form.
     * @param id the ID of the bean.
     * @param name the name of the bean.
     * @param resourceBundle the texts of the buttons.
     * @return the container of the buttons.
     */
    DivTag getDefaultDialogButtons(
            HtmlFormHelper htmlFormHelper,
            long id,
            String name,
            ResourceBundle resourceBundle);

    /**
     * Creates the default buttons of a dialog that contains a form.
     * @param htmlFormHelper the helper of the form.
     * @param id the ID of the bean.
     * @param name the name of the bean.
     * @param resourceBundle the texts of the buttons.
     * @param submitDisabled true to disable the submit button.
     * @return the container of the buttons.
     */
    DivTag getDefaultDialogButtons(
            HtmlFormHelper htmlFormHelper,
            long id,
            String name,
            ResourceBundle resourceBundle,
            boolean submitDisabled);

    /**
     * Creates a container with a single button that closes a dialog.
     * @param resourceBundle the text of the button.
     * @return the container of the button.
     */
    DivTag getLonelyCloseButton(ResourceBundle resourceBundle);

}
