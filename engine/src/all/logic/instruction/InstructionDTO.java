package all.logic.instruction;


 import all.logic.label.Label;
public class InstructionDTO {
    private final int number;
    private final char type;
    private final Label label;
    private final String command;
    private final int cycles;
    private final InstructionDTO parent;
    public InstructionDTO( int number,char type, Label label,  String command , int cycles, InstructionDTO parent) {
        this.number = number;
        this.type = type;
        this.label = label;
        this.command = command;
        this.cycles = cycles;
        this.parent = parent;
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
    public InstructionDTO getParent(){return parent;}

}
