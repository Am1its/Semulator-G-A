package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.Label;
import all.logic.variable.Variable;
public interface Instruction {
    String getName();
    Label execute(Execution context);
    int cycles();
    Label getLabel();
    Variable getVariable();
    int getDegree();
    Instruction getParent();
    int getInstructionNumber();
    void setInstructionNumber(int number);
    void setLabel(Label label);
    void setVariable(Variable variable);
    void setParent(Instruction parent);
    int getArchitecture();
    int getCost();

}
