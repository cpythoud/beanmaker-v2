package org.beanmaker.v2.runtime;

import org.beanmaker.v2.util.DecimalValueFormat;

import java.util.Locale;
import java.util.Optional;

/**
 * A language of the application, read from its languages table. The application must contain a class
 * (usually the generated {@code Language} bean) that implements this interface; the runtime only knows the
 * interface.
 * <p>
 * A language is identified by its ISO 639 code and an optional region code, which together make its tag (for
 * example {@code fr-CH}). The default implementations suit an application without region codes; an application
 * with region codes overrides {@link #getRegionCode()} and {@link #getBareLanguage()}. Languages are passed
 * explicitly to every function that needs one: there is no current language.
 * @see DbBeanLocalization
 */
public interface DbBeanLanguage extends DbBeanInterface {

    /**
     * {@return the name of the language}
     */
    String getName();

    /**
     * Returns the name of the language in another language.
     * @param language the language of the name.
     * @return the result of {@link #getName()} by default.
     */
    default String getName(DbBeanLanguage language) {
        return getName();
    }

    /**
     * {@return the ISO 639 code of the language, in lower case, for example "fr"}
     */
    String getIso();

    /**
     * {@return the region code of the language, for example "CH", if it has one; empty by default}
     */
    default Optional<String> getRegionCode() {
        return Optional.empty();
    }

    /**
     * {@return true if the language has a region code}
     */
    default boolean hasRegion() {
        return getRegionCode().isPresent();
    }

    /**
     * {@return the tag of the language: its ISO code, followed by "-" and its region code if it has one}
     */
    default String getTag() {
        return getRegionCode().map(code -> getIso() + "-" + code).orElseGet(this::getIso);
    }

    /**
     * {@return the text appended to the label of a field, in a form, to tell the language of its input: a space and the
     * tag}
     */
    default String getFieldLabelSuffix() {
        return " " + getTag();
    }

    /**
     * Returns the text appended to the label of a field, in a form, to tell the language of its input.
     * @param language the language of the form.
     * @return the result of {@link #getFieldLabelSuffix()} by default.
     */
    default String getFieldLabelSuffix(DbBeanLanguage language) {
        return getFieldLabelSuffix();
    }

    /**
     * Returns the text appended to the label of a field, in a form, to tell the language of its input.
     * @param localization gives the language of the form.
     * @return the result of {@link #getFieldLabelSuffix(DbBeanLanguage)}.
     */
    default String getFieldLabelSuffix(DbBeanLocalization localization) {
        return getFieldLabelSuffix(localization.getLanguage());
    }

    /**
     * Returns the bare language: the same language, without region code.
     * <p>
     * The default implementation, which returns this language, is only suitable if the application does not use
     * region codes. If it does, this function must be overridden to return the corresponding language without region
     * code; a bare language must return itself.
     * @return the bare language.
     */
    default DbBeanLanguage getBareLanguage() {
        return this;
    }

    /**
     * {@return true if the language has no region code}
     */
    default boolean isBareLanguage() {
        return !hasRegion();
    }

    /**
     * {@return the ISO code of the language, in upper case}
     */
    default String getCapIso() {
        return getIso().toUpperCase();
    }

    /**
     * {@return the locale of the language, from its tag}
     */
    default Locale getLocale() {
        return Locale.forLanguageTag(getTag());
    }

    /**
     * {@return the ISO code of the language in upper case, followed by its region code in parentheses if it has one,
     * for example "FR (CH)"}
     */
    default String getCapTag() {
        return getRegionCode()
                .map(code -> getCapIso() + " (" + code.toUpperCase() + ")")
                .orElseGet(this::getCapIso);
    }


    /**
     * Checks if the language is the default language of the application.
     * <p>
     * The return type is {@code Boolean} and not {@code boolean}, so that the function can be overridden by the
     * getter generated in the base class of the bean for a database field called {@code default_language}.
     * @return {@code true} if the language is the default language; {@code false} by default.
     */
    default Boolean isDefaultLanguage() {
        return false;
    }


    /**
     * Determines whether a space is needed before high punctuation characters, such as the colon and the semicolon
     * (as in French).
     * @return {@code true} if a space is required before high punctuation characters; {@code false} by default.
     */
    default boolean needSpaceBeforeHighPunctuation() {
        return false;
    }

    /**
     * {@return a colon, preceded by a space if needSpaceBeforeHighPunctuation() returns true}
     */
    default String colon() {
        return needSpaceBeforeHighPunctuation() ? " :" : ":";
    }

    /**
     * {@return a semicolon, preceded by a space if needSpaceBeforeHighPunctuation() returns true}
     */
    default String semicolon() {
        return needSpaceBeforeHighPunctuation() ? " ;" : ";";
    }

    /**
     * {@return the format of decimal values in the language: by default, {@link DecimalValueFormat#DOT}, which uses a
     * dot as the decimal separator}
     */
    default DecimalValueFormat decimalValueFormat() {
        return DecimalValueFormat.DOT;
    }

}
