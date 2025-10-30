package all.logic.instruction;


import all.logic.label.Label;
import com.google.gson.annotations.Expose;

public class InstructionDTO {
    private final int number;
    private final char type;
    private final Label label;
    private final String command;
    private final int cycles;
    @Expose(serialize = false)  private final InstructionDTO parent;
    private final int architecture;  // NEW: Which architecture level (1-4) this instruction requires
    private final String instructionType;  // Type name like "NEUTRAL", "INCREASE", etc.

    public InstructionDTO( int number,char type, Label label,  String command , int cycles, InstructionDTO parent,
                           int architecture, String instructionType) {
        this.number = number;
        this.type = type;
        this.label = label;
        this.command = command;
        this.cycles = cycles;
        this.parent = parent;
        this.architecture = architecture;
        this.instructionType = instructionType;
    }

    public int getNumber() {
        return number;
    }
    public char getType() { return type; }
    public Label getLabel() { return label; }
    public String getCommand() { return command; }
    public int getCycles() { return cycles; }
    public InstructionDTO getParent(){return parent;}

    /**
     * Get the architecture level this instruction requires (1-4)
     */
    public int getArchitecture() {
        return architecture;
    }

    /**
     * Get instruction type name (e.g., "NEUTRAL", "INCREASE", "ASSIGNMENT")
     */
    public String getInstructionType() {
        return instructionType;
    }

    @Override
    public String toString() {
        return "InstructionDTO{" +
                "number=" + number +
                ", type=" + type +
                ", label=" + label +
                ", command='" + command + '\'' +
                ", cycles=" + cycles +
                ", architecture=" + architecture +
                ", instructionType='" + instructionType + '\'' +
                '}';
    }

}


