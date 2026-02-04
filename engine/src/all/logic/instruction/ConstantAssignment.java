package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.*;
import all.logic.program.LabelFactory;
import all.logic.program.VariableFactory;
import all.logic.variable.Variable;


import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ConstantAssignment extends AbstractInstruction implements SyntheticInstruction{

    private final long constantValue;

    public ConstantAssignment(Variable variable, Label label, long constantValue, Instruction parent, int instructionNumber) {
        super(InstructionData.CONSTANT_ASSIGMENT, variable, label,parent, instructionNumber);
        this.constantValue = constantValue;
    }

    public ConstantAssignment(Variable variable, long constantValue, Instruction parent, int instructionNumber) {
        super(InstructionData.CONSTANT_ASSIGMENT, variable, FixedLabel.EMPTY, parent , instructionNumber);
        this.constantValue = constantValue;
    }

    @Override
    public Label execute(Execution context) {
        context.updateVariable(this.getVariable(), constantValue);
        return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory) {

        List<Instruction> instructions = new ArrayList<>();
        if(getLabel()!=FixedLabel.EMPTY) {
            usedLabels.add(getLabel());
            instructions.add(new ZeroVariable(getVariable(), this.getLabel(), this, INITIALIZE));
        }else  instructions.add(new ZeroVariable(getVariable(), this, INITIALIZE));


        for (int i = 0; i < constantValue; i++) {
            instructions.add(new Increase(getVariable(), this, INITIALIZE));
        }
        return instructions;
    }
    @Override
    public int getDegree()
    {
        return 2;
    }

    @Override
    public String toString(){
        return String.format ("%s <- %d",getVariable().getRepresentation(),constantValue);

    }
    @Override
    public Label getJumpLabel() {
        return FixedLabel.EMPTY;
    }
    @Override
    public void setJumpLabel(Label label) {}
    public long getConstantValue() {
        return constantValue;
    }

    @Override
    public int getArchitecture() {
        return 2;  // Architecture II
    }

    @Override
    public int getCost(){
        return 100;
    }

}
