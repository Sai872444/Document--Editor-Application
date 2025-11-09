package com.documenteditor.patterns.command;

import com.documenteditor.model.Document;
import com.documenteditor.model.DocumentElement;

public class AddElementCommand implements Command {
    private Document document;
    private DocumentElement element;
    private boolean executed;

    public AddElementCommand(Document document, DocumentElement element) {
        this.document = document;
        this.element = element;
        this.executed = false;
    }

    @Override
    public void execute() {
        document.addElement(element);
        executed = true;
    }

    @Override
    public void undo() {
        if (executed) {
            document.removeElement(element.getId());
        }
    }

    @Override
    public String getDescription() {
        return "Add " + element.getType() + ": " + 
               (element.getContent().length() > 20 ? 
                element.getContent().substring(0, 20) + "..." : 
                element.getContent());
    }
}