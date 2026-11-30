package lab10.recursion;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for ParityChecker.
 * Covers mutual recursion, edge cases, negative handling, large values,
 * consistency checks, and StackOverflowError demonstration for naive version.
 *
 * @author SE-314 Lab 10
 * @version 1.0
 */
class ParityCheckerTest {

    // ==================== OPTIMIZED VERSION TESTS ====================

    @Test
    @DisplayName("isEven returns true for zero")
    void testIsEvenZero() {
        assertTrue(ParityChecker.isEven(0));
    }

    @Test
    @DisplayName("isOdd returns false for zero")
    void testIsOddZero() {
        assertFalse(ParityChecker.isOdd(0));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4, 6, 8, 10, 100, 1000, 10000})
    @DisplayName("isEven returns true for positive even numbers")
    void testIsEvenPositiveEven(int n) {
        assertTrue(ParityChecker.isEven(n), "Expected " + n + " to be even");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 5, 7, 9, 101, 1001, 10001})
    @DisplayName("isEven returns false for positive odd numbers")
    void testIsEvenPositiveOdd(int n) {
        assertFalse(ParityChecker.isEven(n), "Expected " + n + " to be odd");
    }

    @ParameterizedTest
    @ValueSource(ints = {-2, -4, -6, -8, -10, -100, -1000})
    @DisplayName("isEven returns true for negative even numbers")
    void testIsEvenNegativeEven(int n) {
        assertTrue(ParityChecker.isEven(n), "Expected " + n + " to be even");
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -3, -5, -7, -9, -101, -1001})
    @DisplayName("isEven returns false for negative odd numbers")
    void testIsEvenNegativeOdd(int n) {
        assertFalse(ParityChecker.isEven(n), "Expected " + n + " to be odd");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 5, 7, 9, 101, 1001, 10001})
    @DisplayName("isOdd returns true for positive odd numbers")
    void testIsOddPositiveOdd(int n) {
        assertTrue(ParityChecker.isOdd(n), "Expected " + n + " to be odd");
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4, 6, 8, 10, 100, 1000, 10000})
    @DisplayName("isOdd returns false for positive even numbers")
    void testIsOddPositiveEven(int n) {
        assertFalse(ParityChecker.isOdd(n), "Expected " + n + " to be even");
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -3, -5, -7, -9, -101, -1001})
    @DisplayName("isOdd returns true for negative odd numbers")
    void testIsOddNegativeOdd(int n) {
        assertTrue(ParityChecker.isOdd(n), "Expected " + n + " to be odd");
    }

    @ParameterizedTest
    @ValueSource(ints = {-2, -4, -6, -8, -10, -100, -1000})
    @DisplayName("isOdd returns false for negative even numbers")
    void testIsOddNegativeEven(int n) {
        assertFalse(ParityChecker.isOdd(n), "Expected " + n + " to be even");
    }

    // ==================== BOUNDARY TESTS ====================

    @Test
    @DisplayName("isEven handles Integer.MAX_VALUE (odd)")
    void testIsEvenMaxValue() {
        assertFalse(ParityChecker.isEven(Integer.MAX_VALUE));
        assertTrue(ParityChecker.isOdd(Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("isEven handles Integer.MIN_VALUE (even)")
    void testIsEvenMinValue() {
        assertTrue(ParityChecker.isEven(Integer.MIN_VALUE));
        assertFalse(ParityChecker.isOdd(Integer.MIN_VALUE));
    }

    @Test
    @DisplayName("isEven handles -1 (odd)")
    void testIsEvenNegativeOne() {
        assertFalse(ParityChecker.isEven(-1));
        assertTrue(ParityChecker.isOdd(-1));
    }

    @Test
    @DisplayName("isEven handles -2 (even)")
    void testIsEvenNegativeTwo() {
        assertTrue(ParityChecker.isEven(-2));
        assertFalse(ParityChecker.isOdd(-2));
    }

    // ==================== CONSISTENCY TESTS ====================

    @ParameterizedTest
    @ValueSource(ints = {0, 1, -1, 2, -2, 7, -7, 100, -100, 123, -456,
                          9999, -9999, Integer.MAX_VALUE, Integer.MIN_VALUE})
    @DisplayName("isEven(n) == !isOdd(n) for all test values")
    void testConsistency(int n) {
        assertTrue(ParityChecker.checkConsistency(n),
            "Inconsistent for n=" + n + ": isEven=" + ParityChecker.isEven(n) +
            ", isOdd=" + ParityChecker.isOdd(n));
    }

    @Test
    @DisplayName("Consistency holds for range of values")
    void testConsistencyRange() {
        for (int i = -1000; i <= 1000; i++) {
            assertTrue(ParityChecker.checkConsistency(i),
                "Inconsistent at " + i);
        }
    }

    // ==================== NAIVE VERSION TESTS ====================

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10})
    @DisplayName("Naive isEven matches optimized for small values")
    void testNaiveIsEvenSmall(int n) {
        assertEquals(ParityChecker.isEven(n), ParityChecker.isEvenNaive(n));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10})
    @DisplayName("Naive isOdd matches optimized for small values")
    void testNaiveIsOddSmall(int n) {
        assertEquals(ParityChecker.isOdd(n), ParityChecker.isOddNaive(n));
    }

    @Test
    @DisplayName("Naive version throws on negative input")
    void testNaiveNegativeThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> ParityChecker.isEvenNaive(-1));
        assertThrows(IllegalArgumentException.class,
            () -> ParityChecker.isOddNaive(-1));
    }

    @Test
    @DisplayName("Naive version throws StackOverflowError for large values")
    void testNaiveStackOverflow() {
        // Test that naive version overflows on moderately large value
        // Using 100000 to avoid extremely long test time
        assertThrows(StackOverflowError.class,
            () -> ParityChecker.isEvenNaive(100000),
            "Naive version should overflow on large input");

        assertThrows(StackOverflowError.class,
            () -> ParityChecker.isOddNaive(100000),
            "Naive version should overflow on large input");
    }

    // ==================== MUTUAL RECURSION STRUCTURE TESTS ====================

    @Test
    @DisplayName("Mutual recursion base cases work correctly")
    void testMutualRecursionBaseCases() {
        // isEven(0) -> true (base case)
        // isOdd(0) -> false (base case)
        assertTrue(ParityChecker.isEven(0));
        assertFalse(ParityChecker.isOdd(0));
    }

    @Test
    @DisplayName("Mutual recursion step: isEven(1) calls isOdd(0)")
    void testMutualRecursionStep() {
        // isEven(1) -> isOdd(0) -> false
        // isOdd(1) -> isEven(0) -> true
        assertFalse(ParityChecker.isEven(1));
        assertTrue(ParityChecker.isOdd(1));
    }

    @Test
    @DisplayName("Mutual recursion step: isEven(2) calls isOdd(1) calls isEven(0)")
    void testMutualRecursionTwoSteps() {
        // isEven(2) -> isOdd(1) -> isEven(0) -> true
        // isOdd(2) -> isEven(1) -> isOdd(0) -> false
        assertTrue(ParityChecker.isEven(2));
        assertFalse(ParityChecker.isOdd(2));
    }
}