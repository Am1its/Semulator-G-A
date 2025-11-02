package resources.dashboard.header;

import com.google.gson.Gson;

import dto.UserData;
import http.HttpClientUtil;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import resources.dashboard.DashboardController;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;


public class Dheader {
    @FXML private Label username;
    @FXML private Button loadFile;
    @FXML private Button chargeCredits;
    @FXML private Button logout;
    @FXML private Label availableCredits;
    @FXML private Label totalCredits;
    @FXML private TextField filePath;

    private DashboardController dashboardController;


    // Callbacks
    private Consumer<String> onLoadFileAction;
    private Consumer<Integer> onCreditsUpdated;


    // Progress Dialog for file loading
    private Dialog<Void> progressDialog;
    private ProgressBar progressBar;
    private Label progressLabel;


    private final Gson gson = new Gson();
    private String currentUsername;



    @FXML
    public void initialize() throws Exception {
        setupControls();
        setupEventHandlers();
        setupProgressDialog();
        filePath.setEditable(false);

    }

    private void setupProgressDialog() {
        progressDialog = new Dialog<>();
        progressDialog.setTitle("Uploading Program");
        progressDialog.setHeaderText("Uploading S-Program XML to Server...");

        progressBar = new ProgressBar();
        progressBar.setPrefWidth(300);
        progressLabel = new Label("Initializing...");

        VBox content = new VBox(10);
        content.getChildren().addAll(progressLabel, progressBar);
        content.setStyle("-fx-padding: 20; -fx-alignment: center;");

        progressDialog.getDialogPane().setContent(content);
        progressDialog.getDialogPane().getButtonTypes().add(ButtonType.CANCEL);
        progressDialog.setResizable(false);
    }

    private void setupControls() {
        filePath.setEditable(false);
        filePath.setPromptText("No file selected");
    }

    private void setupEventHandlers() {
        loadFile.setOnAction(event -> handleLoadFileWithProgress());
        chargeCredits.setOnAction(event -> handleChargeCredits());
        logout.setOnAction(e -> handleLogout());
    }

    // ==================== PUBLIC METHODS ====================

    public void setUsername(String username) {
        this.currentUsername = username;
        this.username.setText(username);
        refreshUserData();
    }

    public void setOnLoadFileAction(Consumer<String> action) {
        this.onLoadFileAction = action;
    }

    public void setOnCreditsUpdated(Consumer<Integer> action) {
        this.onCreditsUpdated = action;
    }

    public Label getUsernameLabel(){ return username;}

    // ==================== FILE LOADING ====================

    private void handleLoadFileWithProgress() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select S-Program XML File");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("XML Files", "*.xml")
        );

        try {
            Stage stage = (Stage) loadFile.getScene().getWindow();
            File selectedFile = fileChooser.showOpenDialog(stage);

            if (selectedFile != null) {
                uploadFileToServer(selectedFile);
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to open file chooser: " + e.getMessage());
        }
    }

    private void uploadFileToServer(File file) {
        Task<Boolean> uploadTask = new Task<Boolean>() {
            @Override
            protected Boolean call() {
                try {
                    Platform.runLater(() -> {
                        progressLabel.setText("Reading file...");
                        progressBar.setProgress(0.3);
                    });

                    // Read file content
                    String fileContent = new String(java.nio.file.Files.readAllBytes(file.toPath()));

                    Platform.runLater(() -> {
                        progressLabel.setText("Uploading to server...");
                        progressBar.setProgress(0.6);
                    });

                    // Upload to server
                    Map<String, String> requestData = new HashMap<>();
                    requestData.put("username", currentUsername);
                    requestData.put("filename", file.getName());
                    requestData.put("filepath", file.getAbsolutePath());
                    requestData.put("content", fileContent);

                    String json = gson.toJson(requestData);

                    // Synchronous HTTP call (we're already in a background thread)
                    String responseBody = HttpClientUtil.sendPost("/api/upload", requestData);

                    Platform.runLater(() -> {
                        progressLabel.setText("Processing response...");
                        progressBar.setProgress(0.9);
                    });

                    @SuppressWarnings("unchecked")
                    Map<String, Object> response = gson.fromJson(responseBody, Map.class);

                    if (response.get("success") != Boolean.TRUE) {
                        throw new Exception((String) response.get("message"));
                    }

                    Platform.runLater(() -> {
                        progressLabel.setText("Complete!");
                        progressBar.setProgress(1.0);
                        filePath.setText(file.getName());

                        if (onLoadFileAction != null) {
                            onLoadFileAction.accept(file.getName());
                        }
                    });

                    Thread.sleep(300);
                    return true;

                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage(), e);
                }
            }
        };

        uploadTask.setOnSucceeded(e -> {
            progressDialog.hide();
            showInfo("Success", "Program uploaded successfully!");
            refreshUserData();
        });

        uploadTask.setOnFailed(e -> {
            progressDialog.hide();
            Throwable exception = uploadTask.getException();
            String errorMessage = exception != null ? exception.getMessage() : "Unknown error occurred";
            showAlert("Upload Error", "Failed to upload program:\n" + errorMessage);
        });

        progressDialog.show();
        Thread uploadThread = new Thread(uploadTask);
        uploadThread.setDaemon(true);
        uploadThread.start();
    }

    private void handleLogout() {
        try {
            dashboardController.resetAllData();
            resetHeaderData();
            FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/resources/login/Login.fxml"));
            Parent loginRoot = loader.load();
            Stage stage = (javafx.stage.Stage) logout.getScene().getWindow();
            Scene scene = new javafx.scene.Scene(loginRoot, 400, 400);
            stage.setScene(scene);
            stage.setTitle("S-Emulator Login");
            stage.centerOnScreen();
        } catch (Exception ex) {
            showAlert("Error", "Failed to log out: " + ex.getMessage());
        }
    }

    public void setParentDashboardController(DashboardController parent) {
        this.dashboardController = parent;
    }

    private void resetHeaderData(){
        availableCredits.setText("0");
        totalCredits.setText("0");
        username.setText("");
        filePath.setText("");
    }


    // ==================== CREDITS ====================

    private void handleChargeCredits() {
        TextInputDialog dialog = new TextInputDialog("100");
        dialog.setTitle("Charge Credits");
        dialog.setHeaderText("Add Credits to Your Account");
        dialog.setContentText("Enter amount of credits to add:");

        dialog.showAndWait().ifPresent(amountStr -> {
            try {
                int amount = Integer.parseInt(amountStr);
                if (amount <= 0) {
                    showAlert("Invalid Amount", "Please enter a positive number");
                    return;
                }
                if (amount > 10000) {
                    showAlert("Amount Too Large", "Maximum allowed: 10,000 credits");
                    return;
                }
                chargeCreditsOnServer(amount);
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid number");
            }
        });
    }


    private void chargeCreditsOnServer(int amount) {
        Map<String, Object> requestData = new HashMap<>();
        requestData.put("username", currentUsername);
        requestData.put("amount", amount);

        HttpClientUtil.sendPost("/api/credits/add", requestData, (responseBody) -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = gson.fromJson(responseBody, Map.class);

            if (response.get("success") == Boolean.TRUE) {
                Platform.runLater(() -> {
                    Number newCreditsNum = (Number) response.get("newCredits");
                    if (newCreditsNum != null) {
                        int newCredits = newCreditsNum.intValue();
                        dashboardController.setCurrentCredits(newCredits);
                        availableCredits.setText(String.valueOf(newCredits));
                    }

                    showInfo("Success", "Added " + amount + " credits successfully!");

                    if (dashboardController != null) {
                        dashboardController.refreshAllData();

                    }

                });
            } else {
                Platform.runLater(() ->
                        showAlert("Error", (String) response.getOrDefault("message", "Unknown error"))
                );
            }
        }, (error) -> {
            Platform.runLater(() ->
                    showAlert("Network Error", "Failed to add credits: " + error)
            );
        });
    }


    private void refreshUserData() {
        HttpClientUtil.sendGet("/api/users/" + currentUsername, (responseBody) -> {
            UserData user = gson.fromJson(responseBody, UserData.class);
            if (user != null) {
                Platform.runLater(() -> {
                    availableCredits.setText(String.valueOf(user.getCredits()));
                    totalCredits.setText(String.valueOf(
                            user.getCredits() + user.getCreditsSpent()
                    ));
                    System.out.println("✓ Credits updated: " + user.getCredits());

                    // ✅ ADD THIS: Update DashboardController's currentCredits
                    if (dashboardController != null) {
                        dashboardController.setCurrentCredits(user.getCredits());
                    }
                });
            }
        }, (error) -> {
            System.err.println("Failed to refresh user data: " + error);
        });
    }




    // ==================== ALERTS ====================

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setCredits(Integer credits) {
        availableCredits.setText(String.valueOf(credits));
        totalCredits.setText(String.valueOf(credits));
    }
}




