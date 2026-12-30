package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.util.DecimalValue;
import org.beanmaker.v2.util.Money;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * The default {@link BeanDuplicator}.
 * <p>
 * It copies simple values (dates, times and timestamps are copied into new objects), creates a new label for each
 * label field, and keeps the same references: a referenced bean or file is shared by the bean and its copy, not
 * duplicated. To duplicate referenced beans, generated editors call {@link #duplicateBean(DbBeanEditorInterface)},
 * typically from {@code extraDuplicatingActions()}.
 */
public class DefaultBeanDuplicator implements BeanDuplicator {

    private final DbTransaction transaction;
    private final DbBeanLabelBasicFunctions labelBasicFunctions;
    private final DbBeanParameters parameters;

    /**
     * Creates a duplicator.
     * @param transaction the transaction in which the duplication happens; used to create the labels, to save the
     *                    duplicated beans and to compute version numbers.
     * @param labelBasicFunctions the label functions of the application.
     * @param parameters the parameters of the duplicated bean.
     */
    public DefaultBeanDuplicator(
            DbTransaction transaction,
            DbBeanLabelBasicFunctions labelBasicFunctions,
            DbBeanParameters parameters)
    {
        this.transaction = transaction;
        this.labelBasicFunctions = labelBasicFunctions;
        this.parameters = parameters;
    }

    /**
     * {@inheritDoc}
     * @return the same value.
     */
    @Override
    public Boolean duplicateBoolean(Boolean value) {
        return value;
    }

    /**
     * {@inheritDoc}
     * @return the same value.
     */
    @Override
    public Integer duplicateInteger(Integer value) {
        return value;
    }

    /**
     * {@inheritDoc}
     * @return the same value.
     */
    @Override
    public Long duplicateLong(Long value) {
        return value;
    }

    /**
     * {@inheritDoc}
     * @return the same value.
     */
    @Override
    public String duplicateString(String value) {
        return value;
    }

    /**
     * {@inheritDoc}
     * @return a new object with the same value, or null.
     */
    @Override
    public Date duplicateDate(Date date) {
        return DBUtil.copy(date);
    }

    /**
     * {@inheritDoc}
     * @return a new object with the same value, or null.
     */
    @Override
    public Time duplicateTime(Time time) {
        return DBUtil.copy(time);
    }

    /**
     * {@inheritDoc}
     * @return a new object with the same value, or null.
     */
    @Override
    public Timestamp duplicateTimestamp(Timestamp timestamp) {
        return DBUtil.copy(timestamp);
    }

    /**
     * {@inheritDoc}
     * @return the same value, since Money is immutable.
     * @deprecated Use {@link #duplicateDecimalValue(DecimalValue)} instead.
     */
    @Deprecated(since = "2.5")
    @Override
    public Money duplicateMoney(Money money) {
        return money;  // * Money is immutable
    }

    /**
     * {@inheritDoc}
     * @return the same value, since DecimalValue is immutable.
     */
    @Override
    public DecimalValue duplicateDecimalValue(DecimalValue value) {
        return value;  // * DecimalValue is immutable
    }

    /**
     * {@inheritDoc}
     * <p>
     * The label is created in the transaction given to the constructor.
     */
    @Override
    public long duplicateLabel(DbBeanLabel label) {
        return labelBasicFunctions.duplicateLabel(label, transaction);
    }

    /**
     * {@inheritDoc}
     * <p>
     * The label is read in the given transaction, and created in the transaction given to the constructor.
     */
    public long duplicateLabel(long idLabel, DbTransaction transaction) {
        if (idLabel == 0)
            return 0;

        return duplicateLabel(labelBasicFunctions.getLabel(idLabel, transaction));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long duplicateBean(DbBeanEditorInterface editor) {
        var duplicata = editor.duplicate(transaction);
        duplicata.updateDB(transaction);
        return duplicata.getId();
    }

    /**
     * {@inheritDoc}
     * @return the same ID: the copy references the same bean.
     */
    public long duplicateIdBean(long id) {
        return id;
    }

    /**
     * {@inheritDoc}
     * @return the same ID: the copy references the same file, which is not duplicated.
     */
    @Override
    public long duplicateFile(long id) {
        return id;  // * Intended default: the file is shared
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getNextBeanVersion(VersionedBean bean) {
        long id = getOriginalBeanId(bean);
        return transaction.processQuery(
                "SELECT MAX(bean_version) FROM %s WHERE id=? OR id_original_bean=?"
                        .formatted(parameters.getDatabaseTableName()),
                stat -> {
                    stat.setLong(1, id);
                    stat.setLong(2, id);
                },
                rs -> {
                    rs.next();
                    return rs.getInt(1) + 1;
                }
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getOriginalBeanId(VersionedBean bean) {
        long id = bean.getIdOriginalBean();
        if (id == 0)
            return bean.getId();
        return id;
    }

}
