package com.documenteditor.util;

public class Constants {
    public static final String APP_NAME = "Document Editor Professional";
    public static final String APP_VERSION = "2.0.0";
    
    public static final String DEFAULT_FILE_EXTENSION = ".json";
    public static final String HTML_FILE_EXTENSION = ".html";
    public static final String TEXT_FILE_EXTENSION = ".txt";
    
    public static final int MAX_UNDO_LEVELS = 50;
    
    public static final String DEFAULT_CSS_STYLES = """
        body { font-family: Arial, sans-serif; margin: 40px; line-height: 1.6; }
        h1 { color: #2c3e50; border-bottom: 2px solid #3498db; padding-bottom: 10px; }
        h2 { color: #34495e; }
        h3 { color: #7f8c8d; }
        p { margin-bottom: 15px; }
        img { max-width: 100%; height: auto; border: 1px solid #ddd; padding: 5px; }
        """;
}