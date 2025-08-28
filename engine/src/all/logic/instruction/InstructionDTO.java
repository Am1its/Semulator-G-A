package all.logic.instruction;
 import all.logic.instruction.Instruction;

 import all.logic.label.Label
public class InstructionDTO {
    private static int number = 1;
    private char type;
    private Label label;
    private String command;
    private ToStringInstruction toStringInstruction;
    private int cycles;

    public InstructionDTO( char type, Label label,  Instruction inst , int cycles) {
        this.type = type;
        this.label = label;
        this.command = toStringInstruction(inst);
        this.cycles = cycles;
    }

    public int getNumber() {
        return number;
        number++;
    }
    public char getType() { return type; }
    public Label getLabel() { return label; }
    public String getCommand() { return command; }
    public int getCycles() { return cycles; }

}
