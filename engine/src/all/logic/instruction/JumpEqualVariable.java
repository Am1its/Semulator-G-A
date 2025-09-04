package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.LabelFactory;
import all.logic.program.VariableFactory;
import all.logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class JumpEqualVariable extends AbstractInstruction implements SyntheticInstruction {

    private final Label jumpLabel;       // JEVariableLabel
    private final Variable compareVariable;  // variableName

    public JumpEqualVariable(Variable variable, Label label, Label jumpLabel, Variable compareVariable,Instruction parent,int instructionNumber) {
        super(InstructionData.JUMP_EQUAL_VARIABLE, variable, label, parent, instructionNumber);
        this.jumpLabel = jumpLabel;
        this.compareVariable = compareVariable;
    }

    public JumpEqualVariable(Variable variable, Label jumpLabel, Variable compareVariable, Instruction parent, int instructionNumber) {
        super(InstructionData.JUMP_EQUAL_VARIABLE, variable, FixedLabel.EMPTY, parent, instructionNumber);
        this.jumpLabel = jumpLabel;
        this.compareVariable = compareVariable;
    }

    @Override
    public Label execute(Execution context) {
        long val1 = context.getVariableValue(getVariable());
        long val2 = context.getVariableValue(compareVariable);
        if (val1 == val2) {
            return jumpLabel;
        } else {
            return FixedLabel.EMPTY;
        }
    }
    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Integer> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory){

        List<Instruction> instructions = new ArrayList<>();

        Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(z1);
        Variable z2 = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(z2);

        Label label1 = labelFactory.nextFreeLabel(usedLabels);
        String labStr1 = label1.getLabelRepresentation();
        if (labStr1.startsWith("L")) {
            usedLabels.add(Integer.parseInt(labStr1.substring(1)));
        }
        Label label2 = labelFactory.nextFreeLabel(usedLabels);
        String labStr2 = label2.getLabelRepresentation();
        if (labStr2.startsWith("L")) {
            usedLabels.add(Integer.parseInt(labStr2.substring(1)));
        }
        Label label3 = labelFactory.nextFreeLabel(usedLabels);
        String labStr3 = label3.getLabelRepresentation();
        if (labStr3.startsWith("L")) {
            usedLabels.add(Integer.parseInt(labStr3.substring(1)));
        }


        // L1: z1 ← V
        instructions.add(new Assignment(z1,label1,getVariable(), this,INTIALIZE));
        // z2 ← compareVariable
        instructions.add(new Assignment(z2, compareVariable, this,INTIALIZE));

        instructions.add(new JumpZero(z1, label2, this,INTIALIZE)); //L3

        instructions.add(new JumpZero(z2, label1, this,INTIALIZE));// L1

        instructions.add(new Decrease(z1,this,INTIALIZE));
        instructions.add(new Decrease(z2,this,INTIALIZE));
        instructions.add(new GotoLabel(getVariable(), label2,this,INTIALIZE)); //L2 // change from null to getVariable

        instructions.add(new JumpZero(z2, label2,jumpLabel,this,INTIALIZE));
        //instructions.add(new JumpNotZero(z2, label3));
        instructions.add(new Neutral(Variable.RESULT, label1,this,INTIALIZE));
       // instructions.add(new GotoLabel(null, jumpLabel));

        return instructions;
    }

    @Override
    public int getDegree()
    {
        return 3;
    }

    @Override
    public String toString(){
        return String.format("IF %s = %s GOTO %s", getVariable().getRepresentation(), compareVariable.getRepresentation(), jumpLabel.getLabelRepresentation());

    }
}
