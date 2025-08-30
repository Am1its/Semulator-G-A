package all.logic.instruction;


 import all.logic.label.Label;
public class InstructionDTO {
    private int number;
    private char type;
    private Label label;
    private String command;
    private ToStringInstruction toStringInstruction;
    private int cycles;

    public InstructionDTO( int number,char type, Label label,  String command , int cycles) {
        this.number = number;
        this.type = type;
        this.label = label;
        this.command = command;
        this.cycles = cycles;
    }

    public int getNumber() {
        return number;
    }
    public void setNumber(int number) {
        this.number = number;
    }
    public char getType() { return type; }
    public Label getLabel() { return label; }
    public String getCommand() { return command; }
    public int getCycles() { return cycles; }

}
