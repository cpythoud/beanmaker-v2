package org.beanmaker.v2.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class VersionTest {

    @Test
    void version() {
        String version = Version.get();
        assertTrue(version.matches("([^-]+-)?\\d+\\.\\d+(\\.\\d+)?(-.+)?"), version);
        assertTrue(version.startsWith(Version.MAJOR + "." + Version.MINOR) || !Strings.isEmpty(Version.PREFIX));
    }

}
