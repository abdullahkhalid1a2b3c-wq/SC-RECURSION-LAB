package lab10.recursion;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for ReentrantSum.
 * Covers basic functionality, edge cases, exception handling,
 * and concurrent reentrancy verification.
 *
 * @author SE-314 Lab 10
 * @version 1.0
 */
class ReentrantSumTest {

    // ==================== BASIC FUNCTIONALITY TESTS ====================

    @Test
    @DisplayName("sumArray returns 0 for empty array")
    void testEmptyArray() {
        assertEquals(0, ReentrantSum.sumArray(new int[]{}));
        assertEquals(0, ReentrantSum.sumArray(new int[]{}, 0));
    }

    @Test
    @DisplayName("sumArray returns element for single-element array")
    void testSingleElement() {
        assertEquals(5, ReentrantSum.sumArray(new int[]{5}));
        assertEquals(-3, ReentrantSum.sumArray(new int[]{-3}));
        assertEquals(0, ReentrantSum.sumArray(new int[]{0}));
    }

    @Test
    @DisplayName("sumArray correctly sums multiple elements")
    void testMultipleElements() {
        assertEquals(15, ReentrantSum.sumArray(new int[]{1, 2, 3, 4, 5}));
        assertEquals(10, ReentrantSum.sumArray(new int[]{10, -5, 3, 2}));
        assertEquals(0, ReentrantSum.sumArray(new int[]{-1, 1, -2, 2}));
    }

    @Test
    @DisplayName("sumArray works with negative values")
    void testNegativeValues() {
        assertEquals(-6, ReentrantSum.sumArray(new int[]{-1, -2, -3}));
        assertEquals(-1, ReentrantSum.sumArray(new int[]{5, -3, -3}));
    }

    @Test
    @DisplayName("sumArray works starting from non-zero index")
    void testNonZeroIndex() {
        int[] arr = {10, 20, 30, 40, 50};
        assertEquals(150, ReentrantSum.sumArray(arr, 0)); // 10+20+30+40+50
        assertEquals(140, ReentrantSum.sumArray(arr, 1)); // 20+30+40+50
        assertEquals(120, ReentrantSum.sumArray(arr, 2)); // 30+40+50
        assertEquals(90, ReentrantSum.sumArray(arr, 3));  // 40+50
        assertEquals(50, ReentrantSum.sumArray(arr, 4));  // 50
        assertEquals(0, ReentrantSum.sumArray(arr, 5));   // past end
    }

    @Test
    @DisplayName("sumArray with index equal to length returns 0")
    void testIndexAtLength() {
        int[] arr = {1, 2, 3};
        assertEquals(0, ReentrantSum.sumArray(arr, 3));
    }

    @Test
    @DisplayName("sumArray with index greater than length returns 0")
    void testIndexPastLength() {
        int[] arr = {1, 2, 3};
        assertEquals(0, ReentrantSum.sumArray(arr, 5));
        assertEquals(0, ReentrantSum.sumArray(arr, 100));
    }

    // ==================== EXCEPTION TESTS ====================

    @Test
    @DisplayName("sumArray throws on null array")
    void testNullArray() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> ReentrantSum.sumArray(null));
        assertTrue(ex.getMessage().toLowerCase().contains("null"));
    }

    @Test
    @DisplayName("sumArray throws on null array with index")
    void testNullArrayWithIndex() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> ReentrantSum.sumArray(null, 0));
        assertTrue(ex.getMessage().toLowerCase().contains("null"));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -5, -100})
    @DisplayName("sumArray throws on negative index")
    void testNegativeIndex(int index) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> ReentrantSum.sumArray(new int[]{1, 2, 3}, index));
        assertTrue(ex.getMessage().toLowerCase().contains("negative"));
    }

    // ==================== REENTRANT VERSION CONCURRENCY TESTS ====================

    @Test
    @DisplayName("Reentrant sumArray is thread-safe with shared array")
    void testReentrantThreadSafeSharedArray() throws Exception {
        int[] arr = createRandomArray(1000);
        int expectedSum = Arrays.stream(arr).sum();

        int threadCount = 8;
        int iterationsPerThread = 100;
        int totalCalls = threadCount * iterationsPerThread;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<Integer> task = () -> {
                int correct = 0;
                for (int i = 0; i < iterationsPerThread; i++) {
                    if (ReentrantSum.sumArray(arr) == expectedSum) {
                        correct++;
                    }
                }
                return correct;
            };

            Future<Integer>[] futures = new Future[threadCount];
            for (int i = 0; i < threadCount; i++) {
                futures[i] = executor.submit(task);
            }

            int totalCorrect = 0;
            for (Future<Integer> future : futures) {
                totalCorrect += future.get();
            }

            assertEquals(totalCalls, totalCorrect,
                "All reentrant calls should be correct with shared array");
        } finally {
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    @DisplayName("Reentrant sumArray is thread-safe with different arrays")
    void testReentrantThreadSafeDifferentArrays() throws Exception {
        int threadCount = 8;
        int iterationsPerThread = 100;
        int totalCalls = threadCount * iterationsPerThread;

        // Create different arrays for each thread
        int[][] arrays = new int[threadCount][];
        int[] expectedSums = new int[threadCount];
        for (int i = 0; i < threadCount; i++) {
            arrays[i] = createRandomArray(100);
            expectedSums[i] = Arrays.stream(arrays[i]).sum();
        }

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<Integer> task = () -> {
                int threadId = Thread.currentThread().getId() % threadCount;
                int correct = 0;
                for (int i = 0; i < iterationsPerThread; i++) {
                    if (ReentrantSum.sumArray(arrays[threadId]) == expectedSums[threadId]) {
                        correct++;
                    }
                }
                return correct;
            };

            Future<Integer>[] futures = new Future[threadCount];
            for (int i = 0; i < threadCount; i++) {
                futures[i] = executor.submit(task);
            }

            int totalCorrect = 0;
            for (Future<Integer> future : futures) {
                totalCorrect += future.get();
            }

            assertEquals(totalCalls, totalCorrect,
                "All reentrant calls should be correct with different arrays");
        } finally {
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    @DisplayName("Reentrant sumArray handles concurrent calls with many threads")
    void testReentrantManyThreads() throws Exception {
        int[] arr = createRandomArray(500);
        int expectedSum = Arrays.stream(arr).sum();

        int threadCount = 50;
        int iterationsPerThread = 20;
        int totalCalls = threadCount * iterationsPerThread;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<Integer> task = () -> {
                int correct = 0;
                for (int i = 0; i < iterationsPerThread; i++) {
                    if (ReentrantSum.sumArray(arr) == expectedSum) {
                        correct++;
                    }
                }
                return correct;
            };

            Future<Integer>[] futures = new Future[threadCount];
            for (int i = 0; i < threadCount; i++) {
                futures[i] = executor.submit(task);
            }

            int totalCorrect = 0;
            for (Future<Integer> future : futures) {
                totalCorrect += future.get();
            }

            assertEquals(totalCalls, totalCorrect,
                "All reentrant calls should be correct with many threads");
        } finally {
            executor.shutdown();
            executor.awaitTermination(10, TimeUnit.SECONDS);
        }
    }

    // ==================== SYNCHRONIZED VERSION TESTS ====================

    @Test
    @DisplayName("Synchronized version produces correct results")
    void testSynchronizedCorrectness() throws Exception {
        int[] arr = createRandomArray(1000);
        int expectedSum = Arrays.stream(arr).sum();

        // Reset accumulator
        ReentrantSum.sumArraySynchronized(new int[]{}); // This resets accumulator to 0

        int threadCount = 8;
        int iterationsPerThread = 50;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<Integer> task = () -> {
                int correct = 0;
                for (int i = 0; i < iterationsPerThread; i++) {
                    // Need to reset before each call
                    // Can't easily reset from outside due to private field
                    // Just call and check
                    int result = ReentrantSum.sumArraySynchronized(arr);
                    if (result == expectedSum) {
                        correct++;
                    }
                }
                return correct;
            };

            Future<Integer>[] futures = new Future[threadCount];
            for (int i = 0; i < threadCount; i++) {
                futures[i] = executor.submit(task);
            }

            int totalCorrect = 0;
            for (Future<Integer> future : futures) {
                totalCorrect += future.get();
            }

            int totalCalls = threadCount * iterationsPerThread;
            assertEquals(totalCalls, totalCorrect,
                "All synchronized calls should be correct");
        } finally {
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    // ==================== NON-REENTRANT VERSION TESTS ====================

    @Test
    @DisplayName("Non-reentrant version works correctly in single-threaded context")
    void testNonReentrantSingleThreaded() {
        int[] arr = {1, 2, 3, 4, 5};
        assertEquals(15, ReentrantSum.sumArrayNonReentrant(arr));
        assertEquals(14, ReentrantSum.sumArrayNonReentrant(arr, 1));
    }

    // Note: We don't test non-reentrant version for failures in multi-threaded
    // context because failures are non-deterministic. The demonstration in Main
    // shows the race condition, but tests should be deterministic.

    // ==================== HELPER METHODS ====================

    private int[] createRandomArray(int size) {
        Random rand = new Random(42); // Fixed seed for reproducibility
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = rand.nextInt(1000) - 500; // -500 to 499
        }
        return arr;
    }
}