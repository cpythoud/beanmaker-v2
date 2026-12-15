package org.beanmaker.v2.util;

import java.util.regex.Pattern;

/**
 * Domain name helpers.
 */
public final class Domains {

    // * Labels of 1 to 63 letters, digits and hyphens, not starting or ending with a hyphen; the top-level domain is
    // * made of letters, or is an internationalized (xn--) label.
    private static final Pattern DOMAIN_PATTERN = Pattern.compile(
            "^(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)+(?:[a-z]{2,63}|xn--[a-z0-9-]{1,59})$",
            Pattern.CASE_INSENSITIVE);

    private static final int MAX_LENGTH = 253;

    private Domains() { }

    /**
     * Checks the format of a fully qualified domain name, such as {@code example.com} or {@code mail.example.co.uk}:
     * at least two labels separated by dots, each label made of 1 to 63 ASCII letters, digits and hyphens, not
     * starting or ending with a hyphen, a top-level domain made of letters, and at most 253 characters in all.
     * Internationalized domain names must be in their ASCII ({@code xn--}) form (see {@link java.net.IDN}).
     * @param domainStr the domain name to check.
     * @return true if the domain name has a valid format, false otherwise.
     */
    public static boolean validate(String domainStr) {
        return domainStr.length() <= MAX_LENGTH && DOMAIN_PATTERN.matcher(domainStr).matches();
    }

}
