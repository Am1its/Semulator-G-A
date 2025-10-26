package resources.execute.header;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.collections.FXCollections;

/**
 * Controller for Execution Screen Header
 * Displays user info, credits, and architecture selector
 */
public class EheaderController {

    @FXML private Label usernameLabel;
    @FXML private Label programLabel;
    @FXML private Label creditsLabel;
    @FXML private ComboBox<String> architectureSelector;

    public void initialize() {
        if (architectureSelector != null) {
            architectureSelector.setItems(FXCollections.observableArrayList("I", "II", "III", "IV"));
            architectureSelector.setValue("I");
        }
    }

    public void setUsername(String username) {
        if (usernameLabel != null) {
            usernameLabel.setText(username);
        }
    }

    public void setProgram(String programName) {
        if (programLabel != null) {
            programLabel.setText(programName);
        }
    }

    public void setCredits(Integer credits) {
        if (creditsLabel != null) {
            creditsLabel.setText(credits != null ? credits.toString() : "0");
        }
    }

    public String getSelectedArchitecture() {
        if (architectureSelector != null) {
            return architectureSelector.getValue();
        }
        return "I";
    }

    public void setArchitectureSelectionListener(Runnable callback) {
        if (architectureSelector != null) {
            architectureSelector.setOnAction(e -> callback.run());
        }
    }
}
