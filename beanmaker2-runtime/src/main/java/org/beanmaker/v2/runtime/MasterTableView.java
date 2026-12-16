package org.beanmaker.v2.runtime;

/**
 * A table of beans, displayed by the servlet operation {@code display_table}.
 * @see BaseMasterTableView
 */
public interface MasterTableView {

    /**
     * Sets the language of the table.
     * @param language the language.
     */
    void setLanguage(DbBeanLanguage language);

    /**
     * {@return the HTML code of the summary of the table: number of lines in total, shown and filtered out}
     */
    String getSummaryInfo();
    /**
     * {@return the HTML code of the table}
     */
    String getMasterTable();

}
