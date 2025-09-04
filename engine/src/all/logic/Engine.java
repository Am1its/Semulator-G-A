package all.logic;

import java.util.*;

import all.logic.execution.HistoryDTO;
import all.logic.execution.ProgramExecutorImpl;
import all.logic.filemanagement.ProgramLoader;
import all.logic.filemanagement.XMLAnalyzer;
import all.logic.filemanagement.XMLResult;
import all.logic.instruction.Instruction;
import all.logic.instruction.InstructionDTO;
import all.logic.instruction.SyntheticInstruction;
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
  private ProgramImpl expandprogram;
  private ProgramImpl RunProgram;
  private ProgramDTO programDTO;
  private LabelFactory labelFactory = new LabelFactory();
  private VariableFactory variableFactory = new VariableFactory();
  private Set<Variable> usedWorkVars ;
  private Set<Integer> usedLabels ;
    private List<HistoryDTO> history;
  private List<Long> inputs ;
  public Engine() {
      history = new ArrayList<>();
      runNum = 1;
      usedWorkVars = new HashSet<>();
      usedLabels = new HashSet<>();
  }


    public boolean HasProgramLoaded() {
      return programLoaded;
    }


    public void ProgramLoad(String filename) {
        XMLAnalyzer ana =  new XMLAnalyzer(filename);
        res = ana.analyze();
         if (res.isValidXml() && res.isSchemaEndsWithXml()){
             programLoaded = true;
             ProgramLoader loader = new ProgramLoader();
            program = loader.load(filename, res.getProgramName());
            expandprogram = program;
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
        ProgramImpl expanded = new ProgramImpl(expandprogram.getName());
        if (degree == 0) {
            ProgramDTO x = new ProgramDTO(expandprogram.getName(), expandprogram.getInputVariables(), expandprogram.getLabels(), expandprogram.getInstructions(), expandprogram.calculateMaxDegree());
            RunProgram = expandprogram;
            expandprogram = program;
            return x;
        }
        if(degree>0){
            int num = 1;
        for (Instruction instr : expandprogram.getInstructions()) {
            if (instr instanceof SyntheticInstruction) {

                num = expandInstruction(expanded, ((SyntheticInstruction) instr).expand(usedWorkVars, usedLabels, labelFactory, variableFactory),num);

            } else {
                instr.setInstructionNumber(num);
                num++;
                expanded.addInstruction(instr);
            }

        }
        expandprogram = expanded;
        return getExpandedProgram(degree-1);


    }
        return new ProgramDTO(expanded.getName(), expanded.getInputVariables(), expanded.getLabels(), expanded.getInstructions(), expanded.calculateMaxDegree());

    }
    public Map<Variable, Long> run(int degree, List<Long> inputs) {
        getExpandedProgram(degree);
        ProgramExecutorImpl runner = new ProgramExecutorImpl(RunProgram);






        long yResult = runner.run(inputs.toArray(new Long[0]));
        HistoryDTO hist = new HistoryDTO(runNum, degree, runner.getInputVariables(), yResult, runner.getTotalCycles());
        history.add(hist);
        runNum++;
        Map<Variable, Long> endvalues = new HashMap<>();
        endvalues = runner.getVariableValues();
        return endvalues;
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



    }
