package main.java.managers;

import all.logic.Engine;
import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.program.Program;
import all.logic.program.ProgramEngineDTO;
import all.logic.program.Program_DTO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InstructionManager {
    private static final InstructionManager instance = new InstructionManager();
    private Map<String,String> pathMap = new ConcurrentHashMap<>();
    private final List<Program_DTO> programDTOs = new ArrayList<>();



    public void addEngineProgram(String name, List<String> labels, List<InstructionDTO> instructions, List<String> variables, int maxDegree) {
        Program_DTO dto = new Program_DTO(name, variables ,labels,instructions, maxDegree);
        programDTOs.add(dto);
    }

    public static InstructionManager getInstance() {

        return instance;
    }

    public Program_DTO getExpandedprogram(int degree, String programName) throws Exception {
        Engine engine = new Engine();
        engine.programLoad(pathMap.get(programName));
        ProgramEngineDTO p = engine.getExpandedProgram(degree);
        return new Program_DTO(p.getProgramName(),p.getInputVariables(),p.getLabels(),p.getInstructionsDTO(),p.getMaxDegree());

    }
  public void addProgramPath(String filename,String path) {
        pathMap.put(filename,path);
  }

    public List<Program_DTO> getProgramDTOs() {
       return programDTOs;
    }
}