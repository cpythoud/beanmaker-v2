package org.beanmaker.v2.util;

/**
 * Binary memory size units, in bytes.
 */
public final class MemorySizes {

    /** One kibibyte: 1024 bytes. */
    public static final long KB = 1024;
    /** One mebibyte: 1024 KB. */
    public static final long MB = KB * KB;
    /** One gibibyte: 1024 MB. */
    public static final long GB = KB * MB;
    /** One tebibyte: 1024 GB. */
    public static final long TB = KB * GB;

    private MemorySizes() { }

}
