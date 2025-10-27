package all.logic.instruction;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Architecture Enum - Defines different processor architectures (I-IV)
 * Each architecture supports a specific set of instructions with different costs
 *
 * Hierarchy: Each generation includes all capabilities of previous generations
 * I (5 credits) → II (100 credits) → III (500 credits) → IV (1000 credits)
 */
public enum Architecture {

    // ==================== ARCHITECTURE DEFINITIONS ====================

    ARCHITECTURE_I(1, 5, new String[]{
            "NEUTRAL",
            "INCREASE",
            "DECREASE",
            "JUMP_NOT_ZERO"
    }),

    ARCHITECTURE_II(2, 100, new String[]{
            "NEUTRAL",
            "INCREASE",
            "DECREASE",
            "JUMP_NOT_ZERO",
            "ZERO_VARIABLE",
            "CONSTANT_ASSIGNMENT",
            "GOTO_LABEL"
    }),

    ARCHITECTURE_III(3, 500, new String[]{
            "NEUTRAL",
            "INCREASE",
            "DECREASE",
            "JUMP_NOT_ZERO",
            "ZERO_VARIABLE",
            "CONSTANT_ASSIGNMENT",
            "GOTO_LABEL",
            "ASSIGNMENT",
            "JUMP_ZERO",
            "JUMP_EQUAL_CONSTANT",
            "JUMP_EQUAL_VARIABLE"
    }),

    ARCHITECTURE_IV(4, 1000, new String[]{
            "NEUTRAL",
            "INCREASE",
            "DECREASE",
            "JUMP_NOT_ZERO",
            "ZERO_VARIABLE",
            "CONSTANT_ASSIGNMENT",
            "GOTO_LABEL",
            "ASSIGNMENT",
            "JUMP_ZERO",
            "JUMP_EQUAL_CONSTANT",
            "JUMP_EQUAL_VARIABLE",
            "QUOTE",
            "JUMP_EQUAL_FUNCTION"
    });

    // ==================== FIELDS ====================

    private final int level;              // 1, 2, 3, 4
    private final int creditCost;         // Cost per execution
    private final Set<String> supportedInstructions;  // Instructions supported

    // Static map for quick lookup
    private static final Map<Integer, Architecture> LEVEL_MAP = new HashMap<>();
    private static final Map<String, Architecture> NAME_MAP = new HashMap<>();

    static {
        for (Architecture arch : Architecture.values()) {
            LEVEL_MAP.put(arch.level, arch);
            NAME_MAP.put(arch.name(), arch);
        }
    }

    // ==================== CONSTRUCTOR ====================

    Architecture(int level, int creditCost, String[] instructions) {
        this.level = level;
        this.creditCost = creditCost;
        this.supportedInstructions = new HashSet<>(Arrays.asList(instructions));
    }

    // ==================== GETTERS ====================

    public int getLevel() {
        return level;
    }

    public int getCreditCost() {
        return creditCost;
    }

    public Set<String> getSupportedInstructions() {
        return new HashSet<>(supportedInstructions);  // Return copy
    }

    // ==================== QUERY METHODS ====================

    /**
     * Check if this architecture supports a specific instruction
     */
    public boolean supportsInstruction(String instructionType) {
        return supportedInstructions.contains(instructionType);
    }

    /**
     * Check if this architecture supports all instructions in a collection
     */
    public boolean supportsAllInstructions(Set<String> instructions) {
        return supportedInstructions.containsAll(instructions);
    }

    /**
     * Get Roman numeral representation of architecture level
     */
    public String toRoman() {
        switch (level) {
            case 1: return "I";
            case 2: return "II";
            case 3: return "III";
            case 4: return "IV";
            default: return "UNKNOWN";
        }
    }

    // ==================== STATIC UTILITY METHODS ====================

    /**
     * Get Architecture by level (1-4)
     */
    public static Architecture getByLevel(int level) {
        Architecture arch = LEVEL_MAP.get(level);
        if (arch == null) {
            throw new IllegalArgumentException("Invalid architecture level: " + level + ". Must be 1-4.");
        }
        return arch;
    }

    /**
     * Find minimum architecture level that supports all given instructions
     * Returns Architecture I if all instructions are basic
     * Returns null if no architecture supports all instructions
     */
    public static Architecture findMinimumSupportingArchitecture(Set<String> requiredInstructions) {
        // Start from Architecture I and check each level
        for (Architecture arch : new Architecture[]{
                ARCHITECTURE_I, ARCHITECTURE_II, ARCHITECTURE_III, ARCHITECTURE_IV
        }) {
            if (arch.supportsAllInstructions(requiredInstructions)) {
                return arch;
            }
        }
        return null;  // No architecture supports all instructions
    }

    /**
     * Get all instructions unique to this architecture (not in lower levels)
     */
    public Set<String> getUniqueInstructions() {
        Set<String> unique = new HashSet<>(supportedInstructions);

        // Remove instructions from lower level architectures
        if (level > 1) {
            Architecture lowerArch = getByLevel(level - 1);
            unique.removeAll(lowerArch.getSupportedInstructions());
        }

        return unique;
    }

    /**
     * Get all instructions added from one level to the next
     */
    public static String[] getInstructionsByLevel(int level) {
        return switch (level) {
            case 1 -> new String[]{"NEUTRAL", "INCREASE", "DECREASE", "JUMP_NOT_ZERO"};
            case 2 -> new String[]{"ZERO_VARIABLE", "CONSTANT_ASSIGNMENT", "GOTO_LABEL"};
            case 3 -> new String[]{"ASSIGNMENT", "JUMP_ZERO", "JUMP_EQUAL_CONSTANT", "JUMP_EQUAL_VARIABLE"};
            case 4 -> new String[]{"QUOTE", "JUMP_EQUAL_FUNCTION"};
            default -> new String[]{};
        };
    }

    // ==================== QUERY STATISTICS ====================

    /**
     * Count how many instructions are supported
     */
    public int getSupportedInstructionCount() {
        return supportedInstructions.size();
    }

    /**
     * Get total cost to execute on this architecture
     * @param cycleCount Number of cycles to execute
     * @return Total credits = base cost + (cycles * 1 credit per cycle)
     */
    public int calculateTotalCost(int cycleCount) {
        return creditCost + cycleCount;  // 1 cycle = 1 credit
    }

    @Override
    public String toString() {
        return "Architecture " + toRoman() +
                " (Level " + level +
                ", Cost: " + creditCost + " credits" +
                ", Instructions: " + supportedInstructions.size() + ")";
    }
}
