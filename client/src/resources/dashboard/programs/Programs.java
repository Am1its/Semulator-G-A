package resources.dashboard.programs;

import dto.ProgramDTO;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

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

    @FXML
    public void initialize() {
        setupTable();
        setupEventHandlers();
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
            if (selected != null && executeAction != null) {
                executeAction.accept(selected.getProgramName());
            }
        });

        execute.disableProperty().bind(
                table.getSelectionModel().selectedItemProperty().isNull()
        );
    }


    public void updateTable(List<ProgramDTO> programList) {
            table.setItems((ObservableList<ProgramDTO>) programList);

    }
    public void setPrograms(ObservableList<ProgramDTO> programs) {
        table.setItems(programs);
    }

    public void setOnExecuteAction(Consumer<String> action) {
        this.executeAction = action;
    }
}
