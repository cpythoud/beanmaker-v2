package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbAccess;
import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.runtime.dbutil.SingleElements;

/**
 * Implemented by the read-only beans whose table has the versioning fields {@code bean_version} and
 * {@code id_original_bean}.
 * <p>
 * The versions of a bean are records of the same table. The first version has an {@code id_original_bean} of 0
 * (NULL); the next ones reference the first version. The static functions are the implementations used by generated
 * code.
 * @see VersionedBeanEditor
 */
public interface VersionedBean extends IdBasedReference {

    /**
     * {@return the version number of the bean}
     */
    int getBeanVersion();

    /**
     * {@return the ID of the first version of the bean, or 0 if this is the first version}
     */
    long getIdOriginalBean();

    /**
     * {@return the ID of the latest version of the bean}
     */
    long getIdLatestVersionedBean();

    /**
     * Returns the ID of the latest version of the bean.
     * @param transaction the transaction to use.
     * @return the ID of the latest version.
     */
    long getIdLatestVersionedBean(DbTransaction transaction);

    /**
     * {@return true if the bean is the latest version}
     */
    boolean isLatestVersionedBean();

    /**
     * Checks whether the bean is the latest version.
     * @param transaction the transaction to use.
     * @return true if the bean is the latest version.
     */
    boolean isLatestVersionedBean(DbTransaction transaction);

    /**
     * Checks whether a change to the bean requires a new version. Generated code calls
     * {@code isNewBeanVersionRequired()} in {@code BeanParameters}, which returns false unless it is overridden.
     * @return true if a new version must be created instead of updating the bean.
     */
    boolean needsNewBeanVersion();

    /**
     * Checks whether a change to the bean requires a new version.
     * @param transaction the transaction to use.
     * @return true if a new version must be created instead of updating the bean.
     */
    boolean needsNewBeanVersion(DbTransaction transaction);

    /**
     * {@return true if versioning is active for this bean; true by default}
     */
    default boolean isBeanVersioningActive() {
        return true;
    }

    /**
     * Returns the ID of the latest version of a bean.
     * @param bean the bean, any of its versions.
     * @param parameters the parameters of the bean.
     * @param dbAccess the database access.
     * @return the ID of the latest version; the ID of the bean if it has only one version.
     */
    static long getIdLatestVersionedBean(VersionedBean bean, DbBeanParameters parameters, DbAccess dbAccess) {
        long idLatest = getIdLatest(dbAccess, parameters.getDatabaseTableName(), getOriginalID(bean));
        if (idLatest == 0)
            return bean.getId();
        return idLatest;
    }

    /**
     * Returns the ID of the latest version of a bean.
     * @param bean the bean, any of its versions.
     * @param parameters the parameters of the bean.
     * @param transaction the transaction to use.
     * @return the ID of the latest version; the ID of the bean if it has only one version.
     */
    static long getIdLatestVersionedBean(VersionedBean bean, DbBeanParameters parameters, DbTransaction transaction) {
        long idLatest = getIdLatest(transaction, parameters.getDatabaseTableName(), getOriginalID(bean));
        if (idLatest == 0)
            return bean.getId();
        return idLatest;
    }

    // TODO: rewrite by composing other functions in this class
    /**
     * Checks whether a bean is its latest version.
     * @param bean the bean.
     * @param parameters the parameters of the bean.
     * @param dbAccess the database access.
     * @return true if the bean is the latest version.
     * @throws AssertionError if the bean is not a first version and no version of it is found.
     */
    static boolean isLatestVersionedBean(VersionedBean bean, DbBeanParameters parameters, DbAccess dbAccess) {
        long idLatest = getIdLatest(dbAccess, parameters.getDatabaseTableName(), getOriginalID(bean));
        return isTheLatestBean(bean, idLatest);
    }

    // TODO: rewrite by composing other functions in this class
    /**
     * Checks whether a bean is its latest version.
     * @param bean the bean.
     * @param parameters the parameters of the bean.
     * @param transaction the transaction to use.
     * @return true if the bean is the latest version.
     * @throws AssertionError if the bean is not a first version and no version of it is found.
     */
    static boolean isLatestVersionedBean(VersionedBean bean, DbBeanParameters parameters, DbTransaction transaction) {
        long idLatest = getIdLatest(transaction, parameters.getDatabaseTableName(), getOriginalID(bean));
        return isTheLatestBean(bean, idLatest);
    }

    private static long getIdLatest(DbAccess dbAccess, String table, long originalID) {
        return SingleElements.getID(
                "SELECT id FROM %s WHERE id_original_bean=? ORDER BY bean_version DESC LIMIT 1".formatted(table),
                stat -> stat.setLong(1, originalID),
                dbAccess
        );
    }

    private static long getIdLatest(DbTransaction transaction, String table, long originalID) {
        return SingleElements.getID(
                "SELECT id FROM %s WHERE id_original_bean=? ORDER BY bean_version DESC LIMIT 1".formatted(table),
                stat -> stat.setLong(1, originalID),
                transaction
        );
    }

    private static long getOriginalID(VersionedBean bean) {
        return bean.getIdOriginalBean() == 0 ? bean.getId() : bean.getIdOriginalBean();
    }

    private static boolean isTheLatestBean(VersionedBean bean, long idLatest) {
        if (idLatest == 0) {
            if (bean.getIdOriginalBean() == 0)
                return true;

            throw new AssertionError("Impossible: at least one bean version should exist");
        }
        return idLatest == bean.getId();
    }

}
