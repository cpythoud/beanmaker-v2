package org.beanmaker.v2.runtime;

/**
 * An {@link IdBasedReference} that can also be identified by a <em>code</em>: a human-readable identifier stored in
 * a {@code code} field.
 * <p>
 * The code is unique in the table ({@link #hasBeanUniqueCodeField()}), or unique among the latest versions of a
 * versioned bean ({@link #hasVersionedBeanCodeField()}). Generated beans override the default methods when their
 * table has a code field.
 */
public interface CodeBasedReference extends IdBasedReference {

    /**
     * {@return true if the table has a code field whose values are unique in the table; false by default}
     */
    default boolean hasBeanUniqueCodeField() {
        return false;
    }

    /**
     * {@return true if the bean is versioned and has a code field whose values are unique among the latest versions;
     * false by default}
     */
    default boolean hasVersionedBeanCodeField() {
        return false;
    }

    /**
     * {@return true if the bean has a code field of either kind}
     */
    default boolean hasBeanCodeField() {
        return hasBeanUniqueCodeField() || hasVersionedBeanCodeField();
    }

    /**
     * Returns the code of the object.
     * @return the code.
     * @throws UnsupportedOperationException if the object has no code field, which is the default.
     */
    default String getCode() {
        throw new UnsupportedOperationException("bean doesn't contain a code field");
    }

}
