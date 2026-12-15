package org.beanmaker.v2.util;

import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import java.nio.charset.StandardCharsets;

import java.text.Normalizer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Static functions for common string manipulations.
 * <p>
 * This is one of the most used classes of Beanmaker: generated code calls {@link #isEmpty(String)},
 * {@link #getIntVal(String)} and {@link #getLongVal(String)}, and the code generator relies on the case conversion
 * functions. Unless stated otherwise, the functions throw a {@link NullPointerException} when passed a
 * {@code null} String.
 */
public final class Strings {

    private static final Pattern EMPTY = Pattern.compile("\\s*");
    private static final Pattern NEW_LINES = Pattern.compile("\\n|\\r\\n|\\r");
    private static final Pattern NEW_LINES_AND_TABS = Pattern.compile("\\n|\\r\\n|\\r|\\t");
    private static final Pattern WHITE_SPACE = Pattern.compile("\\s+");
    private static final Pattern DIACRITICAL_MARKS = Pattern.compile("\\p{M}");

    private Strings() { }

    /**
     * Checks if a String is empty. A String is considered empty if it is {@code null}, if its length is zero, or if
     * it contains only white space characters as defined by the regular expression class {@code \s}: spaces,
     * tabulations, line breaks, vertical tabulations and form feeds.
     * <p>
     * Unlike {@link String#isBlank()}, other Unicode white space characters (such as the non-breaking space) are not
     * considered empty.
     * @param string to be checked.
     * @return true if string is empty as per the above definition, false otherwise.
     */
    public static boolean isEmpty(String string) {
        return string == null || EMPTY.matcher(string).matches();
    }

    /**
     * Capitalizes a String: returns a String identical to {@code string} except that its first character is
     * converted to uppercase.
     * @param string to be capitalized.
     * @return capitalized String, or {@code string} itself if it is empty.
     */
    public static String capitalize(String string) {
        if (string.isEmpty())
            return string;

        return string.substring(0, 1).toUpperCase() + string.substring(1);
    }

    /**
     * Uncapitalizes a String: returns a String identical to {@code string} except that its first character is
     * converted to lowercase.
     * @param string to be uncapitalized.
     * @return uncapitalized String, or {@code string} itself if it is empty.
     */
    public static String uncapitalize(String string) {
        if (string.isEmpty())
            return string;

        return string.substring(0, 1).toLowerCase() + string.substring(1);
    }

    /**
     * Camelizes a String by suppressing underscores and capitalizing the following letter.
     * Given a String of the form 'some_kind_of_string', this function returns a String of the form 'SomeKindOfString'.
     * Each part is converted to lowercase before being capitalized: 'SOME_STRING' becomes 'SomeString'.
     * This function is mostly used in programs that generate or manipulate source code.
     * @param string to be camelized.
     * @return camelized String, starting with an uppercase letter.
     * @throws java.lang.IllegalArgumentException if the String contains anything but alphanumeric ASCII characters
     * and underscores, or the String starts or ends with an underscore character, or the String contains two
     * consecutive underscore characters.
     * @see #uncamelize(String)
     */
    public static String camelize(String string) {
        if (!string.matches("^[a-zA-Z0-9_]+$"))
            throw new IllegalArgumentException("Illegal identifier character");
        if (string.startsWith("_"))
            throw new IllegalArgumentException("String cannot start with underscore character");
        if (string.contains("__"))
            throw new IllegalArgumentException("String cannot contain two consecutive underscore characters");
        if (string.endsWith("_"))
            throw new IllegalArgumentException("String cannot end with underscore character");

        var buf = new StringBuilder();
        for (String part: string.split("_"))
            buf.append(capitalize(part.toLowerCase()));
        return buf.toString();
    }

    /**
     * Uncamelizes a String by transforming any uppercase letter to its lowercase equivalent and preceding it by an
     * underscore (except for the first character).
     * Given a String of the form 'someKindOfString' or 'SomeKindOfString', this function returns a String of the
     * form 'some_kind_of_string'.
     * This function is mostly used in programs that generate or manipulate source code.
     * @param string to be uncamelized.
     * @return uncamelized String.
     * @throws java.lang.IllegalArgumentException if the String contains anything but alphanumeric ASCII characters.
     * @see #camelize(String)
     */
    public static String uncamelize(String string) {
        if (!string.matches("^[a-zA-Z0-9]+$"))
            throw new IllegalArgumentException("Illegal identifier character");

        var buf = new StringBuilder();
        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            if (i > 0 && c >= 'A' && c <= 'Z')
                buf.append('_');
            buf.append(c);
        }
        return buf.toString().toLowerCase();
    }

    /**
     * Transforms a String into an int value. If the String is {@code null} or cannot be converted to an int (this
     * includes Strings with leading or trailing spaces, decimals, and values out of the int range),
     * returns 0.
     * <p>
     * Generated code uses this function to convert form input that has already been validated.
     * @param string to be converted.
     * @return the int value represented by the String or 0 if the value cannot be extracted.
     */
    public static int getIntVal(String string) {
        try {
            return Integer.parseInt(string);
        } catch (NumberFormatException nfex) {
            return 0;
        }
    }

    /**
     * Transforms a String into a long value. If the String is {@code null} or cannot be converted to a long (this
     * includes Strings with leading or trailing spaces, decimals, and values out of the long range),
     * returns 0.
     * <p>
     * Generated code uses this function to convert form input that has already been validated.
     * @param string to be converted.
     * @return the long value represented by the String or 0 if the value cannot be extracted.
     */
    public static long getLongVal(String string) {
        try {
            return Long.parseLong(string);
        } catch (NumberFormatException nfex) {
            return 0;
        }
    }

    /**
     * Transforms a String into a float value. If the String is {@code null} or cannot be converted to a float,
     * returns 0. The String is parsed by {@link Float#parseFloat(String)}.
     * @param string to be converted.
     * @return the float value represented by the String or 0 if the value cannot be extracted.
     */
    public static float getFloatVal(String string) {
        if (string == null)
            return 0.0f;

        try {
            return Float.parseFloat(string);
        } catch (NumberFormatException nfex) {
            return 0.0f;
        }
    }

    /**
     * Transforms a String into a double value. If the String is {@code null} or cannot be converted to a double,
     * returns 0. The String is parsed by {@link Double#parseDouble(String)}.
     * @param string to be converted.
     * @return the double value represented by the String or 0 if the value cannot be extracted.
     */
    public static double getDoubleVal(String string) {
        if (string == null)
            return 0.0d;

        try {
            return Double.parseDouble(string);
        } catch (NumberFormatException nfex) {
            return 0.0d;
        }
    }

    /**
     * Counts how many times a substring appears inside another String. Overlapping occurrences are counted:
     * {@code occurrenceCount("aaa", "aa")} returns 2.
     * @param string to be searched for occurrences of the substring.
     * @param substring whose occurrences are to be counted. Must not be empty.
     * @return the number of occurrences of {@code substring} in {@code string}.
     * @throws IllegalArgumentException if {@code substring} is empty.
     */
    public static int occurrenceCount(String string, String substring) {
        if (substring.isEmpty())
            throw new IllegalArgumentException("substring cannot be empty");

        int count = 0;
        int index = string.indexOf(substring);
        while (index != -1) {
            count++;
            index = string.indexOf(substring, index + 1);
        }
        return count;
    }

    /**
     * Returns the code points of a String as a list of Strings, each String containing one code point (one or two
     * {@code char}s).
     * @param string whose code points should be enumerated.
     * @return a modifiable list of the code points of {@code string}.
     * @deprecated Use {@code string.codePoints().mapToObj(Character::toString).toList()}, or {@code string.split("")}
     * if the String contains no supplementary characters.
     */
    @Deprecated(since = "2.5")
    public static List<String> toLetterList(String string) {
        return string.codePoints().mapToObj(Character::toString).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Replaces each occurrence of a target String by a replacement String.
     * @param content the String to be altered.
     * @param target the part of the String to be replaced.
     * @param replacement the String to use as a replacement.
     * @return a new String identical to {@code content} except where {@code target} is replaced by
     * {@code replacement}.
     * @deprecated Use {@link String#replace(CharSequence, CharSequence)}: {@code content.replace(target, replacement)}.
     */
    @Deprecated(since = "2.5")
    public static String replace(String content, String target, String replacement) {
        return content.replace(target, replacement);
    }

    /**
     * Replaces parts of a String by other Strings. The replacements are applied one after the other, in the
     * iteration order of the map; use a {@link java.util.LinkedHashMap} if a replacement can create or destroy
     * an occurrence of another target.
     * @param content the String to be altered.
     * @param replacements a Map of parts to be replaced with their replacement.
     * @return a new String identical to {@code content} except where parts of it have been replaced according
     * to the {@code replacements} Map.
     * @see Strings#regexReplaceMany(String, Map)
     */
    public static String replaceMany(String content, Map<String, String> replacements) {
        String result = content;
        for (var replacement: replacements.entrySet())
            result = result.replace(replacement.getKey(), replacement.getValue());
        return result;
    }

    /**
     * Replaces each substring of a String that matches a regular expression by a replacement String.
     * @param content the String to be altered.
     * @param regex a regular expression representing the part of the String to be replaced.
     * @param replacement the String to use as a replacement; {@code $} and {@code \} have the special meaning
     *                    defined by {@link java.util.regex.Matcher#replaceAll(String)}.
     * @return a new String identical to {@code content} except where {@code regex} matches.
     * @deprecated Use {@link String#replaceAll(String, String)}: {@code content.replaceAll(regex, replacement)}.
     */
    @Deprecated(since = "2.5")
    public static String regexReplace(String content, String regex, String replacement) {
        return content.replaceAll(regex, replacement);
    }

    /**
     * Replaces parts of a String by other Strings, using regular expressions. The replacements are applied one
     * after the other, in the iteration order of the map.
     * @param content the String to be altered.
     * @param replacements a Map of regular expressions to their replacements (see
     *                     {@link String#replaceAll(String, String)}).
     * @return a new String identical to {@code content} except where parts of it have been replaced according
     * to the {@code replacements} Map.
     * @see Strings#replaceMany(String, Map)
     */
    public static String regexReplaceMany(String content, Map<String, String> replacements) {
        String result = content;
        for (var replacement: replacements.entrySet())
            result = result.replaceAll(replacement.getKey(), replacement.getValue());
        return result;
    }

    /**
     * Inserts quotes around a String.
     * <br>This function inserts the specified quote characters around a String. It also escapes any such character
     * found inside the String by preceding it with the character '\'. Backslashes already present in the String are
     * not escaped.
     * @param string to quote.
     * @param openingChar code point to use for the opening quote character.
     * @param closingChar code point to use for the closing quote character.
     * @return the quoted String
     * @throws java.lang.NullPointerException if {@code string} is {@code null}.
     * @see Strings#quickQuote(String, String, String)
     * @see Strings#quickQuote(String)
     */
    public static String quote(String string, int openingChar, int closingChar) {
        if (string == null)
            throw new NullPointerException("String to quote cannot be null.");

        var buf = new StringBuilder();
        buf.appendCodePoint(openingChar);
        string.codePoints().forEach(c -> {
            if (c == openingChar || c == closingChar)
                buf.append('\\');
            buf.appendCodePoint(c);
        });
        buf.appendCodePoint(closingChar);

        return buf.toString();
    }

    /**
     * Inserts quotes around a String.
     * <br>This function inserts the specified quote characters around a String. It assumes those characters are not
     * present inside the String and makes no attempt to escape them. If you expect quoting characters to be present
     * inside the String and need them escaped, you should use {@link Strings#quote(String, int, int)} instead.
     * @param string to quote. A {@code null} String is rendered as {@code "null"}.
     * @param openingQuote to use for the opening quote character(s).
     * @param closingQuote to use for the closing quote character(s).
     * @return the quoted String
     * @see Strings#quote(String, int, int)
     * @see Strings#quickQuote(String)
     */
    public static String quickQuote(String string, String openingQuote, String closingQuote) {
        return openingQuote + string + closingQuote;
    }

    /**
     * Inserts double quotes (") around a String.
     * <br>This function assumes there are no double quotes present inside the String and makes no attempt to escape
     * them. If you expect quotes to be present inside the String and need them escaped, you should use
     * {@link Strings#quote(String, int, int)} instead.
     * @param string to quote. A {@code null} String is rendered as {@code "null"}.
     * @return the quoted String
     * @see Strings#quote(String, int, int)
     * @see Strings#quickQuote(String, String, String)
     */
    public static String quickQuote(String string) {
        return quickQuote(string, "\"", "\"");
    }

    /**
     * Returns a String representing a non-negative value, left-padded with zeros to reach exactly {@code digits}
     * characters.
     * @param value to be displayed with leading zeros.
     * @param digits how many digits to represent the value (2-18).
     * @return a String of {@code digits} characters representing value, with leading zeros.
     * @throws java.lang.IllegalArgumentException if value is negative, if {@code digits} is not between 2 and 18, or
     * if value cannot be represented with {@code digits} digits.
     */
    public static String zeroFill(long value, int digits) {
        checkZeroFillDigits(digits);
        if (value < 0)
            throw new IllegalArgumentException("Illegal value " + value + " < 0");

        String formatted = String.format("%0" + digits + "d", value);
        if (formatted.length() > digits)
            throw new IllegalArgumentException("Illegal value " + value + ": more than " + digits + " digits");

        return formatted;
    }

    /**
     * Generates a String consisting of zeros with the specified number of digits.
     *
     * @param digits the number of zeros that the resulting String should contain.
     *                Must be between 2 and 18, inclusive.
     * @return a String composed of the specified number of zeros.
     * @throws IllegalArgumentException if the number of digits is not between 2 and 18.
     */
    public static String zeroFill(int digits) {
        checkZeroFillDigits(digits);
        return "0".repeat(digits);
    }

    private static void checkZeroFillDigits(int digits) {
        if (digits < 2 || digits > 18)
            throw new IllegalArgumentException("Illegal digits number: " + digits + ", must be between 2 and 18.");
    }

    /**
     * Given a String returns the same String repeated n times.
     * @param s the String to repeat; {@code null} is repeated as {@code "null"}.
     * @param times how many times to repeat the String.
     * @return s repeated times times.
     * @throws IllegalArgumentException if {@code times} is negative.
     * @deprecated Use {@link String#repeat(int)}: {@code s.repeat(times)}.
     */
    @Deprecated(since = "2.5")
    public static String repeatString(String s, int times) {
        if (times < 0)
            throw new IllegalArgumentException("Multiplier must be >= 0");

        return String.valueOf(s).repeat(times);
    }

    /**
     * Removes all white space (as defined by the regular expression class {@code \s}) from a String.
     * @param string to be stripped of its white space.
     * @return string without any white space.
     */
    public static String removeWhiteSpace(String string) {
        return WHITE_SPACE.matcher(string).replaceAll("");
    }

    /**
     * Concatenates Strings together, inserting a specified separator between them.
     * @param separator to be inserted between Strings.
     * @param strings to be concatenated.
     * @return the result of the concatenation.
     * @deprecated Use {@link String#join(CharSequence, CharSequence...)}.
     */
    @Deprecated(since = "2.5")
    public static String concatWithSeparator(String separator, String... strings) {
        return String.join(separator, strings);
    }

    /**
     * Concatenates a List of Strings together, inserting a specified separator between them.
     * @param separator to be inserted between Strings.
     * @param strings a list of Strings to be concatenated together.
     * @return the result of the concatenation.
     * @deprecated Use {@link String#join(CharSequence, Iterable)}.
     */
    @Deprecated(since = "2.5")
    public static String concatWithSeparator(String separator, List<String> strings) {
        return String.join(separator, strings);
    }

    /**
     * Concatenates a Collection of Strings together, inserting a specified separator between them.
     * @param separator to be inserted between Strings.
     * @param strings a collection of Strings to be concatenated together.
     * @return the result of the concatenation.
     * @deprecated Use {@link String#join(CharSequence, Iterable)}.
     */
    @Deprecated(since = "2.5")
    public static String concatWithSeparator(String separator, Collection<String> strings) {
        return String.join(separator, strings);
    }

    /**
     * Returns a List of Strings from a List of any type by calling toString() on each element.
     * @param objects list of objects from which the List of Strings will be produced; must not contain
     *                {@code null}.
     * @param <T> any java Object
     * @return a modifiable List of Strings
     * @deprecated Use {@code objects.stream().map(Object::toString).toList()} (unmodifiable result).
     */
    @Deprecated(since = "2.5")
    public static <T> List<String> asListOfStrings(List<T> objects) {
        var strings = new ArrayList<String>(objects.size());
        for (T object: objects)
            strings.add(object.toString());
        return strings;
    }

    /**
     * Given a String, uses a name/value map to replace parameters in that String. Parameter format
     * must be ${parameter-name}, à la JSP. Parameters that are not in the map are left untouched.
     * <p>
     * This is a very simple facility for quick resolution of parameterized Strings.
     * @param target the String containing the parameters.
     * @param parameters a Map of String parameter names to Object. The parameter names should not contain
     *                   the ${} characters. The values are converted with {@code toString()}.
     * @return String with replaced parameters
     * @throws NullPointerException if a value in the map is {@code null}.
     */
    public static String replaceWithParameters(final String target, final Map<String, Object> parameters) {
        final Map<String, String> replacementMap = new HashMap<>();
        for (var parameter: parameters.entrySet())
            replacementMap.put("${" + parameter.getKey() + "}", parameter.getValue().toString());

        return replaceMany(target, replacementMap);
    }

    /**
     * Removes diacritical marks (accents, cedillas, umlauts, …) from a String: 'Crème brûlée' becomes
     * 'Creme brulee'. The String is decomposed (Unicode normalization form NFD) and the combining marks are removed,
     * so the result is in NFD form. Letters that are not composed with a mark (such as 'ø' or 'ß') are kept.
     * @param text to be stripped of its diacritical marks.
     * @return text without diacritical marks.
     */
    public static String removeAccents(String text) {
        return DIACRITICAL_MARKS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD)).replaceAll("");
    }

    /**
     * Shortens a String to a maximum length while respecting word boundaries, i.e., the String is shortened
     * so that no word is cut in the middle (a single word longer than {@code maxLength} is cut), and " ..." is
     * appended to it. The returned String can therefore be up to {@code maxLength + 4} characters long.
     * Words are separated by spaces only.
     * @param text to be shortened.
     * @param maxLength of the text to keep, at least 10.
     * @return text itself if it is not longer than {@code maxLength}, the shortened text followed by " ..."
     * otherwise.
     * @throws IllegalArgumentException if {@code maxLength} is less than 10.
     */
    public static String getShortenedText(String text, int maxLength) {
        if (maxLength < 10)
            throw new IllegalArgumentException("Max length must be at least 10 characters");

        if (text.length() <= maxLength)
            return text;

        String workingString = text.substring(0, maxLength + 1);
        int lastSpace = workingString.lastIndexOf(' ');
        if (lastSpace == -1)
            return text.substring(0, maxLength) + " ...";

        return workingString.substring(0, lastSpace) + " ...";
    }

    /**
     * Splits a long String in a List of lines no longer than {@code maxLength}. The lines are created on word
     * boundaries (words are separated by spaces). Newlines are considered to indicate a new paragraph being started,
     * therefore the current line will end at the newline character. Newlines are removed from the output, and the
     * space at which a line is split is not part of any line.
     * @param text to be decomposed in lines.
     * @param maxLength a line can reach, at least 10.
     * @return a List of lines.
     * @throws IllegalArgumentException if {@code maxLength} is less than 10.
     * @throws IllegalStateException if a word is longer than {@code maxLength}.
     */
    public static List<String> splitIntoLines(String text, int maxLength) {
        if (maxLength < 10)
            throw new IllegalArgumentException("Max length must be at least 10 characters");

        var lines = new ArrayList<String>();
        for (String paragraph: text.split("\n")) {
            var buf = new StringBuilder(paragraph);
            while (buf.length() > maxLength) {
                // * The character just after the limit can be the space that ends a word of the line.
                int lastSpace = buf.substring(0, maxLength + 1).lastIndexOf(' ');
                if (lastSpace == -1)
                    throw new IllegalStateException("Could not split line on word boundary. Found a word more than "
                            + maxLength + " characters long.");
                lines.add(putOnOneLine(buf.substring(0, lastSpace)));
                buf.delete(0, lastSpace + 1);
            }
            if (!buf.isEmpty())
                lines.add(putOnOneLine(buf.toString()));
        }

        return lines;
    }

    /**
     * Returns a String after removing all new line characters (whatever the platform convention: \n, \r\n or \r)
     * and tab characters. This function was added to facilitate String related unit tests in a multi-platform
     * context.
     * @param string to be stripped of new lines and tabs.
     * @return same String without new lines and tabs.
     */
    public static String putOnOneLineNoTabs(String string) {
        return NEW_LINES_AND_TABS.matcher(string).replaceAll("");
    }

    /**
     * Returns a String after removing all new line characters (whatever the platform convention: \n, \r\n or \r).
     * @param string to be stripped of new lines.
     * @return same String without new lines.
     */
    public static String putOnOneLine(String string) {
        return NEW_LINES.matcher(string).replaceAll("");
    }

    /**
     * Reads a UTF-8 text resource. The path is resolved by {@link Class#getResourceAsStream(String)} on this class:
     * a relative path is relative to the package {@code org.beanmaker.v2.util}, and, in a modular application, only
     * resources of the util module or of open packages can be found. Line separators are converted to \n and
     * the last line has no line separator.
     * @param path of the resource.
     * @return the content of the resource.
     * @throws IllegalArgumentException if the resource cannot be found.
     * @deprecated Use {@link Files#readResourceFile(String)}, which looks the resource up from the root of the
     * class path, or read it from a class of your own module:
     * {@code new String(MyClass.class.getResourceAsStream(path).readAllBytes(), StandardCharsets.UTF_8)}.
     */
    @Deprecated(since = "2.5")
    public static String getFromResourceFile(String path) {
        try (InputStream in = Strings.class.getResourceAsStream(path)) {
            if (in == null)
                throw new IllegalArgumentException("Resource not found: " + path);

            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .collect(Collectors.joining("\n"));
        } catch (IOException ioException) {
            throw new UncheckedIOException(ioException);
        }
    }

    /**
     * Converts a money amount to an integer number of its smallest unit: "12.5" with 2 decimals gives 1250.
     * @param moneyAmount the amount.
     * @param decimals the number of decimals (2-10).
     * @param separator between the integer and fractional parts.
     * @return the amount in its smallest unit.
     * @deprecated Use {@code DecimalValueParser.create(separator, decimals).parse(moneyAmount).toInt()}
     * (see {@link DecimalValueParser} and {@link DecimalValue#toInt()}).
     */
    @Deprecated(since = "2.5")
    public static int convertMoneyAmountToCents(String moneyAmount, int decimals, String separator) {
        if (moneyAmount == null)
            throw new IllegalArgumentException("moneyAmount is null");
        if (decimals < 2)
            throw new IllegalArgumentException("decimals must be at least 2");
        if (decimals > 10)
            throw new IllegalArgumentException("decimals must be at most 10");
        if (separator == null)
            throw new IllegalArgumentException("separator is null");

        var parts = moneyAmount.split(Pattern.quote(separator));
        if (parts.length > 2)
            throw new IllegalArgumentException(
                    "incorrect formatting: too many separators (%d) in string: %s".formatted(parts.length, moneyAmount)
            );

        String cents = parts.length == 1 ? "0" : parts[1];
        int length = cents.length();
        if (length > decimals)
            throw new IllegalArgumentException(
                    "incorrect formatting: too many decimals (%d) in string: %s".formatted(length, moneyAmount)
            );
        else if (length < decimals)
            cents = cents + "0".repeat(decimals - length);

        return Integer.parseInt(parts[0] + cents);
    }

    /**
     * Pads a String with spaces on the right to reach a given length.
     * @param string to be padded.
     * @param length the minimum length of the returned String.
     * @return {@code string} followed by as many spaces as needed to reach {@code length} characters, or
     * {@code string} itself if it is already at least {@code length} characters long.
     */
    public static String rightPad(String string, int length) {
        if (string.length() >= length)
            return string;

        return string + " ".repeat(length - string.length());
    }

    /**
     * Replaces all characters in the input String that are not present in the known characters list with an
     * underscore. The comparison is done {@code char} by {@code char}: a supplementary character (such as an emoji)
     * is replaced by two underscores.
     *
     * @param input the String to process
     * @param knownChars a String containing all known/allowed characters
     * @return a new String where all unknown characters are replaced with underscores
     * @throws IllegalArgumentException if either input or knownChars is null
     */
    public static String replaceUnknownChars(String input, String knownChars) {
        if (input == null || knownChars == null)
            throw new IllegalArgumentException("Neither input nor knownChars can be null");

        var result = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            result.append(knownChars.indexOf(c) >= 0 ? c : '_');
        }
        return result.toString();
    }

    /**
     * Reformats a JSON document with the default pretty printer of Jackson (one value per line, indented by two
     * spaces).
     * @param json a valid JSON document.
     * @return the pretty-printed JSON document.
     * @throws tools.jackson.core.JacksonException if {@code json} is not a valid JSON document.
     */
    public static String jsonPrettyPrint(String json) {
        var mapper = new ObjectMapper();
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(mapper.readTree(json));
    }

}
