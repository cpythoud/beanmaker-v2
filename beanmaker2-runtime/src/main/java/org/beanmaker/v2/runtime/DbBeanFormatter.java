package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.ATag;

import org.beanmaker.v2.util.Dates;
import org.beanmaker.v2.util.DecimalValue;
import org.beanmaker.v2.util.DecimalValueFormat;
import org.beanmaker.v2.util.DecimalValueParser;
import org.beanmaker.v2.util.HTMLText;
import org.beanmaker.v2.util.Money;
import org.beanmaker.v2.util.MoneyFormat;
import org.beanmaker.v2.util.SimpleInputDateFormat;
import org.beanmaker.v2.util.SimpleInputTimeFormat;
import org.beanmaker.v2.util.SimpleInputTimestampFormat;
import org.beanmaker.v2.util.Strings;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

import java.text.DateFormat;

/**
 * Converts the values of the fields of beans to and from strings: the formatting of values for display (used by
 * the generated {@code FormattedBeanData} classes, and therefore by HTML tables), the conversion of the strings of
 * HTML forms into typed values (used by editors), and the checks of their formats.
 * <p>
 * Every function has a default implementation. Applications override them in the generated package-wide singleton
 * {@code LocalDbBeanFormatter}. The {@code format...()} functions return HTML-ready text, and {@link #noData()} for
 * null values.
 */
public interface DbBeanFormatter {

    /**
     * The default parser of decimal values: accepts a dot or a comma as decimal separator, and spaces between digits.
     */
    DecimalValueParser DEFAULT_DECIMAL_VALUE_PARSER =
            DecimalValueParser.builder().addSeparators(".", ",").addDecorator(" ").build();
    /**
     * Same as {@link #DEFAULT_DECIMAL_VALUE_PARSER}, in lenient mode: values with more decimals than expected are
     * rounded instead of rejected.
     */
    DecimalValueParser DEFAULT_LENIENT_DECIMAL_VALUE_PARSER =
            DecimalValueParser.builder().addSeparators(".", ",").addDecorator(" ").lenient(true).build();

    /**
     * Escapes a data value before it is returned as formatted, HTML-ready text. Applied to strings, bean names
     * and file names, but not to label values (which may contain HTML on purpose), nor to {@link #noData()}.
     * <p>
     * The default implementation escapes &amp;, &lt;, &gt;, " and ' (see {@link HTMLText#escapeHTMLtext(String)}).
     * Override it (typically in LocalDbBeanFormatter) to change or disable the escaping policy.
     * @param value to be escaped, can be null.
     * @return the escaped value, or null if value is null.
     */
    default String escapeDataValue(String value) {
        if (value == null)
            return null;

        return HTMLText.escapeHTMLtext(value);
    }

    /**
     * Formats a string.
     * @param text the string, can be null.
     * @return the escaped string, or {@link #noData()} if it is null.
     */
    default String formatString(String text) {
        if (text == null)
            return noData();

        return escapeDataValue(text);
    }

    /**
     * Formats a string.
     * @param text the string, can be null.
     * @param dbBeanLocalization not used by the default implementation.
     * @return the escaped string, or {@link #noData()} if it is null.
     */
    default String formatString(String text, DbBeanLocalization dbBeanLocalization) {
        return formatString(text);
    }

    /**
     * Formats a date, in the long format of the locale of the current language.
     * @param date the date, can be null.
     * @param dbBeanLocalization gives the current language.
     * @return the formatted date, or {@link #noData()} if it is null.
     */
    default String formatDate(Date date, DbBeanLocalization dbBeanLocalization) {
        if (date == null)
            return noData();

        return DateFormat.getDateInstance(DateFormat.LONG, dbBeanLocalization.getLocale()).format(date);
    }

    /**
     * Formats a time, in the long format of the locale of the current language.
     * @param time the time, can be null.
     * @param dbBeanLocalization gives the current language.
     * @return the formatted time, or {@link #noData()} if it is null.
     */
    default String formatTime(Time time, DbBeanLocalization dbBeanLocalization) {
        if (time == null)
            return noData();

        return DateFormat.getTimeInstance(DateFormat.LONG, dbBeanLocalization.getLocale()).format(time);
    }

    /**
     * Formats a timestamp, in the long date and time formats of the locale of the current language.
     * @param timestamp the timestamp, can be null.
     * @param dbBeanLocalization gives the current language.
     * @return the formatted timestamp, or {@link #noData()} if it is null.
     */
    default String formatTimestamp(Timestamp timestamp, DbBeanLocalization dbBeanLocalization) {
        if (timestamp == null)
            return noData();

        return DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.LONG, dbBeanLocalization.getLocale()).format(timestamp);
    }

    /**
     * Formats a boolean value with the labels {@code true_value} and {@code false_value}.
     * @param value the value, can be null.
     * @param dbBeanLocalization resolves the labels.
     * @return the text of the label, or {@link #noData()} if the value is null.
     */
    default String formatBoolean(Boolean value, DbBeanLocalization dbBeanLocalization) {
        if (value == null)
            return noData();

        if (value)
            return dbBeanLocalization.getLabel("true_value");

        return dbBeanLocalization.getLabel("false_value");
    }

    /**
     * Formats an integer value.
     * @param value the value, can be null.
     * @param dbBeanLocalization not used by the default implementation.
     * @return the value, or {@link #noData()} if it is null.
     */
    default String formatInteger(Integer value, DbBeanLocalization dbBeanLocalization) {
        if (value == null)
            return noData();

        return value.toString();
    }

    /**
     * Same as {@link #formatInteger(Integer, DbBeanLocalization)}.
     * @param value the value, can be null.
     * @param dbBeanLocalization not used by the default implementation.
     * @return the value, or {@link #noData()} if it is null.
     */
    default String formatInt(Integer value, DbBeanLocalization dbBeanLocalization) {
        return formatInteger(value, dbBeanLocalization);
    }

    /**
     * Formats a long value.
     * @param value the value, can be null.
     * @param dbBeanLocalization not used by the default implementation.
     * @return the value, or {@link #noData()} if it is null.
     */
    default String formatLong(Long value, DbBeanLocalization dbBeanLocalization) {
        if (value == null)
            return noData();

        return value.toString();
    }

    /**
     * Formats a money value.
     * @param value the value, can be null.
     * @param dbBeanLocalization not used by the default implementation.
     * @return the value, or {@link #noData()} if it is null.
     * @deprecated Use {@link #formatDecimalValue(DecimalValue, DecimalValueFormat, DbBeanLocalization)} instead.
     */
    @Deprecated(since = "2.5")
    default String formatMoney(Money value, DbBeanLocalization dbBeanLocalization) {
        if (value == null)
            return noData();

        return value.toString();
    }

    /**
     * Formats a bean reference with the name of the bean.
     * @param bean the bean, can be null.
     * @param dbBeanLocalization gives the language of the name.
     * @return the escaped name, or {@link #noData()} if the bean is null.
     * @see DbBeanInterface#getNameForIdNamePairsAndTitles(DbBeanLanguage)
     */
    default String formatBean(DbBeanInterface bean, DbBeanLocalization dbBeanLocalization) {
        if (bean == null)
            return noData();

        return escapeDataValue(bean.getNameForIdNamePairsAndTitles(dbBeanLocalization.getLanguage()));
    }

    /**
     * Formats a label field with its text in the current language. The text is not escaped: it may contain HTML on
     * purpose.
     * @param label the label, can be null.
     * @param dbBeanLocalization gives the current language.
     * @return the text, or {@link #noData()} if the label is null or has no text in this language.
     */
    default String formatLabel(DbBeanLabel label, DbBeanLocalization dbBeanLocalization) {
        return formatLabel(label, dbBeanLocalization.getLanguage());
    }

    /**
     * Formats a label field with its text in a language. The text is not escaped: it may contain HTML on purpose.
     * @param label the label, can be null.
     * @param language the language.
     * @return the text, or {@link #noData()} if the label is null or has no text in this language.
     */
    default String formatLabel(DbBeanLabel label, DbBeanLanguage language) {
        if (label == null || !label.hasDataFor(language))
            return noData();

        return label.get(language);
    }

    /**
     * Formats a label field with its "safe" value in the current language, which falls back on another language when
     * there is no text in this one. The text is not escaped.
     * @param label the label, must not be null.
     * @param dbBeanLocalization gives the current language.
     * @return the text, or {@link #noData()} if it is empty.
     * @see DbBeanLabel#getSafeValue(DbBeanLanguage)
     */
    default String formatSafeLabel(DbBeanLabel label, DbBeanLocalization dbBeanLocalization) {
        return formatSafeLabel(label, dbBeanLocalization.getLanguage());
    }

    /**
     * Formats a label field with its "safe" value in a language, which falls back on another language when there is
     * no text in this one. The text is not escaped.
     * @param label the label, must not be null.
     * @param language the language.
     * @return the text, or {@link #noData()} if it is empty.
     * @see DbBeanLabel#getSafeValue(DbBeanLanguage)
     */
    default String formatSafeLabel(DbBeanLabel label, DbBeanLanguage language) {
        String text = label.getSafeValue(language);
        if (Strings.isEmpty(text))
            text = noData();

        return text;
    }

    /**
     * Formats a file field with the original name of the file.
     * @param file the file, can be null.
     * @param dbBeanLocalization not used by the default implementation.
     * @return the escaped name of the file, or {@link #noData()} if the file is null.
     */
    default String formatFile(DbBeanFile file, DbBeanLocalization dbBeanLocalization) {
        if (file == null)
            return noData();

        return escapeDataValue(file.getFilename());
    }

    /**
     * Formats a file field as a link to the file, whose text is the original name of the file.
     * @param file the file, can be null.
     * @param dbBeanLocalization not used by the default implementation.
     * @return the HTML code of the link, or {@link #noData()} if the file is null.
     * @see DbBeanFile#getFileUrl()
     */
    default String formatFileLink(DbBeanFile file, DbBeanLocalization dbBeanLocalization) {
        if (file == null)
            return noData();

        return new ATag(escapeDataValue(file.getFilename()), file.getFileUrl()).toString();
    }

    /**
     * Formats a decimal value.
     * @param value the value, can be null.
     * @param format the format.
     * @param dbBeanLocalization not used by the default implementation.
     * @return the formatted value, or {@link #noData()} if it is null.
     */
    default String formatDecimalValue(DecimalValue value, DecimalValueFormat format, DbBeanLocalization dbBeanLocalization) {
        if (value == null)
            return noData();

        return format.format(value);
    }

    /**
     * {@return the text that represents a null value; an empty string by default}
     */
    default String noData() {
        return "";
    }

    // *************

    /**
     * Converts a date typed in a form, in the format yyyy-mm-dd, into a date.
     * @param str the string, can be null or empty.
     * @return the date, or null if the string is empty.
     * @throws IllegalArgumentException if the string is not a valid date; check it first with
     *                                  {@link #validateDateFormat(String)}.
     */
    default Date convertStringToDate(String str) {
        if (Strings.isEmpty(str))
            return null;

        return Dates.getDateFromYYMD(str, "-");
    }

    /**
     * Converts a date into the string displayed in a form field, in the format yyyy-mm-dd.
     * @param date the date, can be null.
     * @return the string, or {@link #noData()} if the date is null.
     */
    default String convertDateToString(Date date) {
        if (date == null)
            return noData();

        return date.toString();
    }

    /**
     * Checks a date typed in a form, in the format yyyy-mm-dd.
     * @param str the string.
     * @return true if the string is a valid date.
     */
    default boolean validateDateFormat(String str) {
        SimpleInputDateFormat simpleInputDateFormat = new SimpleInputDateFormat(SimpleInputDateFormat.ElementOrder.YYMD, "-");
        return simpleInputDateFormat.validate(str);
    }

    /**
     * Converts a time typed in a form, in the format hh:mm:ss, into a time.
     * @param str the string, can be null or empty.
     * @return the time, or null if the string is empty.
     * @throws IllegalArgumentException if the string is not a valid time; check it first with
     *                                  {@link #validateTimeFormat(String)}.
     */
    default Time convertStringToTime(String str) {
        if (Strings.isEmpty(str))
            return null;

        return Dates.getTimeFromString(str, ":");
    }

    /**
     * Converts a time into the string displayed in a form field, in the format hh:mm:ss.
     * @param time the time, can be null.
     * @return the string, or {@link #noData()} if the time is null.
     */
    default String convertTimeToString(Time time) {
        if (time == null)
            return noData();

        return time.toString();
    }

    /**
     * Checks a time typed in a form, in the format hh:mm:ss.
     * @param str the string.
     * @return true if the string is a valid time.
     */
    default boolean validateTimeFormat(String str) {
        SimpleInputTimeFormat simpleInputTimeFormat = new SimpleInputTimeFormat(":");
        return simpleInputTimeFormat.validate(str);
    }

    /**
     * Converts a timestamp typed in a form, in the format yyyy-mm-dd hh:mm:ss[.fraction], into a timestamp.
     * @param str the string, can be null or empty.
     * @return the timestamp, or null if the string is empty.
     * @throws IllegalArgumentException if the string is not a valid timestamp; check it first with
     *                                  {@link #validateTimestampFormat(String)}.
     */
    default Timestamp convertStringToTimestamp(String str) {
        if (Strings.isEmpty(str))
            return null;

        return Dates.getTimestampFromYYMD(str, "-", ":");
    }

    /**
     * Converts a timestamp into the string displayed in a form field, as {@link Timestamp#toString()} prints it.
     * @param timestamp the timestamp, can be null.
     * @return the string, or {@link #noData()} if the timestamp is null.
     */
    default String convertTimestampToString(Timestamp timestamp) {
        if (timestamp == null)
            return noData();

        return timestamp.toString();
    }

    /**
     * Checks a timestamp typed in a form, in the format yyyy-mm-dd hh:mm:ss[.fraction].
     * @param str the string.
     * @return true if the string is a valid timestamp.
     */
    default boolean validateTimestampFormat(String str) {
        SimpleInputTimestampFormat simpleInputTimestampFormat = new SimpleInputTimestampFormat(SimpleInputDateFormat.ElementOrder.YYMD, "-", ":");
        return simpleInputTimestampFormat.validate(str);
    }

    // *************

    /**
     * Returns the format of money values.
     * @return {@link MoneyFormat#DEFAULT_FORMAT} by default.
     * @deprecated Use {@link #getDefaultDecimalValueFormat(DbBeanLocalization)} to print values and
     * {@link #getDefaultDecimalValueParser(int, DbBeanLocalization)} to read them.
     */
    @Deprecated(since = "2.5")
    default MoneyFormat getDefaultMoneyFormat() {
        return MoneyFormat.DEFAULT_FORMAT;
    }

    /**
     * Returns the format used to print decimal values.
     * @param dbBeanLocalization not used by the default implementation.
     * @return {@link DecimalValueFormat#DOT} by default.
     */
    default DecimalValueFormat getDefaultDecimalValueFormat(DbBeanLocalization dbBeanLocalization) {
        return DecimalValueFormat.DOT;
    }

    /**
     * Returns the parser used to read decimal values typed in forms.
     * @param dbBeanLocalization not used by the default implementation.
     * @return {@link #DEFAULT_DECIMAL_VALUE_PARSER} by default.
     */
    default DecimalValueParser getDefaultDecimalValueParser(DbBeanLocalization dbBeanLocalization) {
        return DEFAULT_DECIMAL_VALUE_PARSER;
    }

    /**
     * Returns the parser used to read decimal values with a given number of decimals.
     * @param decimals the number of decimals, strictly positive.
     * @param dbBeanLocalization passed to {@link #getDefaultDecimalValueParser(DbBeanLocalization)}.
     * @return a parser derived from the default parser.
     * @throws IllegalArgumentException if decimals is zero or negative.
     */
    default DecimalValueParser getDefaultDecimalValueParser(int decimals, DbBeanLocalization dbBeanLocalization) {
        if (decimals <= 0)
            throw new IllegalArgumentException("Decimals must be positive");

        return DecimalValueParser.from(getDefaultDecimalValueParser(dbBeanLocalization), decimals);
    }

}
