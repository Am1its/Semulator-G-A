package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;

public class Neutral extends AbstractInstruction {
    public Neutral(Variable variable) {
        super(InstructionData.NO_OP, variable);
    }

    public Neutral(Variable variable, Label label) {
        super(InstructionData.NO_OP, variable, label);
    }

    @Override
    public Label execute(Execution context) {
        return FixedLabel.EMPTY;

    }
}
