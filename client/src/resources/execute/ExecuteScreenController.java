package resources.execute;

import dto.FunctionDTO;
import dto.ProgramDTO;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for ExecuteScreen.fxml
 * Handles program/function execution interface
 */
public class ExecuteScreenController implements Initializable {

    // UI Components - Header
    @FXML private Label titleLabel;
    @FXML private Button backButton;

    // UI Components - Details
    @FXML private Label programNameLabel;
    @FXML private Label functionNameLabel;
    @FXML private Label usernameLabel;

    // UI Components - Execution Controls
    @FXML private Button executeButton;
    @FXML private Button pauseButton;
    @FXML private Button stopButton;
    @FXML private TextArea outputTextArea;

    // UI Components - Statistics
    @FXML private Label instructionsCountLabel;
    @FXML private Label executionTimeLabel;
    @FXML private Label statusLabel;

    // Data
    private String username;
    private ProgramDTO selectedProgram;
    private FunctionDTO selectedFunction;
    private boolean isExecuting = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("ExecuteScreen initialized");
        setupUI();
    }

    /**
     * Setup initial UI state
     */
    private void setupUI() {
        if (outputTextArea != null) {
            outputTextArea.setStyle("-fx-control-inner-background: #2d3748; -fx-text-fill: #e2e8f0;");
        }
    }

    /**
     * Set the username for the current session
     */
    public void setUsername(String username) {
        this.username = username;
        System.out.println("ExecuteScreen - Username set: " + username);
        updateUI();
    }

    /**
     * Set the selected program to execute
     */
    public void setProgram(ProgramDTO program) {
        this.selectedProgram = program;
        System.out.println("ExecuteScreen - Program set: " +
                (program != null ? program.getProgramName() : "null"));
        updateUI();
    }

    /**
     * Set the selected function to execute
     */
    public void setFunction(FunctionDTO function) {
        this.selectedFunction = function;
        System.out.println("ExecuteScreen - Function set: " +
                (function != null ? function.getFunctionName() : "null"));
        updateUI();
    }

    /**
     * Update UI based on current data
     */
    private void updateUI() {
        Platform.runLater(() -> {
            // Update title
            if (titleLabel != null) {
                String title = "S-Emulator - Execution";
                if (username != null) {
                    title += " (" + username + ")";
                }
                titleLabel.setText(title);
            }

            // Update program name
            if (programNameLabel != null) {
                programNameLabel.setText(
                        selectedProgram != null ? selectedProgram.getProgramName() : "N/A"
                );
            }

            // Update function name
            if (functionNameLabel != null) {
                functionNameLabel.setText(
                        selectedFunction != null ? selectedFunction.getFunctionName() : "N/A"
                );
            }

            // Update username
            if (usernameLabel != null) {
                usernameLabel.setText(username != null ? username : "N/A");
            }
        });
    }

    /**
     * Handle Execute button click
     */
    @FXML
    private void handleExecute() {
        if (isExecuting) {
            appendOutput("⚠ Already executing...\n");
            return;
        }

        if (selectedProgram == null && selectedFunction == null) {
            appendOutput("❌ No program or function selected!\n");
            return;
        }

        isExecuting = true;
        executeButton.setDisable(true);
        pauseButton.setDisable(false);
        stopButton.setDisable(false);

        if (selectedProgram != null) {
            appendOutput("▶ Starting execution of program: " + selectedProgram.getProgramName() + "\n");
        } else {
            appendOutput("▶ Starting execution of function: " + selectedFunction.getFunctionName() + "\n");
        }

        updateStatus("RUNNING");

        // TODO: Connect to actual execution engine
        // For now, simulate execution
        simulateExecution();
    }

    /**
     * Simulate execution (placeholder)
     */
    private void simulateExecution() {
        new Thread(() -> {
            try {
                for (int i = 1; i <= 10; i++) {
                    Thread.sleep(300);
                    int step = i;
                    Platform.runLater(() -> {
                        appendOutput("Step " + step + " executed\n");
                        instructionsCountLabel.setText(String.valueOf(step));
                    });
                }

                Platform.runLater(() -> {
                    appendOutput("✓ Execution completed successfully!\n");
                    updateStatus("COMPLETED");
                    resetExecutionButtons();
                });

            } catch (InterruptedException e) {
                Platform.runLater(() -> {
                    appendOutput("❌ Execution interrupted!\n");
                    updateStatus("STOPPED");
                    resetExecutionButtons();
                });
            }
        }).start();
    }

    /**
     * Handle Back to Dashboard button
     */
    @FXML
    private void handleBackToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/resources/dashboard/Dashboard.fxml")
            );
            Parent dashboardRoot = loader.load();

            // Get Dashboard Controller and set username
            Object controller = loader.getController();
            if (controller != null && username != null) {
                // Use reflection or direct cast depending on your setup
                try {
                    controller.getClass().getMethod("setUsername", String.class)
                            .invoke(controller, username);
                } catch (Exception e) {
                    System.err.println("Could not set username on dashboard: " + e.getMessage());
                }
            }

            Stage stage = (Stage) backButton.getScene().getWindow();
            Scene scene = new Scene(dashboardRoot, 1200, 800);
            stage.setScene(scene);
            stage.setTitle("S-Emulator - Dashboard (" + username + ")");

        } catch (IOException e) {
            System.err.println("Error loading dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Append text to output area
     */
    private void appendOutput(String text) {
        Platform.runLater(() -> {
            if (outputTextArea != null) {
                outputTextArea.appendText(text);
            }
        });
    }

    /**
     * Update status label
     */
    private void updateStatus(String status) {
        Platform.runLater(() -> {
            if (statusLabel != null) {
                statusLabel.setText(status);
            }
        });
    }

    /**
     * Reset execution buttons to initial state
     */
    private void resetExecutionButtons() {
        isExecuting = false;
        executeButton.setDisable(false);
        pauseButton.setDisable(true);
        stopButton.setDisable(true);
    }

    // Getters
    public String getUsername() {
        return username;
    }

    public ProgramDTO getSelectedProgram() {
        return selectedProgram;
    }

    public FunctionDTO getSelectedFunction() {
        return selectedFunction;
    }
}
