package all.logic.program;

import all.logic.instruction.Instruction;
import all.logic.label.Label;
import all.logic.variable.VariableImpl;

import java.util.List;

public class ProgramDTO {
    private String programName;
    private List<VariableImpl> variables;
    private List<Label> labels;
    private List<Instruction> instructions;


    public ProgramDTO(String programName, List<VariableImpl> variables, List<Label> labels, List<Instruction> instructions) {
        this.programName = programName;
        this.variables = variables;
        this.labels = labels;
        this.instructions = instructions;

    }
    public String getProgramName() {
        return programName;
    }
    public List<VariableImpl> getVariables() {
        return variables;
    }
    public List<Label> getLabels() {
        return labels;
    }
    public List<Instruction> getInstructions() {
        return instructions;
    }
}
