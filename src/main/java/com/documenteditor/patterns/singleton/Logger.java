package com.documenteditor.patterns.singleton;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static Logger instance;
    private PrintWriter fileWriter;
    private boolean consoleLogging;
    private boolean fileLogging;
    private String logFilename;
    
    private Logger() {
        this.consoleLogging = true;
        this.fileLogging = true;
        this.logFilename = generateLogFilename();
        initializeFileWriter();
    }
    
    public static synchronized Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }
    
    private String generateLogFilename() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return "document_editor_" + timestamp + ".log";
    }
    
    private void initializeFileWriter() {
        if (fileLogging) {
            try {
                fileWriter = new PrintWriter(new FileWriter(logFilename, true));
                info("Logging system initialized. Log file: " + logFilename);
            } catch (IOException e) {
                System.err.println("Failed to initialize file logger: " + e.getMessage());
                fileLogging = false;
            }
        }
    }
    
    public void enableFileLogging(boolean enable) {
        this.fileLogging = enable;
        if (enable && fileWriter == null) {
            initializeFileWriter();
        } else if (!enable && fileWriter != null) {
            fileWriter.close();
            fileWriter = null;
        }
    }
    
    public boolean isFileLoggingEnabled() {
        return fileLogging;
    }
    
    public void enableConsoleLogging(boolean enable) {
        this.consoleLogging = enable;
    }
    
    public void info(String message) {
        log("INFO", message);
    }
    
    public void warn(String message) {
        log("WARN", message);
    }
    
    public void error(String message) {
        log("ERROR", message);
    }
    
    public void debug(String message) {
        log("DEBUG", message);
    }
    
    private void log(String level, String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logMessage = String.format("[%s] %s: %s", timestamp, level, message);
        
        if (consoleLogging) {
            if (level.equals("ERROR")) {
                System.err.println(logMessage);
            } else {
                System.out.println(logMessage);
            }
        }
        
        if (fileLogging && fileWriter != null) {
            fileWriter.println(logMessage);
            fileWriter.flush();
        }
    }
    
    public String getLogFilename() {
        return logFilename;
    }
    
    public void close() {
        if (fileWriter != null) {
            info("Logging system shutting down");
            fileWriter.close();
        }
    }
}