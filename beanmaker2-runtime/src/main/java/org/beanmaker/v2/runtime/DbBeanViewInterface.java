package org.beanmaker.v2.runtime;

/**
 * A view on a bean, identified by its ID or SID.
 */
public interface DbBeanViewInterface {

    /**
     * Sets the ID of the bean to 0, so that the view shows a new bean.
     */
    void resetId();

    /**
     * Sets the bean shown by the view.
     * @param id the ID of the bean, 0 for a new bean.
     */
    void setId(long id);

    /**
     * Sets the bean shown by the view, from a string that contains its ID or its SID.
     * @param idOrSid the ID or the SID of the bean.
     * @see SidManager#getId(org.beanmaker.v2.database.sql.DbExecutor, String, DbBeanParameters)
     */
    void setIdOrSid(String idOrSid);

    /**
     * {@return the ID of the bean, 0 for a new bean}
     */
    long getId();

    /**
     * {@return the SID of the bean}
     */
    String getSid();

    /**
     * {@return the SID of the bean if it uses SIDs, its ID otherwise}
     */
    String getIdOrSid();

}
