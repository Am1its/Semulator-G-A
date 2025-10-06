package main.code;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;
import utils.ThemeManager;
import java.net.URL;

public class MainController extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("main.fxml"));
        ScrollPane root =  loader.load();

        // Create Scene with larger initial size
        Scene scene = new Scene(root, 905, 655);

        // Initialize ThemeManager and apply Default Theme
        ThemeManager themeManager = ThemeManager.getInstance();
        themeManager.setScene(scene);

        // Apply CSS stylesheets in order
        applyCSSStyles(scene);

        // Configure stage
        primaryStage.setScene(scene);
        primaryStage.setTitle("S-Emulator - Advanced S-Language Emulator");
        primaryStage.setResizable(true);
        primaryStage.show();

    }

    private void applyCSSStyles(Scene scene) {
        // List of CSS files to load in order
        String[] cssFiles = {
                "resources/styles/main-styles.css",
                "resources/styles/header-styles.css",
                "resources/styles/debug-styles.css",
                "resources/styles/history-styles.css",
                "resources/styles/instructions-styles.css"
        };


        for (String cssFile : cssFiles) {
            try {
                URL cssResource = getClass().getResource(cssFile);
                if (cssResource != null) {
                    scene.getStylesheets().add(String.valueOf(cssResource));
                    System.out.println("✓ Loaded: " + cssFile);
                } else {
                    System.out.println("✗ Not found: " + cssFile);
                }
            } catch (Exception e) {
                System.out.println("✗ Error loading " + cssFile + ": " + e.getMessage());
            }
        }

        // Try to load default.css
        try {
            URL defaultCss = getClass().getResource("resources/styles/default.css");
            if (defaultCss != null) {
                scene.getStylesheets().add(String.valueOf(defaultCss));
            }
        } catch (Exception e) {
            System.out.println("No default.css found - using built-in JavaFX styling");
        }
        System.out.println("CSS loading completed. Total stylesheets: " + scene.getStylesheets().size());
    }
}