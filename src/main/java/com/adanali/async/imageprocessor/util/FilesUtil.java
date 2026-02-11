package com.adanali.async.imageprocessor.util;

import java.io.File;
import java.util.UUID;

public class FilesUtil {

    public static File addSuffixToFileName(File originalFile, String suffix) {
        String path = originalFile.getAbsolutePath();
        int lastDotIndex = path.lastIndexOf('.');

        // Handle files without extension
        if (lastDotIndex == -1) {
            return new File(path + suffix);
        }

        // Handle folders with dots: Ensure the dot is actually part of the filename
        // We check if the dot is after the last file separator (\ or /)
        int lastSeparator = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));

        if (lastDotIndex > lastSeparator) {
            String base = path.substring(0, lastDotIndex);
            String extension = path.substring(lastDotIndex); // includes the dot
            return new File(base + suffix + extension);
        } else {
            // The dot was in a folder name, not the file extension
            return new File(path + suffix);
        }
    }

    public static String getExtension(File file) {
        String name = file.getName();
        int lastDotIndex = name.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return name.substring(lastDotIndex + 1).toLowerCase();
        }
        return "png"; // Default fallback
    }

    public static String extractId(String filename) {
        // We assume the ID is everything before the first underscore
        int firstUnderscore = filename.indexOf('_');
        if (firstUnderscore != -1) {
            return filename.substring(0, firstUnderscore);
        }
        return filename; // Fallback
    }

    public static String sanitizeFilename(String filename) {
        return new File(filename).getName();
    }

    public static void cleanDirectory(File directory) {
        if (directory == null || !directory.exists() || !directory.isDirectory()) {
            return;
        }

        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    boolean deleted = file.delete();
                    if (!deleted) {
                        System.err.println("Failed to delete startup file: " + file.getName());
                    }
                }
            }
            System.out.println("FileUtils: Cleaned directory " + directory.getAbsolutePath());
        }
    }
}
