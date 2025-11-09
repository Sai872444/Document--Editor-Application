package com.documenteditor.patterns.command;

import com.documenteditor.model.Document;
import com.documenteditor.model.DocumentElement;

public class RemoveElementCommand implements Command {
    private Document document;
    private DocumentElement element;
    private boolean executed;

    public RemoveElementCommand(Document document, DocumentElement element) {
        this.document = document;
        this.element = element;
        this.executed = false;
    }

    @Override
    public void execute() {
        document.removeElement(element.getId());
        executed = true;
    }

    @Override
    public void undo() {
        if (executed) {
            document.addElement(element);
        }
    }

    @Override
    public String getDescription() {
        return "Remove " + element.getType() + ": " + 
               (element.getContent().length() > 20 ? 
                element.getContent().substring(0, 20) + "..." : 
                element.getContent());
    }
}