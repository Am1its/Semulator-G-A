package component.header;

import all.logic.Engine;
import all.logic.program.Function;
import all.logic.variable.Variable;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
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
    private String currentSelectedHighlight = null; // Preserve selection during updates

    // ==================== INITIALIZATION ====================

    @FXML
    public void initialize() throws Exception {
        initializeManagers();
        setupControls();
        setupEventHandlers();
        updateUIState();
    }

    /**
     * Initialize theme and animation managers
     */
    private void initializeManagers() {
        themeManager = ThemeManager.getInstance();
    }

    /**
     * Setup initial control states and properties
     */
    private void setupControls() {
        // Setup expand/collapse combo boxes with persistent prompt text
      //  setupComboBoxWithPersistentPrompt(expand, "");
        //setupComboBoxWithPersistentPrompt(collapse, "");


        // Add initial items for expand/collapse
        expand.getItems().addAll(0, 1, 2, 3, 4);
        collapse.getItems().addAll(0, 1, 2, 3);
        selector.getItems().addAll("cds", "dsf");

        // Setup theme selector
        setupThemeSelector();

        // Setup animations toggle
        setupAnimationsToggle();

        // Setup file path field
        currFile.setEditable(false);
        currFile.setPromptText("Currently Loaded File path");

        // Initialize degree display
        currDegree.setText("0/0");
    }

    /**
     * Setup event handlers for all controls
     */
    private void setupEventHandlers() {
        // Real-time file path validation as user types
        currFile.textProperty().addListener((observable, oldValue, newValue) -> {
            validateFilePath(newValue);
        });

        // Load file when user presses Enter in TextField
       // currFile.setOnAction(event -> handleLoadFile());

        // Load File button action
        loadFile.setOnAction(event -> {
            // Play animation when loading file
            AnimationManager.animateFileLoading(loadFile);
            handleLoadFile();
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

        // Program selector handler (future implementation)
        selector.setOnAction(event -> {
            String selectedFile = selector.getValue();
            if (selectedFile != null && onSelector != null) {
                onSelector.accept(selectedFile);
            }
        });


        // Highlight selection handler
        highlight.setOnAction(event -> {
            String selectedOption = highlight.getValue();
            if (selectedOption != null && onHighlightAction != null) {
                onHighlightAction.accept(selectedOption);
            }
        });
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

            // הוסף event handler לcheckbox
            animationsToggle.setOnAction(event -> {
                boolean enabled = animationsToggle.isSelected();
                AnimationManager.setAnimationsEnabled(enabled);
                System.out.println("Animations " + (enabled ? "enabled" : "disabled"));
            });
        }
    }
    // ==================== THEME MANAGEMENT ====================
    /**
     * Set the scene for theme management
     */
    public void setScene(Scene scene) {
        themeManager.setScene(scene);
    }

    /**
     * Apply theme programmatically
     */
    public void applyTheme(String themeName) {
        themeManager.applyTheme(themeName);
        themeSelector.setValue(themeName);
    }

    // ==================== ANIMATION MANAGEMENT ====================
    /**
     * Enable or disable animations
     */
    public void setAnimationsEnabled(boolean enabled) {
        AnimationManager.setAnimationsEnabled(enabled);
        animationsToggle.setSelected(enabled);
    }

    /**
     * Animate button press for any button
     */
    public void animateButtonPress(Button button) {
        AnimationManager.animateButtonPress(button);
    }

    // ==================== FILE OPERATIONS ====================

    /**
     * Validate file path in real-time with visual feedback
     */
    private void validateFilePath(String path) {
        if (path == null || path.trim().isEmpty()) {
            currFile.setStyle(""); // Reset style for empty field
            return;
        }

        path = path.trim();
        File file = new File(path);

        if (file.exists()) {
            if (file.isFile()) {
                // Valid file - green border
                currFile.setStyle("-fx-border-color: green; -fx-border-width: 2px;");
            } else {
                // Directory - orange border
                currFile.setStyle("-fx-border-color: orange; -fx-border-width: 2px;");
            }
        } else {
            // File doesn't exist - red border
            currFile.setStyle("-fx-border-color: red; -fx-border-width: 2px;");
        }
    }

    /**
     * Handle Load File button click
     */
    @FXML
    private void handleLoadFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select S-Program XML File");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("XML Files", "*.xml")
        );

        try {
            Stage stage = (Stage) loadFile.getScene().getWindow();
            File selectedFile = fileChooser.showOpenDialog(stage);

            if (selectedFile != null && onLoadFileAction != null) {
                onLoadFileAction.accept(selectedFile.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Error opening file chooser: " + e.getMessage());
        }
    }


    public void setSelector(String name, List<Function> functions) {
        selector.getItems().clear();
        selector.getItems().add(name);
        if (!functions.isEmpty()) {
            for (Function f : functions)
                selector.getItems().add(f.getName());
        }
    }

    // ==================== UI STATE MANAGEMENT ====================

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

        // Update degree display only - don't call updateUIState() to preserve highlighting
        currDegree.setText(currentDegree + "/" + maxDegree);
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
     * Update highlight ComboBox with labels and variables, preserving current selection
     */
    public void setHighlight(List<String> usedLabels, List<String> usedVariables) {
        // Preserve current selection
        currentSelectedHighlight = highlight.getValue();

        // Clear and rebuild highlight options
        highlight.getItems().clear();
        highlight.getItems().add("-");

        // Add labels with prefix
        for (String label : usedLabels) {
            if (label != null && !label.trim().isEmpty()) {
                highlight.getItems().add("Label: " + label);
            }
        }

        // Add variables with prefix
        for (String variable : usedVariables) {
            if (variable != null && !variable.trim().isEmpty()) {
                highlight.getItems().add("Var: " + variable);
            }
        }

        // Try to restore previous selection, otherwise set to "None"
        if (currentSelectedHighlight != null &&
                highlight.getItems().contains(currentSelectedHighlight)) {
            highlight.setValue(currentSelectedHighlight);
        } else {
            highlight.setValue("-");
        }

        System.out.println("Updated highlight ComboBox: " + usedLabels.size() +
                " labels, " + usedVariables.size() + " variables");
    }

    /**
     * Set program loaded state (for clearing/resetting)
     */
    public void setProgramLoadedState(boolean loaded) {
        this.programLoaded = loaded;
        if (!loaded) {
            maxDegree = 0;
            currentDegree = 0;
        }
        updateUIState();
    }

    // ==================== CALLBACK SETTERS ====================

    /**
     * Set callback for load file action
     */
    public void setOnLoadFile(Consumer<String> action) {
        this.onLoadFileAction = action;
    }

    /**
     * Set callback for expand action
     */
    public void setOnExpand(Consumer<Integer> action) {
        this.onExpandAction = action;
    }

    /**
     * Set callback for collapse action
     */
    public void setOnCollapse(Consumer<Integer> action) {
        this.onCollapseAction = action;
    }

    /**
     * Set callback for highlight action
     */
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
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Setup ComboBox to always show prompt text even after selection
     */
    private void setupComboBoxWithPersistentPrompt(ComboBox<Integer> comboBox, String promptText) {
        comboBox.setPromptText(promptText);

        // Create ButtonCell that always displays the promptText
        comboBox.setButtonCell(new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(promptText); // Always show prompt text
                setStyle("-fx-text-fill: -fx-text-inner-color;");
            }
        });

        // Set regular CellFactory for dropdown list
        comboBox.setCellFactory(listView -> new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                }
            }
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

    public void clearSelector()
    {
        selector.getItems().clear();
    }

    public void clearExpand(){
        expand.setValue(null);
    }


    public int getMaxDegree() {
        return maxDegree;
    }

    // ==================== FUTURE IMPLEMENTATIONS ====================

}