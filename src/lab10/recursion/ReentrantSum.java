package lab10.recursion;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Utility class demonstrating reentrant vs non-reentrant recursive array summation.
 *
 * <p>Preconditions:</p>
 * <ul>
 *   <li>Input array must not be null</li>
 *   <li>Index must be non-negative</li>
 * </ul>
 *
 * <p>Postconditions:</p>
 * <ul>
 *   <li>sumArray returns the sum of elements from index to end</li>
 *   <li>Reentrant version uses only local variables and parameters (thread-safe)</li>
 *   <li>Non-reentrant version uses static mutable state (not thread-safe)</li>
 *   <li>Synchronized version uses synchronization (thread-safe but serialized)</li>
 * </ul>
 *
 * @author SE-314 Lab 10
 * @version 1.0
 */
public final class ReentrantSum {

    /** Private constructor to prevent instantiation. */
    private ReentrantSum() {
        throw new UnsupportedOperationException("Utility class");
    }

    // ==================== REENTRANT VERSION (thread-safe) ====================

    /**
     * Recursively sums array elements from index to end.
     * Uses only local variables and parameters - fully reentrant and thread-safe.
     * No shared mutable state.
     *
     * @param arr the array to sum (must not be null)
     * @param index starting index (must be >= 0)
     * @return sum of elements from index to end
     * @throws IllegalArgumentException if arr is null or index is negative
     */
    public static int sumArray(int[] arr, int index) {
        if (arr == null) {
            throw new IllegalArgumentException("Array cannot be null");
        }
        if (index < 0) {
            throw new IllegalArgumentException("Index cannot be negative: " + index);
        }

        // Base case: index past end of array
        if (index >= arr.length) {
            return 0;
        }

        // Recursive case: current element + sum of rest
        return arr[index] + sumArray(arr, index + 1);
    }

    /**
     * Convenience overload starting from index 0.
     *
     * @param arr the array to sum
     * @return sum of all elements
     */
    public static int sumArray(int[] arr) {
        return sumArray(arr, 0);
    }

    // ==================== NON-REENTRANT VERSION (not thread-safe) ====================

    /** Shared mutable accumulator - NOT thread-safe. */
    private static int nonReentrantAccumulator;

    /**
     * Non-reentrant recursive sum using a static mutable accumulator.
     * NOT thread-safe: concurrent calls will corrupt each other's results.
     *
     * @param arr the array to sum
     * @param index starting index
     * @return sum of elements from index to end
     */
    public static int sumArrayNonReentrant(int[] arr, int index) {
        if (arr == null) {
            throw new IllegalArgumentException("Array cannot be null");
        }
        if (index < 0) {
            throw new IllegalArgumentException("Index cannot be negative: " + index);
        }

        // Base case
        if (index >= arr.length) {
            int result = nonReentrantAccumulator;
            nonReentrantAccumulator = 0; // Reset for next call
            return result;
        }

        // Accumulate in shared static variable
        nonReentrantAccumulator += arr[index];
        return sumArrayNonReentrant(arr, index + 1);
    }

    /**
     * Convenience overload for non-reentrant version.
     */
    public static int sumArrayNonReentrant(int[] arr) {
        return sumArrayNonReentrant(arr, 0);
    }

    // ==================== SYNCHRONIZED VERSION (thread-safe but serialized) ====================

    /** Shared mutable accumulator for synchronized version. */
    private static int synchronizedAccumulator;

    /**
     * Synchronized non-reentrant recursive sum.
     * Thread-safe due to synchronization, but serializes all callers.
     *
     * @param arr the array to sum
     * @param index starting index
     * @return sum of elements from index to end
     */
    public static synchronized int sumArraySynchronized(int[] arr, int index) {
        if (arr == null) {
            throw new IllegalArgumentException("Array cannot be null");
        }
        if (index < 0) {
            throw new IllegalArgumentException("Index cannot be negative: " + index);
        }

        // Base case
        if (index >= arr.length) {
            int result = synchronizedAccumulator;
            synchronizedAccumulator = 0;
            return result;
        }

        synchronizedAccumulator += arr[index];
        return sumArraySynchronized(arr, index + 1);
    }

    /**
     * Convenience overload for synchronized version.
     */
    public static synchronized int sumArraySynchronized(int[] arr) {
        return sumArraySynchronized(arr, 0);
    }

    // ==================== CONCURRENCY DEMONSTRATION ====================

    /**
     * Result of a concurrency test run.
     */
    public static class ConcurrencyResult {
        public final String testName;
        public final int threadCount;
        public final int iterationsPerThread;
        public final int expectedSum;
        public final int correctResults;
        public final int incorrectResults;
        public final long totalTimeMs;

        public ConcurrencyResult(String testName, int threadCount, int iterationsPerThread,
                                int expectedSum, int correctResults, int incorrectResults,
                                long totalTimeMs) {
            this.testName = testName;
            this.threadCount = threadCount;
            this.iterationsPerThread = iterationsPerThread;
            this.expectedSum = expectedSum;
            this.correctResults = correctResults;
            this.incorrectResults = incorrectResults;
            this.totalTimeMs = totalTimeMs;
        }

        public boolean allCorrect() {
            return incorrectResults == 0;
        }

        @Override
        public String toString() {
            return String.format("%s: threads=%d, iterations=%d, expected=%d, correct=%d, incorrect=%d, time=%dms, %s",
                testName, threadCount, iterationsPerThread, expectedSum,
                correctResults, incorrectResults, totalTimeMs,
                allCorrect() ? "PASS" : "FAIL");
        }
    }

    /**
     * Runs a concurrency test for a given sum method.
     *
     * @param testName name of the test
     * @param methodName name of the method to test ("reentrant", "nonReentrant", "synchronized")
     * @param arr the array to sum
     * @param threadCount number of concurrent threads
     * @param iterationsPerThread how many times each thread calls the method
     * @return test result
     */
    public static ConcurrencyResult runConcurrencyTest(String testName, String methodName,
                                                        int[] arr, int threadCount,
                                                        int iterationsPerThread) {
        int expectedSum = Arrays.stream(arr).sum();
        int correctResults = 0;
        int incorrectResults = 0;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        long startTime = System.nanoTime();

        try {
            Callable<Integer> task = () -> {
                int localCorrect = 0;
                int localIncorrect = 0;
                for (int i = 0; i < iterationsPerThread; i++) {
                    int result;
                    switch (methodName) {
                        case "reentrant":
                            result = sumArray(arr);
                            break;
                        case "nonReentrant":
                            result = sumArrayNonReentrant(arr);
                            break;
                        case "synchronized":
                            result = sumArraySynchronized(arr);
                            break;
                        default:
                            throw new IllegalArgumentException("Unknown method: " + methodName);
                    }
                    if (result == expectedSum) {
                        localCorrect++;
                    } else {
                        localIncorrect++;
                    }
                }
                return localCorrect * 1000000 + localIncorrect; // Encode both counts
            };

            Future<Integer>[] futures = new Future[threadCount];
            for (int i = 0; i < threadCount; i++) {
                futures[i] = executor.submit(task);
            }

            for (Future<Integer> future : futures) {
                int encoded = future.get();
                correctResults += encoded / 1000000;
                incorrectResults += encoded % 1000000;
            }
        } catch (Exception e) {
            throw new RuntimeException("Concurrency test failed", e);
        } finally {
            executor.shutdown();
            try {
                executor.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        long totalTimeMs = (System.nanoTime() - startTime) / 1_000_000;
        return new ConcurrencyResult(testName, threadCount, iterationsPerThread,
                                    expectedSum, correctResults, incorrectResults, totalTimeMs);
    }

    /**
     * Runs comprehensive concurrency demonstration.
     */
    public static void runConcurrencyDemo() {
        // Create test arrays
        int[] sharedArray = new int[1000];
        Random rand = new Random(42);
        for (int i = 0; i < sharedArray.length; i++) {
            sharedArray[i] = rand.nextInt(100);
        }

        int[][] differentArrays = new int[10][100];
        for (int i = 0; i < differentArrays.length; i++) {
            for (int j = 0; j < differentArrays[i].length; j++) {
                differentArrays[i][j] = rand.nextInt(100);
            }
        }

        int threadCount = 8;
        int iterationsPerThread = 100;

        System.out.println("\n=== Reentrancy Demonstration ===");
        System.out.println("Shared read-only array (1000 elements)");
        System.out.println("Thread count: " + threadCount);
        System.out.println("Iterations per thread: " + iterationsPerThread);
        System.out.println("Total calls per version: " + (threadCount * iterationsPerThread));

        // Test 1: Reentrant version with shared array
        ConcurrencyResult r1 = runConcurrencyTest("Reentrant (shared array)", "reentrant",
                                                   sharedArray, threadCount, iterationsPerThread);
        System.out.println(r1);

        // Test 2: Reentrant version with different arrays per thread
        ConcurrencyResult r2 = runConcurrencyTest("Reentrant (different arrays)", "reentrant",
                                                   differentArrays[0], threadCount, iterationsPerThread);
        System.out.println(r2);

        // Test 3: Non-reentrant version (expected to fail)
        // Reset accumulator
        nonReentrantAccumulator = 0;
        ConcurrencyResult r3 = runConcurrencyTest("Non-Reentrant (shared array)", "nonReentrant",
                                                   sharedArray, threadCount, iterationsPerThread);
        System.out.println(r3);
        System.out.println("  ^ Non-reentrant version shows race conditions (incorrect results expected)");

        // Test 4: Synchronized version
        synchronizedAccumulator = 0;
        ConcurrencyResult r4 = runConcurrencyTest("Synchronized (shared array)", "synchronized",
                                                   sharedArray, threadCount, iterationsPerThread);
        System.out.println(r4);
        System.out.println("  ^ Synchronized version is correct but serializes callers (slower)");

        System.out.println("\n=== Summary ===");
        System.out.println("Reentrant version: Always correct, no synchronization overhead");
        System.out.println("Non-reentrant version: Race conditions cause incorrect results");
        System.out.println("Synchronized version: Correct but serialized (performance cost)");
    }
}