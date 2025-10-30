package main.java.managers;

import all.logic.instruction.Instruction;
import all.logic.program.ProgramEngineDTO;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InstructionManager {
    private static final InstructionManager instance = new InstructionManager();
    private final Map<String, ProgramEngineDTO> programDTOs = new ConcurrentHashMap<>();
    private final Map<String, List<Instruction>> Instructions = new ConcurrentHashMap<>();


    public void addEngineProgram(String name, List<String> labels,List<Instruction> instructions, List<String> variables,int maxDegree) {
        ProgramEngineDTO dto = new ProgramEngineDTO(name, variables ,labels,instructions, maxDegree);
        programDTOs.put(name, dto);
    }

    public static InstructionManager getInstance() {
        return instance;
    }

    public Map<String,ProgramEngineDTO> getProgramDTOs() {
        return programDTOs;
    }
}