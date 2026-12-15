package org.beanmaker.v2.util;

import java.io.IOException;
import java.io.InputStream;

import java.util.Properties;

/**
 * This class gives information about the current Beanmaker version, read from the resource
 * {@code version-beanmaker.properties} of the util module.
 */
public final class Version {

    /** Text before the version number, if any. */
    public static final String PREFIX;
    /** Major version number. */
    public static final int MAJOR;
    /** Minor version number. */
    public static final int MINOR;
    /** Patch number. */
    public static final int PATCH;
    /** Text after the version number, such as {@code SNAPSHOT}, if any. */
    public static final String POSTFIX;

    static {
        Properties version = new Properties();
        try (InputStream inputStream = Version.class.getClassLoader().getResourceAsStream("version-beanmaker.properties")) {
            if (inputStream == null)
                throw new IllegalStateException("Resource version-beanmaker.properties not found");
            version.load(inputStream);
            PREFIX  = version.getProperty("version.prefix");
            MAJOR   = Integer.parseInt(version.getProperty("version.major"));
            MINOR   = Integer.parseInt(version.getProperty("version.minor"));
            PATCH   = Integer.parseInt(version.getProperty("version.patch"));
            POSTFIX = version.getProperty("version.postfix");
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private Version() { }

    /**
     * Returns the version: {@code [PREFIX-]MAJOR.MINOR[.PATCH][-POSTFIX]}, the patch number being left out when it
     * is 0, for example {@code 2.5-SNAPSHOT}.
     * @return the version number
     */
    public static String get() {
        var version = new StringBuilder();
        if (!Strings.isEmpty(PREFIX))
            version.append(PREFIX).append("-");
        version.append(MAJOR).append(".").append(MINOR);
        if (PATCH != 0)
            version.append(".").append(PATCH);
        if (!Strings.isEmpty(POSTFIX))
            version.append("-").append(POSTFIX);
        return version.toString();
    }

}
