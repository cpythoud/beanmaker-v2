package org.beanmaker.v2.runtime;

import java.io.File;

/**
 * The editor of a file record, used by {@link DbBeanFileCreator} to store new files. The application implements it
 * with the editor of its {@code File} bean.
 */
public interface DbBeanFileEditor {

    /**
     * {@return the editor of the record, used to save and delete it}
     */
    DbBeanEditor getAssociatedEditor();

    /**
     * {@return the code of the file}
     */
    String getCode();
    /**
     * {@return the original filename}
     */
    String getFilename();
    /**
     * {@return the name of the stored file on disk}
     */
    String getInternalFilename();
    /**
     * {@return the alternative directory of the file}
     */
    String getAltDir();

    /**
     * Sets the code of the file.
     * @param code the code.
     */
    void setCode(String code);
    /**
     * Sets the original filename.
     * @param filename the filename.
     */
    void setFilename(String filename);
    /**
     * Sets the name of the stored file on disk.
     * @param internalFilename the name.
     */
    void setInternalFilename(String internalFilename);
    /**
     * Sets the alternative directory of the file, in which it is stored instead of the default upload directory.
     * @param altDir the directory.
     */
    void setAltDir(String altDir);

    /**
     * {@return true if the file is stored in the default upload directory}
     */
    boolean isAltDirEmpty();

    /**
     * {@return the file record, read-only}
     */
    DbBeanFile getDbBeanFile();

    /**
     * {@return the stored file}
     */
    File getFile();

    /**
     * Creates the directory of the stored file, and the file itself, if they do not exist.
     */
    void makeSureFileExists();

}
