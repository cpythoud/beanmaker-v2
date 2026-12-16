package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.util.DecimalValue;
import org.beanmaker.v2.util.Money;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Duplicates the values of the fields of a bean, when an editor creates a copy of its bean
 * ({@link DbBeanEditorInterface#duplicate(DbTransaction)}).
 * <p>
 * A bean is duplicated field by field. Simple values are copied, but labels, files and referenced beans can be
 * duplicated or shared, depending on the implementation. A duplicator is returned by
 * {@link DbBeanParameters#getBeanDuplicator(DbTransaction, DbBeanLabelBasicFunctions)}.
 * @see DefaultBeanDuplicator
 */
public interface BeanDuplicator {

    /**
     * Duplicates a boolean value.
     * @param value the value, can be null.
     * @return the value of the copy.
     */
    Boolean duplicateBoolean(Boolean value);

    /**
     * Duplicates an integer value.
     * @param value the value, can be null.
     * @return the value of the copy.
     */
    Integer duplicateInteger(Integer value);

    /**
     * Duplicates a long value.
     * @param value the value, can be null.
     * @return the value of the copy.
     */
    Long duplicateLong(Long value);

    /**
     * Duplicates a string value.
     * @param value the value, can be null.
     * @return the value of the copy.
     */
    String duplicateString(String value);

    /**
     * Duplicates a date.
     * @param date the date, can be null.
     * @return the value of the copy.
     */
    Date duplicateDate(Date date);

    /**
     * Duplicates a time.
     * @param time the time, can be null.
     * @return the value of the copy.
     */
    Time duplicateTime(Time time);

    /**
     * Duplicates a timestamp.
     * @param timestamp the timestamp, can be null.
     * @return the value of the copy.
     */
    Timestamp duplicateTimestamp(Timestamp timestamp);

    /**
     * Duplicates a money value.
     * @param money the value, can be null.
     * @return the value of the copy.
     * @deprecated Use {@link #duplicateDecimalValue(DecimalValue)} instead.
     */
    @Deprecated(since = "2.5")
    Money duplicateMoney(Money money);

    /**
     * Duplicates a decimal value.
     * @param value the value, can be null.
     * @return the value of the copy.
     */
    DecimalValue duplicateDecimalValue(DecimalValue value);

    /**
     * Duplicates a label: creates a new label with the same texts.
     * @param label the label.
     * @return the ID of the new label.
     */
    long duplicateLabel(DbBeanLabel label);

    /**
     * Duplicates a label: creates a new label with the same texts.
     * @param idLabel the ID of the label, 0 if there is none.
     * @param transaction the transaction used to read the label.
     * @return the ID of the new label, 0 if idLabel is 0.
     */
    long duplicateLabel(long idLabel, DbTransaction transaction);

    /**
     * Duplicates a bean referenced by the bean being duplicated, and saves the copy.
     * @param editor an editor of the referenced bean.
     * @return the ID of the copy.
     */
    long duplicateBean(DbBeanEditorInterface editor);

    /**
     * Returns the value of a bean reference in the copy.
     * @param id the ID of the referenced bean.
     * @return the ID that the copy references.
     */
    long duplicateIdBean(long id);

    /**
     * Returns the value of a file reference in the copy.
     * @param id the ID of the file.
     * @return the ID of the file that the copy references.
     */
    long duplicateFile(long id);

    /**
     * Returns the version number of a new version of a versioned bean.
     * @param bean the bean, any of its versions.
     * @return the version number following the highest existing version.
     */
    int getNextBeanVersion(VersionedBean bean);

    /**
     * Returns the ID of the first version of a versioned bean.
     * @param bean the bean.
     * @return the ID of the first version, which is the ID of the bean if it is the first version.
     */
    long getOriginalBeanId(VersionedBean bean);

}
