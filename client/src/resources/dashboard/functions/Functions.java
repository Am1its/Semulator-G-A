package resources.dashboard.functions;

import dto.FunctionDTO;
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

public class Functions {

    @FXML private Button execute;
    @FXML private TableView<FunctionDTO> table;
    @FXML private TableColumn<FunctionDTO, String> functions;
    @FXML private TableColumn<FunctionDTO, String> programs;
    @FXML private TableColumn<FunctionDTO, String> users;
    @FXML private TableColumn<FunctionDTO, Integer> Binstructions;
    @FXML private TableColumn<FunctionDTO, Integer> maxDegree;

    private Consumer<String> executeAction;
    private DashboardController dashboardController;
    private ObservableList<FunctionDTO> functionData;

    @FXML
    public void initialize() {
        setupTable();
        setupEventHandlers();
        setupRowHoverEffect();
    }

    private void setupTable() {
        functions.setCellValueFactory(new PropertyValueFactory<>("functionName"));
        programs.setCellValueFactory(new PropertyValueFactory<>("programName"));
        users.setCellValueFactory(new PropertyValueFactory<>("userName"));
        Binstructions.setCellValueFactory(new PropertyValueFactory<>("basicInstructions"));
        maxDegree.setCellValueFactory(new PropertyValueFactory<>("maxDegree"));
    }

    private void setupEventHandlers() {
        execute.setOnAction(event -> {
            FunctionDTO selected = table.getSelectionModel().getSelectedItem();
            if (selected != null && dashboardController != null) {

                // ✅ FIXED: Navigate to execution screen with proper parameters
                dashboardController.navigateToExecutionScreen(
                        dashboardController.getCurrentUsername(),
                        dashboardController.getCurrentCredits(),
                        null  // For functions, program is null
                );

                // Legacy callback support (if needed)
                if (executeAction != null) {
                    executeAction.accept(selected.getFunctionName());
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
            TableRow<FunctionDTO> row = new TableRow<>();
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
        System.out.println("✓ Functions Controller linked to Dashboard");
    }

    public TableView<FunctionDTO> getTableView() {
        return table;
    }

    public void setFunctions(ObservableList<FunctionDTO> functions) {
        Platform.runLater(() -> {
            table.setItems(functions);
            System.out.println("✓ Functions table updated with " + functions.size() + " items");
        });
    }

    public void setOnExecuteAction(Consumer<String> action) {
        this.executeAction = action;
    }
}
