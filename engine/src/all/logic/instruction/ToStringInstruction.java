package all.logic.instruction;

import all.logic.instruction.Instruction;

public class ToStringInstruction {
    private Instruction instruction;
    public ToStringInstruction(Instruction instruction) {
        this.instruction = instruction;
    }
    public String ToString() {
        switch(instruction.getName())
        {
            case "Increase":
                return String.format ("%s <- %s + 1",instruction.getVariable().getRepresentation(),instruction.getVariable().getRepresentation());
            case "Decrease":
                return String.format ("%s <- %s - 1",instruction.getVariable().getRepresentation(),instruction.getVariable().getRepresentation());
            case "JumpNotZero":
                return String.format ("IF %s != 0 GOTO %s", instruction.getVariable().getRepresentation(), instruction.getLabel());
            case "Netrual":
                return String.format("%s <- %s", instruction.getVariable().getRepresentation(), instruction.getVariable().getRepresentation());
            default:
                return null;
        }
    }
}
