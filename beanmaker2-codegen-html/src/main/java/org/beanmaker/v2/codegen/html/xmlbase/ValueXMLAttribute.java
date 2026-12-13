package org.beanmaker.v2.codegen.html.xmlbase;

/**
 * An attribute with a value, rendered as name="value" (or name='value').
 * <p>
 * Only the quote character used to delimit the value is escaped (as &amp;quot; or &amp;#39;), so that the
 * generated markup is always well-formed. Any other escaping (&amp;, &lt;, &gt;) is the responsibility of the
 * caller: this low-level library does not impose an escaping policy.
 */
public class ValueXMLAttribute extends XMLAttribute {

    public final String value;
    public final boolean useSingleQuotes;

    public ValueXMLAttribute(String name, String value) {
        this(name, value, false);
    }

    public ValueXMLAttribute(String name, String value, boolean useSingleQuotes) {
        super(name);
        this.value = value;
        this.useSingleQuotes = useSingleQuotes;
    }

    @Override
    public String toString() {
        return " " + name + "=" + getQuotedValue();
    }

    private String getQuotedValue() {
        if (useSingleQuotes)
            return "'" + escapeQuote(value, '\'', "&#39;") + "'";

        return "\"" + escapeQuote(value, '"', "&quot;") + "\"";
    }

    private static String escapeQuote(String value, char quote, String entity) {
        if (value == null || value.indexOf(quote) < 0)
            return value;

        return value.replace(String.valueOf(quote), entity);
    }

    public XMLAttribute copy() {
        return new ValueXMLAttribute(name, value, useSingleQuotes);
    }

}
