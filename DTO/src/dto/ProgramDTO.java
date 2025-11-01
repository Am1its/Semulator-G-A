package dto;

import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;

import java.util.ArrayList;
import java.util.List;

import static all.logic.program.ProgramEngineDTO.getInstructionTypeName;
import static all.logic.program.ProgramEngineDTO.getType;

public class ProgramDTO {
    private String programName;
    private String userName;
    private int basicInstructions;
    private int maxDegree;
    private int executeNums;
    private int averageCredits;
    private List<String> inputVariables;  // 🆕 Input variables list
    private List<InstructionDTO> instructionsDTO;  // 🆕 Instructions list

    // Constructors
    public ProgramDTO() {}

    public ProgramDTO(String programName, String userName, int basicInstructions,
                      int maxDegree, int executeNums,int averageCredits, List<InstructionDTO> instructionsDTO) {
        this.programName = programName;
        this.userName = userName;
        this.basicInstructions = basicInstructions;
        this.maxDegree = maxDegree;
        this.executeNums = executeNums;
        this.averageCredits = averageCredits;
        this.instructionsDTO = instructionsDTO;

    }

    // Getters & Setters
    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public int getBasicInstructions() { return basicInstructions; }
    public int getInstructionsCount() { return instructionsDTO.size(); }
    public void setBasicInstructions(int basicInstructions) { this.basicInstructions = basicInstructions; }

    public int getMaxDegree() { return maxDegree; }
    public void setMaxDegree(int maxDegree) { this.maxDegree = maxDegree; }

    public int getExecuteNums() { return executeNums; }
    public void setExecuteNums(int executeNums) { this.executeNums = executeNums; }

    public int getAverageCredits() { return averageCredits; }
    public void setAverageCredits(int averageCredits) {this.averageCredits = averageCredits; }




    public List<String> getInputVariables() {
        return inputVariables;
    }

    public void setInputVariables(List<String> inputVariables) {
        this.inputVariables = inputVariables;
    }

    public List<InstructionDTO> getInstructionsDTO() {

        return instructionsDTO;

    }

  /*  public void setInstructionsDTO(List<Object> instructionsDTO) {
        this.instructionsDTO = instructionsDTO;
    }*/

    // Legacy methods (for compatibility)

    public Object getInstruction() {
        return null;
    }

    public Iterable<?> getInstructions() {
        return instructionsDTO;
    }

    public void setInstructionsDTO(List<InstructionDTO> instructionsDTO) {
        this.instructionsDTO = instructionsDTO;
    }


    public void set_InstructionsDTO(List<Instruction> instructions) {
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
            instructionsDTO.add(instructionDTO);
        }
       // instructionsDTO=  instructionDTOs;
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
