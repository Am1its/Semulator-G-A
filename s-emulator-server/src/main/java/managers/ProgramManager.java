package main.java.managers;

import dto.FunctionDTO;
import dto.ProgramDTO;
import dto.StatisticsDTO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ProgramManager {
    private static final ProgramManager instance = new ProgramManager();
    public static ProgramManager getInstance() {
        return instance;
    }

    // Thread-safe storage
    private final Map<String, ProgramInfo> programs = new ConcurrentHashMap<>();
    private final Map<String, FunctionInfo> functions = new ConcurrentHashMap<>();
    private final List<ExecutionRecord> executionHistory = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger executionCounter = new AtomicInteger(0);

    // Inner classes for storage (לא צריכים את program.Program/Function!)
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
    }

    private static class ExecutionRecord {
        private final int runNumber;
        private final String type; // "PROGRAM" or "FUNCTION"
        private final String name;
        private final int generation;
        private final int runDegree;
        private final int yResult;

        public ExecutionRecord(int runNumber, String type, String name,
                               int generation, int runDegree, int yResult) {
            this.runNumber = runNumber;
            this.type = type;
            this.name = name;
            this.generation = generation;
            this.runDegree = runDegree;
            this.yResult = yResult;
        }
    }

    // ==================== PROGRAM MANAGEMENT ====================

    /**
     * Add a program (Engine calls this with metadata)
     */
    public synchronized void addProgram(String programName, String owner,
                                        int basicInstructions, int maxDegree) {
        programs.put(programName, new ProgramInfo(programName, owner, basicInstructions, maxDegree));
    }

    /**
     * Check if program exists
     */
    public boolean programExists(String programName) {
        return programs.containsKey(programName);
    }

    /**
     * Get all programs as DTOs
     */
    public List<ProgramDTO> getAllPrograms() {
        List<ProgramDTO> programDataList = new ArrayList<>();

        for (ProgramInfo info : programs.values()) {
            ProgramDTO data = new ProgramDTO();
            data.setProgramName(info.programName);
            data.setUserName(info.owner);
            data.setBasicInstructions(info.basicInstructions);
            data.setMaxDegree(info.maxDegree);
            //data.setExecuteCount(info.executionCount);

            programDataList.add(data);
        }

        return programDataList;
    }

    /**
     * Record program execution
     */
    public synchronized void recordProgramExecution(String programName) {
        ProgramInfo info = programs.get(programName);
        if (info != null) {
            info.executionCount++;
        }
    }

    // ==================== FUNCTION MANAGEMENT ====================

    /**
     * Add a function (Engine calls this with metadata)
     */
    public synchronized void addFunction(String functionName, String programName, String owner,
                                         int basicInstructions, int maxDegree) {
        String functionKey = programName + "." + functionName;
        functions.put(functionKey, new FunctionInfo(
                functionName, programName, owner, basicInstructions, maxDegree));
    }

    /**
     * Get all functions as DTOs
     */
    public List<FunctionDTO> getAllFunctions() {
        List<FunctionDTO> functionDataList = new ArrayList<>();

        for (FunctionInfo info : functions.values()) {
            FunctionDTO data = new FunctionDTO();
            data.setFunctionName(info.functionName);
            data.setProgramName(info.programName);
            data.setUserName(info.owner);
            data.setBasicInstructions(info.basicInstructions);
            data.setMaxDegree(info.maxDegree);

            functionDataList.add(data);
        }

        return functionDataList;
    }

    /**
     * Get function count for a user
     */
    public int getFunctionCountForUser(String username) {
        return (int) functions.values().stream()
                .filter(f -> f.owner.equals(username))
                .count();
    }

    // ==================== EXECUTION STATISTICS ====================

    /**
     * Record execution statistics
     */
    public synchronized void recordExecution(String type, String name,
                                             int generation, int runDegree, int yResult) {
        int runNumber = executionCounter.incrementAndGet();
        executionHistory.add(new ExecutionRecord(runNumber, type, name,
                generation, runDegree, yResult));
    }

    /**
     * Get all execution statistics as DTOs
     */
    public List<StatisticsDTO> getAllStatistics() {
        List<StatisticsDTO> statsList = new ArrayList<>();

        synchronized (executionHistory) {
            for (ExecutionRecord record : executionHistory) {
                StatisticsDTO data = new StatisticsDTO();
                data.setRunNum(record.runNumber);
                data.setType(record.type);
                data.setName(record.name);
                data.setGeneration(record.generation);
                data.setRunDegree(record.runDegree);
               // data.setyResult(record.yResult);

                statsList.add(data);
            }
        }

        return statsList;
    }

    /**
     * Clear all data (for testing)
     */
    public synchronized void clearAll() {
        programs.clear();
        functions.clear();
        executionHistory.clear();
        executionCounter.set(0);
    }

    /**
     * Get total program count
     */
    public int getProgramCount() {
        return programs.size();
    }

    /**
     * Get total function count
     */
    public int getFunctionCount() {
        return functions.size();
    }
}
