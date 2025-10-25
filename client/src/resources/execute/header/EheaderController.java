package resources.execute.header;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import dto.ProgramDTO;
import resources.execute.ExecuteScreenController;

public class EheaderController {

    @FXML private Label usernameLabel;
    @FXML private Label programNameLabel;
    @FXML private Label availableCreditsLabel;
    @FXML private ComboBox<Integer> architectureCombo;

    private ExecuteScreenController parentController;

    public void setParentController(ExecuteScreenController parent) {
        this.parentController = parent;
    }

    public void updateHeader(String username, int credits, ProgramDTO program) {
        usernameLabel.setText(username);
        availableCreditsLabel.setText(String.valueOf(credits));
        if (program != null) {
            programNameLabel.setText(program.getProgramName());
        }
    }

    public int getSelectedArchitecture() {
        return architectureCombo.getValue() != null ? architectureCombo.getValue() : 1;
    }

    public void setupArchitectures() {
        architectureCombo.getItems().addAll(1, 2, 3, 4);
        architectureCombo.setValue(1);
    }
}
