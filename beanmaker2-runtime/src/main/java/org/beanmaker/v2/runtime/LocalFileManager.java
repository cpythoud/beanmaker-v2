package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

/**
 * The functions that give access to the file records of the application.
 * <p>
 * This interface is a remnant of an earlier design: generated code neither implements nor uses it, and relies
 * instead on the static functions of the generated per-package {@code LocalFileManager} class.
 */
public interface LocalFileManager {

    /**
     * Returns a file record.
     * @param id the ID of the record.
     * @return the file record.
     */
    DbBeanFile get(long id);

    /**
     * Returns a file record, or a new one if id is 0.
     * @param id the ID of the record, or 0.
     * @return the file record.
     */
    DbBeanFile getOrCreate(long id);

    /**
     * Checks whether a file record exists.
     * @param id the ID of the record.
     * @return true if it exists.
     */
    boolean isIdOK(long id);

    /**
     * Checks whether a file record exists, inside a transaction.
     * @param id the ID of the record.
     * @param transaction the transaction.
     * @return true if it exists.
     */
    boolean isIdOK(long id, DbTransaction transaction);

    /**
     * Returns the original filename of a file record.
     * @param id the ID of the record.
     * @return the filename.
     */
    String getFilename(long id);

    /**
     * {@return the default upload directory}
     */
    String getDefaultUploadDir();

    /**
     * {@return the internal filename calculator used for new files}
     */
    DbBeanFileInternalFilenameCalculator getDefaultFileStoredFileNameCalculator();

}
