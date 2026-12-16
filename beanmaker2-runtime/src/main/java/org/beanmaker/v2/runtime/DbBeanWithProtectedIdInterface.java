package org.beanmaker.v2.runtime;

/**
 * Implemented by beans protected by a {@link DbBeanProtectedIdManager}.
 * <p>
 * This is an older mechanism, kept for compatibility. Use SIDs in new code (see {@link SidManager}).
 */
public interface DbBeanWithProtectedIdInterface extends DbBeanInterface { }
