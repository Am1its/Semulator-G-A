package component.header;

import all.logic.Engine;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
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
    private Engine engine = new Engine();

    // Event handlers (callbacks to AppController)
    private Consumer<String> onLoadFileAction;
    private Consumer<Integer> onExpandAction;
    private Runnable onCollapseAction;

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
    private void setupControls() {
        // Setup expand/collapse combo boxes
        expand.getItems().addAll(0, 1, 2, 3, 4);
        collapse.getItems().addAll(0, 1, 2, 3);

        // Setup highlight options
        highlight.getItems().addAll("None", "Synthetic", "Basic", "All");
        highlight.setValue("None");

        currFile.setEditable(true);
        // Initialize current file display
        //currFile.setEditable(false);
        //currFile.setPromptText("No file loaded");

        // Initialize degree display
        //currDegree.setText("0/0");
    }

    /**
     * Setup event handlers for controls
     */
    private void setupEventHandlers() throws Exception {
     /*   loadFile.setOnAction(event -> {
            String path = currFile.getText() == null ? "" : currFile.getText().trim();
            if (path.isEmpty()) {
                //showError("נא להזין נתיב קובץ");
                return;
            }

            // בדיקת קובץ קיים (אופציונלי אבל מומלץ)
            java.io.File f = new java.io.File(path);
            if (!f.exists()) {
                // showError("קובץ לא נמצא:\n" + f.getAbsolutePath());
                return;
            }

            try {
                // טוען את התוכנית
                engine.programLoad(path);
                // מילוי הקומבו מ-0 עד המקסימום – בלי כפילויות
                int max = engine.getMaxDegree();
                java.util.List<Integer> vals = java.util.stream.IntStream
                        .rangeClosed(0, max).boxed().toList();
                expand.getItems().setAll(vals);   // setAll מוחק קודמים ומכניס חדשים

                // אם צריך גם collapse:
                // collapse.getItems().setAll(vals);

                // אם אתה צריך את האובייקט החוזר:
                // var program = engine.getProgram();

            } catch (Exception e) {
               // showError("שגיאה בטעינת הקובץ:\n" + e.getMessage());
            }
        });
*/

        // Load File button
        loadFile.setOnAction(event -> handleLoadFile());

        // Expand selection
        expand.setOnAction(event -> {
            Integer selectedDegree = expand.getValue();
            if (selectedDegree != null && onExpandAction != null) {
                onExpandAction.accept(selectedDegree);
            }
        });

        // Collapse action (expand to degree 0)
        collapse.setOnAction(event -> {
            if (onCollapseAction != null) {
                onCollapseAction.run();
            }
        });

        // Program selector
        selector.setOnAction(event -> handleProgramSelector());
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
    public void setOnCollapse(Runnable action) {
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
        expand.setValue(0);

        updateUIState();
    }

    /**
     * Set current degree display
     */
    public void setCurrentDegree(int degree) {
        this.currentDegree = degree;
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