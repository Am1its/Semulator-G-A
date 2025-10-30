package main.java.managers;

import all.logic.instruction.Instruction;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InstructionManager {
    private static final InstructionManager instance = new InstructionManager();

    private final Map<String, List<Instruction>> Instructions = new ConcurrentHashMap<>();


    public void addInstruction(String programName, List<Instruction> instructions) {
        Instructions.put(programName, instructions);
    }

    public static InstructionManager getInstance() {
        return instance;
    }

    public List<Instruction> getInstructions(String programName) {
        return Instructions.get(programName);
    }
    }
