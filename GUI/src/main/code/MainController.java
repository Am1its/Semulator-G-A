package main.code;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import utils.ThemeManager;

public class MainController extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("main.fxml"));
        BorderPane root = loader.load();

        // Create scene with larger initial size
        Scene scene = new Scene(root, 1100, 750);

        // Initialize ThemeManager and apply default theme
        ThemeManager themeManager = ThemeManager.getInstance();
        themeManager.setScene(scene);

        // Apply CSS directly if resource exists
        try {
            String cssResource = getClass().getResource("/resources/styles/default.css").toExternalForm();
            System.out.println(cssResource);
            scene.getStylesheets().add(cssResource);
            System.out.println("CSS loaded successfully");
        } catch (Exception e) {
            System.out.println("CSS file not found, using default styling: " + e.getMessage());
        }

        // Configure stage
        primaryStage.setScene(scene);
        primaryStage.setTitle("S-Emulator - Advanced S-Language Emulator");
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);

        primaryStage.show();

        System.out.println("S-Emulator started successfully");
    }

    public static void main(String[] args) {
        launch(args);
    }
}