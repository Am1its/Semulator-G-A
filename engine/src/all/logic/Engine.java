package all.logic;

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
  private static int runNum=1;
  private XMLResult res;
  private ProgramImpl program;
  private ProgramImpl expandProgram;
  private ProgramImpl runProgram;
  private ProgramDTO programDTO;
  private LabelFactory labelFactory = new LabelFactory();
  private final VariableFactory variableFactory = new VariableFactory();
  private final Set<Variable> usedWorkVars ;
  private final Set<Label> usedLabels ;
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


    public void programLoad(String filename) {
        XMLAnalyzer analayzer =  new XMLAnalyzer(filename);
        res = analayzer.analyze();
         if (res.isValidXml() && res.isSchemaEndsWithXsd()){
             programLoaded = true;
             ProgramLoader loader = new ProgramLoader();
            program = loader.load(filename, res.getProgramName());
            expandProgram = program;
           for(String l : program.getLabels())
               usedLabels.add(new LabelImpl(Integer.parseInt(l.substring(1))));
    }
  }

    public ProgramDTO getProgram() {

        programDTO = new ProgramDTO(program.getName(),program.getInputVariables(),program.getLabels(), program.getInstructions(), program.calculateMaxDegree());
        return programDTO;
    }

    public int getMaxDegree(){
        return programDTO.getMaxDegree();
    }


    public ProgramDTO getExpandedProgram(int degree) {
        ProgramImpl expanded = new ProgramImpl(expandProgram.getName());
        if (degree == 0) {
            ProgramDTO output = new ProgramDTO(expandProgram.getName(), expandProgram.getInputVariables(), expandProgram.getLabels(), expandProgram.getInstructions(), expandProgram.calculateMaxDegree());
            runProgram = expandProgram;  // the expand program for the run
            expandProgram = program;// reset to the load program
            resetVariablesAndLabels();
            return output;
        }
        if(degree>0){
            int num = 1;
        for (Instruction instr : expandProgram.getInstructions()) {
            if (instr instanceof SyntheticInstruction) {

                num = expandInstruction(expanded, ((SyntheticInstruction) instr).expand(usedWorkVars, usedLabels, labelFactory, variableFactory),num);

            } else {
                instr.setInstructionNumber(num);
                num++;
                expanded.addInstruction(instr);
            }

        }
        expandProgram = expanded;

        return getExpandedProgram(degree-1);


    }
        return new ProgramDTO(expanded.getName(), expanded.getInputVariables(), expanded.getLabels(), expanded.getInstructions(), expanded.calculateMaxDegree());

    }
    public Map<Variable, Long> run(int degree, List<Long> inputs) {
      for(String l : program.getLabels())
        usedLabels.add(new LabelImpl(Integer.parseInt(l.substring(1))));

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
      for(Instruction instruction : instructions){
          instruction.setInstructionNumber(num);
          num++;
          p.addInstruction(instruction);
      }

      return num;
    }

    public List<String> getInputVariables() {
      return programDTO.getInputVariables();
    }


    public void resetVariablesAndLabels()
    {
        labelFactory.reset();
        variableFactory.reset();
        usedLabels.clear();
        usedWorkVars.clear();

    }

    }
