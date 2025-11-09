package com.documenteditor.patterns.command;

public interface Command {
    void execute();
    void undo();
    String getDescription();
}