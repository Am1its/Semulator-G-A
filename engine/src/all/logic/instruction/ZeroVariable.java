package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;

public class ZeroVariable extends AbstractInstruction{
    private final Decrease decrease;
    private final JumpNotZero jnz;

    public ZeroVariable(Variable variable) {
        super(InstructionData.ZERO_VARIABLE,variable);
        this.decrease = new Decrease(variable,FixedLabel.EMPTY);
        this.jnz = new JumpNotZero(variable,FixedLabel.EMPTY);
    }
    public ZeroVariable(Variable variable, Label label) {
        super(InstructionData.ZERO_VARIABLE,variable);
        this.decrease = new Decrease(variable,label);
        this.jnz = new JumpNotZero(variable,label);
    }

    @Override
    public Label execute(Execution context) {
        decrease.execute(context);
        return jnz.execute(context);

    }
}
