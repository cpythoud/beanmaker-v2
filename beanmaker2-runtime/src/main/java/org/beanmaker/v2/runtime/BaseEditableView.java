package org.beanmaker.v2.runtime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A view that collects the error and warning messages of the validation of an editor.
 */
public class BaseEditableView extends BaseView {

    /**
     * The error messages of the last validation.
     */
    protected List<ErrorMessage> errorMessages = new ArrayList<>();
    /**
     * The warning messages of the last validation.
     */
    protected List<WarningMessage> warningMessages = new ArrayList<>();

    /**
     * Creates a view.
     * @param dbBeanLocalization the localization of the bean.
     */
    public BaseEditableView(DbBeanLocalization dbBeanLocalization) {
        super(dbBeanLocalization);
    }

    /**
     * {@return the error messages of the last validation, as an unmodifiable list}
     */
    public List<ErrorMessage> getErrorMessages() {
        return Collections.unmodifiableList(errorMessages);
    }

    /**
     * {@return the warning messages of the last validation, as an unmodifiable list}
     */
    public List<WarningMessage> getWarningMessages() {
        return Collections.unmodifiableList(warningMessages);
    }

}
