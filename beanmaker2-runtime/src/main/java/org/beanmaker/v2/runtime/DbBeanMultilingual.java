package org.beanmaker.v2.runtime;

/**
 * A bean whose text is a label: generated beans implement it when their table has an {@code id_label} field.
 * @see SafeLabels
 */
public interface DbBeanMultilingual extends CodeBasedReference {

    /**
     * {@return the ID of the label, 0 if there is none}
     */
    long getIdLabel();

    /**
     * {@return the label}
     */
    DbBeanLabel getLabel();

    /**
     * Returns the text of the label in a language.
     * @param dbBeanLanguage the language.
     * @return the text.
     */
    String getLabel(DbBeanLanguage dbBeanLanguage);
    /**
     * Returns the text of the label in a language, or a fallback text if there is none.
     * @param dbBeanLanguage the language.
     * @return the text.
     * @throws UnsupportedOperationException when called on an editor.
     */
    String getSafeLabel(DbBeanLanguage dbBeanLanguage);

}
