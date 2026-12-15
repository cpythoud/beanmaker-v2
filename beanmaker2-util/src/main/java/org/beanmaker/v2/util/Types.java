package org.beanmaker.v2.util;

import java.lang.reflect.InvocationTargetException;

import java.util.ArrayList;
import java.util.List;

/**
 * Reflection and typing helpers. The runtime and the generated code use {@link #createInstanceOf(String, Class)} to
 * load classes whose names are only known at run time, such as the database provider or the table classes.
 */
public final class Types {

    private Types() { }

    /**
     * Copies a List of a subtype into a List of one of its supertypes. Java generics do not allow a
     * {@code List<Sub>} to be used as a {@code List<Super>}; this function creates a new, modifiable, List that can.
     * @param supertypes list to copy.
     * @param <T> the supertype.
     * @return a new modifiable List containing the same elements.
     */
    public static <T> List<T> getSubtypeList(List<? extends T> supertypes) {
        return new ArrayList<>(supertypes);
    }

    /**
     * Creates an instance of a class from its name, using its public no-argument constructor, and checks that it
     * is of the expected type.
     * @param className the fully qualified name of the class to instantiate.
     * @param interfaceClass the expected type (interface or class) of the instance.
     * @param <T> the expected type.
     * @return a new instance of the class.
     * @throws IllegalArgumentException if the class cannot be found, or is not a subtype of
     * {@code interfaceClass}.
     * @throws IllegalStateException if the class has no accessible no-argument constructor, or cannot be
     * instantiated (abstract class, exception thrown by the constructor, …). The cause is attached.
     */
    public static <T> T createInstanceOf(String className, Class<T> interfaceClass) {
        Class<?> clazz;
        try {
            clazz = Class.forName(className);
        } catch (ClassNotFoundException ex) {
            throw new IllegalArgumentException("No class found with the specified name: " + className, ex);
        }

        if (!interfaceClass.isAssignableFrom(clazz))
            throw new IllegalArgumentException(className + " doesn't implement or extend " + interfaceClass.getName());

        try {
            return interfaceClass.cast(clazz.getDeclaredConstructor().newInstance());
        } catch (NoSuchMethodException ex) {
            throw new IllegalStateException(className + " doesn't have a no-argument constructor", ex);
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException ex) {
            throw new IllegalStateException("Failed to create an instance of class: " + className, ex);
        }
    }

    /**
     * Checks if an object is an instance of a type.
     * @param object to check, not null.
     * @param interfaceClass the type (interface or class).
     * @return true if object is an instance of {@code interfaceClass}.
     * @deprecated Use {@code interfaceClass.isInstance(object)}, or the {@code instanceof} operator when the type is
     * known at compile time.
     */
    @Deprecated(since = "2.5")
    public static boolean implementsInterface(Object object, Class<?> interfaceClass) {
        return interfaceClass.isAssignableFrom(object.getClass());
    }

}
