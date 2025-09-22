package component.history;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import all.logic.execution.HistoryDTO;
import java.util.List;
import java.util.function.Consumer;

/**
 * Controller for History component
 * Manages execution history and statistics
 */
public class HistoryController {

    @FXML private TableView<HistoryDTO> historyTable;
    @FXML private TableColumn<HistoryDTO, Integer> runNumberColumn;
    @FXML private TableColumn<HistoryDTO, Integer> degreeColumn;
    @FXML private TableColumn<HistoryDTO, String> inputsColumn;
    @FXML private TableColumn<HistoryDTO, Long> resultColumn;
    @FXML private TableColumn<HistoryDTO, Integer> cyclesColumn;

    @FXML private Button showDetailsButton;
    @FXML private Button rerunButton;
    @FXML private Label historyLabel;

    // Event handlers (callbacks to AppController)
    private Consumer<HistoryDTO> onRerunAction;
    private Consumer<HistoryDTO> onShowDetailsAction;

    // Data
    private ObservableList<HistoryDTO> historyData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupHistoryTable();
        setupEventHandlers();
        updateUIState();
    }

    /**
     * Setup the history table
     */
    private void setupHistoryTable() {
        if (historyTable != null) {
            // Create columns if not injected from FXML
            if (runNumberColumn == null) {
                createTableColumns();
            }

            // Configure column cell value factories
            runNumberColumn.setCellValueFactory(new PropertyValueFactory<>("runNum"));
            degreeColumn.setCellValueFactory(new PropertyValueFactory<>("degree"));
            inputsColumn.setCellValueFactory(cellData -> {
                String inputsStr = String.join(", ", cellData.getValue().getInputs());
                return new javafx.beans.property.SimpleStringProperty(inputsStr);
            });
            resultColumn.setCellValueFactory(new PropertyValueFactory<>("resultY"));
            cyclesColumn.setCellValueFactory(new PropertyValueFactory<>("totalCycles"));

            // Set data
            historyTable.setItems(historyData);
            historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            // Add selection listener
            historyTable.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldSelection, newSelection) -> {
                        updateUIState();
                    }
            );
        }
    }

    /**
     * Create table columns programmatically if not injected from FXML
     */
    @SuppressWarnings("unchecked")
    private void createTableColumns() {
        runNumberColumn = new TableColumn<>("Run #");
        degreeColumn = new TableColumn<>("Degree");
        inputsColumn = new TableColumn<>("Inputs");
        resultColumn = new TableColumn<>("Result");
        cyclesColumn = new TableColumn<>("Cycles");

        // Set preferred widths
        runNumberColumn.setPrefWidth(60);
        degreeColumn.setPrefWidth(60);
        inputsColumn.setPrefWidth(120);
        resultColumn.setPrefWidth(60);
        cyclesColumn.setPrefWidth(60);

        // Add columns to table
        if (historyTable != null) {
            historyTable.getColumns().addAll(
                    runNumberColumn, degreeColumn, inputsColumn, resultColumn, cyclesColumn
            );
        }
    }

    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        if (showDetailsButton != null) {
            showDetailsButton.setOnAction(event -> handleShowDetails());
        }

        if (rerunButton != null) {
            rerunButton.setOnAction(event -> handleRerun());
        }

        // Initialize labels
        if (historyLabel != null) {
            historyLabel.setText("Execution History");
        }
    }

    /**
     * Handle Show Details button
     */
    @FXML
    private void handleShowDetails() {
        HistoryDTO selected = getSelectedHistoryItem();
        if (selected != null && onShowDetailsAction != null) {
            onShowDetailsAction.accept(selected);

        } else {
            showAlert("No Selection", "Please select a history item to show details");
        }
    }

    /**
     * Handle Rerun button
     */
    @FXML
    private void handleRerun() {
        HistoryDTO selected = getSelectedHistoryItem();
        if (selected != null && onRerunAction != null) {
            onRerunAction.accept(selected);
        } else {
            showAlert("No Selection", "Please select a history item to rerun");
        }
    }

    /**
     * Get currently selected history item
     */
    private HistoryDTO getSelectedHistoryItem() {
        if (historyTable != null) {
            return historyTable.getSelectionModel().getSelectedItem();
        }
        return null;
    }

    /**
     * Update UI state based on selection
     */
    private void updateUIState() {
        boolean hasSelection = getSelectedHistoryItem() != null;

        if (showDetailsButton != null) {
            showDetailsButton.setDisable(!hasSelection);
        }
        if (rerunButton != null) {
            rerunButton.setDisable(!hasSelection);
        }
    }

    // ==================== PUBLIC INTERFACE ====================

    /**
     * Update history display
     */
    public void updateHistory(List<HistoryDTO> history) {
        historyData.clear();
        if (history != null) {
            historyData.addAll(history);
        }

        // Update label
        if (historyLabel != null) {
            historyLabel.setText("Execution History (" + historyData.size() + " runs)");
        }

        // Clear selection
        if (historyTable != null) {
            historyTable.getSelectionModel().clearSelection();
        }
        updateUIState();
    }

    /**
     * Set callback for rerun action
     */
    public void setOnRerun(Consumer<HistoryDTO> action) {
        this.onRerunAction = action;
    }

    /**
     * Set callback for show details action
     */
    public void setOnShowDetails(Consumer<HistoryDTO> action) {
        this.onShowDetailsAction = action;
    }

    /**
     * Get selected history item
     */
    public HistoryDTO getSelectedItem() {
        return getSelectedHistoryItem();
    }

    /**
     * Clear history
     */
    public void clearHistory() {
        historyData.clear();
        if (historyLabel != null) {
            historyLabel.setText("Execution History");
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

    public TableView<HistoryDTO> getHistoryTable() {
        return historyTable;
    }

    public int getHistoryCount() {
        return historyData.size();
    }
}