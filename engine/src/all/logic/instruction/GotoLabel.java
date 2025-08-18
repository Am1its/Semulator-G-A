package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;
import all.logic.instruction.Increase;
import all.logic.instruction.JumpNotZero;

public class GotoLabel extends AbstractInstruction {
    private final Increase increase;
    private final JumpNotZero jnz;

    public GotoLabel(Variable variable, Label label) {
        super(InstructionData.GOTO_LABEL,variable, label);
            this.increase = new Increase(variable, label);
            this.jnz = new JumpNotZero(variable, label);


    }

    @Override
    public Label execute(Execution context) {
        increase.execute(context);
        return jnz.execute(context);
    }

}