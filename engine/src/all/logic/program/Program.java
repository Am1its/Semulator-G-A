package all.logic.program;

import all.logic.instruction.Instruction;
import all.logic.variable.Variable;

import java.util.List;

public interface Program {
    String getName();
    void addInstruction(Instruction instruction);
    int calculateMaxDegree();
    List<Instruction> getInstructions();
    List<String> getInputVariables();
    void addInputVariable(Variable v);
    List<String> getLabels();
    List<Function> getFunctions();
    int getBasicInstructions();
    int getAddedCycles();


}
