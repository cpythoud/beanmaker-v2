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

public class MasterTableCellDefinition {

    private final String fieldName;
    private final String content;
    private String orderingValue = null;
    private String filteringValue = null;
    private String sumValue = null;
    private String extraCssClasses = null;

    public MasterTableCellDefinition(String fieldName, String content) {
        this.fieldName = fieldName;
        this.content = content;
    }

    public MasterTableCellDefinition(String fieldName, Tag<?> htmlContent) {
        this(fieldName, htmlContent.toString());
    }

    public MasterTableCellDefinition(String fieldName, HtmlCodeFragment htmlContent) {
        this(fieldName, htmlContent.toString());
    }

    public static MasterTableCellDefinition createTextCellDefinition(String fieldName, String text) {
        return new MasterTableCellDefinition(fieldName, text);
    }

    public static MasterTableCellDefinition createDateCellDefinition(String fieldName, String text, Date date) {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(date);
    }

    public static MasterTableCellDefinition createTimeCellDefinition(String fieldName, String text, Time time) {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(time);
    }

    public static MasterTableCellDefinition createTimestampCellDefinition(String fieldName, String text, Timestamp timestamp) {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(timestamp);
    }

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

    public static MasterTableCellDefinition createIntegerCellDefinition(
            String fieldName,
            String text,
            Long value,
            int zeroFilledMaxDigits)
    {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(value, zeroFilledMaxDigits);
    }

    /**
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

    public static MasterTableCellDefinition createDecimalValueCellDefinition(
            String fieldName,
            String text,
            DecimalValue value,
            int zeroFilledMaxDigits)
    {
        return new MasterTableCellDefinition(fieldName, text).orderingValue(value, zeroFilledMaxDigits);
    }

    public static MasterTableCellDefinition createEmptyCellDefinition(String fieldName) {
        return new MasterTableCellDefinition(fieldName, "");
    }

    public static MasterTableCellDefinition createTagCellDefinition(String fieldName, Tag<?> tag) {
        return new MasterTableCellDefinition(fieldName, tag);
    }

    public static MasterTableCellDefinition createBeanTextCellDefinition(
            String fieldName,
            DbBeanInterface bean,
            DbBeanLocalization localization)
    {
        return createBeanTextCellDefinition(fieldName, bean, localization.getLanguage());
    }

    public static MasterTableCellDefinition createBeanValueCellDefinition(
            String fieldName,
            DbBeanInterface bean,
            DbBeanLocalization localization,
            int zeroFilledMaxDigits)
    {
        return createBeanValueCellDefinition(fieldName, bean, localization.getLanguage(), zeroFilledMaxDigits);
    }

    public static MasterTableCellDefinition createBeanTextCellDefinition(
            String fieldName,
            DbBeanInterface bean,
            DbBeanLanguage language)
    {
        return new MasterTableCellDefinition(fieldName, escapeBeanName(bean, language));
    }

    public static MasterTableCellDefinition createBeanValueCellDefinition(
            String fieldName,
            DbBeanInterface bean,
            DbBeanLanguage language,
            int zeroFilledMaxDigits)
    {
        return new MasterTableCellDefinition(fieldName, escapeBeanName(bean, language))
                .filteringValue(bean.getId(), zeroFilledMaxDigits);
    }

    public String fieldName() {
        return fieldName;
    }

    public String content() {
        return content;
    }

    public String orderingValue() {
        return orderingValue;
    }

    public boolean orderingDefined() {
        return orderingValue != null;
    }

    public MasterTableCellDefinition orderingValue(String orderingValue) {
        this.orderingValue = orderingValue;
        return this;
    }

    public MasterTableCellDefinition orderingValue(Date orderingValue) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = orderingValue.toString();
        return this;
    }

    public MasterTableCellDefinition orderingValue(Time orderingValue) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = orderingValue.toString();
        return this;
    }

    public MasterTableCellDefinition orderingValue(Timestamp orderingValue) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = orderingValue.toString();
        return this;
    }

    public MasterTableCellDefinition orderingValue(Boolean orderingValue, String yesValue, String noValue) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = orderingValue ? yesValue : noValue;
        return this;
    }

    public MasterTableCellDefinition orderingValue(Integer orderingValue, int zeroFilledMaxDigits) {
        return orderingValue(orderingValue == null ? null : Long.valueOf(orderingValue), zeroFilledMaxDigits);
    }

    public MasterTableCellDefinition orderingValue(Long orderingValue, int zeroFilledMaxDigits) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = Strings.zeroFill(orderingValue, zeroFilledMaxDigits);
        return this;
    }

    /**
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

    public MasterTableCellDefinition orderingValue(DecimalValue orderingValue, int zeroFilledMaxDigits) {
        if (orderingValue == null)
            this.orderingValue = null;
        else
            this.orderingValue = Strings.zeroFill(orderingValue.toLong(), zeroFilledMaxDigits);
        return this;
    }

    public String filteringValue() {
        return filteringValue;
    }

    public boolean filteringDefined() {
        return filteringValue != null;
    }

    public MasterTableCellDefinition filteringValue(String filteringValue) {
        this.filteringValue = filteringValue;
        return this;
    }

    public MasterTableCellDefinition filteringValue(Boolean filteringValue, String yesValue, String noValue) {
        if (filteringValue == null)
            this.filteringValue = null;
        else
            this.filteringValue = filteringValue ? yesValue : noValue;
        return this;
    }

    public MasterTableCellDefinition filteringValue(Long filteringValue, int zeroFilledMaxDigits) {
        if (filteringValue == null)
            this.filteringValue = null;
        else
            this.filteringValue = Strings.zeroFill(filteringValue, zeroFilledMaxDigits);
        return this;
    }

    public String sumValue() {
        return sumValue;
    }

    public boolean sumDefined() {
        return sumValue != null;
    }

    public MasterTableCellDefinition sumValue(String sumValue) {
        this.sumValue = sumValue;
        return this;
    }

    /**
     * @deprecated Use {@link #sumValue(DecimalValue)} instead.
     */
    @Deprecated(since = "2.5")
    public MasterTableCellDefinition sumValue(Money sumValue) {
        this.sumValue = Double.toString(sumValue.getDoubleVal());
        return this;
    }

    public MasterTableCellDefinition sumValue(DecimalValue sumValue) {
        this.sumValue = sumValue == null ? null : sumValue.toBigDecimal().toPlainString();
        return this;
    }

    public String extraCssClasses() {
        return extraCssClasses;
    }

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
