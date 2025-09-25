package utils;

import javafx.scene.Scene;

/**
 * Simple ThemeManager for S-Emulator - Exactly what's required for bonus points
 * Manages 3 themes: DEFAULT, DARK, GREEN
 */
public class ThemeManager {

    public enum Theme {
        DEFAULT("default"),
        DARK("dark"),
        GREEN("green");

        private final String fileName;

        Theme(String fileName) {
            this.fileName = fileName;
        }

        public String getFileName() { return fileName; }
    }

    private static Theme currentTheme = Theme.DEFAULT;
    private static Scene currentScene;

    /**
     * Set the current scene for theme management
     */
    public static void setScene(Scene scene) {
        currentScene = scene;
        applyTheme(currentTheme);
    }

    /**
     * Apply a specific theme to the current scene
     */
    public static void applyTheme(Theme theme) {
        if (currentScene == null) {
            currentTheme = theme;
            return;
        }

        // Clear existing stylesheets
        currentScene.getStylesheets().clear();

        // Add new theme stylesheet
        String cssPath = "/styles/" + theme.getFileName() + ".css";
        try {
            String cssUrl = ThemeManager.class.getResource(cssPath).toExternalForm();
            currentScene.getStylesheets().add(cssUrl);
            currentTheme = theme;
            System.out.println("Applied theme: " + theme.name());
        } catch (Exception e) {
            System.err.println("Could not load theme: " + theme.name());
            e.printStackTrace();
        }
    }

    /**
     * Get current active theme
     */
    public static Theme getCurrentTheme() {
        return currentTheme;
    }

    /**
     * Get all available themes
     */
    public static Theme[] getAvailableThemes() {
        return Theme.values();
    }
}