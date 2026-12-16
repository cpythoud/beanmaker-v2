package org.beanmaker.v2.runtime;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Builds the result of the {@code toString()} methods of generated beans and editors:
 * {@code [ClassName #id, field1=value1, field2=value2]}.
 */
public class ToStringMaker {

    private final String javaClass;
    private final long databaseID;

    private final Map<String, String> fields = new LinkedHashMap<String, String>();

    /**
     * Creates a builder for a bean.
     * @param bean the bean.
     */
    public ToStringMaker(DbBeanInterface bean) {
        javaClass = bean.getClass().getName();
        databaseID = bean.getId();
    }

    /**
     * Creates a builder for an editor.
     * @param editor the editor.
     */
    public ToStringMaker(DbBeanEditor editor) {
        javaClass = editor.getClass().getName();
        databaseID = editor.getId();
    }

    /**
     * Creates a builder.
     * @param javaClassName the name of the class, displayed first.
     * @param beanID the ID, displayed after the class name.
     */
    public ToStringMaker(String javaClassName, long beanID) {
        javaClass = javaClassName;
        databaseID = beanID;
    }

    /**
     * Adds a field; the fields are displayed in the order they are added.
     * @param name the name of the field.
     * @param value the value, displayed as "null" if it is null.
     */
    public void addField(String name, String value) {
        fields.put(name, Objects.requireNonNullElse(value, "null"));
    }

    /**
     * Adds a field; the fields are displayed in the order they are added.
     * @param name the name of the field.
     * @param value the value, displayed with its toString() method, or as "null" if it is null.
     */
    public void addField(String name, Object value) {
        if (value == null)
            fields.put(name, "null");
        else
            addField(name, value.toString());
    }

    /**
     * Adds a field; the fields are displayed in the order they are added.
     * @param name the name of the field.
     * @param value the value.
     */
    public void addField(String name, boolean value) {
        addField(name, Boolean.toString(value));
    }

    /**
     * Adds a field; the fields are displayed in the order they are added.
     * @param name the name of the field.
     * @param value the value.
     */
    public void addField(String name, int value) {
        addField(name, Integer.toString(value));
    }

    /**
     * Adds a field; the fields are displayed in the order they are added.
     * @param name the name of the field.
     * @param value the value.
     */
    public void addField(String name, long value) {
        addField(name, Long.toString(value));
    }

    /**
     * {@return the description of the bean, with the fields added so far}
     */
    @Override
    public String toString() {
        StringBuilder buf = new StringBuilder();
        buf.append("[").append(javaClass).append(" #").append(databaseID);

        for (var mapEntry: fields.entrySet())
            buf.append(", ").append(mapEntry.getKey()).append("=").append(mapEntry.getValue());

        buf.append("]");
        return buf.toString();
    }

}
