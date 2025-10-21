package resources.dashboard.availableUsers;

import dto.UserData;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.function.Consumer;

public class AvailableUsers {

    @FXML private TableView<UserData> variablesTable;
    @FXML private TableColumn<UserData, String> userName;
    @FXML private TableColumn<UserData, Integer> programs;
    @FXML private TableColumn<UserData, Integer> availableCredits;
    @FXML private TableColumn<UserData, String> functions;
    @FXML private TableColumn<UserData, Integer> creditsSpent;
    @FXML private TableColumn<UserData, Integer> runs;
    @FXML private Button unselectUser;

    private Consumer<String> onUserSelected;

    @FXML
    public void initialize() {
        setupTable();
        setupEventHandlers();
    }

    private void setupTable() {
        userName.setCellValueFactory(new PropertyValueFactory<>("username"));
        programs.setCellValueFactory(new PropertyValueFactory<>("programCount"));
        availableCredits.setCellValueFactory(new PropertyValueFactory<>("credits"));
        functions.setCellValueFactory(new PropertyValueFactory<>("functionCount"));
        creditsSpent.setCellValueFactory(new PropertyValueFactory<>("creditsSpent"));
        runs.setCellValueFactory(new PropertyValueFactory<>("executionCount"));
    }

    private void setupEventHandlers() {
        variablesTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null && onUserSelected != null) {
                        onUserSelected.accept(newSelection.getUsername());
                    }
                }
        );

        unselectUser.setOnAction(event -> {
            variablesTable.getSelectionModel().clearSelection();
        });
    }

    public void setUsers(ObservableList<UserData> users) {
        variablesTable.setItems(users);
    }

    public void setOnUserSelected(Consumer<String> action) {
        this.onUserSelected = action;
    }
}
