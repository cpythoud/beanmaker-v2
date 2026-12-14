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

public interface DbBeanFormatter {

    DecimalValueParser DEFAULT_DECIMAL_VALUE_PARSER =
            DecimalValueParser.builder().addSeparators(".", ",").addDecorator(" ").build();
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

    default String formatString(String text) {
        if (text == null)
            return noData();

        return escapeDataValue(text);
    }

    default String formatString(String text, DbBeanLocalization dbBeanLocalization) {
        return formatString(text);
    }

    default String formatDate(Date date, DbBeanLocalization dbBeanLocalization) {
        if (date == null)
            return noData();

        return DateFormat.getDateInstance(DateFormat.LONG, dbBeanLocalization.getLocale()).format(date);
    }

    default String formatTime(Time time, DbBeanLocalization dbBeanLocalization) {
        if (time == null)
            return noData();

        return DateFormat.getTimeInstance(DateFormat.LONG, dbBeanLocalization.getLocale()).format(time);
    }

    default String formatTimestamp(Timestamp timestamp, DbBeanLocalization dbBeanLocalization) {
        if (timestamp == null)
            return noData();

        return DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.LONG, dbBeanLocalization.getLocale()).format(timestamp);
    }

    default String formatBoolean(Boolean value, DbBeanLocalization dbBeanLocalization) {
        if (value == null)
            return noData();

        if (value)
            return dbBeanLocalization.getLabel("true_value");

        return dbBeanLocalization.getLabel("false_value");
    }

    default String formatInteger(Integer value, DbBeanLocalization dbBeanLocalization) {
        if (value == null)
            return noData();

        return value.toString();
    }

    default String formatInt(Integer value, DbBeanLocalization dbBeanLocalization) {
        return formatInteger(value, dbBeanLocalization);
    }

    default String formatLong(Long value, DbBeanLocalization dbBeanLocalization) {
        if (value == null)
            return noData();

        return value.toString();
    }

    /**
     * @deprecated Use {@link #formatDecimalValue(DecimalValue, DecimalValueFormat, DbBeanLocalization)} instead.
     */
    @Deprecated(since = "2.5")
    default String formatMoney(Money value, DbBeanLocalization dbBeanLocalization) {
        if (value == null)
            return noData();

        return value.toString();
    }

    default String formatBean(DbBeanInterface bean, DbBeanLocalization dbBeanLocalization) {
        if (bean == null)
            return noData();

        return escapeDataValue(bean.getNameForIdNamePairsAndTitles(dbBeanLocalization.getLanguage()));
    }

    default String formatLabel(DbBeanLabel label, DbBeanLocalization dbBeanLocalization) {
        return formatLabel(label, dbBeanLocalization.getLanguage());
    }

    default String formatLabel(DbBeanLabel label, DbBeanLanguage language) {
        if (label == null || !label.hasDataFor(language))
            return noData();

        return label.get(language);
    }

    default String formatSafeLabel(DbBeanLabel label, DbBeanLocalization dbBeanLocalization) {
        return formatSafeLabel(label, dbBeanLocalization.getLanguage());
    }

    default String formatSafeLabel(DbBeanLabel label, DbBeanLanguage language) {
        String text = label.getSafeValue(language);
        if (Strings.isEmpty(text))
            text = noData();

        return text;
    }

    default String formatFile(DbBeanFile file, DbBeanLocalization dbBeanLocalization) {
        if (file == null)
            return noData();

        return escapeDataValue(file.getFilename());
    }

    default String formatFileLink(DbBeanFile file, DbBeanLocalization dbBeanLocalization) {
        if (file == null)
            return noData();

        return new ATag(escapeDataValue(file.getFilename()), file.getFileUrl()).toString();
    }

    default String formatDecimalValue(DecimalValue value, DecimalValueFormat format, DbBeanLocalization dbBeanLocalization) {
        if (value == null)
            return noData();

        return format.format(value);
    }

    default String noData() {
        return "";
    }

    // *************

    default Date convertStringToDate(String str) {
        if (Strings.isEmpty(str))
            return null;

        return Dates.getDateFromYYMD(str, "-");
    }

    default String convertDateToString(Date date) {
        if (date == null)
            return noData();

        return date.toString();
    }

    default boolean validateDateFormat(String str) {
        SimpleInputDateFormat simpleInputDateFormat = new SimpleInputDateFormat(SimpleInputDateFormat.ElementOrder.YYMD, "-");
        return simpleInputDateFormat.validate(str);
    }

    default Time convertStringToTime(String str) {
        if (Strings.isEmpty(str))
            return null;

        return Dates.getTimeFromString(str, ":");
    }

    default String convertTimeToString(Time time) {
        if (time == null)
            return noData();

        return time.toString();
    }

    default boolean validateTimeFormat(String str) {
        SimpleInputTimeFormat simpleInputTimeFormat = new SimpleInputTimeFormat(":");
        return simpleInputTimeFormat.validate(str);
    }

    default Timestamp convertStringToTimestamp(String str) {
        if (Strings.isEmpty(str))
            return null;

        return Dates.getTimestampFromYYMD(str, "-", ":");
    }

    default String convertTimestampToString(Timestamp timestamp) {
        if (timestamp == null)
            return noData();

        return timestamp.toString();
    }

    default boolean validateTimestampFormat(String str) {
        SimpleInputTimestampFormat simpleInputTimestampFormat = new SimpleInputTimestampFormat(SimpleInputDateFormat.ElementOrder.YYMD, "-", ":");
        return simpleInputTimestampFormat.validate(str);
    }

    // *************

    /**
     * @deprecated Use {@link #getDefaultDecimalValueFormat(DbBeanLocalization)} to print values and
     * {@link #getDefaultDecimalValueParser(int, DbBeanLocalization)} to read them.
     */
    @Deprecated(since = "2.5")
    default MoneyFormat getDefaultMoneyFormat() {
        return MoneyFormat.DEFAULT_FORMAT;
    }

    default DecimalValueFormat getDefaultDecimalValueFormat(DbBeanLocalization dbBeanLocalization) {
        return DecimalValueFormat.DOT;
    }

    default DecimalValueParser getDefaultDecimalValueParser(DbBeanLocalization dbBeanLocalization) {
        return DEFAULT_DECIMAL_VALUE_PARSER;
    }

    default DecimalValueParser getDefaultDecimalValueParser(int decimals, DbBeanLocalization dbBeanLocalization) {
        if (decimals <= 0)
            throw new IllegalArgumentException("Decimals must be positive");

        return DecimalValueParser.from(getDefaultDecimalValueParser(dbBeanLocalization), decimals);
    }

}
