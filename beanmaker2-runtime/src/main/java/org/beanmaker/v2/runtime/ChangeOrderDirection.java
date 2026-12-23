package org.beanmaker.v2.runtime;

/**
 * The moves of a bean in its item order, as received by the servlet operation {@code order}.
 * <p>
 * {@link #UP} and {@link #DOWN} move the bean by one position; {@link #AFTER} and {@link #BEFORE} move it next to
 * another bean, the <em>companion</em>.
 */
public enum ChangeOrderDirection {
    /**
     * Move the bean one position up, before the previous bean.
     * @deprecated Use {@link #BEFORE}. Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    UP,
    /**
     * Move the bean one position down, after the next bean.
     * @deprecated Use {@link #AFTER}. Will be removed in a future version.
     */
    @Deprecated(since = "2.5", forRemoval = true)
    DOWN,
    /** Move the bean just after the companion bean. */
    AFTER,
    /** Move the bean just before the companion bean. */
    BEFORE
}
