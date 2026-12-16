package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbTransaction;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.sql.Blob;
import java.sql.SQLException;

/**
 * Stores new files and creates or updates their records. A file can come from an upload, from the file system or
 * from a database {@link Blob}.
 * <p>
 * To store a file, its internal filename is computed from its original filename, the record is saved if it is new
 * (to obtain its ID), the file is written into its own directory named after the ID, and the record is saved again
 * if it already existed. Directories are created in the default upload directory, or in the alternative directory;
 * when the sub-directory threshold is not 0, they are grouped in sub-directories named {@code P-<id / threshold>}.
 */
public class DbBeanFileCreator {

    /**
     * The prefix of the names of the sub-directories that group file directories.
     */
    public static final String SUBDIR_PREFIX = "P-";

    private final String defaultUploadDir;
    private final String alternateUploadDir;
    private final DbBeanFileInternalFilenameCalculator storedFilenameCalculator;
    private final int newUploadSubDirFileCountThreshold;

    /**
     * Creates a file creator that uses {@link DbBeanFileDefaultInternalFilenameCalculator}.
     * @param defaultUploadDir the default upload directory.
     * @param newUploadSubDirFileCountThreshold the number of file directories per sub-directory, 0 for no
     *        sub-directories.
     */
    public DbBeanFileCreator(String defaultUploadDir, int newUploadSubDirFileCountThreshold) {
        this(defaultUploadDir, new DbBeanFileDefaultInternalFilenameCalculator(), newUploadSubDirFileCountThreshold);
    }

    /**
     * Creates a file creator.
     * @param defaultUploadDir the default upload directory.
     * @param storedFilenameCalculator computes the internal filenames.
     * @param newUploadSubDirFileCountThreshold the number of file directories per sub-directory, 0 for no
     *        sub-directories.
     */
    public DbBeanFileCreator(
            String defaultUploadDir,
            DbBeanFileInternalFilenameCalculator storedFilenameCalculator,
            int newUploadSubDirFileCountThreshold)
    {
        this(defaultUploadDir, null, storedFilenameCalculator, newUploadSubDirFileCountThreshold);
    }

    /**
     * Creates a file creator that stores files in an alternative directory.
     * @param defaultUploadDir the default upload directory.
     * @param alternateUploadDir the alternative directory, recorded in each file record; null or the default upload
     *        directory for none.
     * @param storedFilenameCalculator computes the internal filenames.
     * @param newUploadSubDirFileCountThreshold the number of file directories per sub-directory, 0 for no
     *        sub-directories.
     */
    public DbBeanFileCreator(
            String defaultUploadDir,
            String alternateUploadDir,
            DbBeanFileInternalFilenameCalculator storedFilenameCalculator,
            int newUploadSubDirFileCountThreshold)
    {
        this.defaultUploadDir = defaultUploadDir;
        if (alternateUploadDir == null || alternateUploadDir.equals(defaultUploadDir))
            this.alternateUploadDir = null;
        else
            this.alternateUploadDir = alternateUploadDir;
        this.storedFilenameCalculator = storedFilenameCalculator;
        this.newUploadSubDirFileCountThreshold = newUploadSubDirFileCountThreshold;
    }

    // * Create from web form
    /**
     * Stores an uploaded file. If writing the file fails, a new record is deleted.
     * @param dbBeanFileEditor the editor of the record, new or existing.
     * @param uploadedFile the uploaded file.
     * @return the file record.
     * @throws RuntimeException if the file cannot be written.
     */
    public DbBeanFile create(DbBeanFileEditor dbBeanFileEditor, HttpRequestParameters.UploadedFile uploadedFile) {
        String uploadFilename = uploadedFile.getFilename();
        String internalFilename = storedFilenameCalculator.calc(uploadFilename);

        boolean newRecord = configureEditor(dbBeanFileEditor, uploadFilename, internalFilename, null);

        try {
            uploadedFile.writeFile(new File(getOrCreateUploadDirectory(dbBeanFileEditor), internalFilename));
        } catch (Exception ex) {  // function write() is actually marked as throwing Exception !!!
            if (newRecord)
                dbBeanFileEditor.getAssociatedEditor().delete();
            throw new RuntimeException(ex);
        }

        return getActualDbBeanFile(dbBeanFileEditor, newRecord, null);
    }

    private boolean configureEditor(DbBeanFileEditor dbBeanFileEditor, String filename, String internalFilename, DbTransaction transaction) {
        boolean newRecord = false;

        dbBeanFileEditor.setFilename(filename);
        dbBeanFileEditor.setInternalFilename(internalFilename);

        if (alternateUploadDir != null)
            dbBeanFileEditor.setAltDir(alternateUploadDir);

        if (dbBeanFileEditor.getAssociatedEditor().getId() == 0) {
            if (transaction == null)
                dbBeanFileEditor.getAssociatedEditor().updateDB();
            else
                dbBeanFileEditor.getAssociatedEditor().updateDB(transaction);
            newRecord = true;
        }

        return newRecord;
    }

    private File getOrCreateUploadDirectory(DbBeanFileEditor dbBeanFileEditor) {
        File uploadDirectory = getUploadDirectory(dbBeanFileEditor, defaultUploadDir, newUploadSubDirFileCountThreshold);

        if (!uploadDirectory.exists()) {
            if (!uploadDirectory.mkdirs())
                throw new IllegalArgumentException("Could not create directory: " + uploadDirectory.getAbsolutePath());
        } else if (!uploadDirectory.isDirectory())
            throw new IllegalArgumentException(uploadDirectory.getAbsolutePath() + " is not a directory");

        return uploadDirectory;
    }

    private DbBeanFile getActualDbBeanFile(DbBeanFileEditor dbBeanFileEditor, boolean newRecord, DbTransaction transaction) {
        if (!newRecord) {
            if (transaction == null)
                dbBeanFileEditor.getAssociatedEditor().updateDB();
            else
                dbBeanFileEditor.getAssociatedEditor().updateDB(transaction);
        }

        return dbBeanFileEditor.getDbBeanFile();
    }

    // * Create from file system
    /**
     * Stores a copy of a file of the file system.
     * @param dbBeanFileEditor the editor of the record, new or existing.
     * @param path the file to copy.
     * @param filename the original filename.
     * @return the file record.
     * @throws RuntimeException if the file cannot be copied.
     */
    public DbBeanFile create(DbBeanFileEditor dbBeanFileEditor, Path path, String filename) {
        return create(dbBeanFileEditor, path, filename, null);
    }

    // * Create from file system
    /**
     * Stores a copy of a file of the file system, saving its record inside a transaction. The record is not deleted if
     * the copy fails.
     * @param dbBeanFileEditor the editor of the record, new or existing.
     * @param path the file to copy.
     * @param filename the original filename.
     * @param transaction the transaction, which is not committed, or null for none.
     * @return the file record.
     * @throws RuntimeException if the file cannot be copied.
     */
    public DbBeanFile create(DbBeanFileEditor dbBeanFileEditor, Path path, String filename, DbTransaction transaction) {
        String internalFilename = storedFilenameCalculator.calc(filename);

        boolean newRecord = configureEditor(dbBeanFileEditor, filename, internalFilename, transaction);

        Path dir = getOrCreateUploadDirectory(dbBeanFileEditor).toPath();
        try {
            Files.copy(path, dir.resolve(internalFilename), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ioex) {
            throw new RuntimeException(ioex);
        }

        return getActualDbBeanFile(dbBeanFileEditor, newRecord, transaction);
    }

    // * Create from database
    /**
     * Stores the content of a database {@link Blob} as a file.
     * @param dbBeanFileEditor the editor of the record, new or existing.
     * @param blob the content.
     * @param filename the original filename.
     * @return the file record.
     * @throws RuntimeException if the content cannot be read or written.
     */
    public DbBeanFile create(DbBeanFileEditor dbBeanFileEditor, Blob blob, String filename) {
        return create(dbBeanFileEditor, blob, filename, null);
    }

    // * Create from database
    /**
     * Stores the content of a database {@link Blob} as a file, saving its record inside a transaction. The record is
     * not deleted if writing fails.
     * @param dbBeanFileEditor the editor of the record, new or existing.
     * @param blob the content.
     * @param filename the original filename.
     * @param transaction the transaction, which is not committed, or null for none.
     * @return the file record.
     * @throws RuntimeException if the content cannot be read or written.
     */
    public DbBeanFile create(DbBeanFileEditor dbBeanFileEditor, Blob blob, String filename, DbTransaction transaction) {
        String internalFilename = storedFilenameCalculator.calc(filename);

        boolean newRecord = configureEditor(dbBeanFileEditor, filename, internalFilename, transaction);

        dbBeanFileEditor.makeSureFileExists();
        try {
            InputStream in = blob.getBinaryStream();
            OutputStream out = new FileOutputStream(dbBeanFileEditor.getFile());

            byte[] buff = new byte[4096];
            int len;
            while ((len = in.read(buff)) != -1) {
                out.write(buff, 0, len);
            }

            out.close();
        } catch (SQLException | IOException ex) {
            throw new RuntimeException(ex);
        }

        return getActualDbBeanFile(dbBeanFileEditor, newRecord, transaction);
    }

    /**
     * Returns the directory of a file: {@code <altDir>/<id>} if the record has an alternative directory, otherwise
     * {@code <defaultUploadDir>/<id>}, or {@code <defaultUploadDir>/P-<id / threshold>/<id>} if the threshold is not 0.
     * @param dbBeanFileEditor the editor of the record, which must be in the database.
     * @param defaultUploadDir the default upload directory.
     * @param newUploadSubDirFileCountThreshold the number of file directories per sub-directory, 0 for no
     *        sub-directories.
     * @return the directory.
     */
    public static File getUploadDirectory(DbBeanFileEditor dbBeanFileEditor, String defaultUploadDir, int newUploadSubDirFileCountThreshold) {
        if (dbBeanFileEditor.isAltDirEmpty()) {
            File baseDir;
            if (newUploadSubDirFileCountThreshold == 0)
                baseDir = new File(defaultUploadDir);
            else
                baseDir = new File(defaultUploadDir, SUBDIR_PREFIX + (dbBeanFileEditor.getAssociatedEditor().getId() / newUploadSubDirFileCountThreshold));
            return new File(baseDir, Long.toString(dbBeanFileEditor.getAssociatedEditor().getId()));
        }

        return new File(dbBeanFileEditor.getAltDir(), Long.toString(dbBeanFileEditor.getAssociatedEditor().getId()));
    }

}
