package component.header;

import all.logic.Engine;
import all.logic.variable.Variable;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;


/**
 * Controller for Header component
 * Manages file loading, program selection, and expansion controls
 */
public class HeaderController {

    @FXML private Button loadFile;
    @FXML private Button selector;
    @FXML private ComboBox<Integer> expand;
    @FXML private ComboBox<Integer> collapse;
    @FXML private ComboBox<String> highlight;
    @FXML private Label currDegree;
    @FXML private TextField currFile;
    private Consumer<String> onHighlightAction;


    // Event handlers (callbacks to AppController)
    private Consumer<String> onLoadFileAction;
    private Consumer<Integer> onExpandAction;
    private Consumer<Integer> onCollapseAction;

    // State
    private boolean programLoaded = false;
    private int maxDegree = 0;
    private int currentDegree = 0;

    @FXML
    public void initialize() throws Exception {

        setupControls();
        setupEventHandlers();
        updateUIState();

    }

    /**
     * Setup initial control states
     */
    /**
     * Setup initial control states
     */
    private void setupControls() {
        // Setup expand/collapse combo boxes עם promptText קבוע
        setupComboBoxWithPersistentPrompt(expand, "Expand");
        setupComboBoxWithPersistentPrompt(collapse, "Collapse");

        // הוסף items ראשוניים
        expand.getItems().addAll(0, 1, 2, 3, 4);
        collapse.getItems().addAll(0, 1, 2, 3);

        // Setup highlight options
        //highlight.getItems().addAll("None", "Synthetic", "Basic", "All");
        //highlight.setValue("None");

        currFile.setEditable(true);
        currFile.setPromptText("Currently Loaded File path");

        // Initialize degree display
        currDegree.setText("0/0");
    }


    /**
     * Setup event handlers for controls
     */
    /**
     * Setup event handlers for controls
     */
    private void setupEventHandlers() {

        // <<<< זה החלק החשוב - אזנה לשינויים בזמן אמת >>>>
        // Real-time validation as user types
        currFile.textProperty().addListener((observable, oldValue, newValue) -> {
            validateFilePath(newValue);
        });

        // Load file when user presses Enter in TextField
        currFile.setOnAction(event -> handleLoadFile());

        // Load File button action
        loadFile.setOnAction(event -> handleLoadFile());

        // Expand selection
        expand.setOnAction(event -> {
            Integer selectedDegree = expand.getValue();
            if (selectedDegree != null && onExpandAction != null) {
              onExpandAction.accept(selectedDegree);
            }
        });

        // Collapse action
        collapse.setOnAction(event -> {
            Integer selectedDegree = collapse.getValue();
            if (selectedDegree != null && onCollapseAction != null) {
                onCollapseAction.accept(selectedDegree);
            }
        });

        // Program selector
        selector.setOnAction(event -> handleProgramSelector());

        // Highlight selection
        highlight.setOnAction(event -> {
            String selectedOption = highlight.getValue();
            if (selectedOption != null && onHighlightAction != null) {
                onHighlightAction.accept(selectedOption);
            }
        });
    }

    /**
     * Validate file path in real-time as user types
     */
    private void validateFilePath(String path) {
        if (path == null || path.trim().isEmpty()) {
            // Reset style for empty field
            currFile.setStyle("");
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
        String path = currFile.getText();
        File file = new File(path);
        onLoadFileAction.accept(file.getAbsolutePath());



        /*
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
*/
        //File file = new File(path);
        //onLoadFileAction.accept(file.getAbsolutePath());
        //setOnLoadFile(onLoadFileAction);
    }

    /**
     * Handle Program Selector button click
     */
    @FXML
    private void handleProgramSelector() {
        // TODO: Implement program/function selector
        showAlert("Program Selector", "Program selector functionality not yet implemented");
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

    // ==================== PUBLIC INTERFACE ====================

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
     * Update display when program is loaded
     */
    public void setProgramLoaded(String programName, String filePath, int maxDegree) {
        this.programLoaded = true;
        this.maxDegree = maxDegree;
        this.currentDegree = 0;

        // Update file path display
        currFile.setText(filePath);
        currFile.setTooltip(new Tooltip("Program: " + programName + "\nFile: " + filePath));

        // Update expand combo box max values
        expand.getItems().clear();
        for (int i = 0; i <= maxDegree; i++) {
            expand.getItems().add(i);
        }
        collapse.getItems().clear();
        for (int i = 0; i < currentDegree; i++) {
            collapse.getItems().add(i);
        }





        updateUIState();
    }

     public void setHighlight(List<String> UsedLabels , List<String> UsedVariables) {
         highlight.getItems().clear();
         for (String label : UsedLabels) {
             highlight.getItems().add(label);
         }

         for (String variable : UsedVariables) {
             System.out.println(variable);
             highlight.getItems().add(variable);
         }
     }
    /**
     * Set current degree display
     */
    public void setCurrentDegree(int degree) {
        this.currentDegree = degree;
        collapse.getItems().clear();
        for (int i = 0; i < currentDegree; i++) {
            collapse.getItems().add(i);
        }
        updateUIState();
    }

    /**
     * Set program loaded state
     */
    public void setProgramLoadedState(boolean loaded) {
        this.programLoaded = loaded;
        if (!loaded) {
           // currFile.setText("");
            //currFile.setPromptText("No file loaded");
            maxDegree = 0;
            currentDegree = 0;
        }
        updateUIState();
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

        // יוצר ButtonCell שתמיד מציג את ה-promptText
        comboBox.setButtonCell(new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                // תמיד תציג את ה-promptText, לא משנה מה נבחר
                setText(promptText);
                setStyle("-fx-text-fill: -fx-text-inner-color;"); // צבע רגיל (לא אפור כמו placeholder)
            }
        });

        // הגדרת CellFactory רגילה לרשימה הנפתחת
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

    public void setOnHighlight(Consumer<String> action) {
        this.onHighlightAction = action;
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
}