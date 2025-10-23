package resources.dashboard.functions;

import dto.FunctionDTO;
import dto.ProgramDTO;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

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

    @FXML
    public void initialize() {
        setupTable();
        setupEventHandlers();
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
            if (selected != null && executeAction != null) {
                executeAction.accept(selected.getFunctionName());
            }
        });

        execute.disableProperty().bind(
                table.getSelectionModel().selectedItemProperty().isNull()
        );
    }


    public void updateTable(List<ProgramDTO> programList) {}

    public void setFunctions(ObservableList<FunctionDTO> functions) {
    table.setItems(functions);
}

    public void setOnExecuteAction(Consumer<String> action) {
        this.executeAction = action;
    }
}
