package lab10.recursion;

import java.util.Objects;

/**
 * Utility class for integer-to-string conversion using recursion.
 * Supports bases 2 through 36 (digits 0-9, A-Z).
 *
 * <p>Preconditions:</p>
 * <ul>
 *   <li>base must be in range [2, 36]</li>
 *   <li>For static methods, no object state is required</li>
 * </ul>
 *
 * <p>Postconditions:</p>
 * <ul>
 *   <li>Returns uppercase string representation of the integer in the given base</li>
 *   <li>Negative numbers are prefixed with "-"</li>
 *   <li>Integer.MIN_VALUE is handled correctly without overflow</li>
 * </ul>
 *
 * @author SE-314 Lab 10
 * @version 1.0
 */
public final class IntegerConverter {

    /** Digit characters for bases up to 36. */
    private static final char[] DIGITS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

    /** Minimum supported base (inclusive). */
    public static final int MIN_BASE = 2;

    /** Maximum supported base (inclusive). */
    public static final int MAX_BASE = 36;

    /** Private constructor to prevent instantiation. */
    private IntegerConverter() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Validates that the base is within the supported range.
     *
     * @param base the base to validate
     * @throws IllegalArgumentException if base is not in range [2, 36]
     */
    public static void validateBase(int base) {
        if (base < MIN_BASE || base > MAX_BASE) {
            throw new IllegalArgumentException(
                String.format("Base must be between %d and %d (inclusive), got: %d",
                    MIN_BASE, MAX_BASE, base));
        }
    }

    /**
     * Recursive helper that converts a positive long value to the given base.
     * Uses long to safely handle Integer.MIN_VALUE (which becomes positive 2147483648).
     *
     * @param n the positive value to convert (must be >= 0)
     * @param base the target base (2-36)
     * @return string representation in the given base
     */
    private static String stringValueRecursive(long n, int base) {
        // Base case: n < base returns single digit
        if (n < base) {
            return Character.toString(DIGITS[(int) n]);
        }
        // Recursive case: convert n / base, then append digit for n % base
        return stringValueRecursive(n / base, base) + DIGITS[(int) (n % base)];
    }

    /**
     * Converts an integer to its string representation in the given base using recursion.
     *
     * <p>Preconditions:</p>
     * <ul>
     *   <li>base must be in range [2, 36]</li>
     * </ul>
     *
     * <p>Postconditions:</p>
     * <ul>
     *   <li>Returns uppercase string representation</li>
     *   <li>Negative numbers prefixed with "-"</li>
     *   <li>Zero returns "0"</li>
     *   <li>Integer.MIN_VALUE handled correctly</li>
     * </ul>
     *
     * @param n the integer to convert
     * @param base the target base (2-36)
     * @return string representation of n in the given base
     * @throws IllegalArgumentException if base is not in range [2, 36]
     */
    public static String stringValue(int n, int base) {
        validateBase(base);

        // Handle zero explicitly
        if (n == 0) {
            return "0";
        }

        // Handle negative numbers: convert positive equivalent and prefix "-"
        // Use long to safely handle Integer.MIN_VALUE (-2147483648 -> 2147483648)
        if (n < 0) {
            return "-" + stringValueRecursive(-(long) n, base);
        }

        // Positive case
        return stringValueRecursive(n, base);
    }

    /**
     * Iterative version of integer-to-string conversion for benchmarking comparison.
     * Uses StringBuilder for efficient string construction.
     *
     * @param n the integer to convert
     * @param base the target base (2-36)
     * @return string representation of n in the given base
     * @throws IllegalArgumentException if base is not in range [2, 36]
     */
    public static String stringValueIterative(int n, int base) {
        validateBase(base);

        if (n == 0) {
            return "0";
        }

        boolean negative = n < 0;
        long value = negative ? -(long) n : n;

        StringBuilder sb = new StringBuilder();
        while (value > 0) {
            sb.append(DIGITS[(int) (value % base)]);
            value /= base;
        }

        if (negative) {
            sb.append('-');
        }

        return sb.reverse().toString();
    }

    /**
     * Benchmarks recursive vs iterative implementation.
     *
     * @param iterations number of benchmark iterations (after warmup)
     * @param warmup number of warmup iterations
     * @return array [recursiveAvgNs, iterativeAvgNs]
     */
    public static long[] benchmark(int iterations, int warmup) {
        // Test values covering various bases and magnitudes
        int[] testValues = {0, 1, 15, 16, 255, 1024, 65535, 1000000,
                           Integer.MAX_VALUE, Integer.MIN_VALUE, -1, -255, -1000000};
        int[] testBases = {2, 8, 10, 16, 36};

        // Warmup
        for (int w = 0; w < warmup; w++) {
            for (int val : testValues) {
                for (int base : testBases) {
                    stringValue(val, base);
                    stringValueIterative(val, base);
                }
            }
        }

        // Benchmark recursive
        long recursiveStart = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            for (int val : testValues) {
                for (int base : testBases) {
                    stringValue(val, base);
                }
            }
        }
        long recursiveTime = System.nanoTime() - recursiveStart;

        // Benchmark iterative
        long iterativeStart = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            for (int val : testValues) {
                for (int base : testBases) {
                    stringValueIterative(val, base);
                }
            }
        }
        long iterativeTime = System.nanoTime() - iterativeStart;

        long totalCalls = (long) iterations * testValues.length * testBases.length;
        return new long[] { recursiveTime / totalCalls, iterativeTime / totalCalls };
    }
}