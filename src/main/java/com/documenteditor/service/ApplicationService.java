package com.documenteditor.service;

import com.documenteditor.model.Document;
import com.documenteditor.patterns.singleton.Logger;
import com.documenteditor.patterns.observer.ModificationIndicator;
import com.documenteditor.persistence.DocumentRepository;

import java.util.List;

public class ApplicationService {
    private DocumentService documentService;
    private ExportService exportService;
    private DocumentRepository documentRepository;
    private CloudStorageService cloudStorageService;
    private ModificationIndicator modificationIndicator;
    private Logger logger;
    
    public ApplicationService() {
        this.documentService = new DocumentService();
        this.exportService = new ExportService();
        this.documentRepository = new DocumentRepository();
        
        // Initialize cloud storage
        GoogleDriveService googleDriveService = new GoogleDriveService();
        this.cloudStorageService = new CloudStorageService(googleDriveService);
        
        this.modificationIndicator = new ModificationIndicator();
        this.logger = Logger.getInstance();
        
        documentService.getCurrentDocument().attach(modificationIndicator);
        logger.info("ApplicationService initialized");
        
        if (cloudStorageService != null && cloudStorageService.isConnected()) {
            logger.info("Cloud storage service: " + cloudStorageService.getServiceStatus());
        } else {
            logger.warn("Cloud storage service not available: " + 
                       (cloudStorageService != null ? cloudStorageService.getErrorMessage() : "CloudStorageService is null"));
        }
    }
    
    public void createNewDocument(String title) {
        documentService.createNewDocument(title);
        documentService.getCurrentDocument().attach(modificationIndicator);
    }
    
    public boolean saveDocument(String filename) {
        try {
            Document document = documentService.getCurrentDocument();
            boolean success = documentRepository.saveDocument(document, filename);
            
            if (success) {
                document.clearModified();
                logger.info("Document saved: " + filename);
            }
            return success;
        } catch (Exception e) {
            logger.error("Failed to save document: " + e.getMessage());
            return false;
        }
    }
    
    public boolean loadDocument(String filename) {
        try {
            Document document = documentRepository.loadDocument(filename);
            if (document == null) {
                return false;
            }
            
            // Replace current document
            documentService.createNewDocument(document.getTitle());
            Document currentDoc = documentService.getCurrentDocument();
            currentDoc.attach(modificationIndicator);
            
            // Add all elements from loaded document
            for (var element : document.getElements()) {
                documentService.addElement(element.clone());
            }
            
            currentDoc.clearModified();
            logger.info("Document loaded: " + filename);
            return true;
        } catch (Exception e) {
            logger.error("Failed to load document: " + e.getMessage());
            return false;
        }
    }
    
    public List<DocumentRepository.DocumentInfo> getSavedDocuments() {
        return documentRepository.getDocumentList();
    }
    
    public boolean deleteDocument(String filename) {
        return documentRepository.deleteDocument(filename);
    }
    
    // Cloud Storage methods
    public boolean uploadToCloud(String localFilePath, String mimeType) {
        if (cloudStorageService == null || !cloudStorageService.isConnected()) {
            logger.error("Cloud storage service not available: " + 
                        (cloudStorageService != null ? cloudStorageService.getErrorMessage() : "Service is null"));
            return false;
        }
        return cloudStorageService.uploadDocument(localFilePath, mimeType);
    }
    
    public boolean downloadFromCloud(String fileId, String localFilePath) {
        if (cloudStorageService == null || !cloudStorageService.isConnected()) {
            logger.error("Cloud storage service not available: " + 
                        (cloudStorageService != null ? cloudStorageService.getErrorMessage() : "Service is null"));
            return false;
        }
        return cloudStorageService.downloadDocument(fileId, localFilePath);
    }
    
    public List<GoogleDriveService.GoogleDriveFile> listCloudDocuments() {
        if (cloudStorageService == null || !cloudStorageService.isConnected()) {
            logger.error("Cloud storage service not available: " + 
                        (cloudStorageService != null ? cloudStorageService.getErrorMessage() : "Service is null"));
            return java.util.Collections.emptyList();
        }
        return cloudStorageService.listDocuments();
    }
    
    public boolean deleteFromCloud(String fileId) {
        if (cloudStorageService == null || !cloudStorageService.isConnected()) {
            logger.error("Cloud storage service not available: " + 
                        (cloudStorageService != null ? cloudStorageService.getErrorMessage() : "Service is null"));
            return false;
        }
        return cloudStorageService.deleteDocument(fileId);
    }
    
    public boolean isCloudStorageAvailable() {
        return cloudStorageService != null && cloudStorageService.isConnected();
    }
    
    public String getCloudStorageStatus() {
        if (cloudStorageService != null) {
            return cloudStorageService.getServiceStatus();
        }
        return "No cloud service available";
    }
    
    public DocumentService getDocumentService() {
        return documentService;
    }
    
    public ExportService getExportService() {
        return exportService;
    }
    
    public String getModificationStatus() {
        return modificationIndicator.getStatus();
    }
}