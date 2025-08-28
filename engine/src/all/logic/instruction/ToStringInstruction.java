package all.logic.instruction;

import all.logic.instruction.Instruction;

public class ToStringInstruction {

    public String ToString(Instruction instruction) {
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
