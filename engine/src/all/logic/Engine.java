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
  public Engine(){}

    public boolean HasProgramLoaded() {
      return ProgramLoaded;
    }
    public void ProgramLoad(String filename) {
        XMLAnalyzer ana =  new XMLAnalyzer(filename);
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
        List<List<Instruction>> expandedInstruction = List.of();
        if (degree == 0) {
            return programDTO;
        }
        if (degree > 0) {
            ProgramImpl Program1 = new ProgramImpl(programDTO.getProgramName());
            for (Instruction instruction : program.getInstructions()) {
              if (instruction instanceof SyntheticInstruction)
                  expandInstruction(Program1,((SyntheticInstruction) instruction).expand(usedWorkVars, usedLabels, labelFactory, variableFactory));
                 else {
                    Program1.addInstruction(instruction);
                  }

            }
            degree--;
            programDTO = new ProgramDTO(Program1.getName(),Program1.getInputVariables(),Program1.getLabels(), Program1.getInstructions(), Program1.calculateMaxDegree());
            programDTO = getExpandedProgram(degree);

        }
       return programDTO;
    }
      public void Run(int degree){
        getExpandedProgram(degree);
        Programexe runner = new Programexe(program);
        long Yresult = runner.run(inputs);


        history.add(new HistoryDTO(RunNum, programDTO.getMaxDegree(), programDTO.getInputVariables(),Yresult, program.calculateCycles()));
        RunNum += 1;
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
