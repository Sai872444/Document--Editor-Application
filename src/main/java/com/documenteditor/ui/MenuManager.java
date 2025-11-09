package com.documenteditor.ui;

import java.util.ArrayList;
import java.util.List;

public class MenuManager {
    private List<Menu> menus;
    private Menu currentMenu;

    public MenuManager() {
        this.menus = new ArrayList<>();
        initializeMenus();
    }

    private void initializeMenus() {
        // Main Menu
        Menu mainMenu = new Menu("Main Menu", 
            "📄 MAIN MENU\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "1. ✏️  Edit Document\n" +
            "2. 👁️  View Document\n" +
            "3. 📊 Document Statistics\n" +
            "4. 💾 Save/Load Operations\n" +
            "5. 📤 Export Document\n" +
            "6. ↩️  Undo/Redo Operations\n" +
            "7. ⚙️  Application Settings\n" +
            "0. 🚪 Exit Application\n");
        menus.add(mainMenu);

        // Edit Menu
        Menu editMenu = new Menu("Edit Menu",
            "✏️  DOCUMENT EDITING\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "1. 📝 Add Paragraph\n" +
            "2. 🏷️  Add Headline\n" +
            "3. 🖼️  Add Image\n" +
            "4. 🗑️  Remove Element\n" +
            "5. ✏️  Rename Document\n" +
            "6. 👁️  Preview Document\n" +
            "0. ↩️  Back to Main Menu\n");
        menus.add(editMenu);

        // Export Menu
        Menu exportMenu = new Menu("Export Menu",
            "📤 EXPORT DOCUMENT\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "1. 🌐 Export to HTML\n" +
            "2. 🎨 Export to Styled HTML\n" +
            "3. 📝 Export to Markdown\n" +
            "4. 📄 Export to Plain Text\n" +
            "5. 👁️  Preview HTML Export\n" +
            "0. ↩️  Back to Main Menu\n");
        menus.add(exportMenu);

        // Settings Menu
        Menu settingsMenu = new Menu("Settings Menu",
            "⚙️  APPLICATION SETTINGS\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "1. 📝 Toggle File Logging\n" +
            "2. 🔧 Change Word Count Strategy\n" +
            "3. ℹ️  Application Info\n" +
            "0. ↩️  Back to Main Menu\n");
        menus.add(settingsMenu);

        currentMenu = mainMenu;
    }

    public void displayCurrentMenu() {
        System.out.println("\n" + currentMenu.getDisplayText());
    }

    public void navigateTo(String menuName) {
        for (Menu menu : menus) {
            if (menu.getName().equalsIgnoreCase(menuName)) {
                currentMenu = menu;
                return;
            }
        }
        System.out.println("❌ Menu not found: " + menuName);
    }

    public void navigateToMain() {
        currentMenu = menus.get(0); // Main menu is first
    }

    public String getCurrentMenuName() {
        return currentMenu.getName();
    }

    // Inner class for Menu
    private static class Menu {
        private String name;
        private String displayText;

        public Menu(String name, String displayText) {
            this.name = name;
            this.displayText = displayText;
        }

        public String getName() {
            return name;
        }

        public String getDisplayText() {
            return displayText;
        }
    }
}