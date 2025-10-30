package all.logic.program;

import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.instruction.SyntheticInstruction;

import java.util.ArrayList;
import java.util.List;

public class ProgramEngineDTO {
    private final String programName;
    private final List<String> variables;
    private final List<String> labels;
    private final List<Instruction> instructions;
    private int maxDegree;


    public ProgramEngineDTO(String programName, List<String> variables, List<String> labels, List<Instruction> instructions , int maxDegree) {
        this.programName = programName;
        this.variables = variables;
        this.labels = labels;
        this.instructions = instructions;
        this.maxDegree = maxDegree;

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
    public void increaseMaxDegree() {
        maxDegree=4;
    }

    public List<InstructionDTO> getInstructionsDTO() {
        int instructionNumber = 1;
        List<InstructionDTO> instructionDTOs = new ArrayList<>();

        for (Instruction instruction : instructions) {
            // Get type (Basic or Synthetic)
            char type = getType(instruction);

            // Set instruction number
            instruction.setInstructionNumber(instructionNumber);

            // ✅ GET ARCHITECTURE AND TYPE NAME FROM INSTRUCTION FIRST
            int architecture = instruction.getArchitecture();
            String instructionType = getInstructionTypeName(instruction);

            // NOW create the DTO with all values
            InstructionDTO instructionDTO = new InstructionDTO(
                    instruction.getInstructionNumber(),
                    type,
                    instruction.getLabel(),
                    instruction.toString(),
                    instruction.cycles(),
                    changeToDTO(instruction.getParent()),
                    architecture,  // ✅ NOW it's ready
                    instructionType  // ✅ NOW it's ready
            );

            instructionNumber++;
            instructionDTOs.add(instructionDTO);
        }
        return instructionDTOs;
    }

    public static String getInstructionTypeName(Instruction instruction) {
        if (instruction == null) return "UNKNOWN";
        String className = instruction.getClass().getSimpleName();
        return className.toUpperCase();
    }


    public static char getType(Instruction inst) {
        if (inst instanceof SyntheticInstruction)
            return 'S';
        else
            return 'B';
    }

    public int getMaxDegree() {
        return maxDegree;
    }




    public static InstructionDTO changeToDTO(Instruction instruction) {
        if (instruction != null) {
            char type = getType(instruction);

            // ✅ GET VALUES FIRST
            int architecture = instruction.getArchitecture();
            String instructionType = getInstructionTypeName(instruction);

            // NOW create the DTO
            return new InstructionDTO(
                    instruction.getInstructionNumber(),
                    type,
                    instruction.getLabel(),
                    instruction.toString(),
                    instruction.cycles(),
                    changeToDTO(instruction.getParent()),
                    architecture,  // ✅ NOW it's ready
                    instructionType  // ✅ NOW it's ready (fixed typo)
            );
        }
        return null;
    }
}

