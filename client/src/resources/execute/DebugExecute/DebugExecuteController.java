package resources.execute.DebugExecute;

import all.logic.program.Program_DTO;
import all.logic.variable.Variable;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.ProgramDTO;
import http.HttpClientUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import resources.execute.ExecuteScreenController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Debug/Execution Controller - Task 3
 * Handles program execution and step-by-step debugging
 * Tracks credits spent per instruction
 *
 * ✅ NEW: Input variable display and collection system
 */
public class DebugExecuteController {

    // ==================== FXML CONTROLS ====================

    @FXML private Button startExecution;
    @FXML private Button startDebug;
    @FXML private Button stopExecution;
    @FXML private Button resumeExecution;
    @FXML private Button stepOver;
    @FXML private Button newRun;

    @FXML private VBox inputsContainer;
    @FXML private TableView<VariableState> variablesTable;
    @FXML private TableColumn<VariableState, String> variableNameColumn;
    @FXML private TableColumn<VariableState, Integer> variableValueColumn;
    private final List<TextField> inputFields = new ArrayList<>();
    private final ObservableList<VariableState> variableData = FXCollections.observableArrayList();


    @FXML private Label cyclesLabel;
    @FXML private Label resultLabel;
    @FXML private Label creditsSpentLabel;
    @FXML private Label statusLabel;
    @FXML private Label statusIcon;

    // ==================== DATA ====================

    private String currentUsername;
    private ProgramDTO currentProgram;
    private Program_DTO program;
    private Integer currentCredits = 0;
    private ExecuteScreenController parentController;

    private boolean isExecuting = false;
    private boolean isDebugging = false;
    private long totalCycles = 0;
    private long executionResult = 0;
    private int creditsSpent = 0;

    // 🆕 Input management
    private Map<String, TextField> inputFieldsMap = new HashMap<>();
    private List<String> programInputVariables = new ArrayList<>();

    private final Gson gson = new Gson();
    private final ObservableList<VariableState> variables = FXCollections.observableArrayList();

    private static final String EXECUTE_URL = "/api/execute";
    private static final String STEP_URL = "/api/execute/step";

    // ==================== INITIALIZATION ====================

    public void initialize() {
        setupTableColumns();
        setupEventHandlers();
        updateStatusDisplay("READY", "🔴");
        System.out.println("✓ DebugExecuteController initialized");
    }

    private void setupTableColumns() {
        variableNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        variableValueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        variablesTable.setItems(variables);
    }

    private void setupEventHandlers() {
        startExecution.setOnAction(e -> onExecute());
        startDebug.setOnAction(e -> onDebug());
        stopExecution.setOnAction(e -> onStop());
        resumeExecution.setOnAction(e -> onResume());
        stepOver.setOnAction(e -> onStepOver());
        newRun.setOnAction(e -> onNewRun());
    }

    // ==================== PUBLIC SETTERS (from Dashboard/ExecuteScreenController) ====================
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
    public void setParentController(ExecuteScreenController parent) {
        this.parentController = parent;
    }

    public void setUsername(String username) {
        this.currentUsername = username;
        System.out.println("✓ DebugExecuteController: Username set to: " + username);
    }
   /* public void setProgram(Program_DTO program) {
        this.program = program;
        programInputVariables.clear();
        programInputVariables.addAll(program.getInputVariables());
        setupInputVariablesUI();
    }
*/
    public void setProgram(ProgramDTO program, Program_DTO programInput) {
        if (program == null) {
            System.err.println("ERROR: Program is NULL in DebugExecuteController!");
            return;
        }

        this.currentProgram = program;
        this.program = programInput;
        System.out.println("✓ DebugExecuteController: Program set to: " + program.getProgramName());

        // 🆕 Setup input variables UI
        setupInputVariablesUI();
    }

    public void setCredits(Integer credits) {
        this.currentCredits = credits != null ? credits : 0;
        System.out.println("✓ DebugExecuteController: Credits set to: " + currentCredits);
    }

    // ==================== 🆕 INPUT VARIABLES MANAGEMENT ====================

    /**
     * Setup the UI for input variables - create TextFields dynamically
     */
    private void setupInputVariablesUI() {
        if (currentProgram == null || program.getInputVariables() == null) {
            System.err.println("ERROR: Cannot setup inputs - program or inputVariables is NULL");
            return;
        }

        // Clear previous inputs
        inputFieldsMap.clear();
        programInputVariables.clear();
        if (inputsContainer != null) {
            inputsContainer.getChildren().clear();
        }

        programInputVariables.addAll(program.getInputVariables());
        System.out.println("✓ Input variables: " + programInputVariables);

        if (inputsContainer == null) {
            System.err.println("ERROR: inputsContainer is NULL");
            return;
        }

        // Create UI for each input variable
        for (String varName : programInputVariables) {
            // Create a HBox for each input: [Label: x1] [TextField with value]
            HBox inputRow = createInputRow(varName);
            inputsContainer.getChildren().add(inputRow);
        }

        System.out.println("✓ Input UI created for " + programInputVariables.size() + " variables");
    }

    /**
     * Create a single input row: Label + TextField
     */
    private HBox createInputRow(String variableName) {
        HBox row = new HBox();
        row.setSpacing(8);
        row.setPadding(new Insets(5, 8, 5, 8));
        row.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 3; -fx-background-color: #f9f9f9;");

        // Label with variable name
        Label label = new Label(variableName + ":");
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");
        label.setPrefWidth(60);

        // TextField for input value
        TextField textField = new TextField();
        textField.setPromptText("Enter value");
        textField.setText("0");
        textField.setStyle("-fx-font-size: 12;");
        HBox.setHgrow(textField, Priority.ALWAYS);

        // Store the TextField for later retrieval
        inputFieldsMap.put(variableName, textField);

        row.getChildren().addAll(label, textField);
        return row;
    }

    /**
     * Collect all input values from TextFields
     * Returns List<Long> matching the order of programInputVariables
     *
     * @return List of input values, or null if validation fails
     */
    public List<Long> collectInputs() {
        List<Long> inputs = new ArrayList<>();
        System.out.println("DDDDDDDDDDDDDDDDdd");
        for (String varName : programInputVariables) {
            System.out.println("DDDDDDDDDDDDDDDDdd");
            TextField field = inputFieldsMap.get(varName);

            if (field == null) {
                System.err.println("ERROR: TextField for " + varName + " not found!");
                return null;
            }

            String value = field.getText().trim();

            // Validate input
            if (value.isEmpty()) {
                return null;
            }

            try {
                long parsedValue = Long.parseLong(value);
                inputs.add(parsedValue);
                System.out.println("✓ Collected: " + varName + " = " + parsedValue);
            } catch (NumberFormatException e) {
                showAlert("Input Validation", "❌ Invalid number for " + varName + ": " + value);
                return null;
            }
        }

        System.out.println("✓ All inputs collected successfully: " + inputs);
        return inputs;
    }

    /**
     * Set input values programmatically (used for re-running from history)
     */

    public void fillInputs(List<String> inputs) {
        int index = 0;
        for (String varName : programInputVariables) {
            if (index < inputs.size()) {
                TextField field = inputFieldsMap.get(varName);
                if (field != null) {
                    field.setText(inputs.get(index));
                }
            }
            index++;
        }
    }

    // ==================== EXECUTION METHODS ====================

    private void onExecute() {
        if (currentProgram == null || isExecuting) {
            return;
        }

        if (!validateExecution()) {
            return;
        }

        // Collect inputs first
        List<Long> inputs = collectInputs();
        if (inputs == null) {
            return;  // Validation failed
        }

        int architecture = parentController != null ?
                parentController.getSelectedArchitecture() : 1;

        if (!confirmExecution(architecture, false)) {
            return;
        }

        isExecuting = true;
        isDebugging = false;
        updateStatusDisplay("RUNNING...", "⏳");
        disableButtons(true);

        new Thread(() -> executeProgram(inputs, architecture, false)).start();
    }

    private void onDebug() {
        if (currentProgram == null || isDebugging) {
            return;
        }

        if (!validateExecution()) {
            return;
        }

        // Collect inputs first
        List<Long> inputs = collectInputs();
        if (inputs == null) {
            return;  // Validation failed
        }

        int architecture = parentController != null ?
                parentController.getSelectedArchitecture() : 1;

        if (!confirmExecution(architecture, true)) {
            return;
        }

        isDebugging = true;
        isExecuting = true;
        totalCycles = 0;
        creditsSpent = 0;
        variables.clear();

        updateStatusDisplay("DEBUG MODE", "🐛");
        disableButtons(true);
        stepOver.setDisable(false);
        resumeExecution.setDisable(false);
        stopExecution.setDisable(false);

        new Thread(() -> executeProgram(inputs, architecture, true)).start();
    }

    /**
     * Execute program (regular or debug mode)
     */
    private void executeProgram(List<Long> inputs, int architecture, boolean debug) {
        try {
            JsonObject request = new JsonObject();
            request.addProperty("username", currentUsername);
            request.addProperty("programName", currentProgram.getProgramName());
            request.addProperty("architecture", architecture);
            request.addProperty("debug", debug);

            // Add inputs as array
            com.google.gson.JsonArray inputsArray = new com.google.gson.JsonArray();
            for (Long input : inputs) {
                inputsArray.add(input);
            }
            request.add("inputs", inputsArray);

            System.out.println("Executing: " + request.toString());

            Map<String, Object> requestMap = new HashMap<>();
            requestMap.put("username", currentUsername);
            requestMap.put("programName", currentProgram.getProgramName());
            requestMap.put("architecture", architecture);
            requestMap.put("debug", debug);
            requestMap.put("inputs", inputs);

            String response = HttpClientUtil.sendPost(EXECUTE_URL, requestMap);
            JsonObject result = gson.fromJson(response, JsonObject.class);

            Platform.runLater(() -> handleExecutionResult(result));

        } catch (Exception e) {
            Platform.runLater(() -> {
                showAlert("Error", "Execution error: " + e.getMessage());
                updateStatusDisplay("ERROR", "❌");
                isExecuting = false;
                disableButtons(false);
            });
            e.printStackTrace();
        }
    }
    public void updateVariables(Map<Variable, Long> variables) {
        variableData.clear();
        List<VariableState> rows = new ArrayList<>(variables.size());
        VariableState yRow = null;
        for (Map.Entry<Variable, Long> e : variables.entrySet()) {
            VariableState row = new VariableState(e.getKey().getRepresentation(), e.getValue());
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

    private void handleExecutionResult(JsonObject result) {
        try {
            if (result.has("success") && result.get("success").getAsBoolean()) {
                // ✅ Success
                // ✅ תיקון: שדות שונים מה-Server!
                totalCycles = result.get("cycleCount").getAsLong();      // ✅ NOT "cycles"!
                executionResult = result.get("result").getAsLong();      // ✓
                creditsSpent = result.get("creditsSpent").getAsInt();    // ✓
                int remainingCredits = result.get("creditsRemaining").getAsInt();

                // ✅ עדכן את המשתנה הגלובלי
                currentCredits = remainingCredits;

                // Update UI
                updateCycles(totalCycles);
                updateResult(executionResult);
                updateCreditsSpent(creditsSpent);
                updateStatusDisplay("COMPLETED", "✅");

                // Update parent credits
                if (parentController != null) {
                    parentController.setAvailableCredits(currentCredits);
                }

                // ✅ עדכן את המשתנים בטבלה!
                if (result.has("variableStates")) {
                    JsonObject varStates = result.get("variableStates").getAsJsonObject();
                    System.out.println("✅ Variable states received: " + varStates);
                    updateVariablesFromJson(varStates);  // ← זה החלק החשוב!
                }

                isExecuting = false;
                disableButtons(false);

            } else {
                // ❌ Error
                String error = result.has("message") ?
                        result.get("message").getAsString() : "Unknown error";
                showAlert("Execution Failed", error);
                updateStatusDisplay("FAILED", "❌");
                isExecuting = false;
                disableButtons(false);
            }
        } catch (NullPointerException e) {
            System.err.println("❌ NullPointerException in handleExecutionResult!");
            System.err.println("Result JSON: " + result.toString());
            showAlert("Error", "Missing required field in response: " + e.getMessage());
            updateStatusDisplay("ERROR", "❌");
            isExecuting = false;
            disableButtons(false);
        } catch (Exception e) {
            System.err.println("❌ Exception in handleExecutionResult: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Error processing response: " + e.getMessage());
            updateStatusDisplay("ERROR", "❌");
            isExecuting = false;
            disableButtons(false);
        }
    }

    /**
     * Step Over - execute ONE instruction (debug mode)
     */
    private void onStepOver() {
        if (!isDebugging) {
            return;
        }

        new Thread(() -> {
            try {
                JsonObject request = new JsonObject();
                request.addProperty("username", currentUsername);
                request.addProperty("programName", currentProgram.getProgramName());
                request.addProperty("step", true);

                String response = HttpClientUtil.sendPost(STEP_URL, request.toString());
                JsonObject result = gson.fromJson(response, JsonObject.class);

                Platform.runLater(() -> handleStepResult(result));

            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert("Error", "Step error: " + e.getMessage());
                });
                e.printStackTrace();
            }
        }).start();
    }

    private void handleStepResult(JsonObject result) {
        if (result.has("success") && result.get("success").getAsBoolean()) {
            // Update variables
            if (result.has("variables")) {
                updateVariablesFromJson(result.get("variables").getAsJsonObject());
            }

            // Update cycles & credits
            long stepCycles = result.get("cycles").getAsLong();
            int stepCredits = result.get("creditSpent").getAsInt();

            totalCycles += stepCycles;
            creditsSpent += stepCredits;
            currentCredits -= stepCredits;

            updateCycles(totalCycles);
            updateCreditsSpent(creditsSpent);

            // Update parent
            if (parentController != null) {
                parentController.setAvailableCredits(currentCredits);
            }

            // Check if finished
            if (result.get("finished").getAsBoolean()) {
                executionResult = result.get("result").getAsLong();
                updateResult(executionResult);
                updateStatusDisplay("DEBUG FINISHED", "✅");
                isDebugging = false;
                disableButtons(false);
            }
        }
    }

    private void onResume() {
        if (!isDebugging) {
            return;
        }
        // Resume from debug → execute remaining instructions
        int architecture = parentController != null ?
                parentController.getSelectedArchitecture() : 1;

        List<Long> inputs = collectInputs();
        if (inputs != null) {
            new Thread(() -> executeProgram(inputs, architecture, false)).start();
        }
    }

    private void onStop() {
        isExecuting = false;
        isDebugging = false;
        updateStatusDisplay("STOPPED", "⏹");
        disableButtons(false);
    }

    private void onNewRun() {
        totalCycles = 0;
        creditsSpent = 0;
        executionResult = 0;
        variables.clear();
        inputFields.clear();
     //   resumeExecution.setDisable(true);
        stopExecution.setDisable(true);
        updateCycles(0);
        updateResult(0);
        updateCreditsSpent(0);
        updateStatusDisplay("READY", "🔴");
        disableButtons(false);
    }

    // ==================== VALIDATION & CONFIRMATION ====================

    private boolean validateExecution() {
        if (parentController == null) {
            showAlert("Error", "Parent controller not set");
            return false;
        }
        return parentController.validateCreditsForExecution();
    }

    private boolean confirmExecution(int architecture, boolean debug) {
        String archStr = toRoman(architecture);
        String mode = debug ? "Debug" : "Execute";

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm " + mode);
        confirmDialog.setHeaderText(mode + " Program?");
        confirmDialog.setContentText(
                "Program: " + currentProgram.getProgramName() + "\n" +
                        "Architecture: " + archStr + "\n" +
                        "Available Credits: " + currentCredits + "\n\n" +
                        "Continue?"
        );

        return confirmDialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    // ==================== UI UPDATE METHODS ====================

    private void updateVariablesFromJson(JsonObject varsJson) {
        variables.clear();

        // צור את הרשימה
        List<VariableState> rows = new ArrayList<>();
        for (String varName : varsJson.keySet()) {
            try {
                // varsJson מחזיר String values, אז נצטרך להמיר
                String valueStr = varsJson.get(varName).getAsString();
                long value = Long.parseLong(valueStr);
                rows.add(new VariableState(varName, value));
                System.out.println("✅ Added to table: " + varName + " = " + value);
            } catch (Exception e) {
                System.err.println("❌ Error parsing variable: " + varName + " - " + e.getMessage());
            }
        }

        // סדר לפי שם משתנה (y קודם, אחרי זה x, אחרי זה z)
        rows.sort((a, b) -> {
            String n1 = a.getName().toLowerCase();
            String n2 = b.getName().toLowerCase();

            // y comes first
            if (n1.equals("y") && !n2.equals("y")) return -1;
            if (n2.equals("y") && !n1.equals("y")) return 1;

            // x variables
            if (n1.startsWith("x") && n2.startsWith("x")) {
                return compareNumericSuffix(n1, n2);
            }

            // z variables
            if (n1.startsWith("z") && n2.startsWith("z")) {
                return compareNumericSuffix(n1, n2);
            }

            // x before z
            if (n1.startsWith("x") && !n2.startsWith("x")) return -1;
            if (n2.startsWith("x") && !n1.startsWith("x")) return 1;

            return n1.compareTo(n2);
        });

        // הוסף הכל ל-ObservableList
        variables.addAll(rows);
        variablesTable.refresh();

        System.out.println("✅ Variables table refreshed with " + rows.size() + " items");
    }

    public void updateCycles(long cycles) {
        if (cyclesLabel != null) {
            cyclesLabel.setText(String.valueOf(cycles));
        }
    }

    public void updateResult(long result) {
        if (resultLabel != null) {
            resultLabel.setText(String.valueOf(result));
        }
    }

    public void updateCreditsSpent(int spent) {
        if (creditsSpentLabel != null) {
            creditsSpentLabel.setText(String.valueOf(spent));
        }
    }

    private void updateStatusDisplay(String status, String icon) {
        if (statusLabel != null) {
            statusLabel.setText(status);
        }
        if (statusIcon != null) {
            statusIcon.setText(icon);
        }
    }

    private void disableButtons(boolean disable) {
        startExecution.setDisable(disable);
        startDebug.setDisable(disable);
        newRun.setDisable(disable);
        stepOver.setDisable(true);
        resumeExecution.setDisable(true);
        stopExecution.setDisable(disable);
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private String toRoman(int num) {
        return switch (num) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            default -> String.valueOf(num);
        };
    }

    // ==================== GETTERS ====================

    /**
     * Get the current input values from the fields
     * Used by parent controller for various purposes
     */
    public List<Long> getCurrentInputValues() {
        return collectInputs();
    }

    /**
     * Get the list of input variable names
     */
    public List<String> getProgramInputVariables() {
        return new ArrayList<>(programInputVariables);
    }

    // ==================== INNER CLASSES ====================

    /**
     * Data model for variable state display in TableView
     */
    public static class VariableState {
        private String name;
        private Long value;

        public VariableState(String name, Long value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Long getValue() {
            return value;
        }

        public void setValue(Long value) {
            this.value = value;
        }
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

}