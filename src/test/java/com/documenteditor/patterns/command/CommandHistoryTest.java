package com.documenteditor.patterns.command;

import com.documenteditor.model.Document;
import com.documenteditor.model.elements.Paragraph;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

public class CommandHistoryTest {
    private CommandHistory history;
    private Document document;

    @Before
    public void setUp() {
        history = new CommandHistory(10);
        document = new Document("Test Document");
    }

    @Test
    public void testInitialState() {
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
    }

    @Test
    public void testExecuteCommand() {
        Paragraph paragraph = new Paragraph("Test paragraph");
        AddElementCommand command = new AddElementCommand(document, paragraph);
        
        history.executeCommand(command);
        
        assertTrue(history.canUndo());
        assertFalse(history.canRedo());
        assertEquals(1, document.getElements().size());
    }

    @Test
    public void testUndo() {
        Paragraph paragraph = new Paragraph("Test paragraph");
        AddElementCommand command = new AddElementCommand(document, paragraph);
        
        history.executeCommand(command);
        assertEquals(1, document.getElements().size());
        
        boolean undone = history.undo();
        assertTrue(undone);
        assertEquals(0, document.getElements().size());
        assertFalse(history.canUndo());
        assertTrue(history.canRedo());
    }

    @Test
    public void testRedo() {
        Paragraph paragraph = new Paragraph("Test paragraph");
        AddElementCommand command = new AddElementCommand(document, paragraph);
        
        history.executeCommand(command);
        history.undo();
        
        boolean redone = history.redo();
        assertTrue(redone);
        assertEquals(1, document.getElements().size());
        assertTrue(history.canUndo());
        assertFalse(history.canRedo());
    }

    @Test
    public void testUndoEmptyHistory() {
        boolean result = history.undo();
        assertFalse(result);
    }

    @Test
    public void testRedoEmptyHistory() {
        boolean result = history.redo();
        assertFalse(result);
    }

    @Test
    public void testMultipleCommands() {
        for (int i = 0; i < 3; i++) {
            Paragraph p = new Paragraph("Paragraph " + i);
            AddElementCommand cmd = new AddElementCommand(document, p);
            history.executeCommand(cmd);
        }
        
        assertEquals(3, document.getElements().size());
        assertTrue(history.canUndo());
        assertFalse(history.canRedo());
    }

    @Test
    public void testClearHistory() {
        Paragraph paragraph = new Paragraph("Test");
        AddElementCommand command = new AddElementCommand(document, paragraph);
        
        history.executeCommand(command);
        assertTrue(history.canUndo());
        
        history.clear();
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
    }
}