package main.java.managers;

import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.program.ProgramEngineDTO;
import all.logic.program.Program_DTO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InstructionManager {
    private static final InstructionManager instance = new InstructionManager();
    private final List<Program_DTO> programDTOs = new ArrayList<>();



    public void addEngineProgram(String name, List<String> labels, List<InstructionDTO> instructions, List<String> variables, int maxDegree) {
        Program_DTO dto = new Program_DTO(name, variables ,labels,instructions, maxDegree);
        for(InstructionDTO instructionDTO : instructions) {
            System.out.println("d: "+ instructionDTO.getCommand());
        }
       programDTOs.add(dto);
    }

    public static InstructionManager getInstance() {

        System.out.println("getInstance() -> ID=" + System.identityHashCode(instance));
        return instance;
    }



    public List<Program_DTO> getProgramDTOs() {
        System.out.println("scheck\n" + programDTOs.get(0).getMaxDegree());
       return programDTOs;
    }
}