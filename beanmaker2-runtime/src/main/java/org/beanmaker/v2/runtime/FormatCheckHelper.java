package org.beanmaker.v2.runtime;

import org.beanmaker.v2.util.DecimalValueParser;
import org.beanmaker.v2.util.EmailValidator;
import org.beanmaker.v2.util.SimpleInputDateFormat;

import java.util.regex.Pattern;

/**
 * Checks the format of the values typed in forms. Used by the generated validation code.
 */
public final class FormatCheckHelper {

    private static final Pattern NUMBER_PATTERN = Pattern.compile("\\d+");
    private static final SimpleInputDateFormat ISO_DATE_FORMAT =
            new SimpleInputDateFormat(SimpleInputDateFormat.ElementOrder.YYMD, "-");

    private FormatCheckHelper() { }

    /**
     * Checks whether a string contains only ASCII digits.
     * @param s the string, must not be null.
     * @return true if the string is a non-empty sequence of digits.
     * @deprecated Use {@link #isIntNumber(String)} or {@link #isLongNumber(String)}.
     */
    @Deprecated
    public static boolean isNumber(String s) {
		return NUMBER_PATTERN.matcher(s).matches();
	}

	/**
	 * Checks whether a string is a date in the format yyyy-mm-dd.
	 * @param s the string.
	 * @return true if the string is a valid date.
	 * @deprecated Use a {@link org.beanmaker.v2.util.SimpleInputDateFormat} directly.
	 */
    @Deprecated
	public static boolean isValidIsoDate(String s) {
		return ISO_DATE_FORMAT.validate(s);
	}

	/**
	 * Checks whether a string is a valid email address.
	 * @param s the string.
	 * @return true if the address is valid.
	 * @deprecated Use {@link EmailValidator#validate(String, boolean)} directly.
	 */
    @Deprecated
	public static boolean isEmailValid(String s) {
		return EmailValidator.validate(s, true);
	}
	
	/**
	 * Checks whether a string can be parsed as an {@code int}.
	 * @param number the string.
	 * @return true if {@link Integer#parseInt(String)} accepts the string.
	 */
	public static boolean isIntNumber(String number) {
		try {
			Integer.parseInt(number);
		} catch (NumberFormatException nfex) {
			return false;
		}

		return true;
	}

	/**
	 * Checks whether a string can be parsed as a {@code long}.
	 * @param number the string.
	 * @return true if {@link Long#parseLong(String)} accepts the string.
	 */
	public static boolean isLongNumber(String number) {
		try {
			Long.parseLong(number);
		} catch (NumberFormatException nfex) {
			return false;
		}

		return true;
	}

    /**
     * Checks whether a string can be parsed as a decimal value.
     * @param number the string.
     * @param parser the parser of the decimal value.
     * @return true if the parser accepts the string.
     */
    public static boolean isNumber(String number, DecimalValueParser parser) {
        return isNumber(number, parser, false);
    }

    /**
     * Checks whether a string can be parsed as a decimal value, optionally positive or zero.
     * @param number the string.
     * @param parser the parser of the decimal value.
     * @param positiveOnly true to reject negative values.
     * @return true if the parser accepts the string, and the value is not negative when positiveOnly is true.
     */
    public static boolean isNumber(String number, DecimalValueParser parser, boolean positiveOnly) {
        try {
            var value = parser.parse(number);
            if (positiveOnly && value.isNegative())
                return false;
        } catch (NumberFormatException nfex) {
            return false;
        }

        return true;
    }

}
