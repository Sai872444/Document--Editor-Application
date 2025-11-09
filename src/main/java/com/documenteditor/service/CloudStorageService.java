package com.documenteditor.service;

import com.documenteditor.patterns.singleton.Logger;

import java.util.List;

public class CloudStorageService {
    private GoogleDriveService googleDriveService;
    private Logger logger;

    public CloudStorageService(GoogleDriveService googleDriveService) {
        this.googleDriveService = googleDriveService;
        this.logger = Logger.getInstance();
    }

    public boolean uploadDocument(String localFilePath, String mimeType) {
        logger.info("Uploading document to Google Drive: " + localFilePath);
        
        String fileId = googleDriveService.uploadFile(localFilePath, mimeType);
        return fileId != null;
    }

    public boolean downloadDocument(String fileId, String localFilePath) {
        logger.info("Downloading document from Google Drive to: " + localFilePath);
        return googleDriveService.downloadFile(fileId, localFilePath);
    }

    public List<GoogleDriveService.GoogleDriveFile> listDocuments() {
        logger.info("Listing documents from Google Drive");
        return googleDriveService.listFiles("name contains '.json' or name contains '.pdf' or name contains '.html' or name contains '.md' or name contains '.txt'");
    }

    public boolean deleteDocument(String fileId) {
        logger.info("Deleting document from Google Drive: " + fileId);
        return googleDriveService.deleteFile(fileId);
    }

    public boolean isConnected() {
        return googleDriveService.isInitialized();
    }

    public String getServiceStatus() {
        if (isConnected()) {
            return "Google Drive - CONNECTED";
        } else {
            return "Google Drive - DISCONNECTED: " + googleDriveService.getErrorMessage();
        }
    }
    
    public String getErrorMessage() {
        return googleDriveService.getErrorMessage();
    }
}