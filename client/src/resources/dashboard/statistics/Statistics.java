package resources.dashboard.statistics;

import dto.StatisticsDTO;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class Statistics {

    @FXML private TableView<StatisticsDTO> table;
    @FXML private TableColumn<StatisticsDTO, Integer> runNum;
    @FXML private TableColumn<StatisticsDTO, String> type;
    @FXML private TableColumn<StatisticsDTO, String> name;
    @FXML private TableColumn<StatisticsDTO, Integer> generation;
    @FXML private TableColumn<StatisticsDTO, Integer> runDegree;
    @FXML private TableColumn<StatisticsDTO, Integer> Yresult;

    @FXML
    public void initialize() {
        setupTable();
    }

    private void setupTable() {
        runNum.setCellValueFactory(new PropertyValueFactory<>("runNum"));
        type.setCellValueFactory(new PropertyValueFactory<>("type"));
        name.setCellValueFactory(new PropertyValueFactory<>("name"));
        generation.setCellValueFactory(new PropertyValueFactory<>("generation"));
        runDegree.setCellValueFactory(new PropertyValueFactory<>("runDegree"));
        Yresult.setCellValueFactory(new PropertyValueFactory<>("yResult"));
    }

    public void setStatistics(ObservableList<StatisticsDTO> statistics) {
        //table.setItems(statistics);
    }
}
