package all.logic.program;

import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.instruction.SyntheticInstruction;

import java.util.ArrayList;
import java.util.List;

public class ProgramDTO {
    private final String programName;
    private final List<String> variables;
    private final List<String> labels;
    private final List<Instruction> instructions;
    private final int MaxDegree;


    public ProgramDTO(String programName, List<String> variables, List<String> labels, List<Instruction> instructions , int MaxDegree) {
        this.programName = programName;
        this.variables = variables;
        this.labels = labels;
        this.instructions = instructions;
        this.MaxDegree = MaxDegree;

    }
    public String getProgramName() {
        return programName;
    }
    public List<String> getInputVariables() {
        return variables;
    }
    public List<String> getLabels() {
        return labels;
    }

    public List<InstructionDTO> getInstructionsDTO() {
        int instructionNumber = 1;
        List <InstructionDTO> instructionDTOs = new ArrayList<InstructionDTO>();
        for (Instruction instruction : instructions) {

            char type = getType(instruction);
            instruction.setInstructionNumber(instructionNumber);
           InstructionDTO instructionDTO = new InstructionDTO(instruction.getInstructionNumber(), type, instruction.getLabel(), instruction.toString(),instruction.cycles(),ChangeToDTO(instruction.getParent()));
           instructionNumber++;
           instructionDTOs.add(instructionDTO);
        }
        return instructionDTOs;
    }

    public char getType(Instruction inst) {
        if (inst instanceof SyntheticInstruction)
            return 'S';
        else
            return 'B';
    }

    public int getMaxDegree() {
        return MaxDegree;
    }


    public int calculateCycles() {
        int sum = 0;
        for (Instruction instr : instructions) {
            sum += instr.cycles();
        }
        return sum;
    }

    public InstructionDTO ChangetoDTO(Instruction instruction) {
        if (instruction != null ) {
            char type = getType(instruction);
            InstructionDTO dto = new InstructionDTO(instruction.getInstructionNumber(), type, instruction.getLabel(), instruction.toString(), instruction.cycles(), ChangetoDTO(instruction.getParent()));
            return dto;
        }
        return null;
    }

}
