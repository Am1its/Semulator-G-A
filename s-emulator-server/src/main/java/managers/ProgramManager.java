/*



package main.java.managers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

//import all.logic.program.ProgramDTO;
import main.java.dto.UserDTO;
import all.logic.*;


import java.util.*;



     //Manages all programs and their execution on the server

public class ProgramManager {
    private static ProgramManager instance;
    private final Map<String, ProgramDTO> programs; // programName -> ProgramDTO
    private final Engine engine;

    private ProgramManager() {
        programs = new ConcurrentHashMap<>();
        engine = new Engine();
    }

    public static synchronized ProgramManager getInstance() {
        if (instance == null) {
            instance = new ProgramManager();
        }
        return instance;
    }


     // Loads a program from XML string

    public boolean loadProgram(String programName, String xmlContent, String uploaderUsername) {
        try {
            engine.programLoad(xmlContent);

            ProgramDTO programDTO = new ProgramDTO();
            programDTO.setProgramName(programName);
            programDTO.setOwner(uploaderUsername);
            programDTO.setFunctionCount(engine.getAvailableFunctions().size());

            programs.put(programName, programDTO);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


     //Gets all available programs

    public List<ProgramDTO> getAllPrograms() {
        return new ArrayList<>(programs.values());
    }


        //Gets specific program by name

    public ProgramDTO getProgram(String programName) {
        return programs.get(programName);
    }


     //Gets all available functions from loaded programs
    public List<String> getAllFunctions() {
        return new ArrayList<>(engine.getAvailableFunctions().keySet());
    }

        //Gets the Engine instance for execution
    public Engine getEngine() {
        return engine;
    }
}

*/
