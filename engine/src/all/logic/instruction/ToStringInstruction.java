package all.logic.instruction;

import all.logic.instruction.Instruction;

public class ToStringInstruction {

    public String ToString(Instruction instruction) {
        switch(instruction)
        {
            case "Increase":
                return String.format ("%s <- %s + 1",instruction.getVariable().getRepresentation(),instruction.getVariable().getRepresentation());
                break;
            case "Decrease":
                return String.format ("%s <- %s - 1",instruction.getVariable().getRepresentation(),instruction.getVariable().getRepresentation());
                break;
            case "JumpnotZero":
                return String.format ("IF %s != 0 GOTO %s", instruction.getVariable().getRepresentation(), instruction.);
                break;
            case "Netrual":
                return String.format("%s <- %s", instruction.getVariable().getRepresentation(), instruction.getVariable().getRepresentation());
                break;

        }
    }
}
