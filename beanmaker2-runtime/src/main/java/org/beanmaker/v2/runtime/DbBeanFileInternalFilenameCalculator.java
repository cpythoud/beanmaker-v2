package org.beanmaker.v2.runtime;

/**
 * Computes the name under which a file is stored on disk from its original filename.
 */
public interface DbBeanFileInternalFilenameCalculator {

    /**
     * Computes the internal filename.
     * @param orginalFilename the original filename.
     * @return the internal filename.
     */
    String calc(String orginalFilename);
}
