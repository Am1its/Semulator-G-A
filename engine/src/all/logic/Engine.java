package all.logic;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

import all.logic.execution.HistoryDTO;
import all.logic.execution.ProgramExecutorImpl;
import all.logic.filemanagement.ProgramLoader;
import all.logic.filemanagement.XMLAnalyzer;
import all.logic.filemanagement.XMLResult;
import all.logic.instruction.*;
import all.logic.label.LabelImpl;
import all.logic.program.*;
import all.logic.variable.Variable;
import all.logic.label.Label;
import main.java.managers.ExecutionSessionManager;
import main.java.managers.InstructionManager;
import main.java.managers.ProgramManager;
import main.java.managers.UserManager;
import main.java.utils.ServletUtils;

import static all.logic.program.Program_DTO.getInstructionTypeName;
import static all.logic.program.Program_DTO.getType;

public class Engine {

    private boolean programLoaded = false;
    private static int runNum = 1;
    private ProgramImpl program;
    private ProgramImpl expandProgram;
    private ProgramImpl runProgram;
    private ProgramEngineDTO programEngineDTO;
    private final LabelFactory labelFactory = new LabelFactory();
    private final VariableFactory variableFactory = new VariableFactory();
    private final Set<Variable> usedWorkVars;
    private final List<String> usedVariables;
    private final List<String> labelsInWork;
    private Map<Variable, Long> endValues;
    private final Set<Label> usedLabels;
    private final List<HistoryDTO> history;

    public Engine() {
        history = new ArrayList<>();
        runNum = 1;
        usedWorkVars = new HashSet<>();
        usedLabels = new HashSet<>();
        usedVariables = new ArrayList<>();
        labelsInWork = new ArrayList<>();
        endValues = new HashMap<>();
    }


    public boolean hasProgramLoaded() {
        return programLoaded;
    }




    public void programLoad(String filename) throws Exception {
        File file = new File(filename);
        if (!file.exists()) {
            throw new FileNotFoundException("File does not exist: " + filename);
        }

        if (!file.canRead()) {
            throw new IOException("Cannot read file (check permissions): " + filename);
        }

        if (!filename.toLowerCase().endsWith(".xml")) {
            throw new Exception("Warning: The file does not have a .xml extension.");
        }

        XMLAnalyzer analyzer = new XMLAnalyzer(filename);
        XMLResult res;
        try {
            res = analyzer.analyze();
        } catch (Exception e) {
            throw new Exception("XML parsing failed: " + e.getMessage(), e);
        }

        if (!res.isValidXml()) {
            throw new Exception("XML file is not valid or malformed.");
        }

        if (!res.isSchemaEndsWithXsd()) {
            throw new Exception("Warning: XML schema missing or does not end with .xsd");
        }

        if (res.getProgramName() == null || res.getProgramName().trim().isEmpty()) {
            throw new Exception("Program name missing or empty in XML. Please provide a valid XML program file.");
        }

        ProgramImpl loadedProgram = ProgramLoader.load(filename, res.getProgramName());
        if (loadedProgram == null) {
            throw new Exception("Failed to load program from file.");
        }

        validateFunctionReferences(loadedProgram);

        this.program = loadedProgram;
        this.expandProgram = loadedProgram;
        usedLabels.clear();
        for (String l : this.program.getLabels()) {
            usedLabels.add(new LabelImpl(Integer.parseInt(l.substring(1))));
        }

        this.programLoaded = true;
    }


    private void validateFunctionReferences(ProgramImpl program) throws Exception {
        Set<String> definedFunctions = new HashSet<>();
        for (Function f : program.getFunctions()) {
            definedFunctions.add(f.getName());
        }

        validateInstructionsForFunctionReferences(program.getInstructions(), definedFunctions, "main program");

        for (Function f : program.getFunctions()) {
            validateInstructionsForFunctionReferences(f.getInstructions(), definedFunctions,
                    "function '" + f.getName() + "'");
        }
    }


    private void validateInstructionsForFunctionReferences(List<Instruction> instructions,
                                                           Set<String> definedFunctions,
                                                           String context) throws Exception {
        for (Instruction instr : instructions) {
            if (instr instanceof Quote) {
                Quote quote = (Quote) instr;
                String functionName = quote.getFunctionName();
                if (!definedFunctions.contains(functionName)) {
                    throw new Exception("Function reference error in " + context + ": " +
                            "Function '" + functionName + "' is referenced but not defined. " +
                            "Available functions: " + String.join(", ", definedFunctions));
                }

                validateFunctionArgumentsInString(quote.getFunctionArguments(), definedFunctions, context);

            } else if (instr instanceof JumpEqualFunction) {
                JumpEqualFunction jef = (JumpEqualFunction) instr;
                String functionName = jef.getFunctionName();
                if (!definedFunctions.contains(functionName)) {
                    throw new Exception("Function reference error in " + context + ": " +
                            "Function '" + functionName + "' is referenced but not defined. " +
                            "Available functions: " + String.join(", ", definedFunctions));
                }

                validateFunctionArgumentsInString(jef.getFunctionArguments(), definedFunctions, context);
            }
        }
    }


    private void validateFunctionArgumentsInString(String functionArguments,
                                                   Set<String> definedFunctions,
                                                   String context) throws Exception {
        if (functionArguments == null || functionArguments.trim().isEmpty()) {
            return;
        }

        String[] tokens = functionArguments.replaceAll("[(),]", " ").split("\\s+");

        for (String token : tokens) {
            token = token.trim();
            if (!token.isEmpty() &&
                    Character.isUpperCase(token.charAt(0)) &&
                    !token.matches("^[xyz]\\d*$") &&
                    !token.equals("EXIT") &&
                    !token.startsWith("CONST")) {

                if (!definedFunctions.contains(token)) {
                    throw new Exception("Function reference error in " + context + ": " +
                            "Function '" + token + "' is referenced in arguments but not defined. " +
                            "Available functions: " + String.join(", ", definedFunctions));
                }
            }

            if (token.startsWith("CONST") && token.length() > 5) {
                if (!definedFunctions.contains(token)) {
                    throw new Exception("Function reference error in " + context + ": " +
                            "Function '" + token + "' is referenced in arguments but not defined. " +
                            "Available functions: " + String.join(", ", definedFunctions));
                }
            }
        }
    }



    public ProgramEngineDTO getProgram() {

        programEngineDTO = new ProgramEngineDTO(program.getName(), program.getInputVariables(), program.getLabels(), program.getInstructions(), program.calculateMaxDegree());
        return programEngineDTO;
    }

    public int getMaxDegree() {
        for(Instruction instr : program.getInstructions()) {
            if(instr.getName().equals("QUOTE")) {
                programEngineDTO.increaseMaxDegree();
                return programEngineDTO.getMaxDegree();
            }

        }
        return programEngineDTO.getMaxDegree();
    }


    public ProgramEngineDTO getExpandedProgram(int degree) {
        ProgramImpl expanded = new ProgramImpl(expandProgram.getName());
        if (degree == 0) {
            ProgramEngineDTO output = new ProgramEngineDTO(expandProgram.getName(), expandProgram.getInputVariables(), expandProgram.getLabels(), expandProgram.getInstructions(), expandProgram.calculateMaxDegree());
            runProgram = expandProgram;
            expandProgram = program;
            resetVariablesAndLabels();
            return output;
        }
        if (degree > 0) {
            int num = 1;
            for (Instruction instr : expandProgram.getInstructions()) {
                if (instr instanceof SyntheticInstruction) {

                    num = expandInstruction(expanded, ((SyntheticInstruction) instr).expand(usedWorkVars, usedLabels, labelFactory, variableFactory), num);

                } else {
                    instr.setInstructionNumber(num);
                    num++;
                    expanded.addInstruction(instr);
                }

            }
            expandProgram = expanded;

            return getExpandedProgram(degree - 1);


        }
        return new ProgramEngineDTO(expanded.getName(), expanded.getInputVariables(), expanded.getLabels(), expanded.getInstructions(), expanded.calculateMaxDegree());

    }



    public Map<Variable, Long> run(int degree, List<Long> inputs) {
        for (String l : program.getLabels())
            usedLabels.add(new LabelImpl(Integer.parseInt(l.substring(1))));

        getExpandedProgram(degree);
        ProgramExecutorImpl runner = new ProgramExecutorImpl(runProgram);


        long yResult = runner.run(inputs.toArray(new Long[0]));
        HistoryDTO hist = new HistoryDTO(runNum, degree, runner.getInputVariables(), yResult, runner.getTotalCycles());
        history.add(hist);
        runNum++;

        endValues = runner.getVariableValues();

        return endValues;

    }


    public List<HistoryDTO> getHistory() {
        return history;
    }

    public int expandInstruction(ProgramImpl p, List<Instruction> instructions, int num) {
        for (Instruction instruction : instructions) {
            instruction.setInstructionNumber(num);
            num++;
            p.addInstruction(instruction);
        }
        return num;
    }

    public List<String> getInputVariables() {
        return programEngineDTO.getInputVariables();
    }


    public void resetVariablesAndLabels() {
        usedVariables.clear();
        labelsInWork.clear();
        for(Variable var :usedWorkVars)
            usedVariables.add(var.getRepresentation());
        for(Label label :usedLabels)
            labelsInWork.add(label.getLabelRepresentation());
        labelFactory.reset();
        variableFactory.reset();
        usedLabels.clear();
        usedWorkVars.clear();

        for (String l : this.program.getLabels()) {
            usedLabels.add(new LabelImpl(Integer.parseInt(l.substring(1))));
        }
    }

    public List<String> getUsedLabels() {
        if(labelsInWork.isEmpty())
            return programEngineDTO.getLabels();
        List<String> temp = new ArrayList<>();
        for(String label: labelsInWork)
            temp.add(label);
        labelsInWork.clear();
        return temp;
    }

    public ProgramImpl getProgramImpl(){
        if(runProgram == null)
            return program;
        return runProgram;
    }

    public List<String> getUsedWorkVars() {
        if(labelsInWork.isEmpty()) {
            for(Variable var : endValues.keySet())
                usedVariables.add(var.getRepresentation());
        }
        List<String> temp = new ArrayList<>();
        for(String var: usedVariables)
            temp.add(var);
        usedVariables.clear();
        return temp;
    }

    public List<Function> getFunctions() {
        return program.getFunctions();
    }

    /**
     * Load program from XML content
     */
    public void programLoad(String username, String filename,String path) throws Exception {
        //ג… Extract program name
        String programName = filename.replace(".xml", "");

        programLoad(path);

        // ג… Get program metadata
        int basicInstructions = program.getBasicInstructions();
        int maxDegree = program.calculateMaxDegree();

        // ג… Collect function names from program
        Set<String> functionNames = new HashSet<>();
        for (Function function : program.getFunctions()) {
            functionNames.add(function.getName());

            // ג… Also save each function to ProgramManager
            ProgramManager.getInstance().addFunction(
                    function.getName(),
                    programName,
                    username,
                    function.getBasicInstructions(),
                    function.calculateMaxDegree()
            );
        }

        // ג… Update UserManager
       System.out.println("Program loaded: " + programName + ", max degree: " + maxDegree+ "real" + program.calculateMaxDegree());
        InstructionManager.getInstance().addEngineProgram(programName,program.getLabels(),getInstructionsDTO(program.getInstructions()),program.getInputVariables(),program.calculateMaxDegree());
        UserManager.getInstance().addUser(username);
        ProgramManager.getInstance().addProgram(programName, username, basicInstructions, maxDegree);
        UserManager.getInstance().addProgramToUser(username, programName);
        UserManager.getInstance().addProgramWithFunctions(username, programName, functionNames);


    }

    /**
     * Count instructions by architecture level
     */
    public Map<Integer, Integer> countInstructionsByArchitecture(Program program) {
        Map<Integer, Integer> counts = new HashMap<>();
        counts.put(1, 0);
        counts.put(2, 0);
        counts.put(3, 0);
        counts.put(4, 0);

        for (Function function : program.getFunctions()) {
            for (Instruction instruction : function.getInstructions()) {
                int archLevel = instruction.getArchitecture();
                counts.put(archLevel, counts.get(archLevel) + 1);
            }
        }

        return counts;
    }

    /**
     * Find minimum architecture required for program
     */
    public int getMinimumArchitectureRequired(Program program) {
        int minArch = 1;

        for (Function function : program.getFunctions()) {
            for (Instruction instruction : function.getInstructions()) {
                minArch = Math.max(minArch, instruction.getArchitecture());
            }
        }

        return minArch;
    }

    public int getCreditsCost(){
        int credits=0;
        for(Instruction instruction : runProgram.getInstructions()){
            credits+= instruction.getCost();
        }
        return credits;
    }
  // ✅ ADD: Null check here!
    public List<InstructionDTO> getInstructionsDTO(List<Instruction> instructions) {
        if (instructions == null) {
            System.err.println("ERROR: Instructions list is null in ProgramEngineDTO!");
            return new ArrayList<>();
        }

        int instructionNumber = 1;
        List<InstructionDTO> instructionDTOs = new ArrayList<>();

        for (Instruction instruction : instructions) {
            char type = getType(instruction);
            instruction.setInstructionNumber(instructionNumber);
            int architecture = instruction.getArchitecture();
            String instructionType = getInstructionTypeName(instruction);

            InstructionDTO instructionDTO = new InstructionDTO(
                    instruction.getInstructionNumber(),
                    type,
                    instruction.getLabel(),
                    instruction.toString(),
                    instruction.cycles(),
                    changeToDTO(instruction.getParent()),
                    architecture,
                    instructionType
            );

            instructionNumber++;
            instructionDTOs.add(instructionDTO);

        }
        return instructionDTOs;
    }

    public static String getInstructionTypeName(Instruction instruction) {
        if (instruction == null) return "UNKNOWN";
        String className = instruction.getClass().getSimpleName();
        return className.toUpperCase();
    }


    public static char getType(Instruction inst) {
        if (inst instanceof SyntheticInstruction)
            return 'S';
        else
            return 'B';
    }



    public static InstructionDTO changeToDTO(Instruction instruction) {
        if (instruction != null) {
            char type = getType(instruction);

            // ג… GET VALUES FIRST
            int architecture = instruction.getArchitecture();
            String instructionType = getInstructionTypeName(instruction);

            // NOW create the DTO
            return new InstructionDTO(
                    instruction.getInstructionNumber(),
                    type,
                    instruction.getLabel(),
                    instruction.toString(),
                    instruction.cycles(),
                    changeToDTO(instruction.getParent()),
                    architecture,  // ג… NOW it's ready
                    instructionType  // ג… NOW it's ready (fixed typo)
            );
        }
        return null;
    }

    // ✅ NEW: Get ProgramEngineDTO
    public ProgramEngineDTO getProgramEngineDTO() {
        if (program == null) {
            System.err.println("ERROR: Program is null in getProgramEngineDTO()");
            return null;
        }

        if (programEngineDTO == null) {
            programEngineDTO = new ProgramEngineDTO(
                    program.getName(),
                    program.getInputVariables(),
                    program.getLabels(),
                    program.getInstructions(),
                    program.calculateMaxDegree()
            );
        }

        return programEngineDTO;
    }


}


