package lab10.recursion;

import java.io.File;
import java.nio.file.Files;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Utility class for recursively computing directory sizes.
 * Supports optional file extension exclusions and mutual recursion between
 * folder traversal and file processing.
 *
 * <p>Preconditions:</p>
 * <ul>
 *   <li>folder must exist and be a directory (for public getDirectorySize)</li>
 *   <li>excludedExtensions, if provided, contains lowercase extensions starting with "."</li>
 * </ul>
 *
 * <p>Postconditions:</p>
 * <ul>
 *   <li>Returns total size in bytes of all files (respecting exclusions)</li>
 *   <li>Unreadable directories contribute 0</li>
 *   <li>Symbolic links are not followed to avoid cycles</li>
 * </ul>
 *
 * @author SE-314 Lab 10
 * @version 1.0
 */
public final class DirectorySizeCalculator {

    /** Private constructor to prevent instantiation. */
    private DirectorySizeCalculator() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Checks if a file should be excluded based on its extension.
     *
     * @param file the file to check
     * @param excludedExtensions set of excluded extensions (lowercase, with leading dot)
     * @return true if file should be excluded, false otherwise
     */
    private static boolean isExcluded(File file, Set<String> excludedExtensions) {
        if (excludedExtensions == null || excludedExtensions.isEmpty()) {
            return false;
        }
        String name = file.getName().toLowerCase();
        for (String ext : excludedExtensions) {
            if (name.endsWith(ext.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Recursive helper to process an array of files by index.
     * Avoids loops by using index-based recursion.
     *
     * @param files array of files to process
     * @param index current index
     * @param excludedExtensions set of excluded extensions
     * @return total size of all files from index onwards
     */
    private static long processFiles(File[] files, int index, Set<String> excludedExtensions) {
        // Base case: no more files
        if (files == null || index >= files.length) {
            return 0;
        }

        File file = files[index];
        long size = 0;

        // Skip symbolic links to avoid cycles
        if (Files.isSymbolicLink(file.toPath())) {
            // Symbolic link - skip to avoid cycles
        } else if (file.isFile()) {
                if (!isExcluded(file, excludedExtensions)) {
                    size = file.length();
                }
        } else if (file.isDirectory()) {
            // Directory: recurse via traverseFolder
            size = traverseFolder(file, excludedExtensions);
        }

        // Recursive case: process next file
        return size + processFiles(files, index + 1, excludedExtensions);
    }

    /**
     * Traverses a folder and computes total size of all files within it.
     * Mutual recursion: calls processFile for each entry.
     *
     * @param folder the folder to traverse
     * @param excludedExtensions set of excluded extensions (lowercase with leading dot)
     * @return total size in bytes
     */
    public static long traverseFolder(File folder, Set<String> excludedExtensions) {
        if (folder == null || !folder.exists() || !folder.isDirectory()) {
            return 0;
        }

        File[] files = folder.listFiles();
        if (files == null) {
            // Unreadable directory contributes 0
            return 0;
        }

        return processFiles(files, 0, excludedExtensions);
    }

    /**
     * Processes a single file or directory.
     * Mutual recursion: if directory, calls traverseFolder.
     *
     * @param file the file or directory to process
     * @param excludedExtensions set of excluded extensions (lowercase with leading dot)
     * @return size in bytes (0 for excluded files, directory size for directories)
     */
    public static long processFile(File file, Set<String> excludedExtensions) {
        if (file == null || !file.exists()) {
            return 0;
        }

        // Skip symbolic links to avoid cycles
        if (Files.isSymbolicLink(file.toPath())) {
            return 0;
        }

        if (file.isFile()) {
            return isExcluded(file, excludedExtensions) ? 0 : file.length();
        } else if (file.isDirectory()) {
            return traverseFolder(file, excludedExtensions);
        }

        return 0;
    }

    /**
     * Convenience overload with no exclusions.
     *
     * @param folder the folder to traverse
     * @return total size in bytes
     */
    public static long traverseFolder(File folder) {
        return traverseFolder(folder, Collections.emptySet());
    }

    /**
     * Convenience overload with no exclusions.
     *
     * @param file the file or directory to process
     * @return size in bytes
     */
    public static long processFile(File file) {
        return processFile(file, Collections.emptySet());
    }

    /**
     * Computes the total size of all files in a directory and its subdirectories.
     *
     * @param folder the directory to measure
     * @return total size in bytes
     * @throws IllegalArgumentException if folder is null, doesn't exist, or isn't a directory
     */
    public static long getDirectorySize(File folder) {
        return getDirectorySize(folder, Collections.emptySet());
    }

    /**
     * Computes the total size of all files in a directory and its subdirectories,
     * excluding files with specified extensions.
     *
     * @param folder the directory to measure
     * @param excludedExtensions set of file extensions to exclude (e.g., ".tmp", ".log")
     * @return total size in bytes
     * @throws IllegalArgumentException if folder is null, doesn't exist, or isn't a directory
     */
    public static long getDirectorySize(File folder, Set<String> excludedExtensions) {
        Objects.requireNonNull(folder, "Folder cannot be null");
        if (!folder.exists()) {
            throw new IllegalArgumentException("Folder does not exist: " + folder.getAbsolutePath());
        }
        if (!folder.isDirectory()) {
            throw new IllegalArgumentException("Path is not a directory: " + folder.getAbsolutePath());
        }

        // Normalize extensions to lowercase with leading dot
        Set<String> normalizedExclusions = new HashSet<>();
        if (excludedExtensions != null) {
            for (String ext : excludedExtensions) {
                String normalized = ext.toLowerCase();
                if (!normalized.startsWith(".")) {
                    normalized = "." + normalized;
                }
                normalizedExclusions.add(normalized);
            }
        }

        return traverseFolder(folder, normalizedExclusions);
    }

    /**
     * Formats a byte count into a human-readable string.
     * Uses 1024-based units (KiB, MiB, GiB, TiB).
     *
     * @param bytes the byte count
     * @return formatted string (e.g., "1.50 KB", "2.00 MB")
     */
    public static String formatSize(long bytes) {
        if (bytes < 0) {
            return "0 B";
        }

        if (bytes < 1024) {
            return bytes + " B";
        }

        double value = bytes;
        String[] units = {"KB", "MB", "GB", "TB"};
        int unitIndex = -1;

        while (value >= 1024 && unitIndex < units.length - 1) {
            value /= 1024;
            unitIndex++;
        }

        return String.format("%.2f %s", value, units[unitIndex]);
    }
}