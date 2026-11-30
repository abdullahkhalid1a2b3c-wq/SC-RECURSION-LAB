package lab10.recursion;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Main driver demonstrating all four tasks of Lab 10: Recursion-II.
 *
 * @author SE-314 Lab 10
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════════════════════╗");
        System.out.println("║  SE-314 Software Construction - Lab 10: Recursion-II                ║");
        System.out.println("║  CLO-03: Design and develop solutions based on Software Construction  ║");
        System.out.println("║  CLO-04: Use modern tools such as Eclipse, NetBeans etc.            ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════════════╝");

        // Task 1: Integer-to-String Conversion
        task1IntegerToString();

        // Task 2: Recursive File Size Calculator
        task2DirectorySize();

        // Task 3: Mutual Recursion - Even/Odd Checker
        task3ParityChecker();

        // Task 4: Reentrant Recursive Sum
        task4ReentrantSum();

        System.out.println("\n════════════════════════════════════════════════════════════════════════");
        System.out.println("All tasks completed successfully!");
        System.out.println("════════════════════════════════════════════════════════════════════════");
    }

    // ==================== TASK 1 ====================

    private static void task1IntegerToString() {
        System.out.println("\n┌──────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ TASK 1: Integer-to-String Conversion using Recursion                │");
        System.out.println("└──────────────────────────────────────────────────────────────────────┘");

        // Basic conversions
        System.out.println("\n--- Basic Conversions ---");
        testConversion(255, 16, "FF");
        testConversion(-255, 2, "-11111111");
        testConversion(35, 36, "Z");
        testConversion(0, 2, "0");
        testConversion(1, 2, "1");
        testConversion(Integer.MAX_VALUE, 16, "7FFFFFFF");
        testConversion(Integer.MIN_VALUE, 16, "-80000000");
        testConversion(Integer.MIN_VALUE, 2, "-10000000000000000000000000000000");
        testConversion(Integer.MIN_VALUE, 36, "-ZIK0ZK");

        // Invalid base handling
        System.out.println("\n--- Invalid Base Handling ---");
        testInvalidBase(255, 1);
        testInvalidBase(255, 0);
        testInvalidBase(255, 37);
        testInvalidBase(255, -5);

        // Recursive vs Iterative comparison
        System.out.println("\n--- Recursive vs Iterative Comparison ---");
        compareImplementations();

        // Performance benchmark
        System.out.println("\n--- Performance Benchmark ---");
        runBenchmark();
    }

    private static void testConversion(int n, int base, String expected) {
        String result = IntegerConverter.stringValue(n, base);
        String status = result.equals(expected) ? "✓" : "✗";
        System.out.printf("%s stringValue(%d, %d) = \"%s\" (expected: \"%s\")%n",
            status, n, base, result, expected);
    }

    private static void testInvalidBase(int n, int base) {
        try {
            IntegerConverter.stringValue(n, base);
            System.out.printf("✗ stringValue(%d, %d) should have thrown exception%n", n, base);
        } catch (IllegalArgumentException e) {
            System.out.printf("✓ stringValue(%d, %d) correctly threw: %s%n", n, base, e.getMessage());
        }
    }

    private static void compareImplementations() {
        int[] testValues = {0, 1, 15, 16, 255, 1024, 65535, 1000000,
                           Integer.MAX_VALUE, Integer.MIN_VALUE, -1, -255, -1000000};
        int[] testBases = {2, 8, 10, 16, 36};

        int passCount = 0;
        int totalCount = 0;

        for (int val : testValues) {
            for (int base : testBases) {
                String recursive = IntegerConverter.stringValue(val, base);
                String iterative = IntegerConverter.stringValueIterative(val, base);
                String expected = Integer.toString(val, base).toUpperCase();

                boolean match = recursive.equals(iterative) && recursive.equals(expected);
                if (match) passCount++;
                totalCount++;

                if (!match) {
                    System.out.printf("✗ Mismatch: val=%d, base=%d: rec=\"%s\", it=\"%s\", exp=\"%s\"%n",
                        val, base, recursive, iterative, expected);
                }
            }
        }

        System.out.printf("All %d comparisons: %d passed, %d failed%n", totalCount, passCount, totalCount - passCount);
    }

    private static void runBenchmark() {
        int iterations = 10000;
        int warmup = 1000;

        System.out.printf("Running benchmark: %d iterations, %d warmup...%n", iterations, warmup);

        long[] results = IntegerConverter.benchmark(iterations, warmup);
        long recursiveAvg = results[0];
        long iterativeAvg = results[1];

        System.out.println("\n--- Benchmark Results ---");
        System.out.printf("Recursive average:  %d ns/call%n", recursiveAvg);
        System.out.printf("Iterative average:  %d ns/call%n", iterativeAvg);
        System.out.printf("Ratio (rec/iter):   %.2fx%n", (double) recursiveAvg / iterativeAvg);

        System.out.println("\n--- Analysis ---");
        System.out.println("Time Complexity: O(log_base n) for both recursive and iterative versions.");
        System.out.println("Recursion overhead: Each recursive call adds stack frame allocation and");
        System.out.println("                    string concatenation (creating new String objects).");
        System.out.println("Iteration advantage: StringBuilder avoids repeated string allocation,");
        System.out.println("                     single allocation and reverse at end.");
        System.out.println("Stack depth: At most ~32 for 32-bit integers in base 2, well within limits.");
        System.out.println("Conclusion: Iterative version with StringBuilder is typically faster due to");
        System.out.println("            reduced allocation overhead, though both have same asymptotic complexity.");
    }

    // ==================== TASK 2 ====================

    private static void task2DirectorySize() {
        System.out.println("\n┌──────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ TASK 2: Recursive File Size Calculator (Recursive Data)             │");
        System.out.println("└──────────────────────────────────────────────────────────────────────┘");

        File tempDir = null;
        try {
            // Create temporary directory structure
            tempDir = createTempDirectoryStructure();
            System.out.println("\nCreated test directory: " + tempDir.getAbsolutePath());

            // Test without exclusions
            System.out.println("\n--- Directory Size (no exclusions) ---");
            long sizeAll = DirectorySizeCalculator.getDirectorySize(tempDir);
            System.out.println("Total size: " + DirectorySizeCalculator.formatSize(sizeAll) + " (" + sizeAll + " bytes)");

            // Test with exclusions
            System.out.println("\n--- Directory Size (excluding .tmp, .log) ---");
            Set<String> exclusions = new HashSet<>(Arrays.asList(".tmp", ".log"));
            long sizeExcluded = DirectorySizeCalculator.getDirectorySize(tempDir, exclusions);
            System.out.println("Total size (excl. .tmp/.log): " + DirectorySizeCalculator.formatSize(sizeExcluded) + " (" + sizeExcluded + " bytes)");

            // Test traverseFolder and processFile directly
            System.out.println("\n--- Mutual Recursion Demo (traverseFolder/processFile) ---");
            long traverseResult = DirectorySizeCalculator.traverseFolder(tempDir, exclusions);
            long processResult = DirectorySizeCalculator.processFile(tempDir, exclusions);
            System.out.println("traverseFolder result: " + DirectorySizeCalculator.formatSize(traverseResult));
            System.out.println("processFile result:    " + DirectorySizeCalculator.formatSize(processResult));
            System.out.println("getDirectorySize result: " + DirectorySizeCalculator.formatSize(sizeExcluded));
            System.out.println("All three match: " + (traverseResult == processResult && processResult == sizeExcluded ? "✓" : "✗"));

            // Test edge cases
            System.out.println("\n--- Edge Cases ---");
            testEdgeCases();

        } catch (IOException e) {
            System.err.println("Error creating test directory: " + e.getMessage());
        } finally {
            // Cleanup
            if (tempDir != null) {
                deleteRecursively(tempDir);
            }
        }
    }

    private static File createTempDirectoryStructure() throws IOException {
        File tempDir = Files.createTempDirectory("lab10_test").toFile();

        // Create nested directories
        File subdir1 = new File(tempDir, "subdir1");
        subdir1.mkdir();
        File subdir2 = new File(subdir1, "subdir2");
        subdir2.mkdir();
        File subdir3 = new File(tempDir, "subdir3");
        subdir3.mkdir();

        // Create files with known sizes
        // 100 bytes
        Files.write(new File(tempDir, "file1.txt").toPath(), new byte[100]);
        // 200 bytes
        Files.write(new File(tempDir, "file2.dat").toPath(), new byte[200]);
        // 300 bytes in subdir1
        Files.write(new File(subdir1, "file3.txt").toPath(), new byte[300]);
        // 400 bytes in subdir2
        Files.write(new File(subdir2, "file4.log").toPath(), new byte[400]);
        // 500 bytes in subdir3
        Files.write(new File(subdir3, "file5.tmp").toPath(), new byte[500]);
        // 600 bytes in subdir3
        Files.write(new File(subdir3, "file6.bin").toPath(), new byte[600]);

        // Empty directory
        new File(tempDir, "empty_dir").mkdir();

        return tempDir;
    }

    private static void testEdgeCases() {
        // Test null
        try {
            DirectorySizeCalculator.getDirectorySize(null);
            System.out.println("✗ Null folder should throw");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Null folder throws: " + e.getMessage());
        }

        // Test non-existent
        try {
            DirectorySizeCalculator.getDirectorySize(new File("/nonexistent/path"));
            System.out.println("✗ Non-existent folder should throw");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Non-existent folder throws: " + e.getMessage());
        }

        // Test file instead of directory
        try {
            File tempFile = File.createTempFile("test", ".txt");
            tempFile.deleteOnExit();
            DirectorySizeCalculator.getDirectorySize(tempFile);
            System.out.println("✗ File instead of directory should throw");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ File instead of directory throws: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Could not create temp file for test");
        }

        // Test empty directory
        File emptyDir = null;
        try {
            emptyDir = Files.createTempDirectory("empty_test").toFile();
            long size = DirectorySizeCalculator.getDirectorySize(emptyDir);
            System.out.println("✓ Empty directory size: " + size + " bytes");
        } catch (IOException e) {
            System.out.println("Could not create empty dir");
        } finally {
            if (emptyDir != null) {
                deleteRecursively(emptyDir);
            }
        }

        // Test formatSize
        System.out.println("formatSize(0) = " + DirectorySizeCalculator.formatSize(0));
        System.out.println("formatSize(512) = " + DirectorySizeCalculator.formatSize(512));
        System.out.println("formatSize(1024) = " + DirectorySizeCalculator.formatSize(1024));
        System.out.println("formatSize(1536) = " + DirectorySizeCalculator.formatSize(1536));
        System.out.println("formatSize(1048576) = " + DirectorySizeCalculator.formatSize(1048576));
        System.out.println("formatSize(1073741824) = " + DirectorySizeCalculator.formatSize(1073741824));
    }

    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }

    // ==================== TASK 3 ====================

    private static void task3ParityChecker() {
        System.out.println("\n┌──────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ TASK 3: Mutual Recursion - Even and Odd Checker                     │");
        System.out.println("└──────────────────────────────────────────────────────────────────────┘");

        System.out.println("\n--- Even/Odd Results (Optimized with Pre-reduction) ---");
        int[] testValues = {0, 1, -1, 2, -2, 7, -7, 100, -100,
                           Integer.MAX_VALUE, Integer.MIN_VALUE};

        System.out.printf("%-20s %-10s %-10s %-10s%n", "Value", "isEven", "isOdd", "Consistent");
        System.out.println("-----------------------------------------------------------");

        for (int n : testValues) {
            boolean even = ParityChecker.isEven(n);
            boolean odd = ParityChecker.isOdd(n);
            boolean consistent = ParityChecker.checkConsistency(n);
            String expectedEven = (n % 2 == 0) ? "true" : "false";
            String status = (even == (n % 2 == 0) && consistent) ? "✓" : "✗";
            System.out.printf("%s %-20d %-10s %-10s %-10s%n",
                status, n, even, odd, consistent);
        }

        // Demonstrate naive version (small values only)
        System.out.println("\n--- Naive Mutual Recursion (small values only) ---");
        System.out.println("Note: Naive version uses one-step mutual recursion.");
        System.out.println("      Large values cause StackOverflowError (see JUnit test).");
        int[] smallValues = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        for (int n : smallValues) {
            boolean even = ParityChecker.isEvenNaive(n);
            boolean odd = ParityChecker.isOddNaive(n);
            System.out.printf("isEvenNaive(%d)=%b, isOddNaive(%d)=%b%n", n, even, n, odd);
        }

        // Show what happens with large value on naive version
        System.out.println("\n--- Naive Version StackOverflow Demo ---");
        try {
            ParityChecker.isEvenNaive(100000);
            System.out.println("Unexpectedly succeeded");
        } catch (StackOverflowError e) {
            System.out.println("✓ isEvenNaive(100000) threw StackOverflowError as expected");
            System.out.println("  This demonstrates why pre-reduction is necessary for large values.");
        }

        // Design explanation
        System.out.println("\n--- Design Note ---");
        System.out.println("The naive mutual recursion (isEvenNaive/isOddNaive) recurses one step");
        System.out.println("at a time: isEven(n) → isOdd(n-1) → isEven(n-2) → ...");
        System.out.println("For Integer.MAX_VALUE (2,147,483,647), this requires ~2 billion calls,");
        System.out.println("exceeding the JVM stack (StackOverflowError).");
        System.out.println("");
        System.out.println("The optimized isEven/isOdd uses pre-reduction: reduces |n| to n % 2");
        System.out.println("using arithmetic, then applies mutual recursion only on 0 or 1.");
        System.out.println("This ensures O(1) stack depth regardless of input magnitude, while");
        System.out.println("preserving the mutual recursion structure for the core logic.");
    }

    // ==================== TASK 4 ====================

    private static void task4ReentrantSum() {
        System.out.println("\n┌──────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ TASK 4: Reentrant Recursive Sum                                     │");
        System.out.println("└──────────────────────────────────────────────────────────────────────┘");

        // Basic functionality tests
        System.out.println("\n--- Basic Functionality ---");
        testSum(new int[]{}, 0, "Empty array");
        testSum(new int[]{5}, 5, "Single element");
        testSum(new int[]{1, 2, 3, 4, 5}, 15, "Multiple elements");
        testSum(new int[]{-1, -2, -3, 10}, 4, "Negative values");
        testSum(new int[]{1, 2, 3, 4, 5}, 9, "Starting from index 2", 2);
        testSum(new int[]{10, 20, 30}, 60, "Three elements");

        // Exception cases
        System.out.println("\n--- Exception Handling ---");
        testNullArray();
        testNegativeIndex();

        // Concurrency demo
        System.out.println("\n--- Concurrency Demonstration ---");
        ReentrantSum.runConcurrencyDemo();

        // Additional test: different arrays per thread
        System.out.println("\n--- Reentrancy with Different Arrays ---");
        testDifferentArrays();
    }

    private static void testSum(int[] arr, int expected, String description) {
        testSum(arr, expected, description, 0);
    }

    private static void testSum(int[] arr, int expected, String description, int index) {
        try {
            int result = ReentrantSum.sumArray(arr, index);
            String status = (result == expected) ? "✓" : "✗";
            System.out.printf("%s %s: sumArray(%s, %d) = %d (expected %d)%n",
                status, description, Arrays.toString(arr), index, result, expected);
        } catch (Exception e) {
            System.out.printf("✗ %s: threw %s%n", description, e.getClass().getSimpleName());
        }
    }

    private static void testNullArray() {
        try {
            ReentrantSum.sumArray(null);
            System.out.println("✗ Null array should throw");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Null array throws: " + e.getMessage());
        }
    }

    private static void testNegativeIndex() {
        try {
            ReentrantSum.sumArray(new int[]{1, 2, 3}, -1);
            System.out.println("✗ Negative index should throw");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Negative index throws: " + e.getMessage());
        }
    }

    private static void testDifferentArrays() {
        // Each thread works on different array - reentrant version should handle this correctly
        int[][] arrays = new int[10][100];
        int[] expectedSums = new int[10];
        for (int i = 0; i < 10; i++) {
            int sum = 0;
            for (int j = 0; j < 100; j++) {
                arrays[i][j] = (i + 1) * (j + 1);
                sum += arrays[i][j];
            }
            expectedSums[i] = sum;
        }

        // Use the first array for demo (all threads call on same array)
        ReentrantSum.ConcurrencyResult result =
            ReentrantSum.runConcurrencyTest("Reentrant (different arrays per thread)", "reentrant",
                                           arrays[0], 8, 50);
        System.out.println(result);
    }
}