package utils;

import javafx.scene.Scene;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Theme Manager for S-Emulator
 * Handles theme switching and CSS loading
 */
public class ThemeManager {
    public static String Theme;
    private static ThemeManager instance;
    private Scene currentScene;
    private String currentTheme = "🎨 Default";

    // CSS file mappings
    private final Map<String, String> themeFiles = new HashMap<>();

    private ThemeManager() {
        initializeThemes();
    }

    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    /**
     * Initialize available themes
     */
    private void initializeThemes() {
        themeFiles.put("🎨 Default", "/resources/styles/default.css");
        themeFiles.put("\uD83D\uDD34 Red", "/resources/styles/red.css");
        themeFiles.put("🌿 Green", "/resources/styles/green.css");
    }

    /**
     * Set the current scene for theme application
     */
    public void setScene(Scene scene) {
        this.currentScene = scene;
    }

    /**
     * Apply theme to current scene
     */
    public void applyTheme(String themeName) {
        if (currentScene == null) {
            System.err.println("Scene not set in ThemeManager");
            return;
        }

        // Clear existing stylesheets
        currentScene.getStylesheets().clear();

        // Apply new theme
        String cssFile = themeFiles.get(themeName);
        if (cssFile != null) {
            try {
                String cssResource = getClass().getResource(cssFile).toExternalForm();
                currentScene.getStylesheets().add(cssResource);
                currentTheme = themeName;
                System.out.println("Applied theme: " + themeName);
            } catch (Exception e) {
                System.err.println("Failed to load theme: " + themeName + " - " + e.getMessage());
                // Fallback to default theme
                applyDefaultTheme();
            }
        } else {
            System.err.println("Unknown theme: " + themeName);
            applyDefaultTheme();
        }
    }

    /**
     * Apply default theme as fallback
     */
    private void applyDefaultTheme() {
        try {
            String cssResource = getClass().getResource("/resources/styles/default.css").toExternalForm();
            currentScene.getStylesheets().add(cssResource);
            currentTheme = "🎨 Default";
            System.out.println("Applied default theme as fallback");
        } catch (Exception e) {
            System.err.println("Failed to load default theme: " + e.getMessage());
            System.out.println("Running without CSS styling");
        }
    }

    /**
     * Get current theme name
     */
    public String getCurrentTheme() {
        return currentTheme;
    }

    /**
     * Get available theme names
     */
    public String[] getAvailableThemes() {
        return themeFiles.keySet().toArray(new String[0]);
    }

    public void debugCSSFiles() {
        System.out.println("=== CSS Debug ===");
        for (Map.Entry<String, String> entry : themeFiles.entrySet()) {
            String cssFile = entry.getValue();
            URL resource = getClass().getResource(cssFile);
            System.out.println("File: " + cssFile + " -> " + (resource != null ? "FOUND" : "NOT FOUND"));
        }
    }
}