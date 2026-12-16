package org.beanmaker.v2.runtime.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a generated class that is generated only once and then belongs to the application developer, who can
 * edit it.
 * @see DoNotEdit
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR})
public @interface Editable {

    /**
     * {@return the name of the code generator}
     */
    String generator();
    /**
     * {@return the version of the code generator}
     */
    String version();
    /**
     * {@return the date of generation}
     */
    String date();
    /**
     * {@return a comment; empty by default}
     */
    String comment() default "";

}
