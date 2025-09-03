package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.program.VariableFactory;
import all.logic.program.LabelFactory;
import all.logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Assignment extends AbstractInstruction implements SyntheticInstruction {
    private final Variable assignedVariable;
    private int instructionNumber;
    public Assignment(Variable variable, Label label, Variable assignedVariable,Instruction parent, int instructionNumber) {
        super(InstructionData.ASSIGNMENT, variable, label, parent, instructionNumber);
        this.assignedVariable = assignedVariable;
    }
    public Assignment(Variable variable, Variable assignedVariable, Instruction parent,int instructionNumber) {
        super(InstructionData.ASSIGNMENT, variable, FixedLabel.EMPTY, parent, instructionNumber);
        this.assignedVariable = assignedVariable;
    }

    @Override
    public Label execute(Execution context) {
        long valToAssign = context.getVariableValue(assignedVariable);
        context.updateVariable(getVariable(), valToAssign);
        return FixedLabel.EMPTY;
    }
    @Override
    public List<Instruction> expand(Set<Variable> usedWorkVars, Set<Integer> usedLabels, LabelFactory labelFactory, VariableFactory variableFactory) {

        List<Instruction> instructions = new ArrayList<>();

        instructions.add(new ZeroVariable(getVariable(), this.getLabel(), this,0));

        Variable z1 = variableFactory.nextFreeWorkVariable(usedWorkVars);
        usedWorkVars.add(z1);

        Label label1 = labelFactory.nextFreeLabel(usedLabels);
        String label1Str = label1.getLabelRepresentation();
        if (label1Str.startsWith("L")) {
            usedLabels.add(Integer.parseInt(label1Str.substring(1)));
        }

        Label label2 = labelFactory.nextFreeLabel(usedLabels);
        String label2Str = label2.getLabelRepresentation();
        if (label2Str.startsWith("L")) {
            usedLabels.add(Integer.parseInt(label2Str.substring(1)));
        }

        Label label3 = labelFactory.nextFreeLabel(usedLabels);
        String label3Str = label3.getLabelRepresentation();
        if (label3Str.startsWith("L")) {
            usedLabels.add(Integer.parseInt(label3Str.substring(1)));
        }

        // IF V' ≠ 0 GOTO L1
        instructions.add(new JumpNotZero(assignedVariable, label1, this,0));
        // GOTO L3
        instructions.add(new GotoLabel(null, label3, this,0));

        // L1: V' ← V' - 1 , z1 ← z1 + 1, IF V' ≠ 0 GOTO L1
        instructions.add(new Decrease(assignedVariable, label1, this,0));
        instructions.add(new Increase(z1, this,0));
        instructions.add(new JumpNotZero(assignedVariable, label1, this,0));

        // L2: z1 ← z1 - 1 (label2), V ← V+1, V' ← V'+1, IF z1 ≠ 0 GOTO L2
        instructions.add(new Decrease(z1, label2, this,0));
        instructions.add(new Increase(getVariable(), this,0));
        instructions.add(new Increase(assignedVariable, this,0));
        instructions.add(new JumpNotZero(z1, label2, this,0));

        // L3: V ← V
        instructions.add(new Neutral(getVariable(), label3, this,0));

        return instructions;
    }
    @Override
    public int getDegree()
    {
        return 2;
    }

    @Override
    public String toString()
    {

        return String.format ("%s <- %s",getVariable().getRepresentation(),assignedVariable.getRepresentation());

    }
    public void setInstructionNumber(int instructionNumber)
    {
        this.instructionNumber = instructionNumber;
    }
    public int getInstructionNumber(){
        return instructionNumber;
    }
}
