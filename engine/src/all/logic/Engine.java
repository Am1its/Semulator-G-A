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
import all.logic.instruction.Instruction;
import all.logic.instruction.SyntheticInstruction;
import all.logic.label.LabelImpl;
import all.logic.program.LabelFactory;
import all.logic.program.ProgramDTO;
import all.logic.program.ProgramImpl;
import all.logic.program.VariableFactory;
import all.logic.variable.Variable;
import all.logic.label.Label;

public class Engine {
    private boolean programLoaded = false;
    private static int runNum = 1;
    private ProgramImpl program;
    private ProgramImpl expandProgram;
    private ProgramImpl runProgram;
    private ProgramDTO programDTO;
    private final LabelFactory labelFactory = new LabelFactory();
    private final VariableFactory variableFactory = new VariableFactory();
    private final Set<Variable> usedWorkVars;
    private final Set<Label> usedLabels;
    private final List<HistoryDTO> history;

    public Engine() {
        history = new ArrayList<>();
        runNum = 1;
        usedWorkVars = new HashSet<>();
        usedLabels = new HashSet<>();
    }


    public boolean hasProgramLoaded() {
        return programLoaded;
    }

          /*
    public void programLoad(String filename) {
        XMLAnalyzer ana = new XMLAnalyzer(filename);
        res = ana.analyze();
        if (res.isValidXml() && res.isSchemaEndsWithXml()) {
            programLoaded = true;
            ProgramLoader loader = new ProgramLoader();
            program = loader.load(filename, res.getProgramName());
            expandProgram = program;
            for (String l : program.getLabels())
                usedLabels.add(new LabelImpl(Integer.parseInt(l.substring(1))));
        }
    }
           */

    public ProgramDTO getProgram() {

        programDTO = new ProgramDTO(program.getName(), program.getInputVariables(), program.getLabels(), program.getInstructions(), program.calculateMaxDegree());
        return programDTO;
    }

    public int getMaxDegree() {
        return programDTO.getMaxDegree();
    }


    public ProgramDTO getExpandedProgram(int degree) {
        ProgramImpl expanded = new ProgramImpl(expandProgram.getName());
        if (degree == 0) {
            ProgramDTO x = new ProgramDTO(expandProgram.getName(), expandProgram.getInputVariables(), expandProgram.getLabels(), expandProgram.getInstructions(), expandProgram.calculateMaxDegree());
            runProgram = expandProgram;
            expandProgram = program;
            return x;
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
        return new ProgramDTO(expanded.getName(), expanded.getInputVariables(), expanded.getLabels(), expanded.getInstructions(), expanded.calculateMaxDegree());

    }

    public Map<Variable, Long> run(int degree, List<Long> inputs) {
        labelFactory.reset();
        getExpandedProgram(degree);
        ProgramExecutorImpl runner = new ProgramExecutorImpl(runProgram);


        long yResult = runner.run(inputs.toArray(new Long[0]));
        HistoryDTO hist = new HistoryDTO(runNum, degree, runner.getInputVariables(), yResult, runner.getTotalCycles());
        history.add(hist);
        runNum++;
        Map<Variable, Long> endValues;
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
        return programDTO.getInputVariables();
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
            System.out.println("Warning: The file does not have a .xml extension, please verify this is the correct program file.");
        }

        XMLAnalyzer ana = new XMLAnalyzer(filename);
        XMLResult res = ana.analyze();

        if (!res.isValidXml()) {
            throw new Exception("XML file is invalid or malformed.");
        }

        if (!res.isSchemaEndsWithXml()) {
            System.out.println("Warning: XML Schema is missing or not ending with .xsd");
        }

        if (res.getProgramName() == null || res.getProgramName().trim().isEmpty()) {
            throw new Exception("Program name is missing or empty in the XML. Please provide a valid program XML.");
        }

        ProgramImpl loadedProgram = ProgramLoader.load(filename, res.getProgramName());
        if (loadedProgram == null) {
            throw new Exception("Failed to parse program instructions from the XML.");
        }

        this.program = loadedProgram;
        this.expandProgram = loadedProgram;
        this.programLoaded = true;

        // Update used labels
        usedLabels.clear();
        for (String lbl : this.program.getLabels()) {
            usedLabels.add(new LabelImpl(Integer.parseInt(lbl.substring(1))));
        }

        System.out.println("Program '" + res.getProgramName() + "' loaded successfully with "
                + this.program.getInputVariables().size() + " inputs and "
                + this.program.getInstructions().size() + " instructions.");
    }


}




