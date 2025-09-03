package all.logic.instruction;

import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;

public abstract class AbstractInstruction implements Instruction {

    private final InstructionData instructionData;
    private final Variable variable;
    private final Label label;
    private  Instruction parent;

    public AbstractInstruction(InstructionData instructionData, Variable variable, Instruction instruction) {
        this(instructionData, variable, FixedLabel.EMPTY, instruction);
    }

    public AbstractInstruction(InstructionData instructionData, Variable variable, Label label, Instruction instruction) {
        this.instructionData = instructionData;
        this.label = label;
        this.variable = variable;
        this.parent = instruction;
    }

    @Override
    public String getName() {
        return instructionData.getName();
    }

    @Override
    public int cycles() {
        return instructionData.getCycles();
    }

    @Override
    public Label getLabel() {
        return label;
    }

    @Override
    public Variable getVariable() {
        return variable;
    }


    @Override
    public Instruction getParent()
    {
        return parent;
    }



}