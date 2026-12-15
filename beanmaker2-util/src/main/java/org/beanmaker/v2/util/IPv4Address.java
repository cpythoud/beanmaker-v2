package org.beanmaker.v2.util;

import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * This class is used to represent and validate IPv4 Addresses in dotted decimal notation ({@code 192.168.0.1}).
 * This class is used by {@link EmailValidator} to determine if the IP part of an e-mail address is correct.
 * Instances are immutable.
 * <p>
 * To resolve host names or handle IPv6, use {@link java.net.InetAddress} instead.
 */
public class IPv4Address {

    private static final Pattern NUMBERS_ONLY = Pattern.compile("[0-9]{1,3}");

    private final int[] bytes = new int[4];

    /**
     * The constructor expects an array of four ints representing an IPv4 address.
     * @param bytes representing an IPv4 address.
     * @throws java.lang.IllegalArgumentException if the array length is not 4 or if any of the ints is not an
     * acceptable value (i.e., comprised between 0 and 255).
     */
    public IPv4Address(int... bytes) {
        if (bytes.length != 4)
            throw new IllegalArgumentException("Illegal number of bytes in IP v4 Address: " + bytes.length + " (must be 4).");

        for (int i = 0; i < 4; i++)
            if (!isInRange(bytes[i]))
                throw new IllegalArgumentException("Illegal value for byte " + (i + 1) + ": " + bytes[i] + " (must be between 0 and 255).");

        setBytes(bytes);
    }

    /**
     * Copy constructor.
     * @param address to be copied.
     */
    public IPv4Address(IPv4Address address) {
        setBytes(address.bytes);
    }

    /**
     * Creates an IPv4Address from a string representation of an IPv4 address.
     * @param address string representation of an IPv4 address.
     * @throws IllegalArgumentException if {@code address} is not a valid IPv4 address.
     * @see IPv4Address#valueOf(String)
     */
    public IPv4Address(String address) {
        this(valueOf(address));
    }

    private void setBytes(int[] bytes) {
        System.arraycopy(bytes, 0, this.bytes, 0, 4);
    }

    /**
     * Checks if a String is a valid representation of an IPv4 address: four numbers between 0 and 255 of one to
     * three digits, separated by dots.
     * @param address to be checked.
     * @return true if {@code address} is a valid representation of an IPv4 address, false otherwise.
     */
    public static boolean isValid(String address) {
        // * The limit -1 keeps trailing empty strings, so that "1.2.3.4." is rejected.
        String[] parts = address.split("\\.", -1);
        if (parts.length != 4)
            return false;

        for (String part: parts)
            if (!NUMBERS_ONLY.matcher(part).matches() || !isInRange(Integer.parseInt(part)))
                return false;

        return true;
    }

    /**
     * Creates an IPv4Address from a string representation of an IPv4 address.
     * @param address string representation of an IPv4 address.
     * @return IPv4Address created.
     * @throws IllegalArgumentException if {@code address} is not a valid IPv4 address.
     * @see IPv4Address#IPv4Address(String)
     */
    public static IPv4Address valueOf(String address) {
        if (!isValid(address))
            throw new IllegalArgumentException("Invalid IP Address Format: " + address);

        String[] parts = address.split("\\.");

        int[] bytes = new int[4];
        for (int i = 0; i < 4; i++)
            bytes[i] = Integer.parseInt(parts[i]);

        return new IPv4Address(bytes);
    }

    private static boolean isInRange(int bytePart) {
        return bytePart >= 0 && bytePart < 256;
    }

    /**
     * Returns the four parts of the address.
     * @return a new array containing the four parts of the address (0-255), most significant first.
     */
    public int[] getBytes() {
        return bytes.clone();
    }

    /**
     * Returns the address in dotted decimal notation.
     * @return the address in dotted decimal notation, such as {@code 192.168.0.1}.
     */
    @Override
    public String toString() {
        return bytes[0] + "." + bytes[1] + "." + bytes[2] + "." + bytes[3];
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof IPv4Address other))
            return false;

        return Arrays.equals(bytes, other.bytes);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(bytes);
    }

}
