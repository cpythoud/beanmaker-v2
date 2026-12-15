package org.beanmaker.v2.util;

import javax.naming.Context;
import javax.naming.NameNotFoundException;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;

import java.util.Hashtable;

/**
 * E-mail address helpers.
 * @see EmailValidator
 */
public final class Emails {

    private Emails() { }

    /**
     * Validates the format of an e-mail address.
     * @param emailStr the e-mail address to validate.
     * @return true if the e-mail address validates, false otherwise.
     * @deprecated Use {@link EmailValidator#validate(String)}, to which this function now delegates. It used to
     * reject top-level domains of more than 6 characters.
     */
    @Deprecated(since = "2.5")
    public static boolean validate(String emailStr) {
        return EmailValidator.validate(emailStr);
    }

    /**
     * Checks, with a DNS query, that the domain of an e-mail address has at least one MX (mail exchange) record,
     * i.e., that the domain can receive e-mails. This function performs a network request.
     * @param emailOrDomain an e-mail address, or only its domain.
     * @return true if the domain has MX records, false if it has none, does not exist, or is not a valid domain
     * name.
     * @throws RuntimeException wrapping a {@link NamingException} if the DNS query fails for another reason (no
     * network, timeout, …).
     */
    public static boolean hasAssociatedMxRecords(String emailOrDomain) {
        String domain = emailOrDomain.substring(emailOrDomain.lastIndexOf('@') + 1);
        if (!Domains.validate(domain))
            return false;

        try {
            var env = new Hashtable<String, String>();
            env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.dns.DnsContextFactory");
            var initialDirContext = new InitialDirContext(env);
            Attributes attributes;
            try {
                attributes = initialDirContext.getAttributes(domain, new String[] {"MX"});
            } catch (NameNotFoundException nnfex) {
                return false;
            }
            var attribute = attributes.get("MX");
            return attribute != null && attribute.size() > 0;
        } catch (NamingException nex) {
            throw new RuntimeException(nex);
        }
    }

}
