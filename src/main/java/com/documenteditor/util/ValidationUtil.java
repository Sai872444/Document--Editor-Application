package com.documenteditor.util;

import java.util.regex.Pattern;

public class ValidationUtil {
    
    public static boolean isValidFilename(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return false;
        }
        
        // Check for invalid characters in filenames
        Pattern invalidChars = Pattern.compile("[<>:\"/\\\\|?*]");
        return !invalidChars.matcher(filename).find();
    }
    
    public static boolean isValidTextContent(String text) {
        return text != null && !text.trim().isEmpty();
    }
    
    public static boolean isValidDimension(int dimension) {
        return dimension > 0 && dimension <= 10000; // Reasonable limits
    }
    
    public static boolean isValidHeadlineLevel(int level) {
        return level >= 1 && level <= 6;
    }
    
    public static String sanitizeFilename(String filename) {
        if (filename == null) return "";
        
        // Replace invalid characters with underscores
        return filename.replaceAll("[<>:\"/\\\\|?*]", "_");
    }
    
    public static String truncateWithEllipsis(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        
        return text.substring(0, maxLength - 3) + "...";
    }
}