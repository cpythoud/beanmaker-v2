package org.beanmaker.v2.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.Objects;

/**
 * An exact decimal number with a fixed number of decimals, the Java type of the <i>Decimal Value</i> data type of
 * Beanmaker. It is stored in the database as an integer in the smallest unit ({@link #toLong()}): 12.50 with 2
 * decimals is stored as 1250.
 * <p>
 * Instances are immutable. A value is made of a non-negative integer part, a non-negative fractional part
 * (the digits after the separator, as an integer: 5 for 12.05 with 2 decimals), the number of decimals, and a sign.
 * There is no negative zero: a zero value is always positive.
 * <p>
 * Use {@link DecimalValueFormat} to print values and {@link DecimalValueParser} to read them; {@link #toString()}
 * is a debugging representation. {@link #equals(Object)} and {@link #compareTo(DecimalValue)} take the number of
 * decimals into account; use {@link #compareNumerically(DecimalValue)} to compare values with different numbers
 * of decimals.
 */
public final class DecimalValue implements Comparable<DecimalValue> {

    /** The maximum number of decimals: {@link #toLong()} must fit in a long. */
    public static final int MAX_DECIMALS = 18;

    private final long integerPart;
    private final long fractionalPart;
    private final int decimals;
    private final boolean negative;

    private final long noDecimalMultiplier;
    private final int negativeMultiplier;

    /**
     * Creates a DecimalValue from its parts.
     * @param integerPart the integer part, non-negative.
     * @param fractionalPart the digits after the separator, as an integer: 5 for .05 with 2 decimals; must be
     *                       less than 10<sup>decimals</sup>.
     * @param decimals the number of decimals, between 0 and {@link #MAX_DECIMALS}.
     * @param negative true for a negative value; ignored for zero.
     * @throws IllegalArgumentException if a part is negative or decimals is out of range.
     * @throws NumberFormatException if the fractional part has more digits than {@code decimals}.
     */
    public DecimalValue(long integerPart, long fractionalPart, int decimals, boolean negative) {
        if (integerPart < 0)
            throw new IllegalArgumentException("Integer part must be non-negative");
        if (fractionalPart < 0)
            throw new IllegalArgumentException("Fractional part must be non-negative");
        checkDecimals(decimals);

        noDecimalMultiplier = calcNoDecimalMultiplier(decimals);

        if (fractionalPart >= noDecimalMultiplier)
            throw new NumberFormatException(
                    "You specified " + decimals + " decimals. Fraction part "  + fractionalPart + " is too large");

        this.integerPart = integerPart;
        this.fractionalPart = fractionalPart;
        this.decimals = decimals;
        // * No negative zero: -0.00 would not be equal to 0.00.
        this.negative = negative && (integerPart != 0 || fractionalPart != 0);
        negativeMultiplier = this.negative ? -1 : 1;
    }

    private static void checkDecimals(int decimals) {
        if (decimals < 0)
            throw new IllegalArgumentException("Decimals must be non-negative");
        if (decimals > MAX_DECIMALS)
            throw new IllegalArgumentException("Decimals must be at most " + MAX_DECIMALS);
    }

    private static long calcNoDecimalMultiplier(int decimals) {  // * Math.pow() requires doubles and I don't want to go there
        long mul = 1;
        for (int i = 0; i < decimals; i++)
            mul *= 10;
        return mul;
    }

    /**
     * Creates a DecimalValue from a BigDecimal, rounded half up (away from zero) to the number of decimals.
     * @param bigDecimal the value.
     * @param decimals the number of decimals, between 0 and {@link #MAX_DECIMALS}.
     * @return the DecimalValue.
     * @throws IllegalArgumentException if decimals is out of range.
     * @throws ArithmeticException if the integer part does not fit in a long.
     */
    public static DecimalValue from(BigDecimal bigDecimal, int decimals) {
        Objects.requireNonNull(bigDecimal);
        checkDecimals(decimals);

        boolean negative = bigDecimal.signum() < 0;
        var scaled = bigDecimal.abs().setScale(decimals, RoundingMode.HALF_UP);
        long integerPart = scaled.toBigInteger().longValueExact();
        long fractionalPart = scaled.remainder(BigDecimal.ONE)
                .movePointRight(decimals)
                .abs()
                .longValueExact();
        return new DecimalValue(integerPart, fractionalPart, decimals, negative);
    }

    /**
     * Creates a DecimalValue from a number of the smallest unit, the inverse of {@link #toLong()}:
     * {@code from(1250, 2)} is 12.50.
     * @param value the value in the smallest unit.
     * @param decimals the number of decimals, between 0 and {@link #MAX_DECIMALS}.
     * @return the DecimalValue.
     * @throws IllegalArgumentException if decimals is out of range.
     * @throws ArithmeticException if value is {@link Long#MIN_VALUE}.
     */
    public static DecimalValue from(long value, int decimals) {
        return createDecimalValue(value, decimals);
    }

    /**
     * Creates a DecimalValue from a number of the smallest unit, the inverse of {@link #toInt()}:
     * {@code from(1250, 2)} is 12.50.
     * @param value the value in the smallest unit.
     * @param decimals the number of decimals, between 0 and {@link #MAX_DECIMALS}.
     * @return the DecimalValue.
     * @throws IllegalArgumentException if decimals is out of range.
     */
    public static DecimalValue from(int value, int decimals) {
        return createDecimalValue(value, decimals);
    }

    private static DecimalValue createDecimalValue(long value, int decimals) {
        checkDecimals(decimals);
        boolean negative = value < 0;
        long absValue = Math.absExact(value);
        long noDecimalMultiplier = calcNoDecimalMultiplier(decimals);
        long integerPart = absValue / noDecimalMultiplier;
        long fractionalPart = absValue % noDecimalMultiplier;
        return new DecimalValue(integerPart, fractionalPart, decimals, negative);
    }

    /**
     * @return the integer part, without sign.
     */
    public long getIntegerPart() {
        return integerPart;
    }

    /**
     * @return the digits after the separator, as an integer: 5 for 12.05 with 2 decimals.
     */
    public long getFractionalPart() {
        return fractionalPart;
    }

    /**
     * @return the number of decimals.
     */
    public int getDecimals() {
        return decimals;
    }

    /**
     * @return true if the value is negative (never for zero).
     */
    public boolean isNegative() {
        return negative;
    }

    /**
     * @return the value as a BigDecimal, with a scale equal to the number of decimals.
     */
    public BigDecimal toBigDecimal() {
        return new BigDecimal(DecimalValueFormat.DOT.format(this));
    }

    /**
     * Returns the value in the smallest unit: 1250 for 12.50 with 2 decimals.
     * @return the value multiplied by 10<sup>decimals</sup>.
     * @throws ArithmeticException if the result does not fit in a long.
     */
    public long toLong() {
        return Math.addExact(Math.multiplyExact(integerPart, noDecimalMultiplier), fractionalPart) * negativeMultiplier;
    }

    /**
     * Returns the value in the smallest unit: 1250 for 12.50 with 2 decimals.
     * @return the value multiplied by 10<sup>decimals</sup>.
     * @throws NumberFormatException if the result does not fit in an int.
     * @throws ArithmeticException if the result does not fit in a long.
     */
    public int toInt() {
        long l = toLong();
        if (l > Integer.MAX_VALUE || l < Integer.MIN_VALUE)
            throw new NumberFormatException("DecimalValue cannot be converted to int");
        return (int) l;
    }

    /**
     * Returns a debugging representation of the value. To print it, use a {@link DecimalValueFormat}.
     * @return a debugging representation of the value.
     */
    @Override
    public String toString() {
        return "DecimalValue{" +
                "integerPart=" + integerPart +
                ", decimalPart=" + fractionalPart +
                ", decimals=" + decimals +
                ", negative=" + negative +
                '}';
    }

    /**
     * Compares this DecimalValue with another for order. Returns a negative integer, zero, or a positive integer
     * as this object is less than, equal to, or greater than the specified object.
     * <p>
     * <strong>Important:</strong> Both DecimalValue instances must have the same number of decimals.
     * Attempting to compare instances with different decimal precision will result in an IllegalArgumentException.
     * </p>
     *
     * @param decimalValue the DecimalValue to be compared
     * @return a negative integer, zero, or a positive integer as this object is less than, equal to,
     *         or greater than the specified object
     * @throws IllegalArgumentException if the decimal precision differs between the two instances
     */
    @Override
    public int compareTo(DecimalValue decimalValue) {
        if (this.decimals != decimalValue.decimals) {
            throw new IllegalArgumentException(
                    "Cannot compare DecimalValue instances with different decimal precision: " +
                    this.decimals + " vs " + decimalValue.decimals);
        }
        
        int signComparison = Boolean.compare(this.negative, decimalValue.negative);
        if (signComparison != 0) {
            return -signComparison; // * Negative values are less than positive
        }
        
        int intComparison = Long.compare(this.integerPart, decimalValue.integerPart);
        if (intComparison != 0) {
            return this.negative ? -intComparison : intComparison;
        }
        
        int fracComparison = Long.compare(this.fractionalPart, decimalValue.fractionalPart);
        return this.negative ? -fracComparison : fracComparison;
    }

    /**
     * Compares the numerical value of this DecimalValue with a BigDecimal, ignoring the number of decimals.
     * @param value the value to compare with.
     * @return a negative integer, zero, or a positive integer as this object is numerically less than,
     *         equal to, or greater than {@code value}.
     */
    public int compareNumerically(BigDecimal value) {
        Objects.requireNonNull(value);
        return this.toBigDecimal().compareTo(value);
    }

    /**
     * Compares the numerical value of this DecimalValue with a long.
     * @param value the value to compare with.
     * @return a negative integer, zero, or a positive integer as this object is numerically less than,
     *         equal to, or greater than {@code value}.
     */
    public int compareNumerically(long value) {
        return compareNumerically(BigDecimal.valueOf(value));
    }

    /**
     * Compares the numerical value of this DecimalValue with a double, converted with
     * {@link BigDecimal#valueOf(double)} (0.1 is 0.1, not its binary approximation).
     * @param value the value to compare with; must be finite.
     * @return a negative integer, zero, or a positive integer as this object is numerically less than,
     *         equal to, or greater than {@code value}.
     * @throws NumberFormatException if value is infinite or NaN.
     */
    public int compareNumerically(double value) {
        return compareNumerically(BigDecimal.valueOf(value));
    }

    /**
     * Compares the numerical values of two DecimalValue instances, ignoring decimal precision.
     * This method converts both values to BigDecimal for comparison.
     *
     * @param other the DecimalValue to compare with
     * @return a negative integer, zero, or a positive integer as this object is numerically less than,
     *         equal to, or greater than the specified object
     */
    public int compareNumerically(DecimalValue other) {
        Objects.requireNonNull(other);
        return compareNumerically(other.toBigDecimal());
    }

    /**
     * Two DecimalValues are equal if they have the same value and the same number of decimals: 1.50 (2 decimals) is
     * not equal to 1.500 (3 decimals).
     * @param o the object to compare with.
     * @return true if o is an equal DecimalValue.
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) 
            return false;
        
        DecimalValue that = (DecimalValue) o;
        return integerPart == that.integerPart 
                && fractionalPart == that.fractionalPart 
                && decimals == that.decimals 
                && negative == that.negative;
    }

    @Override
    public int hashCode() {
        return Objects.hash(integerPart, fractionalPart, decimals, negative);
    }
    
}
