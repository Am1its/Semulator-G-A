package resources.dashboard.programs;

import dto.ProgramDTO;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import resources.dashboard.DashboardController;

import java.util.List;
import java.util.function.Consumer;

public class Programs {

    @FXML private Button execute;
    @FXML private TableView<ProgramDTO> table;
    @FXML private TableColumn<ProgramDTO, String> programName;
    @FXML private TableColumn<ProgramDTO, String> userName;
    @FXML private TableColumn<ProgramDTO, Integer> Binstructions;
    @FXML private TableColumn<ProgramDTO, Integer> maxDegree;
    @FXML private TableColumn<ProgramDTO, Integer> executeNums;
    @FXML private TableColumn<ProgramDTO, Integer> avgCredits;

    private Consumer<String> executeAction;
    private DashboardController dashboardController;
    private ObservableList<ProgramDTO> programData;

    @FXML
    public void initialize() {
        setupTable();
        setupEventHandlers();
        setupRowHoverEffect();
    }

    private void setupTable() {
        programName.setCellValueFactory(new PropertyValueFactory<>("programName"));
        userName.setCellValueFactory(new PropertyValueFactory<>("userName"));
        Binstructions.setCellValueFactory(new PropertyValueFactory<>("basicInstructions"));
        maxDegree.setCellValueFactory(new PropertyValueFactory<>("maxDegree"));
        executeNums.setCellValueFactory(new PropertyValueFactory<>("executeCount"));
        avgCredits.setCellValueFactory(new PropertyValueFactory<>("averageCredits"));
    }

    private void setupEventHandlers() {
        execute.setOnAction(event -> {
            ProgramDTO selected = table.getSelectionModel().getSelectedItem();
            if (selected != null && dashboardController != null) {

                // ✅ FIXED: Navigate to execution screen with proper parameters
                dashboardController.navigateToExecutionScreen(
                        dashboardController.getCurrentUsername(),
                        dashboardController.getCurrentCredits(),
                        selected  // Pass the selected program!
                );

                // Legacy callback support (if needed)
                if (executeAction != null) {
                    executeAction.accept(selected.getProgramName());
                }
            }
        });

        execute.disableProperty().bind(
                table.getSelectionModel().selectedItemProperty().isNull()
        );
    }

    private void setupRowHoverEffect() {
        if (table == null) return;

        table.setRowFactory(tv -> {
            TableRow<ProgramDTO> row = new TableRow<>();
            row.setOnMouseEntered(e -> {
                if (!row.isEmpty()) {
                    row.setStyle("-fx-background-color: #f0f7ff;");
                }
            });
            row.setOnMouseExited(e -> {
                row.setStyle("");
            });
            return row;
        });
    }


    public void setDashboardController(DashboardController controller) {
        this.dashboardController = controller;
        System.out.println("✓ Programs Controller linked to Dashboard");
    }


    public TableView<ProgramDTO> getTableView() {
        return table;
    }

    public void setPrograms(ObservableList<ProgramDTO> programs) {
        Platform.runLater(() -> {
            table.setItems(programs);
            System.out.println("✓ Programs table updated with " + programs.size() + " items");
        });
    }

    public void setOnExecuteAction(Consumer<String> action) {
        this.executeAction = action;
    }

}
