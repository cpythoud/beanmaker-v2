package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.HtmlCodeFragment;
import org.beanmaker.v2.codegen.html.Tag;

import org.beanmaker.v2.util.DecimalValue;
import org.beanmaker.v2.util.HTMLText;
import org.beanmaker.v2.util.Money;
import org.beanmaker.v2.util.Strings;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * The definition of a cell of a {@link BaseMasterTableView}: the field (which gives the CSS class
 * {@code tb-<field>} of the cell), the displayed content, and optional values used by the browser to sort, filter
 * and sum the column, which can differ from the content.
 * <p>
 * The content is inserted as is: it must already be escaped (the generated {@code FormattedBeanData} classes
 * escape their values). Numbers are sorted as zero-filled strings, so that the browser can sort them as text. The
 * setters return this object, so that calls can be chained.
 * @see BaseMasterTableView#getTableCell(MasterTableCellDefinition)
 */
public class MasterTableCellDefinition {

    private final String fieldName;
    private final String content;
    private String orderingValue = null;
    private String filteringValue = null;
    private String sumValue = null;
    private String extraCssClasses = null;

    /**
     * Creates a cell definition.
     * @param fieldName the name of the field.
     * @param content the content, HTML code.
     */
    public MasterTableCellDefinition(String fieldName, String content) {
        this.fieldName = fieldName;
        this.content = content;
    }

    /**
     * Creates a cell definition whose content is a tag.
     * @param fieldName the name of the field.
     * @param htmlContent the content, rendered immediately.
     */
    public MasterTableCellDefinition(String fieldName, Tag<?> htmlContent) {
        this(fieldName, htmlContent.toString());
    }

    /**
     * Creates a cell definition whose content is a fragment of HTML code.
     * @param fieldName the name of the field.
     * @param htmlContent the content, rendered immediately.
     */
    public MasterTableCellDefinition(String fieldName, HtmlCodeFragment htmlContent) {
        this(fieldName, htmlContent.toString());
    }

    /**
     * Creates the definition of a text cell, sorted and filtered on its content.
     * @param fieldName the name of the field.
     * @param text the content, HTML code.
     * @return the definition.
     */
    public static MasterTableCellDefinition createTextCellDefinition(String fieldName, String text) {
        return new MasterTableCellDefinition(fieldName, text);
    }

    /**
     * Creates the definition of a date cell, sorted on the date in the format yyyy-mm-dd.
     * @param fieldName the name of the field.
     * @param text the formatted date.
     * @param date the date, can be null.
     * @return the definition.
     */
    public static MasterTableCellDefinition createDateCellDefinition(String fieldName, String text, Date date) {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(date);
    }

    /**
     * Creates the definition of a time cell, sorted on the time in the format hh:mm:ss.
     * @param fieldName the name of the field.
     * @param text the formatted time.
     * @param time the time, can be null.
     * @return the definition.
     */
    public static MasterTableCellDefinition createTimeCellDefinition(String fieldName, String text, Time time) {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(time);
    }

    /**
     * Creates the definition of a timestamp cell, sorted on the timestamp as {@link Timestamp#toString()} prints it.
     * @param fieldName the name of the field.
     * @param text the formatted timestamp.
     * @param timestamp the timestamp, can be null.
     * @return the definition.
     */
    public static MasterTableCellDefinition createTimestampCellDefinition(String fieldName, String text, Timestamp timestamp) {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(timestamp);
    }

    /**
     * Creates the definition of a boolean cell, sorted and filtered on yesValue or noValue.
     * @param fieldName the name of the field.
     * @param text the displayed value.
     * @param value the value, can be null.
     * @param yesValue the sort and filter value of true.
     * @param noValue the sort and filter value of false.
     * @return the definition.
     */
    public static MasterTableCellDefinition createBooleanCellDefinition(
            String fieldName,
            String text,
            Boolean value,
            String yesValue,
            String noValue)
    {
        return new MasterTableCellDefinition(fieldName, text)
                .orderingValue(value, yesValue, noValue)
                .filteringValue(value, yesValue, noValue);
    }

    /**
     * Creates the definition of an integer cell, sorted on the zero-filled value.
     * @param fieldName the name of the field.
     * @param text the formatted value.
     * @param value the value, can be null.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled value.
     * @return the definition.
     */
    public static MasterTableCellDefinition createIntegerCellDefinition(
            String fieldName,
            String text,
            Integer value,
            int zeroFilledMaxDigits)
    {
        return createIntegerCellDefinition(
                fieldName,
                text,
                value == null ? null : Long.valueOf(value),
                zeroFilledMaxDigits
        );
    }

    /**
     * Creates the definition of an integer cell, sorted on the zero-filled value.
     * @param fieldName the name of the field.
     * @param text the formatted value.
     * @param value the value, can be null.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled value.
     * @return the definition.
     */
    public static MasterTableCellDefinition createIntegerCellDefinition(
            String fieldName,
            String text,
            Long value,
            int zeroFilledMaxDigits)
    {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(value, zeroFilledMaxDigits);
    }

    /**
     * Creates the definition of a money cell, sorted on the zero-filled number of cents.
     * @param fieldName the name of the field.
     * @param text the formatted value.
     * @param value the value, can be null.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled value.
     * @return the definition.
     * @deprecated Use {@link #createDecimalValueCellDefinition(String, String, DecimalValue, int)} instead.
     */
    @Deprecated(since = "2.5")
    public static MasterTableCellDefinition createMoneyCellDefinition(
            String fieldName,
            String text,
            Money value,
            int zeroFilledMaxDigits)
    {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(value, zeroFilledMaxDigits);
    }

    /**
     * Creates the definition of a decimal value cell, sorted on the zero-filled number of its smallest unit (for
     * example, cents).
     * @param fieldName the name of the field.
     * @param text the formatted value.
     * @param value the value, can be null.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled value.
     * @return the definition.
     */
    public static MasterTableCellDefinition createDecimalValueCellDefinition(
            String fieldName,
            String text,
            DecimalValue value,
            int zeroFilledMaxDigits)
    {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(value, zeroFilledMaxDigits);
    }

    /**
     * Creates the definition of an empty cell.
     * @param fieldName the name of the field.
     * @return the definition.
     */
    public static MasterTableCellDefinition createEmptyCellDefinition(String fieldName) {
        return new MasterTableCellDefinition(fieldName, "");
    }

    /**
     * Creates the definition of a cell whose content is a tag.
     * @param fieldName the name of the field.
     * @param tag the content, rendered immediately.
     * @return the definition.
     */
    public static MasterTableCellDefinition createTagCellDefinition(String fieldName, Tag<?> tag) {
        return new MasterTableCellDefinition(fieldName, tag);
    }

    /**
     * Creates the definition of a cell that displays the escaped name of a bean, sorted and filtered on the name.
     * @param fieldName the name of the field.
     * @param bean the bean, not null.
     * @param localization gives the language of the name.
     * @return the definition.
     */
    public static MasterTableCellDefinition createBeanTextCellDefinition(
            String fieldName,
            DbBeanInterface bean,
            DbBeanLocalization localization)
    {
        return createBeanTextCellDefinition(fieldName, bean, localization.getLanguage());
    }

    /**
     * Creates the definition of a cell that displays the escaped name of a bean, filtered on its zero-filled ID, or on
     * its SID if the bean uses SIDs (to match the options of a filter created by {@link BaseMasterTableView}).
     * @param fieldName the name of the field.
     * @param bean the bean, not null.
     * @param localization gives the language of the name.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled ID.
     * @return the definition.
     */
    public static MasterTableCellDefinition createBeanValueCellDefinition(
            String fieldName,
            DbBeanInterface bean,
            DbBeanLocalization localization,
            int zeroFilledMaxDigits)
    {
        return createBeanValueCellDefinition(fieldName, bean, localization.getLanguage(), zeroFilledMaxDigits);
    }

    /**
     * Creates the definition of a cell that displays the escaped name of a bean, sorted and filtered on the name.
     * @param fieldName the name of the field.
     * @param bean the bean, not null.
     * @param language the language of the name.
     * @return the definition.
     */
    public static MasterTableCellDefinition createBeanTextCellDefinition(
            String fieldName,
            DbBeanInterface bean,
            DbBeanLanguage language)
    {
        return new MasterTableCellDefinition(fieldName, escapeBeanName(bean, language));
    }

    /**
     * Creates the definition of a cell that displays the escaped name of a bean, filtered on its zero-filled ID, or on
     * its SID if the bean uses SIDs.
     * @param fieldName the name of the field.
     * @param bean the bean, not null.
     * @param language the language of the name.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled ID.
     * @return the definition.
     */
    public static MasterTableCellDefinition createBeanValueCellDefinition(
            String fieldName,
            DbBeanInterface bean,
            DbBeanLanguage language,
            int zeroFilledMaxDigits)
    {
        return new MasterTableCellDefinition(fieldName, escapeBeanName(bean, language))
                .filteringValue(getBeanFilteringValue(SidManager.zeroOrSid(bean.getIdOrSid()), zeroFilledMaxDigits));
    }

    /**
     * Returns the value used to filter a column on a bean, for the cells as well as for the options of the filter.
     * @param idOrSid the ID or the SID of the bean.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled ID.
     * @return the SID as is, or the zero-filled ID.
     * @throws IllegalArgumentException if idOrSid is null, blank or negative, or has too many digits.
     */
    static String getBeanFilteringValue(String idOrSid, int zeroFilledMaxDigits) {
        if (SidManager.isSid(idOrSid))
            return idOrSid;

        return Strings.zeroFill(Long.parseLong(idOrSid), zeroFilledMaxDigits);
    }

    /**
     * {@return the name of the field}
     */
    public String fieldName() {
        return fieldName;
    }

    /**
     * {@return the content of the cell, HTML code}
     */
    public String content() {
        return content;
    }

    /**
     * {@return the value used to sort the column, or null to sort on the content}
     */
    public String orderingValue() {
        return orderingValue;
    }

    /**
     * {@return true if a sort value is defined}
     */
    public boolean orderingDefined() {
        return orderingValue != null;
    }

    /**
     * Sets the value used to sort the column.
     * @param orderingValue the value, or null to sort on the content.
     * @return this object.
     */
    public MasterTableCellDefinition orderingValue(String orderingValue) {
        this.orderingValue = orderingValue;
        return this;
    }

    /**
     * Sets the value used to sort the column to a date, in the format yyyy-mm-dd.
     * @param orderingValue the date, or null to sort on the content.
     * @return this object.
     */
    public MasterTableCellDefinition orderingValue(Date orderingValue) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = orderingValue.toString();
        return this;
    }

    /**
     * Sets the value used to sort the column to a time, in the format hh:mm:ss.
     * @param orderingValue the time, or null to sort on the content.
     * @return this object.
     */
    public MasterTableCellDefinition orderingValue(Time orderingValue) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = orderingValue.toString();
        return this;
    }

    /**
     * Sets the value used to sort the column to a timestamp.
     * @param orderingValue the timestamp, or null to sort on the content.
     * @return this object.
     */
    public MasterTableCellDefinition orderingValue(Timestamp orderingValue) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = orderingValue.toString();
        return this;
    }

    /**
     * Sets the value used to sort the column to yesValue or noValue.
     * @param orderingValue the boolean, or null to sort on the content.
     * @param yesValue the sort value of true.
     * @param noValue the sort value of false.
     * @return this object.
     */
    public MasterTableCellDefinition orderingValue(Boolean orderingValue, String yesValue, String noValue) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = orderingValue ? yesValue : noValue;
        return this;
    }

    /**
     * Sets the value used to sort the column to a zero-filled number.
     * @param orderingValue the number, or null to sort on the content.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled value.
     * @return this object.
     */
    public MasterTableCellDefinition orderingValue(Integer orderingValue, int zeroFilledMaxDigits) {
        return orderingValue(orderingValue == null ? null : Long.valueOf(orderingValue), zeroFilledMaxDigits);
    }

    /**
     * Sets the value used to sort the column to a zero-filled number.
     * @param orderingValue the number, or null to sort on the content.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled value.
     * @return this object.
     */
    public MasterTableCellDefinition orderingValue(Long orderingValue, int zeroFilledMaxDigits) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = Strings.zeroFill(orderingValue, zeroFilledMaxDigits);
        return this;
    }

    /**
     * Sets the value used to sort the column to the zero-filled number of cents of a money value.
     * @param orderingValue the value, or null to sort on the content.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled value.
     * @return this object.
     * @deprecated Use {@link #orderingValue(DecimalValue, int)} instead.
     */
    @Deprecated(since = "2.5")
    public MasterTableCellDefinition orderingValue(Money orderingValue, int zeroFilledMaxDigits) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = Strings.zeroFill(orderingValue.getVal(), zeroFilledMaxDigits);
        return this;
    }

    /**
     * Sets the value used to sort the column to the zero-filled number of the smallest unit of a decimal value.
     * @param orderingValue the value, or null to sort on the content.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled value.
     * @return this object.
     */
    public MasterTableCellDefinition orderingValue(DecimalValue orderingValue, int zeroFilledMaxDigits) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = Strings.zeroFill(orderingValue.toLong(), zeroFilledMaxDigits);
        return this;
    }

    /**
     * {@return the value used to filter the column, or null to filter on the content}
     */
    public String filteringValue() {
        return filteringValue;
    }

    /**
     * {@return true if a filter value is defined}
     */
    public boolean filteringDefined() {
        return filteringValue != null;
    }

    /**
     * Sets the value used to filter the column, typically to match the value of an option of a filter drop-down list.
     * @param filteringValue the value, or null to filter on the content.
     * @return this object.
     */
    public MasterTableCellDefinition filteringValue(String filteringValue) {
        this.filteringValue = filteringValue;
        return this;
    }

    /**
     * Sets the value used to filter the column to yesValue or noValue.
     * @param filteringValue the boolean, or null to filter on the content.
     * @param yesValue the filter value of true.
     * @param noValue the filter value of false.
     * @return this object.
     */
    public MasterTableCellDefinition filteringValue(Boolean filteringValue, String yesValue, String noValue) {
        if (filteringValue == null)
            this.filteringValue = null;
        else
            this.filteringValue = filteringValue ? yesValue : noValue;
        return this;
    }

    /**
     * Sets the value used to filter the column to a zero-filled number, typically the ID of a bean.
     * @param filteringValue the number, or null to filter on the content.
     * @param zeroFilledMaxDigits the number of digits of the zero-filled value.
     * @return this object.
     */
    public MasterTableCellDefinition filteringValue(Long filteringValue, int zeroFilledMaxDigits) {
        if (filteringValue == null)
            this.filteringValue = null;
        else
            this.filteringValue = Strings.zeroFill(filteringValue, zeroFilledMaxDigits);
        return this;
    }

    /**
     * {@return the value added to the sum of the column, or null}
     */
    public String sumValue() {
        return sumValue;
    }

    /**
     * {@return true if a sum value is defined}
     */
    public boolean sumDefined() {
        return sumValue != null;
    }

    /**
     * Sets the value added to the sum of the column by the browser.
     * @param sumValue the value, a number, or null for none.
     * @return this object.
     */
    public MasterTableCellDefinition sumValue(String sumValue) {
        this.sumValue = sumValue;
        return this;
    }

    /**
     * Sets the value added to the sum of the column by the browser.
     * @param sumValue the value, not null.
     * @return this object.
     * @deprecated Use {@link #sumValue(DecimalValue)} instead.
     */
    @Deprecated(since = "2.5")
    public MasterTableCellDefinition sumValue(Money sumValue) {
        this.sumValue = Double.toString(sumValue.getDoubleVal());
        return this;
    }

    /**
     * Sets the value added to the sum of the column by the browser.
     * @param sumValue the value, or null for none.
     * @return this object.
     */
    public MasterTableCellDefinition sumValue(DecimalValue sumValue) {
        this.sumValue = sumValue == null ? null : sumValue.toBigDecimal().toPlainString();
        return this;
    }

    /**
     * {@return the extra CSS classes of the cell, or null}
     */
    public String extraCssClasses() {
        return extraCssClasses;
    }

    /**
     * Sets extra CSS classes for the cell.
     * @param extraCssClasses the CSS classes, or null.
     * @return this object.
     */
    public MasterTableCellDefinition extraCssClasses(String extraCssClasses) {
        this.extraCssClasses = extraCssClasses;
        return this;
    }

    private static String escapeBeanName(DbBeanInterface bean, DbBeanLanguage language) {
        String name = bean.getNameForIdNamePairsAndTitles(language);
        if (name == null)
            return null;

        return HTMLText.escapeHTMLtext(name);
    }

}
