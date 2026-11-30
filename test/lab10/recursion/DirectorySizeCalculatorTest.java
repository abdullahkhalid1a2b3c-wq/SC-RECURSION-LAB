package lab10.recursion;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for DirectorySizeCalculator.
 * Covers base cases, nested directories, excluded extensions, mutual recursion,
 * edge cases, and exception conditions.
 *
 * @author SE-314 Lab 10
 * @version 1.0
 */
class DirectorySizeCalculatorTest {

    @TempDir
    File tempDir;

    // ==================== BASIC FUNCTIONALITY TESTS ====================

    @Test
    @DisplayName("getDirectorySize returns correct size for flat directory")
    void testFlatDirectory() throws IOException {
        // Create files: 100 + 200 + 300 = 600 bytes
        Files.write(new File(tempDir, "file1.txt").toPath(), new byte[100]);
        Files.write(new File(tempDir, "file2.dat").toPath(), new byte[200]);
        Files.write(new File(tempDir, "file3.bin").toPath(), new byte[300]);

        long size = DirectorySizeCalculator.getDirectorySize(tempDir);
        assertEquals(600, size);
    }

    @Test
    @DisplayName("getDirectorySize handles nested directories")
    void testNestedDirectories() throws IOException {
        // Structure:
        // tempDir/
        //   file1.txt (100)
        //   subdir1/
        //     file2.txt (200)
        //     subdir2/
        //       file3.txt (300)
        //   subdir3/
        //     file4.txt (400)
        Files.write(new File(tempDir, "file1.txt").toPath(), new byte[100]);

        File subdir1 = new File(tempDir, "subdir1");
        subdir1.mkdir();
        Files.write(new File(subdir1, "file2.txt").toPath(), new byte[200]);

        File subdir2 = new File(subdir1, "subdir2");
        subdir2.mkdir();
        Files.write(new File(subdir2, "file3.txt").toPath(), new byte[300]);

        File subdir3 = new File(tempDir, "subdir3");
        subdir3.mkdir();
        Files.write(new File(subdir3, "file4.txt").toPath(), new byte[400]);

        long size = DirectorySizeCalculator.getDirectorySize(tempDir);
        assertEquals(1000, size); // 100 + 200 + 300 + 400
    }

    @Test
    @DisplayName("getDirectorySize handles empty directory")
    void testEmptyDirectory() {
        long size = DirectorySizeCalculator.getDirectorySize(tempDir);
        assertEquals(0, size);
    }

    @Test
    @DisplayName("getDirectorySize ignores empty subdirectories")
    void testEmptySubdirectories() throws IOException {
        File empty1 = new File(tempDir, "empty1");
        empty1.mkdir();
        File empty2 = new File(empty1, "empty2");
        empty2.mkdir();

        Files.write(new File(tempDir, "file.txt").toPath(), new byte[500]);

        long size = DirectorySizeCalculator.getDirectorySize(tempDir);
        assertEquals(500, size);
    }

    // ==================== EXCLUSION TESTS ====================

    @Test
    @DisplayName("getDirectorySize excludes specified extensions")
    void testExcludedExtensions() throws IOException {
        Files.write(new File(tempDir, "file1.txt").toPath(), new byte[100]);
        Files.write(new File(tempDir, "file2.tmp").toPath(), new byte[200]);
        Files.write(new File(tempDir, "file3.log").toPath(), new byte[300]);
        Files.write(new File(tempDir, "file4.dat").toPath(), new byte[400]);

        Set<String> exclusions = new HashSet<>();
        exclusions.add(".tmp");
        exclusions.add(".log");

        long size = DirectorySizeCalculator.getDirectorySize(tempDir, exclusions);
        assertEquals(500, size); // 100 + 400 (txt + dat)
    }

    @Test
    @DisplayName("getDirectorySize exclusion is case-insensitive")
    void testExclusionCaseInsensitive() throws IOException {
        Files.write(new File(tempDir, "file1.TMP").toPath(), new byte[100]);
        Files.write(new File(tempDir, "file2.Log").toPath(), new byte[200]);
        Files.write(new File(tempDir, "file3.tmp").toPath(), new byte[300]);
        Files.write(new File(tempDir, "file4.log").toPath(), new byte[400]);

        Set<String> exclusions = new HashSet<>();
        exclusions.add(".tmp");
        exclusions.add(".log");

        long size = DirectorySizeCalculator.getDirectorySize(tempDir, exclusions);
        assertEquals(0, size); // All excluded
    }

    @Test
    @DisplayName("getDirectorySize handles exclusions without leading dot")
    void testExclusionWithoutDot() throws IOException {
        Files.write(new File(tempDir, "file1.txt").toPath(), new byte[100]);
        Files.write(new File(tempDir, "file2.tmp").toPath(), new byte[200]);

        Set<String> exclusions = new HashSet<>();
        exclusions.add("tmp"); // Without leading dot

        long size = DirectorySizeCalculator.getDirectorySize(tempDir, exclusions);
        assertEquals(100, size);
    }

    @Test
    @DisplayName("getDirectorySize with null exclusions works like no exclusions")
    void testNullExclusions() throws IOException {
        Files.write(new File(tempDir, "file1.txt").toPath(), new byte[100]);
        Files.write(new File(tempDir, "file2.tmp").toPath(), new byte[200]);

        long size = DirectorySizeCalculator.getDirectorySize(tempDir, null);
        assertEquals(300, size);
    }

    @Test
    @DisplayName("getDirectorySize with empty exclusions works like no exclusions")
    void testEmptyExclusions() throws IOException {
        Files.write(new File(tempDir, "file1.txt").toPath(), new byte[100]);
        Files.write(new File(tempDir, "file2.tmp").toPath(), new byte[200]);

        long size = DirectorySizeCalculator.getDirectorySize(tempDir, new HashSet<>());
        assertEquals(300, size);
    }

    // ==================== MUTUAL RECURSION TESTS ====================

    @Test
    @DisplayName("traverseFolder and processFile match getDirectorySize")
    void testMutualRecursionConsistency() throws IOException {
        Files.write(new File(tempDir, "file1.txt").toPath(), new byte[100]);

        File subdir = new File(tempDir, "subdir");
        subdir.mkdir();
        Files.write(new File(subdir, "file2.txt").toPath(), new byte[200]);

        Set<String> exclusions = new HashSet<>();
        exclusions.add(".tmp");

        long size1 = DirectorySizeCalculator.getDirectorySize(tempDir, exclusions);
        long size2 = DirectorySizeCalculator.traverseFolder(tempDir, exclusions);
        long size3 = DirectorySizeCalculator.processFile(tempDir, exclusions);

        assertEquals(size1, size2);
        assertEquals(size2, size3);
    }

    @Test
    @DisplayName("processFile returns file size for file")
    void testProcessFileOnFile() throws IOException {
        File file = new File(tempDir, "test.txt");
        Files.write(file.toPath(), new byte[250]);

        long size = DirectorySizeCalculator.processFile(file);
        assertEquals(250, size);
    }

    @Test
    @DisplayName("processFile returns 0 for excluded file")
    void testProcessFileExcluded() throws IOException {
        File file = new File(tempDir, "test.tmp");
        Files.write(file.toPath(), new byte[250]);

        Set<String> exclusions = new HashSet<>();
        exclusions.add(".tmp");

        long size = DirectorySizeCalculator.processFile(file, exclusions);
        assertEquals(0, size);
    }

    @Test
    @DisplayName("processFile returns directory size for directory")
    void testProcessFileOnDirectory() throws IOException {
        File subdir = new File(tempDir, "subdir");
        subdir.mkdir();
        Files.write(new File(subdir, "file.txt").toPath(), new byte[300]);

        long size = DirectorySizeCalculator.processFile(subdir);
        assertEquals(300, size);
    }

    // ==================== EDGE CASE TESTS ====================

    @Test
    @DisplayName("getDirectorySize throws on null folder")
    void testNullFolder() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> DirectorySizeCalculator.getDirectorySize(null));
        assertTrue(ex.getMessage().toLowerCase().contains("null"));
    }

    @Test
    @DisplayName("getDirectorySize throws on non-existent folder")
    void testNonExistentFolder() {
        File nonExistent = new File(tempDir, "nonexistent");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> DirectorySizeCalculator.getDirectorySize(nonExistent));
        assertTrue(ex.getMessage().toLowerCase().contains("exist"));
    }

    @Test
    @DisplayName("getDirectorySize throws on file instead of directory")
    void testFileInsteadOfDirectory() throws IOException {
        File file = new File(tempDir, "test.txt");
        Files.write(file.toPath(), new byte[100]);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> DirectorySizeCalculator.getDirectorySize(file));
        assertTrue(ex.getMessage().toLowerCase().contains("directory"));
    }

    @Test
    @DisplayName("getDirectorySize returns 0 for unreadable directory")
    void testUnreadableDirectory() {
        // Can't easily test unreadable on Windows without special permissions
        // Just verify the method handles null listFiles() gracefully
        // by testing traverseFolder directly with a mock-like approach
        long size = DirectorySizeCalculator.traverseFolder(null);
        assertEquals(0, size);
    }

    // ==================== formatSize TESTS ====================

    @Test
    @DisplayName("formatSize returns correct strings")
    void testFormatSize() {
        assertEquals("0 B", DirectorySizeCalculator.formatSize(0));
        assertEquals("512 B", DirectorySizeCalculator.formatSize(512));
        assertEquals("1023 B", DirectorySizeCalculator.formatSize(1023));
        assertEquals("1.00 KB", DirectorySizeCalculator.formatSize(1024));
        assertEquals("1.50 KB", DirectorySizeCalculator.formatSize(1536));
        assertEquals("1023.99 KB", DirectorySizeCalculator.formatSize(1048575));
        assertEquals("1.00 MB", DirectorySizeCalculator.formatSize(1048576));
        assertEquals("1.50 MB", DirectorySizeCalculator.formatSize(1572864));
        assertEquals("1.00 GB", DirectorySizeCalculator.formatSize(1073741824));
        assertEquals("1.00 TB", DirectorySizeCalculator.formatSize(1099511627776L));
    }

    @Test
    @DisplayName("formatSize handles negative bytes")
    void testFormatSizeNegative() {
        assertEquals("0 B", DirectorySizeCalculator.formatSize(-1));
        assertEquals("0 B", DirectorySizeCalculator.formatSize(-1000));
    }

    // ==================== DEEP NESTING TEST ====================

    @Test
    @DisplayName("getDirectorySize handles deep nesting")
    void testDeepNesting() throws IOException {
        File current = tempDir;
        int depth = 50;
        int fileSize = 100;

        for (int i = 0; i < depth; i++) {
            current = new File(current, "level" + i);
            current.mkdir();
        }

        Files.write(new File(current, "deep.txt").toPath(), new byte[fileSize]);

        long size = DirectorySizeCalculator.getDirectorySize(tempDir);
        assertEquals(fileSize, size);
    }
}