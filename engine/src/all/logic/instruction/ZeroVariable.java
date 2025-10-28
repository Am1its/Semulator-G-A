package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.VariableFactory;
import all.logic.variable.Variable;
import all.logic.program.LabelFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ZeroVariable extends AbstractInstruction implements SyntheticInstruction{

    public ZeroVariable(Variable variable, Instruction parent, int instructionNumber) {
        super(InstructionData.ZERO_VARIABLE,variable, parent, instructionNumber);
    }
    public ZeroVariable(Variable variable, Label label, Instruction parent, int instructionNumber) {
        super(InstructionData.ZERO_VARIABLE,variable, label , parent, instructionNumber);
    }

    @Override
    public Label execute(Execution context) {
        context.updateVariable(getVariable(),0);
        return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Label> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory) {
        List<Instruction> instructions = new ArrayList<>();


        if(getLabel()!=FixedLabel.EMPTY) {
            usedLabels.add(getLabel());}
        Label label1 = labelFactory.nextFreeLabel(usedLabels);
        usedLabels.add(label1);

        if(getLabel()!=FixedLabel.EMPTY) {
            instructions.add(new Decrease(getVariable(), getLabel(), this, INITIALIZE));
            instructions.add(new JumpNotZero(getVariable(), getLabel(), this, INITIALIZE));}
        else
        {  instructions.add(new Decrease(getVariable(), label1, this, INITIALIZE));
            instructions.add(new JumpNotZero(getVariable(), label1, this, INITIALIZE));}

        return instructions;
    }


    @Override
    public int getDegree()
    {
        return 1;
    }

    @Override
    public String toString()
    {
        return String.format ("%s <- 0",getVariable().getRepresentation());

    }
    @Override
    public Label getJumpLabel() {
        return FixedLabel.EMPTY;
    }
    @Override
    public void setJumpLabel(Label label) {}

    @Override
    public int getArchitecture() {
        return 2;  // Architecture II
    }
    @Override
    public int getCost(){
        return 100;
    }

}
