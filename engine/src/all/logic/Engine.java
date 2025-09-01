package all.logic;

import java.util.*;

import all.logic.execution.HistoryDTO;
import all.logic.execution.Programexe;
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
import all.logic.variable.VariableImpl;

public class Engine {
    private boolean ProgramLoaded = false;
  private static int RunNum=1;
  private XMLResult res;
  private ProgramImpl program;
  private ProgramDTO programDTO;
  private LabelFactory labelFactory = new LabelFactory();
  private VariableFactory variableFactory = new VariableFactory();
  private Set<Variable> usedWorkVars = new HashSet<>();
  private Set<Integer> usedLabels = new HashSet<>();
  private List<HistoryDTO> history = new ArrayList<>();
  private List<Long> inputs = new ArrayList<>();
  public Engine() {
      inputs = new ArrayList<>();
      history = new ArrayList<>();
      RunNum = 1;
      usedWorkVars = new HashSet<>();
      usedLabels = new HashSet<>();
  }


    public boolean HasProgramLoaded() {
      return ProgramLoaded;
    }

    public void clearProgram(){
        ProgramLoaded = false;
        program = null;
    }

    public void ProgramLoad(String filename) {
        XMLAnalyzer ana =  new XMLAnalyzer(filename);
        System.out.println("Loading program...");
        System.out.println(filename);
        res = ana.analyze();
         if (res.isValidXml() && res.isSchemaEndsWithXml()){
             ProgramLoaded = true;
             ProgramLoader loader = new ProgramLoader();
            program = loader.load(filename, res.getProgramName());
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
        if (degree == 0) {
            return new ProgramDTO(program.getName(), program.getInputVariables(), program.getLabels(), program.getInstructions(), program.calculateMaxDegree());
        }
        ProgramImpl expanded = new ProgramImpl(program.getName());
        for (Instruction instr : program.getInstructions()) {
            if (instr instanceof SyntheticInstruction) {
                expandInstruction(expanded, ((SyntheticInstruction) instr).expand(usedWorkVars, usedLabels, labelFactory, variableFactory));
            } else {
                expanded.addInstruction(instr);
            }
        }
        return new ProgramDTO(expanded.getName(), expanded.getInputVariables(), expanded.getLabels(), expanded.getInstructions(), expanded.calculateMaxDegree());
    }

    public void run(int degree, List<Long> inputs) {
        ProgramDTO expandedProg = getExpandedProgram(degree);
        Programexe runner = new Programexe(program); // שים לב, השתמש ב־program או ב־expandedProg לפי הפתרון
        long yResult = runner.run(runner.run(inputs.toArray(new Long[0])));
        HistoryDTO hist = new HistoryDTO(RunNum, expandedProg.getMaxDegree(), expandedProg.getInputVariables(), yResult, expandedProg.calculateCycles());
        history.add(hist);
        RunNum++;
    }


    public List<HistoryDTO> getHistory(){
            return history;
        }

        public void expandInstruction(ProgramImpl p,List<Instruction> instructions){
          for(Instruction instruction : instructions){
              p.addInstruction(instruction);
          }
        }

       public List<String> getInputVariables(){
       return programDTO.getInputVariables();
       }

       public void setInputVariable(long inputVariable) {
          inputs.add(inputVariable);
       }

}
