package all.logic.instruction;
import java.util.Arrays;
import java.util.List;

/**
 * Represents different CPU architecture generations supporting various instruction sets.
 * Each generation has a credit cost and supports a specific set of instructions.
 * Higher generations are backward compatible (include all lower generation instructions).
 */
public enum Architecture {
    GEN_I(5, "Generation I - Basic Instructions"),
    GEN_II(100, "Generation II - Variable Management"),
    GEN_III(500, "Generation III - Advanced Jumps"),
    GEN_IV(1000, "Generation IV - Complex Functions");

    private final int creditCost;
    private final String description;

    Architecture(int creditCost, String description) {
        this.creditCost = creditCost;
        this.description = description;
    }

    public int getCreditCost() {
        return creditCost;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Checks if this architecture generation supports a given instruction type.
     * @param instructionType The type of instruction (e.g., "NEUTRAL", "INCREASE")
     * @return true if the instruction is supported, false otherwise
     */
    public boolean supportsInstruction(String instructionType) {
        switch (this) {
            case GEN_I:
                return getGenIInstructions().contains(instructionType);
            case GEN_II:
                return getGenIInstructions().contains(instructionType) ||
                        getGenIIInstructions().contains(instructionType);
            case GEN_III:
                return getGenIInstructions().contains(instructionType) ||
                        getGenIIInstructions().contains(instructionType) ||
                        getGenIIIInstructions().contains(instructionType);
            case GEN_IV:
                return true; // Gen IV supports all instructions
            default:
                return false;
        }
    }

    /**
     * Returns the minimum architecture generation that supports a given instruction.
     * @param instructionType The instruction type to check
     * @return The minimum generation that supports this instruction, or null if unsupported
     */
    public static Architecture getMinimumGenerationFor(String instructionType) {
        for (Architecture arch : values()) {
            if (arch.supportsInstruction(instructionType)) {
                return arch;
            }
        }
        return null;
    }

    /**
     * Checks if a program with given instructions can run on this architecture.
     * @param instructionTypes List of instruction types in the program
     * @return true if all instructions are supported
     */
    public boolean canRunProgram(List<String> instructionTypes) {
        for (String type : instructionTypes) {
            if (!supportsInstruction(type)) {
                return false;
            }
        }
        return true;
    }

    // Generation I instructions (Basic operations)
    private static List<String> getGenIInstructions() {
        return Arrays.asList(
                "NEUTRAL",
                "INCREASE",
                "DECREASE",
                "JUMP_NOT_ZERO"
        );
    }

    // Generation II instructions (Variable management)
    private static List<String> getGenIIInstructions() {
        return Arrays.asList(
                "ZERO_VARIABLE",
                "CONSTANT_ASSIGNMENT",
                "GOTO_LABEL"
        );
    }

    // Generation III instructions (Advanced jumps)
    private static List<String> getGenIIIInstructions() {
        return Arrays.asList(
                "ASSIGNMENT",
                "JUMP_ZERO",
                "JUMP_EQUAL_CONSTANT",
                "JUMP_EQUAL_VARIABLE"
        );
    }

    // Generation IV instructions (Complex functions)
    private static List<String> getGenIVInstructions() {
        return Arrays.asList(
                "QUOTE",
                "JUMP_EQUAL_FUNCTION"
        );
    }

    /**
     * Returns a formatted string with architecture details.
     */
    @Override
    public String toString() {
        return name() + " (" + creditCost + " credits) - " + description;
    }
}
