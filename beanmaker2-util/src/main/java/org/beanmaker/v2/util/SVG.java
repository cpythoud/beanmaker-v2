package org.beanmaker.v2.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Removes size attributes from SVG documents so that they scale to their container. The documents are processed as
 * text: the first {@code width="…"}, {@code height="…"} and {@code viewBox="…"} attributes with numeric values
 * are removed, wherever they are.
 */
public final class SVG {

    /** The MIME type of SVG documents. */
    public static final String SVG_MIME_TYPE = "image/svg+xml";

    private SVG() { }

    // ! This and similar functions below it only work if the attributes to be removed are actually present !
    // TODO: fix function to ensure that the removed attributes are indeed part of the svg tag
    /**
     * Removes the first numeric width and height attributes from an SVG document.
     * @param svg the SVG document.
     * @return the document without these attributes.
     */
    public static String removeWidthAndHeight(String svg) {
        return svg.replaceFirst("width=\"\\d+(\\.\\d+)?\"", "")
                .replaceFirst("height=\"\\d+(\\.\\d+)?\"", "");
    }

    /**
     * Reads an SVG file and removes its first numeric width and height attributes.
     * @param path of the SVG file (UTF-8).
     * @return the document without these attributes.
     * @throws IOException if the file cannot be read.
     */
    public static String removeWidthAndHeight(Path path) throws IOException {
        return removeWidthAndHeight(java.nio.file.Files.readString(path));
    }

    /**
     * Reads an SVG file and removes its first numeric width and height attributes.
     * @param file the SVG file (UTF-8).
     * @return the document without these attributes.
     * @throws IOException if the file cannot be read.
     */
    public static String removeWidthAndHeight(File file) throws IOException {
        return removeWidthAndHeight(file.toPath());
    }

    /**
     * Copies an SVG file without its first numeric width and height attributes.
     * @param path of the SVG file (UTF-8).
     * @param targetFile the file to create or replace.
     * @throws IOException if a file cannot be read or written.
     */
    public static void removeWidthAndHeight(Path path, Path targetFile) throws IOException {
        java.nio.file.Files.writeString(targetFile, removeWidthAndHeight(path));
    }

    /**
     * Copies an SVG file without its first numeric width and height attributes.
     * @param file the SVG file (UTF-8).
     * @param targetFile the file to create or replace.
     * @throws IOException if a file cannot be read or written.
     */
    public static void removeWidthAndHeight(File file, File targetFile) throws IOException {
        removeWidthAndHeight(file.toPath(), targetFile.toPath());
    }

    /**
     * Copies an SVG file without its first numeric width and height attributes.
     * @param svgFile path of the SVG file (UTF-8).
     * @param targetFile path of the file to create or replace.
     * @throws IOException if a file cannot be read or written.
     */
    public static void removeWidthAndHeight(String svgFile, String targetFile) throws IOException {
        removeWidthAndHeight(Path.of(svgFile), Path.of(targetFile));
    }

    // ! This and similar functions below it only work if the attribute to be removed is actually present !
    // TODO: fix function to ensure that the removed attribute is indeed part of the svg tag
    /**
     * Removes the first viewBox attribute made of four non-negative numbers from an SVG document.
     * @param svg the SVG document.
     * @return the document without this attribute.
     */
    public static String removeViewBox(String svg) {
        return svg.replaceFirst(
                "viewBox=\"\\d+(\\.\\d+)? \\d+(\\.\\d+)? \\d+(\\.\\d+)? \\d+(\\.\\d+)?\"",
                ""
        );
    }

    /**
     * Reads an SVG file and removes its first numeric viewBox attribute.
     * @param path of the SVG file (UTF-8).
     * @return the document without this attribute.
     * @throws IOException if the file cannot be read.
     */
    public static String removeViewBox(Path path) throws IOException {
        return removeViewBox(java.nio.file.Files.readString(path));
    }

    /**
     * Reads an SVG file and removes its first numeric viewBox attribute.
     * @param file the SVG file (UTF-8).
     * @return the document without this attribute.
     * @throws IOException if the file cannot be read.
     */
    public static String removeViewBox(File file) throws IOException {
        return removeViewBox(file.toPath());
    }

    /**
     * Copies an SVG file without its first numeric viewBox attribute.
     * @param path of the SVG file (UTF-8).
     * @param targetFile the file to create or replace.
     * @throws IOException if a file cannot be read or written.
     */
    public static void removeViewBox(Path path, Path targetFile) throws IOException {
        java.nio.file.Files.writeString(targetFile, removeViewBox(path));
    }

    /**
     * Copies an SVG file without its first numeric viewBox attribute.
     * @param file the SVG file (UTF-8).
     * @param targetFile the file to create or replace.
     * @throws IOException if a file cannot be read or written.
     */
    public static void removeViewBox(File file, File targetFile) throws IOException {
        removeViewBox(file.toPath(), targetFile.toPath());
    }

    /**
     * Copies an SVG file without its first numeric viewBox attribute.
     * @param svgFile path of the SVG file (UTF-8).
     * @param targetFile path of the file to create or replace.
     * @throws IOException if a file cannot be read or written.
     */
    public static void removeViewBox(String svgFile, String targetFile) throws IOException {
        removeViewBox(Path.of(svgFile), Path.of(targetFile));
    }

}
