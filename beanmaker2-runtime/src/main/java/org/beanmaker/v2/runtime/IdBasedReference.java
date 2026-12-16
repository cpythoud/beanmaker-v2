package org.beanmaker.v2.runtime;

import org.beanmaker.v2.util.Strings;

/**
 * An object identified by a database {@code ID}, and possibly by a secure ID (SID).
 * <p>
 * This is the root of the reference interfaces implemented by beans and editors. The whole HTML layer identifies
 * beans with the string returned by {@link #getIdOrSid()}.
 * @see SidManager
 */
public interface IdBasedReference {

    /**
     * {@return the database ID of the object, or 0 for an object that is not stored in the database yet}
     */
    long getId();

    /**
     * Returns the secure ID (SID) of the object. Only beans whose table has an {@code sid} field have one.
     * @return the SID of the object.
     * @throws UnsupportedOperationException if the object has no SID, which is the default.
     */
    default String getSid() {
        throw new UnsupportedOperationException("No SID available for this element");
    }

    /**
     * Returns the identifier that should be shown outside the application, in HTML code, URLs and JSON responses:
     * the SID if the object uses SIDs, its ID otherwise. The default implementation returns the ID; generated beans
     * that use SIDs override it.
     * @return the SID or the ID of the object, as a string.
     */
    default String getIdOrSid() {
        return Long.toString(getId());
    }

}
