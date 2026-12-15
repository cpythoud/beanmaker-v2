package org.beanmaker.v2.util;

/**
 * Reflection helper.
 * @deprecated Use {@link Types#createInstanceOf(String, Class)}, which also checks the type of the instance:
 * {@code Types.createInstanceOf(className, Object.class)}.
 */
@Deprecated(since = "2.5")
public final class Classes {

    private Classes() { }

    /**
     * Instantiates an object of the specified class using its no-argument constructor.
     *
     * @param className the fully qualified name of the class to instantiate
     * @return a new instance of the specified class
     * @throws RuntimeException if the class cannot be found, accessed, or instantiated
     * @deprecated Use {@code Types.createInstanceOf(className, Object.class)}.
     */
    @Deprecated(since = "2.5")
    public static Object instantiateClass(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            return clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Cannot instantiate class: " + className, e);
        }
    }

}
