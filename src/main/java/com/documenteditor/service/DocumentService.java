package com.documenteditor.service;

import com.documenteditor.model.Document;
import com.documenteditor.model.DocumentElement;
import com.documenteditor.patterns.command.Command;
import com.documenteditor.patterns.command.CommandHistory;
import com.documenteditor.patterns.command.AddElementCommand;
import com.documenteditor.patterns.command.RemoveElementCommand;
import com.documenteditor.patterns.visitor.WordCountVisitor;
import com.documenteditor.patterns.visitor.HTMLExportVisitor;
import com.documenteditor.patterns.singleton.Logger;

import java.util.ArrayList;
import java.util.List;

public class DocumentService {
    private Document currentDocument;
    private CommandHistory commandHistory;
    private Logger logger;
    
    public DocumentService() {
        this.currentDocument = new Document();
        this.commandHistory = new CommandHistory();
        this.logger = Logger.getInstance();
        logger.info("DocumentService initialized");
    }
    
    public void createNewDocument(String title) {
        this.currentDocument = new Document(title);
        commandHistory.clear();
        logger.info("Created new document: " + title);
    }
    
    public void addElement(DocumentElement element) {
        Command command = new AddElementCommand(currentDocument, element);
        commandHistory.executeCommand(command);
        logger.info("Added element: " + element.getType());
    }
    
    public void removeElement(String elementId) {
        List<DocumentElement> elementsToRemove = new ArrayList<>();
        for (DocumentElement element : currentDocument.getElements()) {
            if (element.getId().equals(elementId)) {
                elementsToRemove.add(element);
                break;
            }
        }
        
        if (!elementsToRemove.isEmpty()) {
            Command command = new RemoveElementCommand(currentDocument, elementsToRemove.get(0));
            commandHistory.executeCommand(command);
            logger.info("Removed element: " + elementId);
        }
    }
    
    public boolean undo() {
        boolean success = commandHistory.undo();
        if (success) {
            logger.info("Undo operation performed");
        }
        return success;
    }
    
    public boolean redo() {
        boolean success = commandHistory.redo();
        if (success) {
            logger.info("Redo operation performed");
        }
        return success;
    }
    
    public int getWordCount() {
        WordCountVisitor visitor = new WordCountVisitor();
        currentDocument.accept(visitor);
        return visitor.getTotalWords();
    }
    
    public String exportToHTML() {
        HTMLExportVisitor visitor = new HTMLExportVisitor();
        return currentDocument.accept(visitor);
    }
    
    public void renderDocument() {
        currentDocument.render();
    }
    
    public Document getCurrentDocument() {
        return currentDocument;
    }
    
    public CommandHistory getCommandHistory() {
        return commandHistory;
    }
    
    public boolean canUndo() {
        return commandHistory.canUndo();
    }
    
    public boolean canRedo() {
        return commandHistory.canRedo();
    }
    
    public String getUndoDescription() {
        return commandHistory.getUndoDescription();
    }
    
    public String getRedoDescription() {
        return commandHistory.getRedoDescription();
    }
}