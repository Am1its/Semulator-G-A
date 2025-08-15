package all.logic.program;

import all.logic.instruction.Instruction;

import java.util.List;

public interface Program {
    String getName();
    void addInstruction(Instruction instruction);
    List<Instruction> getInstructions();

    boolean validate();
    int calculateMaxDegree();
    int calculateCycles();

}
