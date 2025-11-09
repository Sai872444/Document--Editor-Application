package com.documenteditor.patterns.factory;

import com.documenteditor.service.GoogleDriveService;
import com.documenteditor.patterns.singleton.Logger;

public class CloudStorageFactory {
    private static final Logger logger = Logger.getInstance();

    public static GoogleDriveService createStorageService(String serviceType) {
        switch (serviceType.toUpperCase()) {
            case "GOOGLE_DRIVE":
                try {
                    GoogleDriveService googleDriveService = new GoogleDriveService();
                    if (googleDriveService.isInitialized()) {
                        logger.info("Google Drive service created successfully");
                        return googleDriveService;
                    } else {
                        logger.warn("Google Drive service initialization failed: " + googleDriveService.getErrorMessage());
                        return null;
                    }
                } catch (Exception e) {
                    logger.error("Failed to create Google Drive service: " + e.getMessage());
                    return null;
                }
            
            // Future cloud services can be added here
            case "DROPBOX":
                logger.info("Dropbox service not implemented yet");
                return null;
                
            default:
                logger.warn("Unknown cloud storage service: " + serviceType);
                return null;
        }
    }

    public static String[] getAvailableServices() {
        return new String[]{"GOOGLE_DRIVE"}; // Only Google Drive is implemented
    }
}