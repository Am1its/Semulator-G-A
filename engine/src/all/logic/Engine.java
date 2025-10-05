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
import all.logic.instruction.JumpEqualFunction;
import all.logic.instruction.Quote;
import all.logic.instruction.SyntheticInstruction;
import all.logic.label.LabelImpl;
import all.logic.program.*;
import all.logic.variable.Variable;
import all.logic.label.Label;

import static all.logic.filemanagement.InstructionParser.parseVariable;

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
    private final List<String> UsedVariables;
    private final List<String> LabelsinWork;
    private Map<Variable, Long> endValues;
    private final Set<Label> usedLabels;
    private final List<HistoryDTO> history;

    public Engine() {
        history = new ArrayList<>();
        runNum = 1;
        usedWorkVars = new HashSet<>();
        usedLabels = new HashSet<>();
        UsedVariables = new ArrayList<>();
        LabelsinWork = new ArrayList<>();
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
            System.out.println("Warning: The file does not have a .xml extension.");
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
            System.out.println("Warning: XML schema missing or does not end with .xsd");
        }

        if (res.getProgramName() == null || res.getProgramName().trim().isEmpty()) {
            throw new Exception("Program name missing or empty in XML. Please provide a valid XML program file.");
        }

        ProgramImpl loadedProgram = ProgramLoader.load(filename, res.getProgramName());
        if (loadedProgram == null) {
            throw new Exception("Failed to load program from file.");
        }

        // **NEW: בדיקות תקינות הפניות פונקציות**
        validateFunctionReferences(loadedProgram);

        this.program = loadedProgram;
        this.expandProgram = loadedProgram;
        usedLabels.clear();
        for (String l : this.program.getLabels()) {
            usedLabels.add(new LabelImpl(Integer.parseInt(l.substring(1))));
        }

        this.programLoaded = true;
        System.out.println("Program '" + res.getProgramName() + "' loaded successfully. Inputs: " + this.program.getInputVariables().size() + ", Instructions: " + this.program.getInstructions().size());
    }

    /**
     * בדיקות תקינות הפניות פונקציות
     */
    private void validateFunctionReferences(ProgramImpl program) throws Exception {
        // איסוף שמות הפונקציות המוגדרות
        Set<String> definedFunctions = new HashSet<>();
        for (Function f : program.getFunctions()) {
            definedFunctions.add(f.getName());
        }

        // בדיקה 1: אין הפניה לפונקציה שאינה מוגדרת בתוכנית הראשית
        validateInstructionsForFunctionReferences(program.getInstructions(), definedFunctions, "main program");

        // בדיקה 2: אין הפניה לפונקציה שאינה מוגדרת במסגרת הפונקציות
        for (Function f : program.getFunctions()) {
            validateInstructionsForFunctionReferences(f.getInstructions(), definedFunctions,
                    "function '" + f.getName() + "'");
        }
    }

    /**
     * בדיקת הוראות עבור הפניות פונקציות לא תקינות
     */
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

                // בדיקת פונקציות בתוך ארגומנטים של Quote
                validateFunctionArgumentsInString(quote.getFunctionArguments(), definedFunctions, context);

            } else if (instr instanceof JumpEqualFunction) {
                JumpEqualFunction jef = (JumpEqualFunction) instr;
                String functionName = jef.getFunctionName();
                if (!definedFunctions.contains(functionName)) {
                    throw new Exception("Function reference error in " + context + ": " +
                            "Function '" + functionName + "' is referenced but not defined. " +
                            "Available functions: " + String.join(", ", definedFunctions));
                }

                // בדיקת פונקציות בתוך ארגומנטים של JumpEqualFunction
                validateFunctionArgumentsInString(jef.getFunctionArguments(), definedFunctions, context);
            }
        }
    }

    /**
     * בדיקת פונקציות שמוזכרות בתוך מחרוזת ארגומנטים
     */
    private void validateFunctionArgumentsInString(String functionArguments,
                                                   Set<String> definedFunctions,
                                                   String context) throws Exception {
        if (functionArguments == null || functionArguments.trim().isEmpty()) {
            return;
        }

        // חיפוש פונקציות בתוך הארגומנטים - פשוט אבל יעיל
        // מחפש מילים שמתחילות באות גדולה ובודק אם הן פונקציות
        String[] tokens = functionArguments.replaceAll("[(),]", " ").split("\\s+");

        for (String token : tokens) {
            token = token.trim();
            // אם המילה מתחילה באות גדולה ואינה משתנה (x/z/y) - ככל הנראה פונקציה
            if (!token.isEmpty() &&
                    Character.isUpperCase(token.charAt(0)) &&
                    !token.matches("^[xyz]\\d*$") &&
                    !token.equals("EXIT") &&
                    !token.startsWith("CONST")) { // CONST הוא סוג של פונקציה מיוחדת

                if (!definedFunctions.contains(token)) {
                    throw new Exception("Function reference error in " + context + ": " +
                            "Function '" + token + "' is referenced in arguments but not defined. " +
                            "Available functions: " + String.join(", ", definedFunctions));
                }
            }

            // בדיקה מיוחדת עבור פונקציות CONST (הן מתחילות בCONST)
            if (token.startsWith("CONST") && token.length() > 5) {
                if (!definedFunctions.contains(token)) {
                    throw new Exception("Function reference error in " + context + ": " +
                            "Function '" + token + "' is referenced in arguments but not defined. " +
                            "Available functions: " + String.join(", ", definedFunctions));
                }
            }
        }
    }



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
            ProgramDTO output = new ProgramDTO(expandProgram.getName(), expandProgram.getInputVariables(), expandProgram.getLabels(), expandProgram.getInstructions(), expandProgram.calculateMaxDegree());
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
        return new ProgramDTO(expanded.getName(), expanded.getInputVariables(), expanded.getLabels(), expanded.getInstructions(), expanded.calculateMaxDegree());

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
        return programDTO.getInputVariables();
    }


    public void resetVariablesAndLabels() {
        UsedVariables.clear();
        LabelsinWork.clear();
        for(Variable var :usedWorkVars)
            UsedVariables.add(var.getRepresentation());
        for(Label label :usedLabels)
            LabelsinWork.add(label.getLabelRepresentation());
        labelFactory.reset();
        variableFactory.reset();
        usedLabels.clear();
        usedWorkVars.clear();
        /*for(String s : this.program.getInputVariables())
            usedWorkVars.add(parseVariable(s));
        for(Function s :this.getFunctions())
          for(String v :s.getInputVariables())
              usedWorkVars.add(parseVariable(v));*/
        for (String l : this.program.getLabels()) {
            usedLabels.add(new LabelImpl(Integer.parseInt(l.substring(1))));
        }
    }

    public List<String> getUsedLabels() {
        if(LabelsinWork.isEmpty())
            return programDTO.getLabels();
        List<String> temp = new ArrayList<>();
        for(String label:LabelsinWork)
            temp.add(label);
        LabelsinWork.clear();
        return temp;
    }

    public ProgramImpl getProgramImpl(){
        if(runProgram == null)
           return program;
        return runProgram;
    }

    public List<String> getUsedWorkVars() {
        if(LabelsinWork.isEmpty()) {
            for(Variable var : endValues.keySet())
                UsedVariables.add(var.getRepresentation());
        }
        List<String> temp = new ArrayList<>();
        for(String var:UsedVariables)
            temp.add(var);
        UsedVariables.clear();
        return temp;
    }

    public List<Function> getFunctions() {
        return program.getFunctions();
    }
}



/*
public List<String> getUsedWorkVars() {
    // אם עדיין לא התחלנו להרחיב - החזר רשימה ריקה או משתנים בסיסיים
    if (LabelsinWork.isEmpty() && UsedVariables.isEmpty()) {
        // החזר רשימה ריקה במקום משתנים שעדיין לא נוצרו
        return new ArrayList<>();
    }

    Set<String> uniqueVars = new LinkedHashSet<>(UsedVariables);
    List<String> temp = new ArrayList<>(uniqueVars);

    UsedVariables.clear();
    return temp;
}

 public List<String> getUsedLabels() {
        // אם עדיין לא התחלנו להרחיב - החזר את התוויות הבסיסיות
        if (LabelsinWork.isEmpty() && UsedVariables.isEmpty()) {
            return programDTO.getLabels();
        }

        // אחרת, החזר את התוויות מההרחבה (ללא כפילויות)
        Set<String> uniqueLabels = new LinkedHashSet<>(LabelsinWork);
        List<String> temp = new ArrayList<>(uniqueLabels);

        LabelsinWork.clear();
        return temp;
    }


     public void resetVariablesAndLabels() {
        UsedVariables.clear();
        LabelsinWork.clear();

        // FIXED: השתמש ב-Set כדי למנוע כפילויות
        Set<String> uniqueVars = new HashSet<>();
        Set<String> uniqueLabels = new HashSet<>();

        for(Variable var : usedWorkVars)
            uniqueVars.add(var.getRepresentation());

        for(Label label : usedLabels)
            uniqueLabels.add(label.getLabelRepresentation());

        // המר חזרה לרשימות ללא כפילויות
        UsedVariables.addAll(uniqueVars);
        LabelsinWork.addAll(uniqueLabels);

        labelFactory.reset();
        variableFactory.reset();
        usedLabels.clear();
        usedWorkVars.clear();
    }
 */
