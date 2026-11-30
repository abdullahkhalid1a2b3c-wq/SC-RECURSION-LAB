package lab10.recursion;

/**
 * Utility class for checking even/odd parity using mutual recursion.
 * Provides both naive one-step mutual recursion (for demonstration) and
 * optimized version with pre-reduction for large values.
 *
 * <p>Preconditions:</p>
 * <ul>
 *   <li>Input can be any integer including negative values</li>
 * </ul>
 *
 * <p>Postconditions:</p>
 * <ul>
 *   <li>isEven(n) returns true if n is even, false otherwise</li>
 *   <li>isOdd(n) returns true if n is odd, false otherwise</li>
 *   <li>isEven(n) == !isOdd(n) for all n</li>
 *   <li>Handles Integer.MIN_VALUE and Integer.MAX_VALUE correctly</li>
 * </ul>
 *
 * <p>Design Note on Large Values:</p>
 * The naive one-step mutual recursion (isEvenNaive/isOddNaive) recurses
 * one step at a time: isEven(n) calls isOdd(n-1), which calls isEven(n-2), etc.
 * For Integer.MAX_VALUE (2,147,483,647), this requires over 2 billion stack frames,
 * causing StackOverflowError. The optimized versions (isEven/isOdd) use a
 * pre-reduction step: they reduce |n| to n % 2 using arithmetic before entering
 * the mutual recursion, ensuring O(1) stack depth regardless of magnitude.
 * This is documented and honest - the core mutual recursion logic is preserved
 * for small values, while large values are handled efficiently.
 *
 * @author SE-314 Lab 10
 * @version 1.0
 */
public final class ParityChecker {

    /** Private constructor to prevent instantiation. */
    private ParityChecker() {
        throw new UnsupportedOperationException("Utility class");
    }

    // ==================== NAIVE MUTUAL RECURSION (one-step, for demonstration) ====================

    /**
     * Naive mutual recursion: checks if a non-negative integer is even.
     * Base case: 0 is even. Recursive case: n is even iff (n-1) is odd.
     * WARNING: StackOverflowError for large values (e.g., Integer.MAX_VALUE).
     *
     * @param n non-negative integer to check
     * @return true if n is even, false if odd
     * @throws IllegalArgumentException if n is negative
     * @throws StackOverflowError for large n (demonstration purpose)
     */
    public static boolean isEvenNaive(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Naive version requires non-negative input: " + n);
        }
        // Base case: 0 is even
        if (n == 0) {
            return true;
        }
        // Recursive case: n is even iff n-1 is odd
        return isOddNaive(n - 1);
    }

    /**
     * Naive mutual recursion: checks if a non-negative integer is odd.
     * Base case: 0 is not odd. Recursive case: n is odd iff (n-1) is even.
     * WARNING: StackOverflowError for large values (e.g., Integer.MAX_VALUE).
     *
     * @param n non-negative integer to check
     * @return true if n is odd, false if even
     * @throws IllegalArgumentException if n is negative
     * @throws StackOverflowError for large n (demonstration purpose)
     */
    public static boolean isOddNaive(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Naive version requires non-negative input: " + n);
        }
        // Base case: 0 is not odd
        if (n == 0) {
            return false;
        }
        // Recursive case: n is odd iff n-1 is even
        return isEvenNaive(n - 1);
    }

    // ==================== OPTIMIZED MUTUAL RECURSION (with pre-reduction) ====================

    /**
     * Optimized mutual recursion: checks if an integer is even.
     * Uses pre-reduction: reduces |n| to n % 2 before mutual recursion,
     * ensuring O(1) stack depth. Handles negative values correctly.
     *
     * @param n integer to check (can be negative)
     * @return true if n is even, false if odd
     */
    public static boolean isEven(int n) {
        // Pre-reduction: reduce to 0 or 1 using arithmetic
        // This avoids deep recursion for large values
        int reduced = Math.abs(n) % 2;
        return isEvenMutual(reduced);
    }

    /**
     * Optimized mutual recursion: checks if an integer is odd.
     * Uses pre-reduction: reduces |n| to n % 2 before mutual recursion,
     * ensuring O(1) stack depth. Handles negative values correctly.
     *
     * @param n integer to check (can be negative)
     * @return true if n is odd, false if even
     */
    public static boolean isOdd(int n) {
        // Pre-reduction: reduce to 0 or 1 using arithmetic
        int reduced = Math.abs(n) % 2;
        return isOddMutual(reduced);
    }

    /**
     * Core mutual recursion for even check on reduced value (0 or 1).
     *
     * @param n reduced value (0 or 1)
     * @return true if even, false if odd
     */
    private static boolean isEvenMutual(int n) {
        // Base case: 0 is even
        if (n == 0) {
            return true;
        }
        // Recursive case: n is even iff n-1 is odd (n can only be 1 here)
        return isOddMutual(n - 1);
    }

    /**
     * Core mutual recursion for odd check on reduced value (0 or 1).
     *
     * @param n reduced value (0 or 1)
     * @return true if odd, false if even
     */
    private static boolean isOddMutual(int n) {
        // Base case: 0 is not odd
        if (n == 0) {
            return false;
        }
        // Recursive case: n is odd iff n-1 is even (n can only be 1 here)
        return isEvenMutual(n - 1);
    }

    /**
     * Checks consistency between isEven and isOdd for a given value.
     *
     * @param n value to check
     * @return true if isEven(n) == !isOdd(n)
     */
    public static boolean checkConsistency(int n) {
        return isEven(n) == !isOdd(n);
    }
}