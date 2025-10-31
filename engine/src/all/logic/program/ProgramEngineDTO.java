package all.logic.program;

import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.instruction.SyntheticInstruction;
import com.google.gson.annotations.Expose;
import javafx.fxml.FXML;

import java.util.ArrayList;
import java.util.List;

public class ProgramEngineDTO {
   @Expose
   private  String programName;
   @Expose
    private  List<String> variables;
    @Expose
    private  List<String> labels;
    @Expose
    private  List<Instruction> instructions;
    @Expose
    private int maxDegree;


    public ProgramEngineDTO(String programName, List<String> variables, List<String> labels, List<Instruction> instructions , int maxDegree) {
        this.programName = programName;
        this.variables = variables;
        this.labels = labels;
        this.instructions = instructions;
        this.maxDegree = maxDegree;


    }


    public ProgramEngineDTO() {
        this.programName = "";
        this.variables = new ArrayList<>();
        this.labels = new ArrayList<>();
        this.instructions = new ArrayList<>();
        this.maxDegree = 0;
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

    // ✅ ADD: Null check here!
    public List<InstructionDTO> getInstructionsDTO() {
        if (instructions == null) {
            System.err.println("ERROR: Instructions list is null in ProgramEngineDTO!");
            return new ArrayList<>();
        }

        int instructionNumber = 1;
        List<InstructionDTO> instructionDTOs = new ArrayList<>();

        for (Instruction instruction : instructions) {
            char type = getType(instruction);
            instruction.setInstructionNumber(instructionNumber);
            int architecture = instruction.getArchitecture();
            String instructionType = getInstructionTypeName(instruction);

            InstructionDTO instructionDTO = new InstructionDTO(
                    instruction.getInstructionNumber(),
                    type,
                    instruction.getLabel(),
                    instruction.toString(),
                    instruction.cycles(),
                    null,
                    architecture,
                    instructionType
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

            // ג… GET VALUES FIRST
            int architecture = instruction.getArchitecture();
            String instructionType = getInstructionTypeName(instruction);

            // NOW create the DTO
            return new InstructionDTO(
                    instruction.getInstructionNumber(),
                    type,
                    instruction.getLabel(),
                    instruction.toString(),
                    instruction.cycles(),
                    null,
                    architecture,  // ג… NOW it's ready
                    instructionType  // ג… NOW it's ready (fixed typo)
            );
        }
        return null;
    }
}
