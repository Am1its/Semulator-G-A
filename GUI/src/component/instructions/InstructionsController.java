package component.instructions;


import all.logic.execution.HistoryDTO;
import all.logic.instruction.InstructionDTO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
public class InstructionsController {
    @FXML
    private TableView<InstructionDTO> instructionTable;
    @FXML
    private TableView<HistoryDTO> histroyTable;

}
