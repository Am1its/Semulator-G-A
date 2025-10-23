package resources.dashboard.availableUsers;

import dto.UserData;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.function.Consumer;

public class AvailableUsers {

    @FXML private TableView<UserData> usersTable;
    @FXML private TableColumn<UserData, String> userName;
    @FXML private TableColumn<UserData, Integer> programs;
    @FXML private TableColumn<UserData, Integer> availableCredits;
    @FXML private TableColumn<UserData, Integer> functions;
    @FXML private TableColumn<UserData, Integer> creditsSpent;
    @FXML private TableColumn<UserData, Integer> runs;
    @FXML private Button unselectUser;

    private Consumer<String> onUserSelected;

    @FXML
    public void initialize() {
        setupTable();
        setupEventHandlers();
    }


/*    private void setupTable() {
        userName.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().getUsername()));
        programs.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getProgramsUploaded()));
        availableCredits.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getCredits()));
        functions.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getFunctionsContributed()));
        creditsSpent.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getCreditsSpent()));
        runs.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getTotalRuns()));
    }*/


    private void setupTable() {
        userName.setCellValueFactory(new PropertyValueFactory<>("username"));
        programs.setCellValueFactory(new PropertyValueFactory<>("programsUploaded"));
        availableCredits.setCellValueFactory(new PropertyValueFactory<>("credits"));
        functions.setCellValueFactory(new PropertyValueFactory<>("functionsContributed"));
        creditsSpent.setCellValueFactory(new PropertyValueFactory<>("creditsSpent"));
        runs.setCellValueFactory(new PropertyValueFactory<>("totalRuns"));
    }

    private void setupEventHandlers() {
        usersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null && onUserSelected != null) {
                        onUserSelected.accept(newSelection.getUsername());
                    }
                }
        );

        unselectUser.setOnAction(event -> {
            usersTable.getSelectionModel().clearSelection();
        });
    }

    public void setUsers(ObservableList<UserData> users) {
       System.out.println("nullllll");
        for(UserData user : users) {
            System.out.println(user.getUsername());
        }
        usersTable.setItems(users);
    }

    public void setOnUserSelected(Consumer<String> action) {
        this.onUserSelected = action;
    }


}
