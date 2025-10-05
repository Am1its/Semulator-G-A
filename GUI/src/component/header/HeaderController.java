package component.header;

import all.logic.Engine;
import all.logic.program.Function;
import all.logic.variable.Variable;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.concurrent.Task;
import javafx.application.Platform;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javafx.stage.Stage;
import javafx.scene.Scene;
import utils.AnimationManager;
import utils.ThemeManager;

/**
 * Controller for Header component
 * Manages file loading, program expansion/collapse, and highlighting controls
 */
public class HeaderController {

    // ==================== FXML COMPONENTS ====================
    @FXML
    private Button loadFile;

    @FXML
    private ComboBox<String> selector;

    @FXML
    private ComboBox<Integer> expand;

    @FXML
    private ComboBox<Integer> collapse;

    @FXML
    private ComboBox<String> highlight;

    @FXML
    private Label currDegree;

    @FXML
    private TextField currFile;

    @FXML
    private ComboBox<String> themeSelector;

    @FXML
    private CheckBox animationsToggle;

    // Progress Dialog for file loading
    private Dialog<Void> progressDialog;
    private ProgressBar progressBar;
    private Label progressLabel;

    private ThemeManager themeManager;

    // ==================== CALLBACK HANDLERS ====================
    private Consumer<String> onLoadFileAction;
    private Consumer<Integer> onExpandAction;
    private Consumer<Integer> onCollapseAction;
    private Consumer<String> onHighlightAction;
    private Consumer<String> onSelector;

    // ==================== STATE VARIABLES ====================
    private boolean programLoaded = false;
    private int maxDegree = 0;
    private int currentDegree = 0;
    private String currentSelectedHighlight = null;

    // Placeholders for default values
    private static final String DEFAULT_SELECTOR = "Program Selector";
    private static final String DEFAULT_HIGHLIGHT = "Highlight";

    // ==================== INITIALIZATION ====================
    @FXML
    public void initialize() throws Exception {
        initializeManagers();
        setupControls();
        setupEventHandlers();
        setupProgressDialog();
        updateUIState();
    }

    /**
     * Initialize theme and animation managers
     */
    private void initializeManagers() {
        themeManager = ThemeManager.getInstance();
    }

    /**
     * Setup progress dialog for file loading
     */
    private void setupProgressDialog() {
        progressDialog = new Dialog<>();
        progressDialog.setTitle("Loading File");
        progressDialog.setHeaderText("Loading S-Program XML File...");

        // Create progress components
        progressBar = new ProgressBar();
        progressBar.setPrefWidth(300);
        progressLabel = new Label("Initializing...");

        // Create dialog content
        VBox content = new VBox(10);
        content.getChildren().addAll(progressLabel, progressBar);
        content.setStyle("-fx-padding: 20; -fx-alignment: center;");

        progressDialog.getDialogPane().setContent(content);
        progressDialog.getDialogPane().getButtonTypes().add(ButtonType.CANCEL);

        // Hide dialog by default
        progressDialog.setResizable(false);
    }

    /**
     * Setup initial control states and properties
     */
    private void setupControls() {
        // Add initial items for expand/collapse
        expand.getItems().addAll(0, 1, 2, 3, 4);
        collapse.getItems().addAll(0, 1, 2, 3);

        // Setup selector with placeholder - START WITH EMPTY STATE
        selector.getItems().clear();

        // Setup theme selector
        setupThemeSelector();

        // Setup animations toggle
        setupAnimationsToggle();

        // Setup file path field
        currFile.setEditable(false);
        currFile.setPromptText("Currently Loaded File path");

        // Initialize degree display
        currDegree.setText("0/0");

        // Setup highlight with placeholder - START WITH EMPTY STATE
        highlight.getItems().clear();
    }

    /**
     * Setup event handlers for all controls
     */
    private void setupEventHandlers() {
        // Load File button action with Task and ProgressBar
        loadFile.setOnAction(event -> {
            AnimationManager.animateFileLoading(loadFile);
            handleLoadFileWithProgress();
        });

        // Theme selector handler
        themeSelector.setOnAction(event -> {
            String selectedTheme = themeSelector.getValue();
            if (selectedTheme != null) {
                themeManager.applyTheme(selectedTheme);
                System.out.println("Theme changed to: " + selectedTheme);
            }
        });

        // Expand selection handler
        expand.setOnAction(event -> {
            Integer selectedDegree = expand.getValue();
            if (selectedDegree != null && onExpandAction != null) {
                onExpandAction.accept(selectedDegree);
            }
        });

        // Collapse action handler
        collapse.setOnAction(event -> {
            Integer selectedDegree = collapse.getValue();
            if (selectedDegree != null && onCollapseAction != null) {
                onCollapseAction.accept(selectedDegree);
            }
        });

        // FIXED Program selector handler - handle default selection
        selector.setOnAction(event -> {
            String selectedFile = selector.getValue();
            if (selectedFile != null && !DEFAULT_SELECTOR.equals(selectedFile) && onSelector != null) {
                onSelector.accept(selectedFile);
            } else if (DEFAULT_SELECTOR.equals(selectedFile)) {
                // User selected "Program Selector" - show default full program
                if (onSelector != null) {
                    onSelector.accept(null); // Pass null to indicate "show all"
                }
            }
        });

        // FIXED Highlight selection handler - handle default selection
        highlight.setOnAction(event -> {
            String selectedOption = highlight.getValue();
            if (selectedOption != null && !DEFAULT_HIGHLIGHT.equals(selectedOption) && onHighlightAction != null) {
                onHighlightAction.accept(selectedOption);
            } else if (DEFAULT_HIGHLIGHT.equals(selectedOption)) {
                // User selected "Highlight" - clear all highlighting
                if (onHighlightAction != null) {
                    onHighlightAction.accept(null); // Pass null to clear highlighting
                }
            }
        });
    }

    /**
     * Handle Load File button click with Task and ProgressBar
     */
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
                loadFileWithTask(selectedFile.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Error opening file chooser: " + e.getMessage());
            showAlert("Error", "Failed to open file chooser: " + e.getMessage());
        }
    }

    /**
     * Load file using JavaFX Task with progress indication
     */
    private void loadFileWithTask(String filePath) {
        // Create the task for file loading
        Task<Boolean> loadTask = new Task<Boolean>() {
            @Override
            protected Boolean call() throws Exception {
                // Update progress and message
                Platform.runLater(() -> {
                    progressLabel.setText("Reading file: " + new File(filePath).getName());
                    progressBar.setProgress(0.2);
                });

                // Simulate some loading time and add validation
                Thread.sleep(500);

                // Validate file existence and readability
                File file = new File(filePath);
                if (!file.exists()) {
                    throw new Exception("File does not exist: " + filePath);
                }
                if (!file.canRead()) {
                    throw new Exception("Cannot read file: " + filePath);
                }
                if (!file.getName().toLowerCase().endsWith(".xml")) {
                    throw new Exception("File must be an XML file: " + file.getName());
                }

                Platform.runLater(() -> {
                    progressLabel.setText("Parsing XML content...");
                    progressBar.setProgress(0.4);
                });

                Thread.sleep(300);

                Platform.runLater(() -> {
                    progressLabel.setText("Validating program structure...");
                    progressBar.setProgress(0.6);
                });

                Thread.sleep(400);

                Platform.runLater(() -> {
                    progressLabel.setText("Checking function references...");
                    progressBar.setProgress(0.8);
                });

                Thread.sleep(300);

                Platform.runLater(() -> {
                    progressLabel.setText("Finalizing load...");
                    progressBar.setProgress(0.95);
                });

                Thread.sleep(200);


                // Actually load the file - זה המקום שבו תיתפס השגיאה
                Engine tempEngine = new Engine(); // יצירת Engine זמני לבדיקה
                try {
                    tempEngine.programLoad(filePath); // זה עכשיו יכשל עם הודעה ברורה

                    // אם הגענו לכאן - הקובץ תקין, אפשר לטעון באמת
                    if (onLoadFileAction != null) {
                        Platform.runLater(() -> onLoadFileAction.accept(filePath));
                    }
                } catch (Exception e) {
                    // השגיאה מ-Engine תכלול הודעה מפורטת
                    throw e;
                }

                Platform.runLater(() -> {
                    progressLabel.setText("Load complete!");
                    progressBar.setProgress(1.0);
                });

                Thread.sleep(300);

                return true;
            }
        };

        // Handle task completion
        loadTask.setOnSucceeded(e -> {
            Platform.runLater(() -> {
                progressDialog.hide();
                System.out.println("File loaded successfully: " + filePath);
            });
        });

        // Handle task failure - עכשיו יכלול את השגיאות החדשות
        loadTask.setOnFailed(e -> {
            Platform.runLater(() -> {
                progressDialog.hide();
                Throwable exception = loadTask.getException();
                String errorMessage = exception != null ? exception.getMessage() : "Unknown error occurred";
                System.err.println("Failed to load file: " + errorMessage);
                showAlert("Load Error", "Failed to load file:\n" + errorMessage);
            });
        });

        // Handle task cancellation
        loadTask.setOnCancelled(e -> {
            Platform.runLater(() -> {
                progressDialog.hide();
                System.out.println("File loading cancelled by user");
                showAlert("Cancelled", "File loading was cancelled");
            });
        });

        // Set up cancel button
        progressDialog.setOnCloseRequest(e -> {
            loadTask.cancel();
        });

        // Reset progress and show dialog
        progressBar.setProgress(0.0);
        progressLabel.setText("Starting file load...");
        progressDialog.show();

        // Start the task in background thread
        Thread loadThread = new Thread(loadTask);
        loadThread.setDaemon(true);
        loadThread.start();
    }

    /**
     * Setup theme selector with available themes
     */
    private void setupThemeSelector() {
        if (themeSelector != null) {
            themeSelector.getItems().clear();
            for (String theme : themeManager.getAvailableThemes()) {
                themeSelector.getItems().add(theme);
            }
            themeSelector.setValue(themeManager.getCurrentTheme());
        }
    }

    /**
     * Setup animations toggle checkbox
     */
    private void setupAnimationsToggle() {
        if (animationsToggle != null) {
            animationsToggle.setSelected(AnimationManager.areAnimationsEnabled());
            animationsToggle.setOnAction(event -> {
                boolean enabled = animationsToggle.isSelected();
                AnimationManager.setAnimationsEnabled(enabled);
                System.out.println("Animations " + (enabled ? "enabled" : "disabled"));
            });
        }
    }

    // ==================== PUBLIC INTERFACE ====================

    /**
     * Update display when program is successfully loaded
     */
    public void setProgramLoaded(String programName, String filePath, int maxDegree) {
        this.programLoaded = true;
        this.maxDegree = maxDegree;
        this.currentDegree = 0;

        // Update file path display
        currFile.setText(filePath);
        currFile.setTooltip(new Tooltip("Program: " + programName + "\nFile: " + filePath));

        // Update expand combo box with max degree range
        expand.getItems().clear();
        for (int i = 0; i <= maxDegree; i++) {
            expand.getItems().add(i);
        }

        // Clear collapse items (no current degree yet)
        collapse.getItems().clear();
        updateUIState();
    }

    /**
     * Set current degree display without affecting other UI elements
     */
    public void setCurrentDegree(int degree) {
        this.currentDegree = degree;
        // Update collapse items only
        collapse.getItems().clear();
        for (int i = 0; i < currentDegree; i++) {
            collapse.getItems().add(i);
        }

        // Update degree display only
        currDegree.setText(currentDegree + "/" + maxDegree);
    }

    /**
     * FIXED: Update highlight ComboBox with labels and variables, with proper default
     */
    public void setHighlight(List<String> usedLabels, Set<String> usedVariables) {
        // שמירת הבחירה הנוכחית (אם תרצה להשתמש בה אח"כ)
        currentSelectedHighlight = highlight.getValue();

        // להכין רשימות עבודה בטוחות
        List<String> labels = new ArrayList<>();
        if (usedLabels != null) labels.addAll(usedLabels);
        labels.sort(Comparator.comparingInt(this::parseLabelNum)); // L1,L2,...

        List<String> vars = new ArrayList<>();
        if (usedVariables != null) vars.addAll(usedVariables);

        // חלוקה לקבוצות: y, x*, z*
        List<String> yVars = new ArrayList<>();
        List<String> xVars = new ArrayList<>();
        List<String> zVars = new ArrayList<>();
        for (String v : vars) {
            if (v == null || v.isBlank()) continue;
            char c = Character.toLowerCase(v.charAt(0));
            if (c == 'y') {
                // y יחיד
                yVars.add("y");
            } else if (c == 'x') {
                xVars.add(v);
            } else if (c == 'z') {
                zVars.add(v);
            }
        }

        // מיון מספרי בתוך כל קבוצה
        Comparator<String> byIndex = Comparator.comparingInt(this::parseVarIndex);
        xVars.sort(byIndex);
        zVars.sort(byIndex);
        // y לא צריך מיון

        // בנייה מחדש של הרשימה בקומבו
        highlight.getItems().clear();
        highlight.getItems().add(DEFAULT_HIGHLIGHT);

        // קודם Labels
        for (String label : labels) {
            if (label != null && !label.trim().isEmpty()) {
                highlight.getItems().add("Label: " + label);
            }
        }
        // אחר כך y
        for (String y : yVars) {
            highlight.getItems().add("Var: " + y);
        }
        // אחר כך x*
        for (String x : xVars) {
            highlight.getItems().add("Var: " + x);
        }
        // ולבסוף z*
        for (String z : zVars) {
            highlight.getItems().add("Var: " + z);
        }

        // ברירת מחדל – ללא הדגשה
        highlight.setValue(DEFAULT_HIGHLIGHT);

        System.out.println("Updated highlight ComboBox: " +
                (usedLabels == null ? 0 : usedLabels.size()) + " labels, " +
                (usedVariables == null ? 0 : usedVariables.size()) + " variables");
    }

// ===== עזרות =====

    // מחלץ את המספר מתוך "L12" → 12; אם אין/שגוי מחזיר MAX_VALUE כדי שיילך לסוף
    private int parseLabelNum(String l) {
        if (l == null) return Integer.MAX_VALUE;
        String s = l.trim();
        if (s.length() >= 2 && (s.charAt(0) == 'L' || s.charAt(0) == 'l')) {
            try {
                return Integer.parseInt(s.substring(1));
            } catch (NumberFormatException ignore) {
            }
        }
        return Integer.MAX_VALUE;
    }

    // מחלץ את האינדקס מתוך משתנה "x10"/"z3"; y → 0 כדי ש־y יבוא ראשון בקבוצתו (אבל אנחנו ממקמים אותו ידנית ממילא)
    private int parseVarIndex(String v) {
        if (v == null) return Integer.MAX_VALUE;
        String s = v.trim();
        if (s.length() == 1 && (s.equalsIgnoreCase("y"))) return 0;
        if (s.length() >= 2) {
            try {
                return Integer.parseInt(s.substring(1));
            } catch (NumberFormatException ignore) {
            }
        }
        return Integer.MAX_VALUE;
    }


    /**
     * FIXED: Update selector ComboBox with functions, with proper default
     */
    public void setSelector(String name, List<Function> functions) {
        selector.getItems().clear();
        selector.getItems().add(DEFAULT_SELECTOR); // Add default first

        if (!functions.isEmpty()) {
            for (Function f : functions) {
                selector.getItems().add(f.getName());
            }
        }

        // Set to default (show all program) initially
        selector.setValue(DEFAULT_SELECTOR);
    }

    /**
     * Set program loaded state (for clearing/resetting)
     */
    public void setProgramLoadedState(boolean loaded) {
        this.programLoaded = loaded;
        if (!loaded) {
            maxDegree = 0;
            currentDegree = 0;
            currFile.clear();
            // Clear ComboBoxes to empty state
            selector.getItems().clear();
            highlight.getItems().clear();
        }
        updateUIState();
    }

    /**
     * Update UI state based on program loaded status
     */
    private void updateUIState() {
        // Enable/disable controls based on program loaded state
        expand.setDisable(!programLoaded);
        collapse.setDisable(!programLoaded);
        selector.setDisable(!programLoaded);
        highlight.setDisable(!programLoaded);

        // Update degree display
        currDegree.setText(currentDegree + "/" + maxDegree);
    }

    // ==================== CALLBACK SETTERS ====================

    public void setOnLoadFile(Consumer<String> action) {
        this.onLoadFileAction = action;
    }

    public void setOnExpand(Consumer<Integer> action) {
        this.onExpandAction = action;
    }

    public void setOnCollapse(Consumer<Integer> action) {
        this.onCollapseAction = action;
    }

    public void setOnHighlight(Consumer<String> action) {
        this.onHighlightAction = action;
    }

    public void setOnSelector(Consumer<String> action) {
        this.onSelector = action;
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Show simple alert dialog
     */
    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    // ==================== GETTERS ====================

    public Button getLoadFileButton() {
        return loadFile;
    }

    public boolean isProgramLoaded() {
        return programLoaded;
    }

    public int getCurrentDegree() {
        return currentDegree;
    }

    public int getMaxDegree() {
        return maxDegree;
    }

    public void clearSelector() {
        selector.getItems().clear();
    }

    public void clearExpand() {
        expand.setValue(null);
    }

    // ==================== THEME MANAGEMENT ====================

    public void setScene(Scene scene) {
        themeManager.setScene(scene);
    }

    public void applyTheme(String themeName) {
        themeManager.applyTheme(themeName);
        themeSelector.setValue(themeName);
    }

    public void setAnimationsEnabled(boolean enabled) {
        AnimationManager.setAnimationsEnabled(enabled);
        animationsToggle.setSelected(enabled);
    }

    public void animateButtonPress(Button button) {
        AnimationManager.animateButtonPress(button);
    }

    public void clearHighlight() {
        highlight.getItems().clear();
    }
}