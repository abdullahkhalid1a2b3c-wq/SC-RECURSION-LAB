package lab10.recursion;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for IntegerConverter.
 * Covers base cases, standard recursive cases, boundary conditions,
 * exception cases, and comparison with Integer.toString.
 *
 * @author SE-314 Lab 10
 * @version 1.0
 */
class IntegerConverterTest {

    // ==================== VALIDATION TESTS ====================

    @Test
    @DisplayName("validateBase accepts valid bases 2-36")
    void testValidateBaseValid() {
        for (int base = 2; base <= 36; base++) {
            assertDoesNotThrow(() -> IntegerConverter.validateBase(base),
                "Base " + base + " should be valid");
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 0, -1, -5, 37, 100})
    @DisplayName("validateBase rejects invalid bases")
    void testValidateBaseInvalid(int base) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> IntegerConverter.validateBase(base));
        assertTrue(ex.getMessage().contains("Base must be between"));
    }

    // ==================== BASIC CONVERSION TESTS ====================

    @Test
    @DisplayName("stringValue handles zero for all bases")
    void testZero() {
        for (int base = 2; base <= 36; base++) {
            assertEquals("0", IntegerConverter.stringValue(0, base),
                "Zero in base " + base);
        }
    }

    @Test
    @DisplayName("stringValue handles positive values")
    void testPositiveValues() {
        assertEquals("1", IntegerConverter.stringValue(1, 2));
        assertEquals("10", IntegerConverter.stringValue(2, 2));
        assertEquals("11", IntegerConverter.stringValue(3, 2));
        assertEquals("100", IntegerConverter.stringValue(4, 2));
        assertEquals("FF", IntegerConverter.stringValue(255, 16));
        assertEquals("10", IntegerConverter.stringValue(16, 16));
        assertEquals("Z", IntegerConverter.stringValue(35, 36));
        assertEquals("10", IntegerConverter.stringValue(36, 36));
    }

    @Test
    @DisplayName("stringValue handles negative values")
    void testNegativeValues() {
        assertEquals("-1", IntegerConverter.stringValue(-1, 2));
        assertEquals("-10", IntegerConverter.stringValue(-2, 2));
        assertEquals("-11111111", IntegerConverter.stringValue(-255, 2));
        assertEquals("-FF", IntegerConverter.stringValue(-255, 16));
        assertEquals("-Z", IntegerConverter.stringValue(-35, 36));
    }

    // ==================== BOUNDARY TESTS ====================

    @Test
    @DisplayName("stringValue handles Integer.MAX_VALUE")
    void testMaxValue() {
        for (int base = 2; base <= 36; base++) {
            String expected = Integer.toString(Integer.MAX_VALUE, base).toUpperCase();
            String actual = IntegerConverter.stringValue(Integer.MAX_VALUE, base);
            assertEquals(expected, actual, "MAX_VALUE in base " + base);
        }
    }

    @Test
    @DisplayName("stringValue handles Integer.MIN_VALUE")
    void testMinValue() {
        for (int base = 2; base <= 36; base++) {
            String expected = Integer.toString(Integer.MIN_VALUE, base).toUpperCase();
            String actual = IntegerConverter.stringValue(Integer.MIN_VALUE, base);
            assertEquals(expected, actual, "MIN_VALUE in base " + base);
        }
    }

    @Test
    @DisplayName("stringValue handles base boundaries (2 and 36)")
    void testBaseBoundaries() {
        // Base 2
        assertEquals("1010", IntegerConverter.stringValue(10, 2));
        assertEquals("-1010", IntegerConverter.stringValue(-10, 2));

        // Base 36
        assertEquals("10", IntegerConverter.stringValue(36, 36));
        assertEquals("Z", IntegerConverter.stringValue(35, 36));
        assertEquals("1Z", IntegerConverter.stringValue(71, 36)); // 36 + 35
    }

    // ==================== COMPREHENSIVE COMPARISON TESTS ====================

    @ParameterizedTest
    @MethodSource("allValuesAndBases")
    @DisplayName("stringValue matches Integer.toString for all values and bases")
    void testAgainstIntegerToString(int value, int base) {
        String expected = Integer.toString(value, base).toUpperCase();
        String actual = IntegerConverter.stringValue(value, base);
        assertEquals(expected, actual,
            "value=" + value + ", base=" + base + ": expected=" + expected + ", actual=" + actual);
    }

    static Object[][] allValuesAndBases() {
        int[] values = {0, 1, 2, 3, 4, 5, 7, 8, 9, 10, 15, 16, 31, 32, 33,
                       63, 64, 65, 100, 255, 256, 511, 512, 1000, 1023, 1024,
                       65535, 65536, 100000, 1000000,
                       -1, -2, -3, -4, -5, -7, -8, -9, -10, -15, -16, -31, -32, -33,
                       -63, -64, -65, -100, -255, -256, -511, -512, -1000, -1023, -1024,
                       -65535, -65536, -100000, -1000000,
                       Integer.MAX_VALUE, Integer.MIN_VALUE};
        int[] bases = {2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16,
                      17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36};

        Object[][] result = new Object[values.length * bases.length][2];
        int idx = 0;
        for (int v : values) {
            for (int b : bases) {
                result[idx++] = new Object[]{v, b};
            }
        }
        return result;
    }

    // ==================== RECURSIVE VS ITERATIVE TESTS ====================

    @ParameterizedTest
    @MethodSource("allValuesAndBases")
    @DisplayName("Recursive and iterative versions produce identical results")
    void testRecursiveEqualsIterative(int value, int base) {
        String recursive = IntegerConverter.stringValue(value, base);
        String iterative = IntegerConverter.stringValueIterative(value, base);
        assertEquals(recursive, iterative,
            "Mismatch for value=" + value + ", base=" + base);
    }

    @Test
    @DisplayName("Benchmark runs without error")
    void testBenchmark() {
        long[] results = IntegerConverter.benchmark(100, 10);
        assertEquals(2, results.length);
        assertTrue(results[0] >= 0, "Recursive time should be non-negative");
        assertTrue(results[1] >= 0, "Iterative time should be non-negative");
    }
}