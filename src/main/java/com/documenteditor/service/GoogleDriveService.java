package com.documenteditor.service;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.FileContent;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.documenteditor.patterns.singleton.Logger;

import java.io.*;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class GoogleDriveService {
    private static final String APPLICATION_NAME = "Document Editor";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final List<String> SCOPES = Collections.singletonList(DriveScopes.DRIVE_FILE);
    private static final String TOKENS_DIRECTORY_PATH = "tokens";
    private static final String CREDENTIALS_FILE_PATH = "/credentials.json";

    private Drive driveService;
    private Logger logger;
    private boolean initialized;
    private String errorMessage;

    public GoogleDriveService() {
        this.logger = Logger.getInstance();
        this.initialized = false;
        this.errorMessage = "Not initialized";
        initializeDriveService();
    }

    private void initializeDriveService() {
        try {
            logger.info("Initializing Google Drive service...");
            
            final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
            logger.info("Google Net HTTP Transport created");
            
            Credential credential = getCredentials(HTTP_TRANSPORT);
            if (credential == null) {
                this.errorMessage = "Failed to get credentials";
                logger.error("Google Drive credentials are null");
                return;
            }
            
            driveService = new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
                    .setApplicationName(APPLICATION_NAME)
                    .build();
                    
            initialized = true;
            errorMessage = null;
            logger.info("Google Drive service initialized successfully");
            
        } catch (GeneralSecurityException e) {
            this.errorMessage = "Security exception: " + e.getMessage();
            logger.error("Google Drive security exception: " + e.getMessage());
            initialized = false;
        } catch (IOException e) {
            this.errorMessage = "IO exception: " + e.getMessage();
            logger.error("Google Drive IO exception: " + e.getMessage());
            initialized = false;
        } catch (Exception e) {
            this.errorMessage = "Unexpected error: " + e.getMessage();
            logger.error("Google Drive unexpected error: " + e.getMessage());
            initialized = false;
        }
    }

    private Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT) throws IOException {
        logger.info("Loading Google Drive credentials from: " + CREDENTIALS_FILE_PATH);
        
        // Load client secrets
        InputStream in = GoogleDriveService.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
        if (in == null) {
            logger.error("Google Drive credentials not found at: " + CREDENTIALS_FILE_PATH);
            logger.error("Please make sure credentials.json is in src/main/resources/");
            return null;
        }
        
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));
        logger.info("Google client secrets loaded successfully");

        // Build flow and trigger user authorization request
        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, SCOPES)
                .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(TOKENS_DIRECTORY_PATH)))
                .setAccessType("offline")
                .build();
        
        logger.info("Google authorization flow built");
        
        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
        logger.info("Local server receiver created on port 8888");
        
        try {
            Credential credential = new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
            logger.info("User authorization completed successfully");
            return credential;
        } catch (Exception e) {
            logger.error("Authorization failed: " + e.getMessage());
            return null;
        }
    }

    public boolean isInitialized() {
        return initialized;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String uploadFile(String filename, String mimeType) {
        if (!initialized) {
            logger.error("Google Drive service not initialized: " + errorMessage);
            return null;
        }

        try {
            File fileMetadata = new File();
            fileMetadata.setName(new java.io.File(filename).getName());
            
            java.io.File filePath = new java.io.File(filename);
            if (!filePath.exists()) {
                logger.error("File not found: " + filename);
                return null;
            }
            
            FileContent mediaContent = new FileContent(mimeType, filePath);
            
            File file = driveService.files().create(fileMetadata, mediaContent)
                    .setFields("id, name, webViewLink")
                    .execute();
            
            logger.info("File uploaded to Google Drive: " + file.getName() + " (ID: " + file.getId() + ")");
            return file.getId();
            
        } catch (IOException e) {
            logger.error("Failed to upload file to Google Drive: " + e.getMessage());
            return null;
        } catch (Exception e) {
            logger.error("Unexpected error during upload: " + e.getMessage());
            return null;
        }
    }

    public boolean downloadFile(String fileId, String destinationPath) {
        if (!initialized) {
            logger.error("Google Drive service not initialized: " + errorMessage);
            return false;
        }

        try (OutputStream outputStream = new FileOutputStream(destinationPath)) {
            driveService.files().get(fileId).executeMediaAndDownloadTo(outputStream);
            logger.info("File downloaded from Google Drive: " + destinationPath);
            return true;
        } catch (IOException e) {
            logger.error("Failed to download file from Google Drive: " + e.getMessage());
            return false;
        }
    }

    public List<GoogleDriveFile> listFiles(String query) {
        List<GoogleDriveFile> files = new ArrayList<>();
        if (!initialized) {
            logger.error("Google Drive service not initialized: " + errorMessage);
            return files;
        }

        try {
            String pageToken = null;
            do {
                FileList result = driveService.files().list()
                        .setQ(query)
                        .setSpaces("drive")
                        .setFields("nextPageToken, files(id, name, mimeType, createdTime, modifiedTime, size)")
                        .setPageToken(pageToken)
                        .execute();
                
                for (File file : result.getFiles()) {
                    files.add(new GoogleDriveFile(
                        file.getId(),
                        file.getName(),
                        file.getMimeType(),
                        file.getCreatedTime() != null ? file.getCreatedTime().getValue() : 0,
                        file.getModifiedTime() != null ? file.getModifiedTime().getValue() : 0,
                        file.getSize() != null ? file.getSize() : 0
                    ));
                }
                pageToken = result.getNextPageToken();
            } while (pageToken != null);
            
            logger.info("Retrieved " + files.size() + " files from Google Drive");
            return files;
            
        } catch (IOException e) {
            logger.error("Failed to list files from Google Drive: " + e.getMessage());
            return files;
        }
    }

    public boolean deleteFile(String fileId) {
        if (!initialized) {
            logger.error("Google Drive service not initialized: " + errorMessage);
            return false;
        }

        try {
            driveService.files().delete(fileId).execute();
            logger.info("File deleted from Google Drive: " + fileId);
            return true;
        } catch (IOException e) {
            logger.error("Failed to delete file from Google Drive: " + e.getMessage());
            return false;
        }
    }

    public static class GoogleDriveFile {
        private String id;
        private String name;
        private String mimeType;
        private long createdTime;
        private long modifiedTime;
        private long size;

        public GoogleDriveFile(String id, String name, String mimeType, long createdTime, long modifiedTime, long size) {
            this.id = id;
            this.name = name;
            this.mimeType = mimeType;
            this.createdTime = createdTime;
            this.modifiedTime = modifiedTime;
            this.size = size;
        }

        // Getters
        public String getId() { return id; }
        public String getName() { return name; }
        public String getMimeType() { return mimeType; }
        public long getCreatedTime() { return createdTime; }
        public long getModifiedTime() { return modifiedTime; }
        public long getSize() { return size; }

        public String getFormattedSize() {
            if (size < 1024) return size + " B";
            else if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
            else return String.format("%.1f MB", size / (1024.0 * 1024.0));
        }

        public String getFormattedDate() {
            return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new java.util.Date(modifiedTime));
        }

        public boolean isDocumentFile() {
            return name.endsWith(".json") || name.endsWith(".pdf") || 
                   name.endsWith(".html") || name.endsWith(".md") || 
                   name.endsWith(".txt");
        }
    }
}