package main.java.managers;

import all.logic.instruction.Instruction;
import all.logic.program.Program;
import all.logic.program.ProgramImpl;
import all.logic.program.Function;
import dto.FunctionDTO;
import dto.ProgramDTO;
import dto.StatisticsDTO;
import all.logic.program.ProgramEngineDTO;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ProgramManager - Task 3 Updated
 * Now stores both metadata AND actual Program/Function objects
 */
public class ProgramManager {

    private static final ProgramManager instance = new ProgramManager();

    public static ProgramManager getInstance() {
        return instance;
    }

    // STORAGE
    // Metadata storage (existing)
    private final Map<String, ProgramInfo> programs = new ConcurrentHashMap<>();
    private final Map<String,ProgramEngineDTO> programDTOs = new ConcurrentHashMap<>();
    private final Map<String, FunctionInfo> functions = new ConcurrentHashMap<>();
    private final List<ExecutionInfo> executionHistory = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger executionCounter = new AtomicInteger(0);

    // NEW: Actual object storage
    private final Map<String, ProgramImpl> programObjects = new ConcurrentHashMap<>();
    private final Map<String, Function> functionObjects = new ConcurrentHashMap<>();

    // ===== INNER CLASSES =====

    private static class ProgramInfo {
        private final String programName;
        private final String owner;
        private final int basicInstructions;
        private final int maxDegree;
        private int executionCount;

        public ProgramInfo(String programName, String owner, int basicInstructions, int maxDegree) {
            this.programName = programName;
            this.owner = owner;
            this.basicInstructions = basicInstructions;
            this.maxDegree = maxDegree;
            this.executionCount = 0;
        }

        public String getProgramName() { return programName; }
        public String getOwner() { return owner; }
        public int getBasicInstructions() { return basicInstructions; }
        public int getMaxDegree() { return maxDegree; }
        public int getExecutionCount() { return executionCount; }
        public void incrementExecutionCount() { executionCount++; }
    }

    private static class FunctionInfo {
        private final String functionName;
        private final String programName;
        private final String owner;
        private final int basicInstructions;
        private final int maxDegree;

        public FunctionInfo(String functionName, String programName, String owner,
                            int basicInstructions, int maxDegree) {
            this.functionName = functionName;
            this.programName = programName;
            this.owner = owner;
            this.basicInstructions = basicInstructions;
            this.maxDegree = maxDegree;
        }

        public String getFunctionName() { return functionName; }
        public String getProgramName() { return programName; }
        public String getOwner() { return owner; }
        public int getBasicInstructions() { return basicInstructions; }
        public int getMaxDegree() { return maxDegree; }
    }

    private static class ExecutionInfo {
        private final String username;
        private final String programName;
        private final long result;
        private final int cycles;
        private final long timestamp;

        public ExecutionInfo(String username, String programName, long result, int cycles) {
            this.username = username;
            this.programName = programName;
            this.result = result;
            this.cycles = cycles;
            this.timestamp = System.currentTimeMillis();
        }

        public String getUsername() { return username; }
        public String getProgramName() { return programName; }
        public long getResult() { return result; }
        public int getCycles() { return cycles; }
        public long getTimestamp() { return timestamp; }
    }

    // ===== PROGRAM MANAGEMENT =====

    public void addProgram(String programName, String owner, int basicInstructions, int maxDegree) {
        programs.put(programName, new ProgramInfo(programName, owner, basicInstructions, maxDegree));
    }

    public void addFunction(String functionName, String programName, String owner,
                            int basicInstructions, int maxDegree) {
        String key = programName + ":" + functionName;
        functions.put(key, new FunctionInfo(functionName, programName, owner, basicInstructions, maxDegree));
    }

    // ✅ NEW: Retrieve Program (returns Program interface, not ProgramImpl)
    public Program getProgram(String programName) {
        return programObjects.get(programName);
    }

    // ✅ NEW: Retrieve actual ProgramImpl object (for cases that specifically need ProgramImpl)
    public ProgramImpl getProgramImpl(String programName) {
        return programObjects.get(programName);
    }

    // NEW: Store actual Function object
    public void addFunctionObject(String functionKey, Function function) {
        functionObjects.put(functionKey, function);
    }

    // NEW: Retrieve actual Function object
    public Function getFunctionByKey(String functionKey) {
        return functionObjects.get(functionKey);
    }

    // ===== PROGRAM RETRIEVAL WITH SETTERS =====

    public List<ProgramDTO> getProgramsByUser(String username) {
        List<ProgramDTO> userPrograms = new ArrayList<>();
        for (ProgramInfo info : programs.values()) {
            if (info.getOwner().equals(username)) {
                // ✅ USE SETTERS instead of constructor
                ProgramDTO dto = new ProgramDTO();
                dto.setProgramName(info.getProgramName());
                dto.setBasicInstructions(info.getBasicInstructions());
                dto.setMaxDegree(info.getMaxDegree());
                dto.setExecuteNums(info.getExecutionCount());
                userPrograms.add(dto);
            }
        }
        return userPrograms;
    }

    public List<FunctionDTO> getFunctionsByProgram(String programName) {
        List<FunctionDTO> programFunctions = new ArrayList<>();
        for (FunctionInfo info : functions.values()) {
            if (info.getProgramName().equals(programName)) {
                // ✅ USE SETTERS instead of constructor
                FunctionDTO dto = new FunctionDTO();
                dto.setFunctionName(info.getFunctionName());
                dto.setProgramName(info.getProgramName());
                dto.setBasicInstructions(info.getBasicInstructions());
                dto.setMaxDegree(info.getMaxDegree());
                programFunctions.add(dto);
            }
        }
        return programFunctions;
    }

    public ProgramDTO getProgramDTOByName(String programName) {
        ProgramInfo info = programs.get(programName);
        if (info != null) {
            // ✅ USE SETTERS instead of constructor
            ProgramDTO dto = new ProgramDTO();
            dto.setProgramName(info.getProgramName());
            dto.setBasicInstructions(info.getBasicInstructions());
            dto.setMaxDegree(info.getMaxDegree());
            dto.setExecuteNums(info.getExecutionCount());
            return dto;
        }
        return null;
    }

    public FunctionDTO getFunctionDTO(String programName, String functionName) {
        String key = programName + ":" + functionName;
        FunctionInfo info = functions.get(key);
        if (info != null) {
            // ✅ USE SETTERS instead of constructor
            FunctionDTO dto = new FunctionDTO();
            dto.setFunctionName(info.getFunctionName());
            dto.setProgramName(info.getProgramName());
            dto.setBasicInstructions(info.getBasicInstructions());
            dto.setMaxDegree(info.getMaxDegree());
            return dto;
        }
        return null;
    }

    // ✅ NEW: Get ALL programs
    public List<ProgramDTO> getAllPrograms() {
        List<ProgramDTO> allPrograms = new ArrayList<>();
        for (ProgramInfo info : programs.values()) {
            ProgramDTO dto = new ProgramDTO();
            dto.setProgramName(info.getProgramName());
            dto.setBasicInstructions(info.getBasicInstructions());
            dto.setMaxDegree(info.getMaxDegree());
            dto.setExecuteNums(info.getExecutionCount());
            allPrograms.add(dto);
        }
        return allPrograms;
    }

    // ✅ NEW: Get ALL functions
    public List<FunctionDTO> getAllFunctions() {
        List<FunctionDTO> allFunctions = new ArrayList<>();
        for (FunctionInfo info : functions.values()) {
            FunctionDTO dto = new FunctionDTO();
            dto.setFunctionName(info.getFunctionName());
            dto.setProgramName(info.getProgramName());
            dto.setBasicInstructions(info.getBasicInstructions());
            dto.setMaxDegree(info.getMaxDegree());
            allFunctions.add(dto);
        }
        return allFunctions;
    }

    // ===== STATISTICS =====

    public void recordExecution(String username, String programName, long result, int cycles) {
        executionHistory.add(new ExecutionInfo(username, programName, result, cycles));

        // Increment program execution count
        ProgramInfo info = programs.get(programName);
        if (info != null) {
            info.incrementExecutionCount();
        }
    }

    public List<StatisticsDTO> getExecutionStatistics(String username) {
        List<StatisticsDTO> stats = new ArrayList<>();
        Map<String, Integer> programExecutions = new HashMap<>();

        for (ExecutionInfo exec : executionHistory) {
            if (exec.getUsername().equals(username)) {
                programExecutions.put(
                        exec.getProgramName(),
                        programExecutions.getOrDefault(exec.getProgramName(), 0) + 1
                );
            }
        }

        for (Map.Entry<String, Integer> entry : programExecutions.entrySet()) {
            // ✅ USE SETTERS instead of constructor
            StatisticsDTO dto = new StatisticsDTO();
            dto.setName(entry.getKey());
            //dto.setExecutionCount(entry.getValue());
            stats.add(dto);
        }

        return stats;
    }

    public List<ExecutionInfo> getExecutionHistory() {
        return new ArrayList<>(executionHistory);
    }

    public int getTotalExecutions() {
        return executionCounter.get();
    }

    // ===== QUERIES =====

    public boolean programExists(String programName) {
        return programs.containsKey(programName);
    }

    public boolean functionExists(String programName, String functionName) {
        String key = programName + ":" + functionName;
        return functions.containsKey(key);
    }

    public int getProgramCount() {
        return programs.size();
    }

    public int getFunctionCount() {
        return functions.size();
    }

    public void addEngineProgram(String name, List<String> labels,List<Instruction> instructions, List<String> variables,int maxDegree) {
        ProgramEngineDTO dto = new ProgramEngineDTO(name, variables ,labels,instructions, maxDegree);
        programDTOs.put(name, dto);
    }

    public void addProgramObject(String programName, ProgramImpl program) {
        programObjects.put(programName, program);
        System.out.println("✅ Program object stored in ProgramManager: " + programName);
    }


    // ===== RESET =====

    public void clear() {
        programs.clear();
        functions.clear();
        executionHistory.clear();
        programObjects.clear();
        functionObjects.clear();
        executionCounter.set(0);
    }
}
