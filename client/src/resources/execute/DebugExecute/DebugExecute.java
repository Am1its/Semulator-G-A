package resources.execute.DebugExecute;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class DebugExecute {


/**
 * Controller for Debug/Execution Component
 * Manages program execution, debugging, and variable display
 */
    // FXML Controls for execution
    @FXML
    private Button startExecution;
    @FXML private Button startDebug;
    @FXML private Button stopExecution;
    @FXML private Button resumeExecution;
    @FXML private Button stepOver;
    @FXML private Button newRun;
    @FXML private Button back;
    @FXML private ComboBox<Integer> generation;


    // Input controls
    @FXML private VBox inputsContainer;

    // Variables display
    @FXML private TableView<VariableRow> variablesTable;
    @FXML private TableColumn<VariableRow, String> variableNameColumn;
    @FXML private TableColumn<VariableRow, Long> variableValueColumn;

    // Results Display
    @FXML private Label resultLabel;
    @FXML private Label cyclesLabel;
    @FXML private Label statusLabel;

    // Event handlers
    private BiConsumer<List<Long>, Integer> onExecutionAction;
    private Runnable onDebugAction;
    private Runnable onStopAction;
    private Runnable onNewRunAction;
    private Runnable onStepOverAction;
    private Runnable onResumeAction;
    private Runnable onBackAction;

    // State
    private boolean programLoaded = false;
    private boolean isDebugging = false;
    private boolean isRunning = false;
    private boolean isExecuted = false;
    private final List<TextField> inputFields = new ArrayList<>();
    private final ObservableList<VariableRow> variableData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupControls();
        setupVariablesTable();
        setupEventHandlers();
        updateUIState();
    }

    /**
     *  Set up initial control states
     */
    private void setupControls() {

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
    public void createTableColumns() {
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
        if(newRun != null) {
            newRun.setOnAction(event -> handleNewRun());
        }
        if(back != null) {
            back.setOnAction(event -> {
                navigateToDashboard();//need to write
            });
        }


    }

    // ==================== EVENT HANDLERS ====================

    /**
     * Handle Start Execution Button
     */
    @FXML
    private void handleStartExecution() {
        if (!programLoaded) {
            showAlert("No Program", "Please load a program first");
            return;
        }

        AnimationManager.animateExecutionStart(this.startExecution.getParent());


        List<Long> inputs = collectInputs();
        int degree = -1; // Default degree
        if (onExecutionAction != null) {
            isExecuted = true;
            setRunningState(true);
            stopExecution.setDisable(true);
            onExecutionAction.accept(inputs, degree);
        }
    }

    /**
     * Handle Start Debug Button
     */
    @FXML
    private void handleStartDebug() {

        if (!programLoaded) {
            showAlert("No Program", "Please load a program first");
            return;
        }

        AnimationManager.animateExecutionStart(this.startDebug.getParent());


        if (onDebugAction != null) {
            setDebuggingState(true);
            onDebugAction.run();
        }

    }

    /**
     * Handle Stop Execution Button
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
     * Handle Resume Execution Button
     */
    @FXML
    public void handleResumeExecution() {

        onResumeAction.run();
        setDebuggingState(false);
        setRunningState(false);
        startDebug.setDisable(true);
        stopExecution.setDisable(true);
        resumeExecution.setDisable(true);
        stepOver.setDisable(true);
    }

    /**
     * Handle Step Over Button
     */
    @FXML
    private void handleStepOver() {
        onStepOverAction.run();
    }



    /**
     * Handle New Run button
     */
    @FXML
    public void handleNewRun() {
        clearResults();
        clearInputs();
        setRunningState(false);
        setDebuggingState(false);
        setReadyState();
        stepOver.setDisable(true);
    }

    // ==================== INPUT MANAGEMENT ====================

    /**
     * Setup input fields for program inputs
     */
    public void setupInputs(List<String> inputs) {
        if (inputsContainer == null) return;
        inputsContainer.getChildren().clear();
        inputFields.clear();

        if (inputs != null && !inputs.isEmpty()) {
            Label inputsLabel = new Label("Execution Inputs:");
            inputsLabel.setStyle("-fx-font-weight: bold;");
            inputsContainer.getChildren().add(inputsLabel);

            for (String variable : inputs) {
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
        }
        else {
            Label noInputsLabel = new Label("No inputs required");
            inputsContainer.getChildren().add(noInputsLabel);
        }
    }


    public void fillInputs(List<String> values) {
        int n = Math.min(values.size(), inputFields.size());
        for (int i = 0; i < n; i++) {
            inputFields.get(i).setText(values.get(i)); // לא setPromptText
        }
    }

    /**
     * Collect inputs from input fields
     */
    public List<Long> collectInputs() {
        List<Long> inputs = new ArrayList<>();

        for (TextField field : inputFields) {
            field.editableProperty().set(false);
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



    public void setDisable(){
        startDebug.setDisable(true);
        startExecution.setDisable(true);
    }
    /**
     * Clear input fields
     */
    private void clearInputs() {
        for (TextField field : inputFields) {
            field.editableProperty().set(true);
            field.clear();
        }
    }

    // ==================== RESULTS MANAGEMENT ====================

    /**
     * Update variables display
     */
    public void updateVariables(Map<Variable, Long> variables) {
        variableData.clear();
        List<VariableRow> rows = new ArrayList<>(variables.size());
        VariableRow yRow = null;
        for (Map.Entry<Variable, Long> e : variables.entrySet()) {
            VariableRow row = new VariableRow(e.getKey().getRepresentation(), e.getValue());
            rows.add(row);

            if ("y".equalsIgnoreCase(row.getName())) {
                yRow = row; // Store 'y' row
            }

        }

        rows.sort((a, b) -> {
            String n1 = a.getName().toLowerCase();
            String n2 = b.getName().toLowerCase();


            if (n1.equals("y") && !n2.equals("y")) return -1;
            if (n2.equals("y") && !n1.equals("y")) return 1;


            boolean isX1 = n1.startsWith("x");
            boolean isX2 = n2.startsWith("x");
            boolean isZ1 = n1.startsWith("z");
            boolean isZ2 = n2.startsWith("z");

            if (isX1 && isX2) {
                return compareNumericSuffix(n1, n2);
            }
            if (isZ1 && isZ2) {
                return compareNumericSuffix(n1, n2);
            }

            if (isX1 && !isX2) return -1;
            if (isX2 && !isX1) return 1;

            if (isZ1 && !isZ2) return -1;
            if (isZ2 && !isZ1) return 1;

            return n1.compareTo(n2);
        });

        variableData.addAll(rows);

    }


    /**
     * Update execution results
     */
    public void updateResults(long result, int cycles) {
        if (resultLabel != null) {
            if (result != -1)
            {  resultLabel.setText("Result: y = " + result);
                setFinishRunningState();}
        }
        if (cyclesLabel != null) {
            cyclesLabel.setText("Cycles: " + cycles);
        }

        isExecuted = true;
    }

    /**
     * Clear results display
     */
    private void clearResults() {
        variableData.clear();
        isExecuted = false;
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
     * Set Running State
     */
    private void setRunningState(boolean running) {
        this.isRunning = running;
        updateUIState();

        if (statusLabel != null && running) {
            statusLabel.setText("Executing...");
        }
    }

    /**
     * Set Debugging State
     */
    private void setDebuggingState(boolean debugging) {
        this.isDebugging = debugging;
        updateUIState();

        if (statusLabel != null && debugging) {
            statusLabel.setText("Debugging...");
        }
    }

    public void setSelector(boolean mainSelector) {
        if(statusLabel != null) {
            if(mainSelector) {
                statusLabel.setText("⚠️Not Supported");
                setDisable();
                statusLabel.setStyle(
                        "-fx-font-weight: bold;" +
                                "-fx-text-fill: #b71c1c;" +
                                "-fx-background-color: #ffebee;" +
                                "-fx-border-color: #b71c1c;" +
                                "-fx-border-radius: 6;" +
                                "-fx-background-radius: 6;" +
                                "-fx-padding: 6 10;"
                );}
            else{
                statusLabel.setStyle("");
                setReadyState();
            }}
    }

    private void setReadyState() {
        if(statusLabel != null) {
            statusLabel.setText("Ready to execute/debug");
        }
    }

    private void setFinishRunningState() {
        if(statusLabel != null) {
            statusLabel.setText("Finish running...");
        }
    }

    /**
     * Update UI state based on Current State
     */
    private void updateUIState() {
        // Enable/disable buttons based on state
        if (startExecution != null) {
            startExecution.setDisable(!programLoaded || isRunning || isDebugging || isExecuted);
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
        if(newRun!=null){
            newRun.setDisable(!isExecuted);
        }

    }

    // ==================== PUBLIC INTERFACE ====================

    /**
     * Set callback for execution action
     */
    public void setOnExecution(BiConsumer<List<Long>, Integer> action) {
        this.onExecutionAction = action;
    }

    public void setStepOver(Runnable action) {
        this.onStepOverAction = action;
    }

    public void setOnResume(Runnable action) {
        this.onResumeAction = action;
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

    public void setOnNewRun(Runnable action) {
        this.onNewRunAction = action;}

    // ==================== UTILITY METHODS ====================

    /**
     * Show Simple Alert Dialog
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

        public Long getValue() { return value; }
    }

    private int compareNumericSuffix(String s1, String s2) {
        try {
            int i1 = Integer.parseInt(s1.substring(1));
            int i2 = Integer.parseInt(s2.substring(1));
            return Integer.compare(i1, i2);
        } catch (NumberFormatException e) {
            return s1.compareTo(s2);
        }
    }

    public ObservableList<VariableRow> getVariableData() {
        return variableData;
    }

}