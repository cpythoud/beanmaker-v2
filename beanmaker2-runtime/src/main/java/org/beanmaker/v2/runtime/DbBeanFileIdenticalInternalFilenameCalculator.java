package org.beanmaker.v2.runtime;

/**
 * An internal filename calculator that keeps the original filename.
 */
public class DbBeanFileIdenticalInternalFilenameCalculator implements DbBeanFileInternalFilenameCalculator {

    /**
     * {@inheritDoc}
     */
    @Override
    public String calc(String originalFilename) {
        return originalFilename;
    }
}
