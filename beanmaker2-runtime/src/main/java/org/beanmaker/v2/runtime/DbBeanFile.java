package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.ATag;

import org.beanmaker.v2.util.HTMLText;

import java.io.File;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * A file record of the application: the original filename, and the location of the stored file on disk. The
 * application implements it with its {@code File} bean.
 * @see DbBeanFileCreator
 */
public interface DbBeanFile extends DbBeanInterface {

    /**
     * Creates a link to a file, whose text is its escaped original filename.
     * @param dbBeanFile the file.
     * @return the link.
     */
    static ATag getLink(DbBeanFile dbBeanFile) {
        // * the filename comes from the user: escape it (the link label of the other variant is not escaped)
        return new ATag(HTMLText.escapeHTMLtext(dbBeanFile.getFilename()), dbBeanFile.getFileUrl());
    }

    /**
     * Creates a link to a file.
     * @param dbBeanFile the file.
     * @param linkLabel the text of the link, not escaped.
     * @return the link.
     */
    static ATag getLink(DbBeanFile dbBeanFile, String linkLabel) {
        return new ATag(linkLabel, dbBeanFile.getFileUrl());
    }

    /**
     * {@return the code of the file}
     */
    String getCode();
    /**
     * {@return the original filename, as uploaded}
     */
    String getFilename();
    /**
     * {@return the name of the stored file on disk}
     */
    String getInternalFilename();
    /**
     * {@return the alternative directory of the file, or an empty value if it is stored in the default upload
     * directory}
     */
    String getAltDir();

    /**
     * {@return true if the file is stored in the default upload directory}
     */
    boolean isAltDirEmpty();

    /**
     * {@return the stored file}
     */
    File getFile();
    /**
     * {@return the URL at which the file can be downloaded, typically served by a download servlet of the application}
     */
    String getFileUrl();

    /**
     * {@return the date of the last modification of the record}
     */
    Date getModificationDate();
    /**
     * {@return the time of the last modification of the record}
     */
    Timestamp getModificationTimestamp();

}
