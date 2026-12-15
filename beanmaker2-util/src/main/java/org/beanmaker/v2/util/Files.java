package org.beanmaker.v2.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;

import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLDecoder;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Path;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Static functions to work with files and file names, and to read class path resources.
 * <p>
 * The name of this class clashes with {@link java.nio.file.Files}; the functions that only wrap
 * {@code java.nio.file.Files} are kept for compatibility.
 */
public final class Files {

    private Files() { }

    /**
     * Checks if a file name has an extension, as evidenced by a dot character in the file name that is neither its
     * first nor its last character. If {@code filename} is a path, only its last element (after the last / or \)
     * is considered: {@code .bashrc}, {@code file.} and {@code dir.d/file} have no extension.
     * @param filename to check.
     * @return true if filename has an extension, false otherwise.
     * @see Files#hasExtension(File)
     */
    public static boolean hasExtension(String filename) {
        String name = getNamePart(filename);
        int lastDotPosition = name.lastIndexOf('.');
        return lastDotPosition > 0 && lastDotPosition < name.length() - 1;
    }

    private static String getNamePart(String path) {
        int lastSeparator = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return path.substring(lastSeparator + 1);
    }

    /**
     * Checks if a file has an extension, as evidenced by a dot character in its name that is neither the first
     * nor the last character of the name.
     * @param file to check.
     * @return true if the corresponding filename has an extension, false otherwise.
     * @see Files#hasExtension(String)
     */
    public static boolean hasExtension(File file) {
        return hasExtension(file.getName());
    }

    /**
     * Returns the extension of a filename: the characters after its last dot, see {@link #hasExtension(String)}.
     * The case is preserved.
     * @param filename which extension we are interested in.
     * @return filename's extension, without the dot.
     * @throws java.lang.IllegalArgumentException if the filename has no extension
     * @see Files#hasExtension(String)
     * @see Files#getExtension(File)
     */
    public static String getExtension(String filename) {
        if (!hasExtension(filename))
            throw new IllegalArgumentException("File has no extension");

        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * Returns the extension of a filename.
     * @param file which extension we are interested in.
     * @return file's extension.
     * @throws java.lang.IllegalArgumentException if the filename has no extension
     * @see Files#hasExtension(File)
     * @see Files#getExtension(String)
     */
    public static String getExtension(File file) {
        return getExtension(file.getName());
    }

    /**
     * Checks a filename extension against a list of acceptable extensions. The extension of the file name is
     * converted to lowercase before the check.
     * @param filename to be checked.
     * @param extensions list of acceptable extensions, in lowercase and without the dot.
     * @return true if filename has an extension and this extension match at least one of the allowed extensions.
     * @see Files#isFileExtensionOK(File, List)
     */
    public static boolean isFileExtensionOK(String filename, List<String> extensions) {
        if (!hasExtension(filename))
            return false;

        String extension = getExtension(filename).toLowerCase(Locale.ROOT);

        return extensions.contains(extension);
    }

    /**
     * Checks a file's extension against a list of acceptable extensions. The extension of the file name is
     * converted to lowercase before the check.
     * @param file to be checked.
     * @param extensions list of acceptable extensions, in lowercase and without the dot.
     * @return true if the file has an extension and this extension match at least one of the allowed extensions.
     * @see Files#isFileExtensionOK(String, List)
     */
    public static boolean isFileExtensionOK(File file, List<String> extensions) {
        return isFileExtensionOK(file.getName(), extensions);
    }

    /**
     * Removes the extension (and its dot) from a filename. Follows the same rules as {@link #hasExtension(String)}:
     * {@code .bashrc} is returned unchanged.
     * @param filename to be stripped of its extension.
     * @return filename without its extension, or filename itself if it has no extension.
     * @throws NullPointerException if filename is {@code null}.
     */
    public static String removeFileExtension(String filename) {
        if (filename == null)
            throw new NullPointerException("Filename cannot be null");

        if (!hasExtension(filename))
            return filename;

        return filename.substring(0, filename.lastIndexOf('.'));
    }

    /**
     * Replaces the extension of a given filename if it matches the specified old extension. The extensions are
     * compared and replaced as plain suffixes, case-sensitively: include the dot in both or in neither.
     *
     * @param filename the name of the file whose extension is to be replaced
     * @param oldExt the old extension that should be replaced, such as {@code ".jpeg"}
     * @param newExt the new extension to be applied to the filename, such as {@code ".jpg"}
     * @return the filename with the new extension
     * @throws IllegalArgumentException if the filename does not have the specified old extension
     */
    public static String replaceExtension(String filename, String oldExt, String newExt) {
        if (filename.endsWith(oldExt)) {
            return filename.substring(0, filename.length() - oldExt.length()) + newExt;
        }

        throw new IllegalArgumentException("Filename " + filename + " does not have extension " + oldExt);
    }

    /**
     * Writes a String to a UTF-8 text file, replacing the file if it exists.
     * Equivalent to {@code java.nio.file.Files.writeString(file.toPath(), s)}, except that I/O errors are unchecked.
     * @param s text to be written to file.
     * @param file into which the text is to be written
     * @throws UncheckedIOException if the file cannot be written.
     * @see Files#write(String, File, String)
     */
    public static void write(String s, File file) {
        write(s, file, StandardCharsets.UTF_8);
    }

    /**
     * Writes a String to a text file, replacing the file if it exists.
     * @param s text to be written to file.
     * @param file into which the text is to be written
     * @param encoding of the resulting file, the name of a {@link Charset}
     * @throws UncheckedIOException if the file cannot be written.
     * @throws java.nio.charset.UnsupportedCharsetException if the encoding is not supported.
     * @see Files#write(String, File)
     */
    public static void write(String s, File file, String encoding) {
        write(s, file, Charset.forName(encoding));
    }

    private static void write(String s, File file, Charset charset) {
        try {
            java.nio.file.Files.writeString(file.toPath(), s, charset);
        } catch (IOException ioex) {
            throw new UncheckedIOException(ioex);
        }
    }

    /**
     * Create an empty file or replace an existing file with an empty file
     * @param file to be created or made empty.
     * @throws IllegalStateException if an existing file cannot be deleted, or the file cannot be created.
     * @throws RuntimeException wrapping an IOException if the file cannot be created.
     */
    public static void createEmptyFile(File file) {
        if (file.exists() && !file.delete())
            throw new IllegalStateException("Could not delete preexisting file");

        try {
            if (!file.createNewFile())
                throw new IllegalStateException("Could not create file");
        } catch (IOException ioex) {
            throw new RuntimeException(ioex);
        }
    }

    /**
     * Downloads a file from a URL into a directory.
     * @param fileURL HTTP URL of the file to be downloaded
     * @param destinationDir path of the directory to save the file
     * @throws IOException if something goes wrong
     * @see #downloadFile(String, Path)
     */
    public static void downloadFile(String fileURL, String destinationDir) throws IOException {
        downloadFile(fileURL, Path.of(destinationDir));
    }

    /**
     * Downloads a file from a URL into a directory. The name of the file is taken from the
     * {@code Content-Disposition} header if there is one, from the last element of the URL path otherwise. Only the
     * last element of that name is used, so the file is always created inside {@code destinationDir}. An existing
     * file with the same name is replaced.
     * @param fileURL HTTP URL of the file to be downloaded
     * @param destinationDir path of the directory to save the file
     * @throws IOException if the server does not answer with HTTP 200 (OK), if no file name can be determined, or
     * if the download or the file creation fails.
     */
    public static void downloadFile(String fileURL, Path destinationDir) throws IOException {
        var uri = URI.create(fileURL);
        var connection = (HttpURLConnection) uri.toURL().openConnection();
        try {
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK)
                throw new IOException("File download failed. HTTP code: " + responseCode);

            String dispositionHeader = connection.getHeaderField("Content-Disposition");
            String fileName;
            if (dispositionHeader != null) {
                fileName = getFilenameFromContentDisposition(dispositionHeader);
                if (fileName == null)
                    throw new IOException("Content-Disposition header does not contain filename information");
            } else {
                fileName = uri.getPath() == null ? "" : uri.getPath();
            }
            fileName = getSafeFilename(fileName);

            try (
                    InputStream in = connection.getInputStream();
                    var out = new FileOutputStream(destinationDir.resolve(fileName).toFile())
            ) {
                in.transferTo(out);
            }
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Extracts the file name from the value of a {@code Content-Disposition} header. {@code filename*} (RFC 5987,
     * percent-encoded) takes precedence over {@code filename}; quotes around the value are removed.
     * @param header value of the Content-Disposition header.
     * @return the file name, as sent by the server (it can contain a path), or {@code null} if there is none.
     */
    static String getFilenameFromContentDisposition(String header) {
        String filename = null;
        for (String parameter: header.split(";")) {
            int equalSign = parameter.indexOf('=');
            if (equalSign == -1)
                continue;

            String name = parameter.substring(0, equalSign).strip().toLowerCase(Locale.ROOT);
            String value = unquote(parameter.substring(equalSign + 1).strip());
            if (name.equals("filename*")) {
                // * charset'language'percent-encoded-value, e.g. UTF-8''na%C3%AFve.txt
                int secondQuote = value.indexOf('\'', value.indexOf('\'') + 1);
                if (secondQuote != -1) {
                    Charset charset;
                    try {
                        charset = Charset.forName(value.substring(0, value.indexOf('\'')));
                    } catch (IllegalArgumentException ex) {
                        charset = StandardCharsets.UTF_8;
                    }
                    // * URLDecoder turns + into a space, which RFC 5987 does not use
                    return URLDecoder.decode(value.substring(secondQuote + 1).replace("+", "%2B"), charset);
                }
            } else if (name.equals("filename")) {
                filename = value;
            }
        }
        return filename;
    }

    private static String unquote(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\""))
            return value.substring(1, value.length() - 1);
        return value;
    }

    /**
     * Keeps only the last element of a file name received from outside, so that it cannot designate a file
     * outside the intended directory.
     * @param fileName the file name, possibly containing / or \.
     * @return the last element of the file name.
     * @throws IOException if there is no usable file name.
     */
    static String getSafeFilename(String fileName) throws IOException {
        String name = getNamePart(fileName).strip();
        if (name.isEmpty() || name.equals(".") || name.equals(".."))
            throw new IOException("Cannot determine a file name for the download: " + fileName);
        return name;
    }

    /**
     * Reads the content of a UTF-8 resource file using the specified file name
     * and returns it as a string. The name is resolved by the class loader of this class, from the root of the
     * class path (no leading /).
     *
     * @param fileName the name of the resource file
     * @return the content of the resource file as a string
     * @throws IllegalArgumentException if the file is not found
     */
    public static String readResourceFile(String fileName) {
        return readResourceFile(fileName, StandardCharsets.UTF_8);
    }

    /**
     * Reads the content of a resource file using the specified file name and encoding,
     * and returns it as a string. The name is resolved by the class loader of this class, from the root of the
     * class path (no leading /).
     *
     * @param fileName  the name of the resource file
     * @param encoding  the character encoding of the resource file
     * @return the content of the resource file as a string
     * @throws IllegalArgumentException if the file is not found
     */
    public static String readResourceFile(String fileName, Charset encoding) {
        try (var inputStream = Files.class.getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream == null)
                throw new IllegalArgumentException("File not found! " + fileName);

            return new String(inputStream.readAllBytes(), encoding);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read file " + fileName, e);
        }
    }


    /**
     * Reads the content of a UTF-8 resource file using the specified file name and returns it as a list of lines.
     * The name is resolved as in {@link #readResourceFile(String)}.
     *
     * @param fileName the name of the resource file
     * @return the content of the resource file as a list of strings
     * @throws IllegalArgumentException if the file is not found
     */
    public static List<String> readResourceFileToList(String fileName) {
        return readResourceFileToList(fileName, StandardCharsets.UTF_8);
    }

    /**
     * Reads the content of a resource file using the specified file name and returns it as a list of lines.
     * The name is resolved as in {@link #readResourceFile(String)}.
     *
     * @param fileName the name of the resource file
     * @param encoding the character encoding of the resource file
     * @return the content of the resource file as a list of strings
     * @throws IllegalArgumentException if the file is not found
     */
    public static List<String> readResourceFileToList(String fileName, Charset encoding) {
        var inputStream = Files.class.getClassLoader().getResourceAsStream(fileName);
        if (inputStream == null)
            throw new IllegalArgumentException("File not found! " + fileName);

        try (var isr = new InputStreamReader(inputStream, encoding);
            var reader = new BufferedReader(isr)) {
            return reader.lines().collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file " + fileName, e);
        }
    }

    /**
     * Represents detailed information about a file.
     *
     * This class encapsulates the file path and the file name.
     *
     * @param path The path of the file.
     * @param fileName The name of the file.
     */
    public record FileDetail(Path path, String fileName) { }

    /**
     * Retrieves a single file from the specified directory.
     * If there are no files or more than one file in the directory,
     * an IllegalStateException is thrown.
     *
     * @param directory the directory to search for a single file
     * @return a FileDetail object representing the single file in the directory
     * @throws IOException if an I/O error occurs accessing the directory
     * @throws IllegalStateException if zero or more than one file is found in the directory
     */
    public static FileDetail getSingleFile(Path directory) throws IOException {
        try (DirectoryStream<Path> stream = java.nio.file.Files.newDirectoryStream(directory)) {
            Iterator<Path> iterator = stream.iterator();

            if (!iterator.hasNext())
                throw new IllegalStateException("No files found in the directory");

            Path file = iterator.next();

            if (iterator.hasNext())
                throw new IllegalStateException("More than one file found in the directory");

            return new FileDetail(file, file.getFileName().toString());
        }
    }

    /**
     * Generates a new name for a duplicated file by augmenting the base
     * name with a numerical suffix or incrementing an existing one: {@code report.pdf} becomes
     * {@code report (1).pdf}, and {@code report (1).pdf} becomes {@code report (2).pdf}.
     *
     * @param filename the original file name
     * @return a new file name for the duplicated file with an incremented suffix
     */
    public static String nameForDuplicatedFile(String filename) {
        String extension = "";
        if (hasExtension(filename))
            extension = "." + getExtension(filename);
        String baseName = removeFileExtension(filename);

        return augmentFilename(baseName) + extension;
    }

    private static String augmentFilename(String filename) {
        if (DUPLICATED_FILE_PATTERN.matcher(filename).matches()) {
            int lastDigit = filename.lastIndexOf("(");
            String baseName = filename.substring(0, lastDigit);
            String digit = filename.substring(lastDigit + 1, filename.length() - 1);
            int newDigit = Integer.parseInt(digit) + 1;
            return baseName + "(" + newDigit + ")";
        }
        return filename + " (1)";
    }

    private static final Pattern DUPLICATED_FILE_PATTERN = Pattern.compile("(.*) \\((\\d+)\\)$");

}
