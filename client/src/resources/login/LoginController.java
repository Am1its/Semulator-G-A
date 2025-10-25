package resources.login;

import com.google.gson.Gson;
import dto.LoginResponse;
import http.HttpClientUtil;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import resources.dashboard.DashboardController;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private Button loginButton;
    @FXML private Label messageLabel;

    private final Gson gson = new Gson();

    @FXML
    private void initialize() {
        // כפתור Login
        loginButton.setOnAction(event -> handleLogin());

        // Enter key גם כן מבצע login
        usernameField.setOnAction(event -> handleLogin());

        // Clear error message when typing
        usernameField.textProperty().addListener((obs, old, newVal) -> {
            messageLabel.setText("");
        });
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();

        // Validation
        if (username.isEmpty()) {
            showError("Please enter a username");
            return;
        }

        // Disable button and show loading
        loginButton.setDisable(true);
        messageLabel.setText("Connecting to server...");
        messageLabel.setStyle("-fx-text-fill: blue;");

        // Run HTTP request in background thread
        new Thread(() -> {
            try {
                // Prepare request
                Map<String, String> requestBody = new HashMap<>();
                requestBody.put("username", username);

                // Send POST request
                String response = HttpClientUtil.sendPost("/api/login", requestBody);

                // Parse response
                LoginResponse loginResponse = gson.fromJson(response, LoginResponse.class);

                // Update UI on JavaFX thread
                Platform.runLater(() -> {
                    if (loginResponse.isSuccess()) {
                        navigateToDashboard(username);
                    } else {
                        showError(loginResponse.getMessage());
                        loginButton.setDisable(false);
                    }
                });

            } catch (IOException e) {
                Platform.runLater(() -> {
                    showError("Connection error: " + e.getMessage());
                    loginButton.setDisable(false);
                });
                e.printStackTrace();
            }
        }).start();
    }


   private void navigateToDashboard(String username) {
        try {
            URL url = getClass().getResource("/resources/dashboard/Dashboard.fxml");
            System.out.println("FXML URL = " + url);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/dashboard/Dashboard.fxml"));
            Parent dashboardRoot = loader.load();

            // Pass username to Dashboard
            DashboardController dashboardController = loader.getController();
            dashboardController.setUsername(username);

            // Switch scene
            Stage stage = (Stage) loginButton.getScene().getWindow();
            DashboardController.setApplicationStage(stage);  // ✅ שמור את Stage
            Scene scene = new Scene(dashboardRoot, 900, 700);
            stage.setScene(scene);
            stage.setTitle("S-Emulator - Dashboard (" + username + ")");

        } catch (IOException e) {
            showError("Error loading dashboard: " + e.getMessage());
            loginButton.setDisable(false);
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: red;");
    }
}
