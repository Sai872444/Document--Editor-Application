package com.documenteditor.ui;

import com.documenteditor.service.ApplicationService;
import com.documenteditor.service.DocumentService;
import com.documenteditor.service.ExportService;
import com.documenteditor.service.GoogleDriveService;
import com.documenteditor.model.DocumentElement;
import com.documenteditor.patterns.factory.DocumentElementFactory;
import com.documenteditor.patterns.singleton.Logger;
import com.documenteditor.patterns.strategy.SimpleWordCountStrategy;
import com.documenteditor.patterns.strategy.AdvancedWordCountStrategy;
import com.documenteditor.patterns.strategy.WordCountStrategy;
import com.documenteditor.persistence.DocumentRepository;
import com.documenteditor.exception.InvalidElementException;

import java.util.Scanner;
import java.util.List;

public class ConsoleUI {
    private ApplicationService appService;
    private DocumentService docService;
    private ExportService exportService;
    private Scanner scanner;
    private Logger logger;
    private boolean running;
    private WordCountStrategy currentWordCountStrategy;

    public ConsoleUI(ApplicationService appService) {
        this.appService = appService;
        this.docService = appService.getDocumentService();
        this.exportService = appService.getExportService();
        this.scanner = new Scanner(System.in);
        this.logger = Logger.getInstance();
        this.running = true;
        this.currentWordCountStrategy = new SimpleWordCountStrategy();
    }

    public void start() {
        logger.info("Console UI started");
        displayWelcome();
        
        while (running) {
            displayMainMenu();
            String choice = getInput("Choose an option: ");
            handleMainMenu(choice);
        }
        
        scanner.close();
        logger.info("Console UI stopped");
    }

    private void displayWelcome() {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("           DOCUMENT EDITOR - Professional Edition");
        System.out.println("============================================================");
        System.out.println("A robust document management system with full undo/redo");
        System.out.println("support, multiple export formats, and professional features.");
        System.out.println("============================================================");
        System.out.println();
        waitForEnter();
    }

    private void displayMainMenu() {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("                          MAIN MENU");
        System.out.println("------------------------------------------------------------");
        System.out.printf("  Document: %-45s\n", truncate(docService.getCurrentDocument().getTitle(), 45));
        System.out.printf("  Statistics: %-4d words, %-3d elements %-15s\n", 
            docService.getWordCount(), 
            docService.getCurrentDocument().getElements().size(),
            appService.getModificationStatus());
        System.out.printf("  Cloud Storage: %-40s\n", appService.getCloudStorageStatus());
        System.out.println("------------------------------------------------------------");
        System.out.println("  1. Edit Document");
        System.out.println("  2. View Document");
        System.out.println("  3. Document Statistics");
        System.out.println("  4. Save/Load Operations");
        System.out.println("  5. Export Document");
        System.out.println("  6. Undo/Redo Operations");
        System.out.println("  7. Application Settings");
        System.out.println("  8. Word Count Settings");
        System.out.println("  9. Google Drive Integration");
        System.out.println("  0. Exit Application");
        System.out.println("============================================================");
        
        if (docService.canUndo()) {
            System.out.println("Tip: Use option 6 to undo your last action");
        }
    }

    private void handleMainMenu(String choice) {
        switch (choice) {
            case "1": showEditMenu(); break;
            case "2": showViewMenu(); break;
            case "3": showStatisticsMenu(); break;
            case "4": showSaveLoadMenu(); break;
            case "5": showExportMenu(); break;
            case "6": showUndoRedoMenu(); break;
            case "7": showSettingsMenu(); break;
            case "8": showWordCountSettings(); break;
            case "9": showCloudStorageMenu(); break;
            case "0": exitApplication(); break;
            case "": break;
            default: 
                System.out.println("Invalid option. Please try again.");
                waitForEnter();
        }
    }

    private void showEditMenu() {
        boolean inEditMenu = true;
        
        while (inEditMenu) {
            clearScreen();
            System.out.println("============================================================");
            System.out.println("                       EDIT DOCUMENT");
            System.out.println("------------------------------------------------------------");
            System.out.printf("  Document: %-47s\n", docService.getCurrentDocument().getTitle());
            System.out.printf("  Elements: %-3d paragraphs, %-2d headlines, %-2d images\n", 
                countElements("PARAGRAPH"), countElements("HEADLINE"), countElements("IMAGE"));
            System.out.println("------------------------------------------------------------");
            System.out.println("  1. Add Paragraph");
            System.out.println("  2. Add Headline");
            System.out.println("  3. Add Image");
            System.out.println("  4. Remove Element");
            System.out.println("  5. Rename Document");
            System.out.println("  6. Preview Document");
            System.out.println("  0. Back to Main Menu");
            System.out.println("============================================================");
            
            String choice = getInput("Choose editing option: ");
            
            switch (choice) {
                case "1": addParagraph(); break;
                case "2": addHeadline(); break;
                case "3": addImage(); break;
                case "4": removeElement(); break;
                case "5": renameDocument(); break;
                case "6": previewDocument(); break;
                case "0": inEditMenu = false; break;
                default: 
                    System.out.println("Invalid option.");
                    waitForEnter();
            }
        }
    }

    private int countElements(String type) {
        return (int) docService.getCurrentDocument().getElements().stream()
            .filter(e -> e.getType().equals(type))
            .count();
    }

    private void addParagraph() {
        System.out.println("\nADD PARAGRAPH");
        System.out.println("----------------------------------------");
        String text = getMultilineInput("Enter paragraph text (empty line to finish):");
        
        if (!text.trim().isEmpty()) {
            try {
                DocumentElement paragraph = DocumentElementFactory.createParagraph(text);
                docService.addElement(paragraph);
                System.out.println("Paragraph added successfully!");
                logger.info("Added paragraph: " + truncate(text, 50));
            } catch (Exception e) {
                System.out.println("Error adding paragraph: " + e.getMessage());
                logger.error("Failed to add paragraph: " + e.getMessage());
            }
        } else {
            System.out.println("Paragraph text cannot be empty.");
        }
        waitForEnter();
    }

    private void addHeadline() {
        System.out.println("\nADD HEADLINE");
        System.out.println("----------------------------------------");
        String text = getInput("Enter headline text: ");
        String levelStr = getInput("Enter headline level (1-6): ");
        
        try {
            int level = Integer.parseInt(levelStr);
            DocumentElement headline = DocumentElementFactory.createHeadline(text, level);
            docService.addElement(headline);
            System.out.println("Headline (H" + level + ") added successfully!");
            logger.info("Added headline: " + text);
        } catch (NumberFormatException e) {
            System.out.println("Headline level must be a number.");
        } catch (InvalidElementException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            logger.error("Failed to add headline: " + e.getMessage());
        }
        waitForEnter();
    }

    private void addImage() {
        System.out.println("\nADD IMAGE");
        System.out.println("----------------------------------------");
        String filename = getInput("Enter image filename: ");
        String widthStr = getInput("Enter image width (px): ");
        String heightStr = getInput("Enter image height (px): ");
        String altText = getInput("Enter alt text (optional): ");
        
        try {
            int width = Integer.parseInt(widthStr);
            int height = Integer.parseInt(heightStr);
            
            if (width <= 0 || height <= 0) {
                System.out.println("Width and height must be positive numbers.");
                waitForEnter();
                return;
            }
            
            DocumentElement image;
            if (altText.trim().isEmpty()) {
                image = DocumentElementFactory.createImage(filename, width, height);
            } else {
                image = DocumentElementFactory.createImage(filename, width, height, altText);
            }
            
            docService.addElement(image);
            System.out.println("Image added successfully!");
            logger.info("Added image: " + filename);
        } catch (NumberFormatException e) {
            System.out.println("Width and height must be numbers.");
        } catch (Exception e) {
            System.out.println("Error adding image: " + e.getMessage());
            logger.error("Failed to add image: " + e.getMessage());
        }
        waitForEnter();
    }

    private void removeElement() {
        var elements = docService.getCurrentDocument().getElements();
        if (elements.isEmpty()) {
            System.out.println("No elements to remove.");
            waitForEnter();
            return;
        }

        System.out.println("\nREMOVE ELEMENT");
        System.out.println("----------------------------------------");
        System.out.println("Current elements:");
        
        for (int i = 0; i < elements.size(); i++) {
            DocumentElement element = elements.get(i);
            String contentPreview = truncate(element.getContent(), 40);
            System.out.printf("%2d. %s: %s\n", i + 1, element.getType(), contentPreview);
        }
        
        String choiceStr = getInput("\nEnter element number to remove (0 to cancel): ");
        try {
            int choice = Integer.parseInt(choiceStr);
            if (choice == 0) return;
            
            if (choice >= 1 && choice <= elements.size()) {
                DocumentElement element = elements.get(choice - 1);
                docService.removeElement(element.getId());
                System.out.println("Element removed successfully!");
                logger.info("Removed element: " + element.getType());
            } else {
                System.out.println("Invalid element number.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
        waitForEnter();
    }

    private void renameDocument() {
        System.out.println("\nRENAME DOCUMENT");
        System.out.println("----------------------------------------");
        String currentTitle = docService.getCurrentDocument().getTitle();
        System.out.println("Current title: " + currentTitle);
        String newTitle = getInput("Enter new document title: ");
        
        if (!newTitle.trim().isEmpty()) {
            docService.getCurrentDocument().setTitle(newTitle);
            System.out.println("Document renamed to: " + newTitle);
            logger.info("Renamed document to: " + newTitle);
        } else {
            System.out.println("Document title cannot be empty.");
        }
        waitForEnter();
    }

    private void previewDocument() {
        System.out.println("\nDOCUMENT PREVIEW");
        System.out.println("============================================================");
        docService.renderDocument();
        System.out.println("============================================================");
        waitForEnter();
    }

    private void showViewMenu() {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("                       VIEW DOCUMENT");
        System.out.println("------------------------------------------------------------");
        docService.renderDocument();
        waitForEnter();
    }

    private void showStatisticsMenu() {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("                    DOCUMENT STATISTICS");
        System.out.println("------------------------------------------------------------");
        
        DocumentService docService = appService.getDocumentService();
        int wordCount = docService.getWordCount();
        int elementCount = docService.getCurrentDocument().getElements().size();
        
        System.out.printf("  Document: %-47s\n", docService.getCurrentDocument().getTitle());
        System.out.printf("  Word Count: %-5d words\n", wordCount);
        System.out.printf("  Total Elements: %-3d\n", elementCount);
        
        long paragraphs = countElements("PARAGRAPH");
        long headlines = countElements("HEADLINE");
        long images = countElements("IMAGE");
            
        System.out.printf("  Paragraphs: %-3d\n", paragraphs);
        System.out.printf("  Headlines: %-3d\n", headlines);
        System.out.printf("  Images: %-5d\n", images);
        System.out.printf("  Status: %-42s\n", appService.getModificationStatus());
        System.out.printf("  Word Count Strategy: %-31s\n", currentWordCountStrategy.getDescription());
        System.out.println("============================================================");
        
        if (elementCount > 0) {
            System.out.println("\nAdditional Statistics:");
            System.out.printf("   Average words per element: %.1f\n", (double) wordCount / elementCount);
            System.out.printf("   Text elements: %d\n", paragraphs + headlines);
            System.out.printf("   Media elements: %d\n", images);
        }
        
        waitForEnter();
    }

    private void showSaveLoadMenu() {
        boolean inMenu = true;
        
        while (inMenu) {
            clearScreen();
            System.out.println("============================================================");
            System.out.println("                    SAVE/LOAD OPERATIONS");
            System.out.println("------------------------------------------------------------");
            System.out.println("  1. Save Document");
            System.out.println("  2. Load Document");
            System.out.println("  3. Create New Document");
            System.out.println("  4. List Saved Documents");
            System.out.println("  5. Delete Document");
            System.out.println("  0. Back to Main Menu");
            System.out.println("============================================================");
            
            String choice = getInput("Choose option: ");
            
            switch (choice) {
                case "1": saveDocument(); break;
                case "2": loadDocument(); break;
                case "3": createNewDocument(); break;
                case "4": listSavedDocuments(); break;
                case "5": deleteDocument(); break;
                case "0": inMenu = false; break;
                default: 
                    System.out.println("Invalid option.");
                    waitForEnter();
            }
        }
    }

    private void saveDocument() {
        System.out.println("\nSAVE DOCUMENT");
        System.out.println("----------------------------------------");
        String defaultName = docService.getCurrentDocument().getTitle().replaceAll("[^a-zA-Z0-9]", "_") + ".json";
        System.out.println("Suggested filename: " + defaultName);
        String filename = getInput("Enter filename to save (or press Enter for default): ");
        
        if (filename.trim().isEmpty()) {
            filename = defaultName;
        }
        
        if (!filename.endsWith(".json")) {
            filename += ".json";
        }
        
        boolean success = appService.saveDocument(filename);
        if (success) {
            System.out.println("Document saved successfully: " + filename);
            logger.info("Document saved: " + filename);
        } else {
            System.out.println("Failed to save document. Check logs for details.");
        }
        waitForEnter();
    }

    private void loadDocument() {
        System.out.println("\nLOAD DOCUMENT");
        System.out.println("----------------------------------------");
        String filename = getInput("Enter filename to load: ");
        
        if (filename.trim().isEmpty()) {
            System.out.println("Filename cannot be empty.");
        } else {
            if (appService.getModificationStatus().contains("MODIFIED")) {
                String saveFirst = getInput("You have unsaved changes. Save before loading? (y/N): ");
                if (saveFirst.equalsIgnoreCase("y")) {
                    saveDocument();
                }
            }
            
            boolean success = appService.loadDocument(filename);
            if (success) {
                System.out.println("Document loaded successfully: " + filename);
                logger.info("Document loaded: " + filename);
            } else {
                System.out.println("Failed to load document. File may not exist or be corrupted.");
            }
        }
        waitForEnter();
    }

    private void createNewDocument() {
        System.out.println("\nCREATE NEW DOCUMENT");
        System.out.println("----------------------------------------");
        
        if (appService.getModificationStatus().contains("MODIFIED")) {
            String saveFirst = getInput("You have unsaved changes. Save before creating new? (y/N): ");
            if (saveFirst.equalsIgnoreCase("y")) {
                saveDocument();
            }
        }
        
        String title = getInput("Enter document title: ");
        
        if (title.trim().isEmpty()) {
            System.out.println("Document title cannot be empty.");
        } else {
            appService.createNewDocument(title);
            System.out.println("New document created: " + title);
            logger.info("Created new document: " + title);
        }
        waitForEnter();
    }

    private void listSavedDocuments() {
        System.out.println("\nSAVED DOCUMENTS");
        System.out.println("----------------------------------------");
        
        var documents = appService.getSavedDocuments();
        
        if (documents.isEmpty()) {
            System.out.println("No saved documents found.");
            System.out.println("Documents are saved as .json files in the current directory.");
        } else {
            System.out.println("Found " + documents.size() + " saved document(s):");
            System.out.println();
            System.out.printf("%-4s %-30s %-20s %-12s %s\n", 
                "No.", "Filename", "Title", "Size", "Last Modified");
            System.out.println("--------------------------------------------------------------------------------");
            
            for (int i = 0; i < documents.size(); i++) {
                var doc = documents.get(i);
                String title = doc.getTitle() != null ? doc.getTitle() : "Unknown";
                if (title.length() > 18) title = title.substring(0, 15) + "...";
                
                String filename = doc.getFilename();
                if (filename.length() > 28) filename = filename.substring(0, 25) + "...";
                
                System.out.printf("%-4d %-30s %-20s %-12s %s\n",
                    i + 1, filename, title, doc.getFormattedSize(), doc.getFormattedDate());
            }
            
            System.out.println();
            String choice = getInput("Enter document number to load, or press Enter to return: ");
            if (!choice.trim().isEmpty()) {
                try {
                    int docNumber = Integer.parseInt(choice);
                    if (docNumber >= 1 && docNumber <= documents.size()) {
                        String filename = documents.get(docNumber - 1).getFilename();
                        loadSpecificDocument(filename);
                    } else {
                        System.out.println("Invalid document number.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                }
            }
        }
        waitForEnter();
    }

    private void loadSpecificDocument(String filename) {
        if (appService.getModificationStatus().contains("MODIFIED")) {
            String saveFirst = getInput("You have unsaved changes. Save before loading? (y/N): ");
            if (saveFirst.equalsIgnoreCase("y")) {
                saveDocument();
            }
        }
        
        boolean success = appService.loadDocument(filename);
        if (success) {
            System.out.println("Document loaded successfully: " + filename);
            logger.info("Document loaded: " + filename);
        } else {
            System.out.println("Failed to load document.");
        }
    }

    private void deleteDocument() {
        System.out.println("\nDELETE DOCUMENT");
        System.out.println("----------------------------------------");
        
        var documents = appService.getSavedDocuments();
        
        if (documents.isEmpty()) {
            System.out.println("No saved documents found to delete.");
        } else {
            System.out.println("Saved documents:");
            for (int i = 0; i < documents.size(); i++) {
                var doc = documents.get(i);
                System.out.printf("%2d. %s", i + 1, doc.getFilename());
                if (doc.getTitle() != null) {
                    System.out.printf(" - %s", doc.getTitle());
                }
                System.out.println();
            }
            
            String choiceStr = getInput("\nEnter document number to delete (0 to cancel): ");
            try {
                int choice = Integer.parseInt(choiceStr);
                if (choice == 0) return;
                
                if (choice >= 1 && choice <= documents.size()) {
                    String filename = documents.get(choice - 1).getFilename();
                    String confirm = getInput("Are you sure you want to delete '" + filename + "'? (y/N): ");
                    if (confirm.equalsIgnoreCase("y")) {
                        boolean success = appService.deleteDocument(filename);
                        if (success) {
                            System.out.println("Document deleted successfully: " + filename);
                            logger.info("Document deleted: " + filename);
                        } else {
                            System.out.println("Failed to delete document.");
                        }
                    }
                } else {
                    System.out.println("Invalid document number.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
        waitForEnter();
    }

    private void showExportMenu() {
        boolean inMenu = true;
        
        while (inMenu) {
            clearScreen();
            System.out.println("============================================================");
            System.out.println("                       EXPORT DOCUMENT");
            System.out.println("------------------------------------------------------------");
            System.out.println("  1. Export to HTML");
            System.out.println("  2. Export to Styled HTML");
            System.out.println("  3. Export to Markdown");
            System.out.println("  4. Export to Plain Text");
            System.out.println("  5. Export to PDF");
            System.out.println("  6. Preview HTML Export");
            System.out.println("  0. Back to Main Menu");
            System.out.println("============================================================");
            
            String choice = getInput("Choose export option: ");
            
            switch (choice) {
                case "1": exportToHTML(); break;
                case "2": exportToStyledHTML(); break;
                case "3": exportToMarkdown(); break;
                case "4": exportToPlainText(); break;
                case "5": exportToPDF(); break;
                case "6": previewHTML(); break;
                case "0": inMenu = false; break;
                default: 
                    System.out.println("Invalid option.");
                    waitForEnter();
            }
        }
    }

    private void exportToHTML() {
        System.out.println("\nEXPORT TO HTML");
        System.out.println("----------------------------------------");
        String defaultName = docService.getCurrentDocument().getTitle().replaceAll("[^a-zA-Z0-9]", "_") + ".html";
        String filename = getInput("Enter output filename (or press Enter for " + defaultName + "): ");
        
        if (filename.trim().isEmpty()) {
            filename = defaultName;
        }
        
        if (!filename.endsWith(".html")) {
            filename += ".html";
        }
        
        boolean success = exportService.exportToHTML(docService.getCurrentDocument(), filename);
        if (success) {
            System.out.println("Document exported to HTML: " + filename);
            logger.info("Exported to HTML: " + filename);
        } else {
            System.out.println("Failed to export document.");
        }
        waitForEnter();
    }

    private void exportToStyledHTML() {
        System.out.println("\nEXPORT TO STYLED HTML");
        System.out.println("----------------------------------------");
        String defaultName = docService.getCurrentDocument().getTitle().replaceAll("[^a-zA-Z0-9]", "_") + "_styled.html";
        String filename = getInput("Enter output filename (or press Enter for " + defaultName + "): ");
        
        if (filename.trim().isEmpty()) {
            filename = defaultName;
        }
        
        if (!filename.endsWith(".html")) {
            filename += ".html";
        }
        
        System.out.println("\nEnter CSS styles (press Enter twice to finish, or just Enter for default styles):");
        String css = getMultilineInput("");
        
        if (css.trim().isEmpty()) {
            css = """
                body { 
                    font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; 
                    max-width: 800px; 
                    margin: 0 auto; 
                    padding: 40px; 
                    line-height: 1.6; 
                    color: #333;
                    background-color: #f8f9fa;
                }
                h1 { 
                    color: #2c3e50; 
                    border-bottom: 3px solid #3498db; 
                    padding-bottom: 15px;
                    margin-bottom: 30px;
                }
                h2 { 
                    color: #34495e; 
                    margin-top: 30px;
                }
                h3 { 
                    color: #7f8c8d; 
                    margin-top: 25px;
                }
                p { 
                    margin-bottom: 20px; 
                    text-align: justify;
                }
                img { 
                    max-width: 100%; 
                    height: auto; 
                    border: 1px solid #ddd; 
                    padding: 8px;
                    border-radius: 4px;
                    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
                }
                .container {
                    background: white;
                    padding: 40px;
                    border-radius: 8px;
                    box-shadow: 0 4px 6px rgba(0,0,0,0.1);
                }
                """;
        }
        
        boolean success = exportService.exportToStyledHTML(docService.getCurrentDocument(), filename, css);
        if (success) {
            System.out.println("Document exported to styled HTML: " + filename);
            logger.info("Exported to styled HTML: " + filename);
        } else {
            System.out.println("Failed to export document.");
        }
        waitForEnter();
    }

    private void exportToMarkdown() {
        System.out.println("\nEXPORT TO MARKDOWN");
        System.out.println("----------------------------------------");
        String defaultName = docService.getCurrentDocument().getTitle().replaceAll("[^a-zA-Z0-9]", "_") + ".md";
        String filename = getInput("Enter output filename (or press Enter for " + defaultName + "): ");
        
        if (filename.trim().isEmpty()) {
            filename = defaultName;
        }
        
        if (!filename.endsWith(".md")) {
            filename += ".md";
        }
        
        boolean success = exportService.exportToMarkdown(docService.getCurrentDocument(), filename);
        if (success) {
            System.out.println("Document exported to Markdown: " + filename);
            logger.info("Exported to Markdown: " + filename);
        } else {
            System.out.println("Failed to export document.");
        }
        waitForEnter();
    }

    private void exportToPlainText() {
        System.out.println("\nEXPORT TO PLAIN TEXT");
        System.out.println("----------------------------------------");
        String defaultName = docService.getCurrentDocument().getTitle().replaceAll("[^a-zA-Z0-9]", "_") + ".txt";
        String filename = getInput("Enter output filename (or press Enter for " + defaultName + "): ");
        
        if (filename.trim().isEmpty()) {
            filename = defaultName;
        }
        
        if (!filename.endsWith(".txt")) {
            filename += ".txt";
        }
        
        boolean success = exportService.exportToPlainText(docService.getCurrentDocument(), filename);
        if (success) {
            System.out.println("Document exported to plain text: " + filename);
            logger.info("Exported to plain text: " + filename);
        } else {
            System.out.println("Failed to export document.");
        }
        waitForEnter();
    }

    private void exportToPDF() {
        System.out.println("\nEXPORT TO PDF");
        System.out.println("----------------------------------------");
        String defaultName = docService.getCurrentDocument().getTitle().replaceAll("[^a-zA-Z0-9]", "_") + ".pdf";
        String filename = getInput("Enter output filename (or press Enter for " + defaultName + "): ");
        
        if (filename.trim().isEmpty()) {
            filename = defaultName;
        }
        
        if (!filename.endsWith(".pdf")) {
            filename += ".pdf";
        }
        
        boolean success = exportService.exportToPDF(docService.getCurrentDocument(), filename);
        if (success) {
            System.out.println("Document exported to PDF: " + filename);
            logger.info("Exported to PDF: " + filename);
            
            // Ask if user wants to upload to Google Drive
            String upload = getInput("Upload to Google Drive? (y/N): ");
            if (upload.equalsIgnoreCase("y")) {
                uploadToGoogleDrive(filename, "application/pdf");
            }
        } else {
            System.out.println("Failed to export document to PDF.");
        }
        waitForEnter();
    }

    private void previewHTML() {
        System.out.println("\nHTML EXPORT PREVIEW");
        System.out.println("============================================================");
        String html = docService.exportToHTML();
        System.out.println(html);
        System.out.println("============================================================");
        waitForEnter();
    }

    private void showUndoRedoMenu() {
        boolean inMenu = true;
        
        while (inMenu) {
            clearScreen();
            System.out.println("============================================================");
            System.out.println("                     UNDO/REDO OPERATIONS");
            System.out.println("------------------------------------------------------------");
            
            String undoStatus = docService.canUndo() ? docService.getUndoDescription() : "Empty";
            String redoStatus = docService.canRedo() ? docService.getRedoDescription() : "Empty";
            
            System.out.printf("  Undo Stack: %-50s\n", undoStatus);
            System.out.printf("  Redo Stack: %-50s\n", redoStatus);
            System.out.println("------------------------------------------------------------");
            System.out.println("  1. Undo Last Action");
            System.out.println("  2. Redo Last Action");
            System.out.println("  3. Clear History");
            System.out.println("  0. Back to Main Menu");
            System.out.println("============================================================");
            
            String choice = getInput("Choose option: ");
            
            switch (choice) {
                case "1":
                    if (docService.undo()) {
                        System.out.println("Action undone successfully.");
                        logger.info("Undo operation performed");
                    } else {
                        System.out.println("Nothing to undo.");
                    }
                    waitForEnter();
                    break;
                case "2":
                    if (docService.redo()) {
                        System.out.println("Action redone successfully.");
                        logger.info("Redo operation performed");
                    } else {
                        System.out.println("Nothing to redo.");
                    }
                    waitForEnter();
                    break;
                case "3":
                    docService.getCommandHistory().clear();
                    System.out.println("Command history cleared.");
                    logger.info("Command history cleared");
                    waitForEnter();
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("Invalid option.");
                    waitForEnter();
            }
        }
    }

    private void showSettingsMenu() {
        boolean inMenu = true;
        
        while (inMenu) {
            clearScreen();
            System.out.println("============================================================");
            System.out.println("                     APPLICATION SETTINGS");
            System.out.println("------------------------------------------------------------");
            System.out.println("  1. Toggle File Logging");
            System.out.println("  2. Word Count Strategy");
            System.out.println("  3. Application Info");
            System.out.println("  4. Clear Screen");
            System.out.println("  0. Back to Main Menu");
            System.out.println("============================================================");
            
            String choice = getInput("Choose option: ");
            
            switch (choice) {
                case "1": toggleFileLogging(); break;
                case "2": showWordCountSettings(); break;
                case "3": showAppInfo(); break;
                case "4": clearScreen(); break;
                case "0": inMenu = false; break;
                default: 
                    System.out.println("Invalid option.");
                    waitForEnter();
            }
        }
    }

    private void showWordCountSettings() {
        boolean inMenu = true;
        
        while (inMenu) {
            clearScreen();
            System.out.println("============================================================");
            System.out.println("                     WORD COUNT SETTINGS");
            System.out.println("------------------------------------------------------------");
            System.out.printf("  Current Strategy: %-40s\n", currentWordCountStrategy.getDescription());
            System.out.println("------------------------------------------------------------");
            System.out.println("  1. Simple Word Count (space-separated)");
            System.out.println("  2. Advanced Word Count (Unicode-aware)");
            System.out.println("  3. Test Current Strategy");
            System.out.println("  0. Back to Settings");
            System.out.println("============================================================");
            
            String choice = getInput("Choose option: ");
            
            switch (choice) {
                case "1":
                    currentWordCountStrategy = new SimpleWordCountStrategy();
                    System.out.println("Switched to Simple Word Count strategy");
                    logger.info("Word count strategy changed to: Simple");
                    waitForEnter();
                    break;
                case "2":
                    currentWordCountStrategy = new AdvancedWordCountStrategy();
                    System.out.println("Switched to Advanced Word Count strategy");
                    logger.info("Word count strategy changed to: Advanced");
                    waitForEnter();
                    break;
                case "3":
                    testWordCountStrategy();
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("Invalid option.");
                    waitForEnter();
            }
        }
    }

    private void testWordCountStrategy() {
        System.out.println("\nWORD COUNT STRATEGY TEST");
        System.out.println("----------------------------------------");
        System.out.println("Current strategy: " + currentWordCountStrategy.getDescription());
        
        String testText = getInput("Enter text to test word counting (or press Enter for sample): ");
        if (testText.trim().isEmpty()) {
            testText = "Hello, world! This is a test - with various punctuation marks.";
        }
        
        int wordCount = currentWordCountStrategy.countWords(testText);
        System.out.println("\nTest Text: " + testText);
        System.out.println("Word Count: " + wordCount + " words");
        waitForEnter();
    }

    private void toggleFileLogging() {
        System.out.println("\nFILE LOGGING");
        System.out.println("----------------------------------------");
        System.out.println("File logging is currently: " + (Logger.getInstance().isFileLoggingEnabled() ? "ENABLED" : "DISABLED"));
        String choice = getInput("Toggle file logging? (y/N): ");
        
        if (choice.equalsIgnoreCase("y")) {
            boolean current = Logger.getInstance().isFileLoggingEnabled();
            Logger.getInstance().enableFileLogging(!current);
            System.out.println("File logging " + (!current ? "ENABLED" : "DISABLED"));
            logger.info("File logging " + (!current ? "enabled" : "disabled"));
        }
        waitForEnter();
    }

    private void showAppInfo() {
        clearScreen();
        System.out.println("============================================================");
        System.out.println("                     APPLICATION INFORMATION");
        System.out.println("------------------------------------------------------------");
        System.out.println("  Document Editor - Professional Edition");
        System.out.println("  Version: 2.0.0");
        System.out.println("  Built with: Java 17");
        System.out.println("  Author: CPSC7700 Team");
        System.out.println("------------------------------------------------------------");
        System.out.println("                    DESIGN PATTERNS USED");
        System.out.println("------------------------------------------------------------");
        System.out.println("  Composite Pattern - Document structure");
        System.out.println("  Factory Method - Element creation");
        System.out.println("  Visitor Pattern - Document operations");
        System.out.println("  Command Pattern - Undo/redo functionality");
        System.out.println("  Strategy Pattern - Word count algorithms");
        System.out.println("  Adapter Pattern - JSON serialization");
        System.out.println("  Decorator Pattern - Export formats");
        System.out.println("  Singleton Pattern - Logger");
        System.out.println("  Observer Pattern - Modification tracking");
        System.out.println("  Facade Pattern - Google Drive integration");
        System.out.println("============================================================");
        waitForEnter();
    }

    private void showCloudStorageMenu() {
        boolean inMenu = true;
        
        while (inMenu) {
            clearScreen();
            System.out.println("============================================================");
            System.out.println("                    GOOGLE DRIVE INTEGRATION");
            System.out.println("------------------------------------------------------------");
            System.out.printf("  Status: %-50s\n", appService.getCloudStorageStatus());
            System.out.println("------------------------------------------------------------");
            System.out.println("  1. Upload Current Document to Google Drive");
            System.out.println("  2. List Documents on Google Drive");
            System.out.println("  3. Download Document from Google Drive");
            System.out.println("  4. Delete Document from Google Drive");
            System.out.println("  5. Upload PDF to Google Drive");
            System.out.println("  0. Back to Main Menu");
            System.out.println("============================================================");
            
            String choice = getInput("Choose option: ");
            
            switch (choice) {
                case "1": uploadCurrentDocument(); break;
                case "2": listCloudDocuments(); break;
                case "3": downloadFromCloud(); break;
                case "4": deleteFromCloud(); break;
                case "5": uploadPDFToCloud(); break;
                case "0": inMenu = false; break;
                default: 
                    System.out.println("Invalid option.");
                    waitForEnter();
            }
        }
    }

    private void uploadCurrentDocument() {
        if (!appService.isCloudStorageAvailable()) {
            System.out.println("Google Drive service is not available. Please check credentials.");
            waitForEnter();
            return;
        }
        
        System.out.println("\nUPLOAD CURRENT DOCUMENT TO GOOGLE DRIVE");
        System.out.println("----------------------------------------");
        
        // First save locally
        String defaultName = docService.getCurrentDocument().getTitle().replaceAll("[^a-zA-Z0-9]", "_") + ".json";
        String filename = getInput("Enter filename to save locally (or press Enter for " + defaultName + "): ");
        
        if (filename.trim().isEmpty()) {
            filename = defaultName;
        }
        
        if (!filename.endsWith(".json")) {
            filename += ".json";
        }
        
        boolean saved = appService.saveDocument(filename);
        if (saved) {
            boolean uploaded = appService.uploadToCloud(filename, "application/json");
            if (uploaded) {
                System.out.println("Document uploaded successfully to Google Drive!");
            } else {
                System.out.println("Failed to upload document to Google Drive.");
            }
        } else {
            System.out.println("Failed to save document locally.");
        }
        waitForEnter();
    }

    private void uploadToGoogleDrive(String filename, String mimeType) {
        if (!appService.isCloudStorageAvailable()) {
            System.out.println("Google Drive service is not available.");
            return;
        }
        
        boolean uploaded = appService.uploadToCloud(filename, mimeType);
        if (uploaded) {
            System.out.println("File uploaded successfully to Google Drive!");
        } else {
            System.out.println("Failed to upload file to Google Drive.");
        }
    }

    private void uploadPDFToCloud() {
        if (!appService.isCloudStorageAvailable()) {
            System.out.println("Google Drive service is not available.");
            waitForEnter();
            return;
        }
        
        System.out.println("\nUPLOAD PDF TO GOOGLE DRIVE");
        System.out.println("----------------------------------------");
        String filename = getInput("Enter PDF filename to upload: ");
        
        if (filename.trim().isEmpty()) {
            System.out.println("Filename cannot be empty.");
        } else {
            if (!new java.io.File(filename).exists()) {
                System.out.println("File does not exist: " + filename);
            } else {
                boolean uploaded = appService.uploadToCloud(filename, "application/pdf");
                if (uploaded) {
                    System.out.println("PDF uploaded successfully to Google Drive!");
                } else {
                    System.out.println("Failed to upload PDF to Google Drive.");
                }
            }
        }
        waitForEnter();
    }

    private void listCloudDocuments() {
        if (!appService.isCloudStorageAvailable()) {
            System.out.println("Google Drive service is not available.");
            waitForEnter();
            return;
        }
        
        System.out.println("\nDOCUMENTS ON GOOGLE DRIVE");
        System.out.println("----------------------------------------");
        
        List<GoogleDriveService.GoogleDriveFile> cloudFiles = appService.listCloudDocuments();
        
        if (cloudFiles.isEmpty()) {
            System.out.println("No documents found on Google Drive.");
            System.out.println("Note: Only showing document files (.json, .pdf, .html, .md, .txt)");
        } else {
            System.out.println("Found " + cloudFiles.size() + " document(s) on Google Drive:");
            System.out.println();
            System.out.printf("%-4s %-20s %-25s %-12s %s\n", 
                "No.", "Type", "Filename", "Size", "Modified");
            System.out.println("--------------------------------------------------------------------------------");
            
            int docCount = 0;
            for (int i = 0; i < cloudFiles.size(); i++) {
                GoogleDriveService.GoogleDriveFile file = cloudFiles.get(i);
                if (file.isDocumentFile()) {
                    docCount++;
                    String filename = file.getName();
                    if (filename.length() > 24) filename = filename.substring(0, 21) + "...";
                    
                    String fileType = getFileType(filename);
                    if (fileType.length() > 19) fileType = fileType.substring(0, 16) + "...";
                    
                    System.out.printf("%-4d %-20s %-25s %-12s %s\n",
                        docCount, fileType, filename, file.getFormattedSize(), file.getFormattedDate());
                }
            }
            
            if (docCount == 0) {
                System.out.println("No document files found.");
            } else {
                System.out.println();
                String choice = getInput("Enter document number to download, or press Enter to return: ");
                if (!choice.trim().isEmpty()) {
                    try {
                        int docNumber = Integer.parseInt(choice);
                        int actualIndex = -1;
                        int count = 0;
                        
                        for (int i = 0; i < cloudFiles.size(); i++) {
                            if (cloudFiles.get(i).isDocumentFile()) {
                                count++;
                                if (count == docNumber) {
                                    actualIndex = i;
                                    break;
                                }
                            }
                        }
                        
                        if (actualIndex != -1) {
                            downloadSpecificCloudDocument(cloudFiles.get(actualIndex));
                        } else {
                            System.out.println("Invalid document number.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid number.");
                    }
                }
            }
        }
        waitForEnter();
    }

    private void downloadFromCloud() {
        if (!appService.isCloudStorageAvailable()) {
            System.out.println("Google Drive service is not available.");
            waitForEnter();
            return;
        }
        
        System.out.println("\nDOWNLOAD FROM GOOGLE DRIVE");
        System.out.println("----------------------------------------");
        String fileId = getInput("Enter Google Drive File ID: ");
        
        if (fileId.trim().isEmpty()) {
            System.out.println("File ID cannot be empty.");
        } else {
            String filename = getInput("Enter local filename to save as: ");
            if (filename.trim().isEmpty()) {
                System.out.println("Filename cannot be empty.");
            } else {
                boolean downloaded = appService.downloadFromCloud(fileId, filename);
                if (downloaded) {
                    System.out.println("File downloaded successfully: " + filename);
                    
                    // If it's a JSON document, ask if user wants to load it
                    if (filename.endsWith(".json")) {
                        String load = getInput("Load this document? (y/N): ");
                        if (load.equalsIgnoreCase("y")) {
                            appService.loadDocument(filename);
                            System.out.println("Document loaded successfully!");
                        }
                    }
                } else {
                    System.out.println("Failed to download file.");
                }
            }
        }
        waitForEnter();
    }

    private void downloadSpecificCloudDocument(GoogleDriveService.GoogleDriveFile file) {
        System.out.println("\nDOWNLOAD: " + file.getName());
        System.out.println("----------------------------------------");
        
        String filename = getInput("Enter local filename (or press Enter for " + file.getName() + "): ");
        if (filename.trim().isEmpty()) {
            filename = file.getName();
        }
        
        boolean downloaded = appService.downloadFromCloud(file.getId(), filename);
        if (downloaded) {
            System.out.println("File downloaded successfully: " + filename);
            
            // If it's a JSON document, ask if user wants to load it
            if (filename.endsWith(".json")) {
                String load = getInput("Load this document? (y/N): ");
                if (load.equalsIgnoreCase("y")) {
                    if (appService.getModificationStatus().contains("MODIFIED")) {
                        String saveFirst = getInput("You have unsaved changes. Save before loading? (y/N): ");
                        if (saveFirst.equalsIgnoreCase("y")) {
                            saveDocument();
                        }
                    }
                    
                    appService.loadDocument(filename);
                    System.out.println("Document loaded successfully!");
                }
            }
        } else {
            System.out.println("Failed to download file.");
        }
    }

    private void deleteFromCloud() {
        if (!appService.isCloudStorageAvailable()) {
            System.out.println("Google Drive service is not available.");
            waitForEnter();
            return;
        }
        
        System.out.println("\nDELETE FROM GOOGLE DRIVE");
        System.out.println("----------------------------------------");
        String fileId = getInput("Enter Google Drive File ID to delete: ");
        
        if (fileId.trim().isEmpty()) {
            System.out.println("File ID cannot be empty.");
        } else {
            String confirm = getInput("Are you sure you want to delete this file from Google Drive? (y/N): ");
            if (confirm.equalsIgnoreCase("y")) {
                boolean deleted = appService.deleteFromCloud(fileId);
                if (deleted) {
                    System.out.println("File deleted successfully from Google Drive.");
                } else {
                    System.out.println("Failed to delete file from Google Drive.");
                }
            }
        }
        waitForEnter();
    }

    private String getFileType(String filename) {
        if (filename.endsWith(".json")) return "JSON Document";
        if (filename.endsWith(".pdf")) return "PDF Document";
        if (filename.endsWith(".html")) return "HTML Document";
        if (filename.endsWith(".md")) return "Markdown Document";
        if (filename.endsWith(".txt")) return "Text Document";
        return "Unknown";
    }

    private void exitApplication() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("           Thank you for using Document Editor!");
        System.out.println("=".repeat(60));
        
        if (appService.getModificationStatus().contains("MODIFIED")) {
            String save = getInput("You have unsaved changes. Save before exiting? (y/N): ");
            if (save.equalsIgnoreCase("y") || save.equalsIgnoreCase("yes")) {
                saveDocument();
            }
        }
        
        System.out.println("Logs have been saved. Goodbye!");
        running = false;
    }

    // Utility methods
    private String getInput(String prompt) {
        System.out.print(prompt + " ");
        return scanner.nextLine().trim();
    }

    private String getMultilineInput(String prompt) {
        System.out.println(prompt);
        StringBuilder sb = new StringBuilder();
        String line;
        while (!(line = scanner.nextLine()).isEmpty()) {
            sb.append(line).append("\n");
        }
        return sb.toString().trim();
    }

    private void waitForEnter() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }
}