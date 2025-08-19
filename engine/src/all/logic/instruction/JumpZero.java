package all.logic.instruction;


import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;

public class JumpZero extends AbstractInstruction {
    public JumpZero(Variable variable, Label  jzLabel) {
        super(InstructionData.JUMP_ZERO,variable ,jzLabel);
    }

    @Override
    public Label execute(Execution context) {
        return FixedLabel.EMPTY;
    }
}
