package all.logic.instruction;

import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.variable.Variable;

public abstract class AbstractInstruction implements Instruction {
    public  static final int INITIALIZE = 0;
    private final InstructionData instructionData;
    private final Variable variable;
    private final Label label ;
    private final Instruction parent;
    private int instructionNumber;

    public AbstractInstruction(InstructionData instructionData, Variable variable, Instruction instruction, int instructionNumber) {
        this(instructionData, variable, FixedLabel.EMPTY, instruction, instructionNumber);
    }

    public AbstractInstruction(InstructionData instructionData, Variable variable, Label label, Instruction instruction, int instructionNumber) {
        this.instructionData = instructionData;
        this.label = label;
        this.variable = variable;
        this.parent = instruction;
        this.instructionNumber = instructionNumber;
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

    @Override
    public int getInstructionNumber() {
        return instructionNumber;
    }

    @Override
    public void setInstructionNumber(int number)
    {
        this.instructionNumber = number;
    }




}