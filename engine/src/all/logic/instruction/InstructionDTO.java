package all.logic.instruction;


import all.logic.label.FixedLabel;
import all.logic.label.Label;
import com.google.gson.annotations.Expose;

public class InstructionDTO {
    @Expose
    private final int number;
    @Expose
    private final char type;
    @Expose private String label;

    private final Label label1;
    @Expose
    private final String command;
    @Expose
    private final int cycles;
   @Expose private final InstructionDTO parent;
   // @Expose(serialize = false)  private final InstructionDTO parent;
    @Expose private final int architecture;  // NEW: Which architecture level (1-4) this instruction requires
    @Expose  private final String instructionType;  // Type name like "NEUTRAL", "INCREASE", etc.

    public InstructionDTO(int number, char type, Label label1, String command , int cycles, InstructionDTO parent,
                          int architecture, String instructionType) {
        this.number = number;
        this.type = type;
        this.label1 = label1;
        this.label=label1.getLabelRepresentation();
        this.command = command;
        this.cycles = cycles;
        this.parent = parent;
        this.architecture = architecture;
        this.instructionType = instructionType;
    }

    public InstructionDTO() {
        this.number = 0;
        this.type = ' ';
        this.label = "";
        this.label1 = FixedLabel.EMPTY;
        this.command = "";
        this.cycles = 0;
        this.parent = null;
        this.architecture = 0;
        this.instructionType = "";
    }


    public int getNumber() {
        return number;
    }
    public char getType() { return type; }
    public Label get_Label() { return label1; }

    public String getLabel() {
        return label;
    }

    public String getCommand() { return command; }
    public int getCycles() { return cycles; }
    public InstructionDTO getParent(){return parent;}
    public int getArchitecture() {
        return architecture;
    }
    public String getInstructionType() {
        return instructionType;
    }

    @Override
    public String toString() {
        return "InstructionDTO{" +
                "number=" + number +
                ", type=" + type +
                ", label=" + label1 +
                ", command='" + command + '\'' +
                ", cycles=" + cycles +
                ", architecture=" + architecture +
                ", instructionType='" + instructionType + '\'' +
                '}';
    }

}


