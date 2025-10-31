package all.logic.program;

import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.instruction.SyntheticInstruction;
import com.google.gson.annotations.Expose;
import javafx.fxml.FXML;

import java.util.ArrayList;
import java.util.List;

public class Program_DTO {
    @Expose
    private  String programName;
    @Expose
    private  List<String> variables;
    @Expose
    private  List<String> labels;
    @Expose
    private  List<InstructionDTO> instructions;
    @Expose
    private int maxDegree;


    public Program_DTO(String programName, List<String> variables, List<String> labels, List<InstructionDTO> instructions , int maxDegree) {
        this.programName = programName;
        this.variables = variables;
        this.labels = labels;
        this.instructions = instructions;
        this.maxDegree = maxDegree;

    }

    public Program_DTO() {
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

   public List<InstructionDTO> getInstructions() {
        return instructions;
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





}
