package component.debug_execution;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.scene.Scene;
import all.logic.variable.Variable;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Controller for Debug/Execution component
 * Manages program execution, debugging, and variable display
 */
public class DebuggerExecutionController {

    // FXML Controls for execution
    @FXML private Button startExecution;
    @FXML private Button startDebug;
    @FXML private Button stopExecution;
    @FXML private Button resumeExecution;
    @FXML private Button stepOver;

    // Input controls
    @FXML private VBox inputsContainer;
    @FXML private Button newRun;

    // Variables display
    @FXML private TableView<VariableRow> variablesTable;
    @FXML private TableColumn<VariableRow, String> variableNameColumn;
    @FXML private TableColumn<VariableRow, Long> variableValueColumn;

    // Results display
    @FXML private Label resultLabel;
    @FXML private Label cyclesLabel;
    @FXML private Label statusLabel;

    // Event handlers (callbacks to AppController)
    private BiConsumer<List<Long>, Integer> onExecutionAction;
    private Runnable onDebugAction;
    private Runnable onStopAction;

    // State
    private boolean programLoaded = false;
    private boolean isDebugging = false;
    private boolean isRunning = false;
    private List<TextField> inputFields = new ArrayList<>();
    private ObservableList<VariableRow> variableData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupControls();
        setupVariablesTable();
        setupEventHandlers();
        updateUIState();
    }

    /**
     * Setup initial control states
     */
    private void setupControls() {
        // Initialize containers if not injected from FXML
        if (inputsContainer == null) {
            inputsContainer = new VBox(5);
        }

        // Initialize status labels
        if (statusLabel != null) {
            statusLabel.setText("No program loaded");
        }
        if (resultLabel != null) {
            resultLabel.setText("Result: -");
        }
        if (cyclesLabel != null) {
            cyclesLabel.setText("Cycles: 0");
        }
    }

    /**
     * Setup variables table
     */
    private void setupVariablesTable() {
        if (variablesTable != null) {
            // Create columns if not injected from FXML
            if (variableNameColumn == null) {
                createTableColumns();
            }

            // Configure columns
            variableNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
            variableValueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));

            // Set data
            variablesTable.setItems(variableData);
            variablesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        }
    }

    /**
     * Create table columns programmatically
     */
    @SuppressWarnings("unchecked")
    private void createTableColumns() {
        variableNameColumn = new TableColumn<>("Variable");
        variableValueColumn = new TableColumn<>("Value");

        variableNameColumn.setPrefWidth(100);
        variableValueColumn.setPrefWidth(80);

        if (variablesTable != null) {
            variablesTable.getColumns().addAll(variableNameColumn, variableValueColumn);
        }
    }

    /**
     * Setup event handlers for controls
     */
    private void setupEventHandlers() {
        // Execution buttons
        if (startExecution != null) {
            startExecution.setOnAction(event -> handleStartExecution());
        }

        if (startDebug != null) {
            startDebug.setOnAction(event -> handleStartDebug());
        }

        if (stopExecution != null) {
            stopExecution.setOnAction(event -> handleStopExecution());
        }

        if (resumeExecution != null) {
            resumeExecution.setOnAction(event -> handleResumeExecution());
        }

        if (stepOver != null) {
            stepOver.setOnAction(event -> handleStepOver());
        }

        if (newRun != null) {
            newRun.setOnAction(event -> handleNewRun());
        }
    }

    // ==================== EVENT HANDLERS ====================

    /**
     * Handle Start Execution button
     */
    @FXML
    private void handleStartExecution() {
        if (!programLoaded) {
            showAlert("No Program", "Please load a program first");
            return;
        }

        List<Long> inputs = collectInputs();
        int degree = 0; // Default degree - can be made configurable

        if (onExecutionAction != null) {
            setRunningState(true);
            onExecutionAction.accept(inputs, degree);
        }
    }

    /**
     * Handle Start Debug button
     */
    @FXML
    private void handleStartDebug() {
        if (!programLoaded) {
            showAlert("No Program", "Please load a program first");
            return;
        }

        if (onDebugAction != null) {
            setDebuggingState(true);
            onDebugAction.run();
        }
    }

    /**
     * Handle Stop Execution button
     */
    @FXML
    private void handleStopExecution() {
        if (onStopAction != null) {
            onStopAction.run();
        }
        setRunningState(false);
        setDebuggingState(false);
    }

    /**
     * Handle Resume Execution button
     */
    @FXML
    private void handleResumeExecution() {
        // TODO: Implement resume functionality
        showAlert("Resume", "Resume functionality not yet implemented");
    }

    /**
     * Handle Step Over button
     */
    @FXML
    private void handleStepOver() {
        // TODO: Implement step over functionality
        showAlert("Step Over", "Step over functionality not yet implemented");
    }

    /**
     * Handle New Run button
     */
    @FXML
    private void handleNewRun() {
        clearResults();
        clearInputs();
        setRunningState(false);
        setDebuggingState(false);

        if (statusLabel != null) {
            statusLabel.setText("Ready for new run");
        }
    }

    // ==================== INPUT MANAGEMENT ====================

    /**
     * Setup input fields for program inputs
     */
    public void setupInputs(List<String> inputVariables) {
        if (inputsContainer == null) return;

        inputsContainer.getChildren().clear();
        inputFields.clear();

        if (inputVariables != null && !inputVariables.isEmpty()) {
            Label inputsLabel = new Label("Execution Inputs:");
            inputsLabel.setStyle("-fx-font-weight: bold;");
            inputsContainer.getChildren().add(inputsLabel);

            for (String variable : inputVariables) {
                HBox inputRow = new HBox(5);
                inputRow.setPadding(new Insets(2));

                Label varLabel = new Label(variable + ":");
                varLabel.setPrefWidth(40);

                TextField inputField = new TextField();
                inputField.setPromptText("0");
                inputField.setPrefWidth(60);

                inputRow.getChildren().addAll(varLabel, inputField);
                inputsContainer.getChildren().add(inputRow);
                inputFields.add(inputField);
            }
        } else {
            Label noInputsLabel = new Label("No inputs required");
            inputsContainer.getChildren().add(noInputsLabel);
        }
    }

    /**
     * Collect inputs from input fields
     */
    private List<Long> collectInputs() {
        List<Long> inputs = new ArrayList<>();

        for (TextField field : inputFields) {
            String text = field.getText().trim();
            if (text.isEmpty()) {
                inputs.add(0L);
            } else {
                try {
                    inputs.add(Long.parseLong(text));
                } catch (NumberFormatException e) {
                    inputs.add(0L);
                    field.setText("0");
                }
            }
        }

        return inputs;
    }

    /**
     * Clear input fields
     */
    private void clearInputs() {
        for (TextField field : inputFields) {
            field.clear();
        }
    }

    // ==================== RESULTS MANAGEMENT ====================

    /**
     * Update variables display
     */
    public void updateVariables(Map<Variable, Long> variables) {
        variableData.clear();

        if (variables != null) {
            for (Map.Entry<Variable, Long> entry : variables.entrySet()) {
                variableData.add(new VariableRow(
                        entry.getKey().toString(),
                        entry.getValue()
                ));
            }
        }

        // Update result if 'y' variable exists
        Variable yVariable = findYVariable(variables);
        if (yVariable != null && resultLabel != null) {
            resultLabel.setText("Result: y = " + variables.get(yVariable));
        }
    }

    /**
     * Find the 'y' result variable
     */
    private Variable findYVariable(Map<Variable, Long> variables) {
        if (variables == null) return null;

        for (Variable var : variables.keySet()) {
            if ("y".equals(var.toString())) {
                return var;
            }
        }
        return null;
    }

    /**
     * Update execution results
     */
    public void updateResults(long result, int cycles) {
        if (resultLabel != null) {
            resultLabel.setText("Result: y = " + result);
        }
        if (cyclesLabel != null) {
            cyclesLabel.setText("Cycles: " + cycles);
        }

        setRunningState(false);
    }

    /**
     * Clear results display
     */
    private void clearResults() {
        variableData.clear();

        if (resultLabel != null) {
            resultLabel.setText("Result: -");
        }
        if (cyclesLabel != null) {
            cyclesLabel.setText("Cycles: 0");
        }
    }

    // ==================== STATE MANAGEMENT ====================

    /**
     * Set program loaded state
     */
    public void setProgramLoadedState(boolean loaded) {
        this.programLoaded = loaded;
        updateUIState();

        if (statusLabel != null) {
            statusLabel.setText(loaded ? "Program loaded - ready to run" : "No program loaded");
        }
    }

    /**
     * Set running state
     */
    private void setRunningState(boolean running) {
        this.isRunning = running;
        updateUIState();

        if (statusLabel != null && running) {
            statusLabel.setText("Executing...");
        }
    }

    /**
     * Set debugging state
     */
    private void setDebuggingState(boolean debugging) {
        this.isDebugging = debugging;
        updateUIState();

        if (statusLabel != null && debugging) {
            statusLabel.setText("Debugging...");
        }
    }

    /**
     * Update UI state based on current state
     */
    private void updateUIState() {
        // Enable/disable buttons based on state
        if (startExecution != null) {
            startExecution.setDisable(!programLoaded || isRunning || isDebugging);
        }
        if (startDebug != null) {
            startDebug.setDisable(!programLoaded || isRunning || isDebugging);
        }
        if (stopExecution != null) {
            stopExecution.setDisable(!isRunning && !isDebugging);
        }
        if (resumeExecution != null) {
            resumeExecution.setDisable(!isDebugging);
        }
        if (stepOver != null) {
            stepOver.setDisable(!isDebugging);
        }
        if (newRun != null) {
            newRun.setDisable(!programLoaded);
        }
    }

    // ==================== PUBLIC INTERFACE ====================

    /**
     * Set callback for execution action
     */
    public void setOnExecution(BiConsumer<List<Long>, Integer> action) {
        this.onExecutionAction = action;
    }

    /**
     * Set callback for debug action
     */
    public void setOnDebug(Runnable action) {
        this.onDebugAction = action;
    }

    /**
     * Set callback for stop action
     */
    public void setOnStop(Runnable action) {
        this.onStopAction = action;
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Show simple alert dialog
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ==================== INNER CLASSES ====================

    /**
     * Row class for variables table
     */
    public static class VariableRow {
        private String name;
        private Long value;

        public VariableRow(String name, Long value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Long getValue() { return value; }
        public void setValue(Long value) { this.value = value; }
    }
}