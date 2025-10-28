package resources.dashboard.statistics;

import dto.StatisticsDTO;
import javafx.application.Platform;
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
    @FXML private TableColumn<StatisticsDTO, String> generation;
    @FXML private TableColumn<StatisticsDTO, Integer> runDegree;
    @FXML private TableColumn<StatisticsDTO, Long> Yresult;
    @FXML private TableColumn<StatisticsDTO, Long> cycles;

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
        cycles.setCellValueFactory(new PropertyValueFactory<>("cycles"));  // ✅ NEW
    }

    public void setStatistics(ObservableList<StatisticsDTO> statistics) {
        Platform.runLater(() -> {
            table.setItems(statistics);
            table.refresh();
            System.out.println("✓ Statistics table updated with " + statistics.size() + " items");
        });
    }

    public TableView<StatisticsDTO> getTableView() {
        return table;
    }
}
