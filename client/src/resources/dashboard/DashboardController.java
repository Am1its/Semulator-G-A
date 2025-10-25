package resources.dashboard;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dto.*;
import http.HttpClientUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import resources.dashboard.availableUsers.AvailableUsers;
import resources.dashboard.functions.Functions;
import resources.dashboard.header.Dheader;
import resources.dashboard.programs.Programs;
import resources.dashboard.statistics.Statistics;
import resources.execute.ExecuteScreenController;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Statistics statisticsGridController;
    @FXML private Dheader headerController;
    @FXML private Functions functionsGridController;
    @FXML private Programs programsGridController;
    @FXML private AvailableUsers availableUsersGridController;


    private final Gson gson = new Gson();
    private String currentUsername;
    private Integer currentCredits;

    // Observable Lists for data
    private final ObservableList<UserData> availableUsers = FXCollections.observableArrayList();
    private final ObservableList<ProgramDTO> programs = FXCollections.observableArrayList();
    private final ObservableList<FunctionDTO> functions = FXCollections.observableArrayList();
    private final ObservableList<StatisticsDTO> statistics = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupEventHandlers();
        initializeUIState();
        linkSubControllers();
    }

    // ==================== PUBLIC METHODS ====================


    public void setUsername(String username) {
        this.currentUsername = username;
        if (headerController != null) {
            headerController.setUsername(username);

        }
        refreshAllData();
    }

    public void setCurrentCredits(int credits) {
        this.currentCredits = credits;
        if (headerController != null) {
            headerController.updateCredits(credits);
        }
    }

    // ==================== SETUP ====================

    private void setupEventHandlers() {
        // Header callbacks
        if (headerController != null) {
            headerController.setOnLoadFileAction(this::handleFileLoaded);
            headerController.setOnCreditsUpdated(this::handleCreditsUpdated);
        }

        // Programs controller callbacks
        if (programsGridController != null) {
            programsGridController.setOnExecuteAction(this::handleExecuteProgram);
        }

        // Functions controller callbacks
        if (functionsGridController != null) {
            functionsGridController.setOnExecuteAction(this::handleExecuteFunction);
        }

        // Available Users controller callbacks
        if (availableUsersGridController != null) {
            availableUsersGridController.setOnUserSelected(this::handleUserSelected);
        }
    }

    private void initializeUIState() {
        // Initialize all tables with empty data
        if (availableUsersGridController != null) {
            availableUsersGridController.setUsers(availableUsers);
        }
        if (programsGridController != null) {
            programsGridController.setPrograms(programs);
        }
        if (functionsGridController != null) {
            functionsGridController.setFunctions(functions);
        }
        if (statisticsGridController != null) {
            statisticsGridController.setStatistics(statistics);
        }
    }

    public void navigateToExecution(ProgramDTO selectedProgram, FunctionDTO selectedFunction) {
        try {
            // Load FXML
            URL url = getClass().getResource("/resources/execute/ExecuteScreen.fxml");
            if (url == null) {
                System.err.println("ERROR: ExecuteScreen.fxml not found at /resources/execute/ExecuteScreen.fxml");
                return;
            }

            System.out.println("✓ Loading ExecuteScreen from: " + url);
            FXMLLoader loader = new FXMLLoader(url);
            Parent executionRoot = loader.load();

            // Get controller and pass data
            ExecuteScreenController executionController = loader.getController();

            if (executionController == null) {
                System.err.println("ERROR: ExecuteScreenController is null!");
                return;
            }

            // Set data
            if (selectedProgram != null) {
                System.out.println("✓ Setting program: " + selectedProgram.getProgramName());
                executionController.setProgramData(selectedProgram);
            }

            if (selectedFunction != null) {
                System.out.println("✓ Setting function: " + selectedFunction.getFunctionName());
                executionController.setProgramData(selectedProgram);   //need to change to function
            }

            executionController.setUsername(this.currentUsername);
            executionController.setAvailableCredits(this.currentCredits);
            System.out.println("✓ Username set: " + this.currentUsername);

            // Switch scene
            Stage stage = (Stage) headerController.getUsernameLabel().getScene().getWindow();
            Scene scene = new Scene(executionRoot, 1400, 850);

            // Apply CSS
            try {
                scene.getStylesheets().add(
                        getClass().getResource("/resources/dashboard/dashboard-style.css").toExternalForm()
                );
            } catch (Exception e) {
                System.err.println("Warning: Could not load CSS: " + e.getMessage());
            }

            stage.setScene(scene);
            stage.setTitle("S-Emulator - Execution (" + this.currentUsername + ")");

            System.out.println("✓ Navigation to ExecuteScreen successful!");

        } catch (IOException e) {
            System.err.println("ERROR loading execution screen: " + e.getMessage());
            e.printStackTrace();
            //showError("Failed to load execution screen: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("UNEXPECTED ERROR: " + e.getMessage());
            e.printStackTrace();
            //showError("Unexpected error: " + e.getMessage());
        }
    }

    private void linkSubControllers() {
        System.out.println("Linking sub-controllers to Dashboard...");

        if (programsGridController != null) {
            programsGridController.setDashboardController(this);
            System.out.println("✓ Programs controller linked");
        } else {
            System.err.println("❌ Programs controller is NULL!");
        }

        if (functionsGridController != null) {
            functionsGridController.setDashboardController(this);
            System.out.println("✓ Functions controller linked");
        } else {
            System.err.println("❌ Functions controller is NULL!");
        }
    }

    // ==================== DATA REFRESH ====================

    private void refreshAllData() {
        refreshUsers();
        refreshPrograms();
        refreshFunctions();
        refreshStatistics();
    }

    private void refreshUsers() {
        HttpClientUtil.sendGet("/api/users", (responseBody) -> {
            if (responseBody == null || responseBody.trim().isEmpty()) {
                System.err.println("ERROR: Users response is empty");
                return;
            }

            try {
                List<UserData> userList = gson.fromJson(responseBody,
                        new TypeToken<List<UserData>>(){}.getType());

                Platform.runLater(() -> {
                    if (userList != null) {
                        availableUsers.clear();
                        availableUsers.addAll(userList);  // ✅ ObservableList כבר עדכנה אוטומטית
                        availableUsersGridController.setUsers(availableUsers);
                    }
                });
            } catch (Exception e) {
                System.err.println("ERROR parsing users: " + e.getMessage());
                e.printStackTrace();
            }
        }, this::handleError);
    }

    private void refreshPrograms() {
        HttpClientUtil.sendGet("/api/programs", (responseBody) -> {
            List<ProgramDTO> programList = gson.fromJson(responseBody,
                    new TypeToken<List<ProgramDTO>>(){}.getType());

            Platform.runLater(() -> {
                programs.clear();
                programs.addAll(programList);

                if (programsGridController != null) {
                    programsGridController.setPrograms(programs);
                }
            });
        }, this::handleError);
    }

    private void refreshFunctions() {
        HttpClientUtil.sendGet("/api/functions", (responseBody) -> {
            List<FunctionDTO> functionList = gson.fromJson(responseBody,
                    new TypeToken<List<FunctionDTO>>(){}.getType());

            Platform.runLater(() -> {
                functions.clear();
                functions.addAll(functionList);

                if (functionsGridController != null) {
                    functionsGridController.setFunctions(functions);
                }

            });
        }, this::handleError);
    }

    private void refreshStatistics() {
        HttpClientUtil.sendGet("/api/statistics", (responseBody) -> {
            List<StatisticsDTO> statsList = gson.fromJson(responseBody,
                    new TypeToken<List<StatisticsDTO>>(){}.getType());

            Platform.runLater(() -> {
                statistics.clear();
                statistics.addAll(statsList);

                if (statisticsGridController != null) {
                    statisticsGridController.setStatistics(statistics);
                }
            });
        }, this::handleError);
    }

    // ==================== EVENT HANDLERS ====================

    private void handleFileLoaded(String filename) {
        refreshPrograms();
        refreshFunctions();
        refreshUsers();
    }

    private void handleCreditsUpdated(Integer amount) {
        System.out.println("Credits updated: " + amount);
        refreshUsers();
    }

    private void handleExecuteProgram(String programName) {
        System.out.println("Executing program: " + programName);

        // Send execute request to server
        String json = gson.toJson(new ExecuteRequest(currentUsername, programName, "PROGRAM"));

        HttpClientUtil.sendPost("/api/execute", json, (responseBody) -> {
            ExecuteResponse response = gson.fromJson(responseBody, ExecuteResponse.class);

            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Execution Complete",
                            "Program executed successfully!\nResult: " + response.getResult());
                    refreshStatistics();
                    refreshUsers();
                } else {
                    showAlert("Execution Failed", response.getMessage());
                }
            });
        }, this::handleError);
    }

    private void handleExecuteFunction(String functionName) {
        System.out.println("Executing function: " + functionName);

        String json = gson.toJson(new ExecuteRequest(currentUsername, functionName, "FUNCTION"));

        HttpClientUtil.sendPost("/api/execute", json, (responseBody) -> {
            ExecuteResponse response = gson.fromJson(responseBody, ExecuteResponse.class);

            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Execution Complete",
                            "Function executed successfully!\nResult: " + response.getResult());
                    refreshStatistics();
                    refreshUsers();
                } else {
                    showAlert("Execution Failed", response.getMessage());
                }
            });
        }, this::handleError);
    }

    private void handleUserSelected(String username) {
        System.out.println("User selected: " + username);
        // Filter programs/functions by user
    }

    // ==================== ERROR HANDLING ====================

    private void handleError(String error) {
        Platform.runLater(() -> {
            System.err.println("Error: " + error);
            showAlert("Error", "An error occurred: " + error);
        });
    }

    private void showAlert(String title, String message) {
      /*  Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();*/
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // =========== GETTERS ========
    public String getCurrentUsername() {return this.currentUsername;}

    public Integer getCurrentCredits() {
        return this.currentCredits;
    }

    // ==================== HELPER CLASSES ====================

    private static class ExecuteRequest {
        private final String username;
        private final String name;
        private final String type;

        public ExecuteRequest(String username, String name, String type) {
            this.username = username;
            this.name = name;
            this.type = type;
        }
    }

    private static class ExecuteResponse {
        private boolean success;
        private String message;
        private int result;

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public int getResult() { return result; }
    }
}
