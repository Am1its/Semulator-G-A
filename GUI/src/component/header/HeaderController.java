package component.header;

import javafx.fxml.FXML;
import javafx.scene.control.*;


public class HeaderController {
    @FXML private Button loadFile;
    @FXML private Button selector;
    @FXML private ComboBox<String> Expand;
    @FXML private ComboBox<String> Collapse;
    @FXML private ComboBox<String> highlight;
    @FXML private Label currDegree;
    @FXML private TextField currFile;
}
