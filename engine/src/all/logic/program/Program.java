package all.logic.program;

import all.logic.instruction.Instruction;

import java.util.List;

public interface Program {
    String getName();
    void addInstruction(Instruction instruction);
    boolean validate();
    int calculateMaxDegree();
    int calculateCycles();
    List<Instruction> getInstructions();
    List<String> getInputVariables();
    List<String> getLabels();


}
