package com.documenteditor.persistence;

import com.documenteditor.model.Document;
import com.documenteditor.patterns.adapter.DocumentAdapter;
import com.documenteditor.patterns.singleton.Logger;
import com.documenteditor.exception.FileOperationException;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DocumentRepository {
    private DocumentAdapter adapter;
    private Logger logger;
    private String documentsDirectory;

    public DocumentRepository() {
        this.adapter = new DocumentAdapter();
        this.logger = Logger.getInstance();
        this.documentsDirectory = "."; // Current directory
    }

    public DocumentRepository(String documentsDirectory) {
        this();
        this.documentsDirectory = documentsDirectory;
    }

    public boolean saveDocument(Document document, String filename) {
        try {
            String json = adapter.serializeDocument(document);
            Path filePath = getFullPath(filename);
            
            // Create parent directories if they don't exist
            Files.createDirectories(filePath.getParent());
            
            try (FileWriter writer = new FileWriter(filePath.toFile())) {
                writer.write(json);
            }
            
            logger.info("Document saved successfully: " + filePath);
            return true;
        } catch (IOException e) {
            logger.error("Failed to save document: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error while saving document: " + e.getMessage());
            return false;
        }
    }

    public Document loadDocument(String filename) {
        try {
            Path filePath = getFullPath(filename);
            if (!Files.exists(filePath)) {
                logger.warn("Document file not found: " + filePath);
                return null;
            }

            String json = new String(Files.readAllBytes(filePath));
            Document document = adapter.deserializeDocument(json);
            
            logger.info("Document loaded successfully: " + filePath);
            return document;
        } catch (IOException e) {
            logger.error("Failed to load document: " + e.getMessage());
            return null;
        } catch (Exception e) {
            logger.error("Unexpected error while loading document: " + e.getMessage());
            return null;
        }
    }

    public List<String> listSavedDocuments() {
        try {
            Path dirPath = Paths.get(documentsDirectory);
            if (!Files.exists(dirPath)) {
                return new ArrayList<>();
            }

            return Files.walk(dirPath)
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".json"))
                    .map(path -> {
                        try {
                            return path.getFileName().toString();
                        } catch (Exception e) {
                            return path.toString();
                        }
                    })
                    .sorted()
                    .collect(Collectors.toList());
        } catch (IOException e) {
            logger.error("Failed to list documents: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<DocumentInfo> getDocumentList() {
        List<String> filenames = listSavedDocuments();
        List<DocumentInfo> documentInfos = new ArrayList<>();
        
        for (String filename : filenames) {
            try {
                Path filePath = getFullPath(filename);
                DocumentInfo info = new DocumentInfo();
                info.setFilename(filename);
                info.setSize(Files.size(filePath));
                info.setLastModified(Files.getLastModifiedTime(filePath).toMillis());
                
                // Try to load basic info without full deserialization
                String json = new String(Files.readAllBytes(filePath));
                if (json.contains("\"title\"")) {
                    int titleStart = json.indexOf("\"title\"") + 8;
                    int titleEnd = json.indexOf("\"", titleStart);
                    if (titleEnd > titleStart) {
                        info.setTitle(json.substring(titleStart, titleEnd));
                    }
                }
                
                documentInfos.add(info);
            } catch (Exception e) {
                // Skip files that can't be read
                logger.warn("Could not read document info for: " + filename);
            }
        }
        
        return documentInfos;
    }

    public boolean deleteDocument(String filename) {
        try {
            Path filePath = getFullPath(filename);
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                logger.info("Document deleted: " + filePath);
            } else {
                logger.warn("Document not found for deletion: " + filePath);
            }
            return deleted;
        } catch (IOException e) {
            logger.error("Failed to delete document: " + e.getMessage());
            return false;
        }
    }

    public boolean documentExists(String filename) {
        return Files.exists(getFullPath(filename));
    }

    private Path getFullPath(String filename) {
        return Paths.get(documentsDirectory, filename);
    }

    public static class DocumentInfo {
        private String filename;
        private String title;
        private long size;
        private long lastModified;

        // Getters and setters
        public String getFilename() { return filename; }
        public void setFilename(String filename) { this.filename = filename; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public long getSize() { return size; }
        public void setSize(long size) { this.size = size; }
        
        public long getLastModified() { return lastModified; }
        public void setLastModified(long lastModified) { this.lastModified = lastModified; }
        
        public String getFormattedSize() {
            if (size < 1024) return size + " B";
            else if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
            else return String.format("%.1f MB", size / (1024.0 * 1024.0));
        }
        
        public String getFormattedDate() {
            return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new java.util.Date(lastModified));
        }
    }
}