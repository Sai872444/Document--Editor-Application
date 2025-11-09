package com.documenteditor.patterns.command;

import java.util.Stack;

public class CommandHistory {
    private Stack<Command> undoStack;
    private Stack<Command> redoStack;
    private int maxSize;

    public CommandHistory() {
        this(50);
    }

    public CommandHistory(int maxSize) {
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
        this.maxSize = maxSize;
    }

    public void executeCommand(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        
        if (undoStack.size() > maxSize) {
            undoStack.remove(0);
        }
    }

    public boolean undo() {
        if (!undoStack.isEmpty()) {
            Command command = undoStack.pop();
            command.undo();
            redoStack.push(command);
            return true;
        }
        return false;
    }

    public boolean redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.execute();
            undoStack.push(command);
            return true;
        }
        return false;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }

    // Add the missing methods for test compatibility
    public String getUndoDescription() {
        return undoStack.isEmpty() ? "Nothing to undo" : 
               "Undo: " + undoStack.peek().getDescription();
    }

    public String getRedoDescription() {
        return redoStack.isEmpty() ? "Nothing to redo" : 
               "Redo: " + redoStack.peek().getDescription();
    }
}