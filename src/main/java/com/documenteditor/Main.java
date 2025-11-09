package com.documenteditor;

import com.documenteditor.service.ApplicationService;
import com.documenteditor.ui.ConsoleUI;
import com.documenteditor.patterns.singleton.Logger;

public class Main {
    public static void main(String[] args) {
        System.out.println("🚀 Starting Document Editor...");
        
        try {
            Logger logger = Logger.getInstance();
            logger.info("=== Document Editor Application Starting ===");
            
            ApplicationService appService = new ApplicationService();
            ConsoleUI consoleUI = new ConsoleUI(appService);
            consoleUI.start();
            
        } catch (Exception e) {
            System.err.println("❌ Critical error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            Logger.getInstance().close();
        }
    }
}