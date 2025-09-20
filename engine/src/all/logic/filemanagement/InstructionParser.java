package all.logic.filemanagement;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import all.logic.instruction.*;
import all.logic.label.*;
import all.logic.program.ProgramImpl;
import all.logic.variable.*;
import org.w3c.dom.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class InstructionParser {
    private static final Instruction INITIALIZE = null;
    public static void parse(String inputFile, ProgramImpl program) {
 
        int instructionNumber = 1;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(inputFile));

            NodeList instrNodes = doc.getElementsByTagName("S-Instruction");
            for (int i = 0; i < instrNodes.getLength(); i++) {
                Element instr = (Element) instrNodes.item(i);


                String instrName = instr.getAttribute("name");

                Variable variable = null;
                NodeList varList = instr.getElementsByTagName("S-Variable");
                if (varList.getLength() > 0) {
                    String text = varList.item(0).getTextContent().trim();
                    variable = parseVariable(text);

                }

                Label label = null;
                NodeList labelList = instr.getElementsByTagName("S-Label");
                if (labelList.getLength() > 0) {
                    String text = labelList.item(0).getTextContent().trim();
                    label = parseLabel(text);
                }

                List<String> argValues = new ArrayList<>();

                NodeList argsList = instr.getElementsByTagName("S-Instruction-Argument");
                for (int j = 0; j < argsList.getLength(); j++) {
                    Element argElem = (Element) argsList.item(j);
                    String value = argElem.getAttribute("value");


                     if (value != null && !value.isEmpty()) {
                        argValues.add(value.trim());
                    }
                }

                for (String argVal : argValues) {
                    if (argVal.startsWith("x")) {
                        Variable inputVar = parseVariable(argVal);
                        if (inputVar != null) {
                            program.addInputVariable(inputVar);
                        }
                    }
                }


                Label labelTarget = null;
                Variable vari = null;
                int constValue = 0;

                if (instrName.equals("JUMP_EQUAL_CONSTANT") && argValues.size() == 2) {
                    labelTarget = parseLabel(argValues.get(0));

                    constValue = Integer.parseInt(argValues.get(1));
                } else if (instrName.equals("JUMP_EQUAL_VARIABLE") && argValues.size() == 2) {
                    labelTarget = parseLabel(argValues.get(0));
                    vari = parseVariable(argValues.get(1));

                } else if (argValues.size() == 1) {
                    String argValue = argValues.get(0);
                    if (argValue.matches("\\d+")) {
                        constValue = Integer.parseInt(argValue);
                    } else if (argValue.startsWith("L")) {
                        labelTarget = parseLabel(argValue);
                    } else if (argValue.equals("EXIT")) {
                        labelTarget = FixedLabel.EXIT;
                    }
                    else {
                        vari = parseVariable(argValue);
                    }

                }


                Instruction instruction = null;

                switch (instrName) {
                    case "INCREASE":
                        instruction = (label != null)
                                ? new Increase(variable, label ,INITIALIZE,instructionNumber)
                                : new Increase(variable , INITIALIZE,instructionNumber);
                        break;

                    case "DECREASE":
                        instruction = (label != null)
                                ? new Decrease(variable, label, INITIALIZE,instructionNumber)
                                : new Decrease(variable, INITIALIZE,instructionNumber);
                        break;

                    case "NEUTRAL":
                        instruction = (label != null)
                                ? new Neutral(variable, label, INITIALIZE,instructionNumber)
                                : new Neutral(variable, INITIALIZE,instructionNumber);
                        break;

                    case "JUMP_NOT_ZERO":
                        instruction = (label != null)
                                ? new JumpNotZero(variable, label , labelTarget, INITIALIZE,instructionNumber)
                                : new JumpNotZero(variable, labelTarget, INITIALIZE,instructionNumber);

                        break;

                    case "ZERO_VARIABLE":
                        instruction = (label != null)
                                ? new ZeroVariable(variable, label, INITIALIZE,instructionNumber)
                                : new ZeroVariable(variable, INITIALIZE,instructionNumber);
                        break;

                    case "GOTO_LABEL":
                        instruction = (label != null)
                                ? new GotoLabel(variable, label, labelTarget, INITIALIZE,instructionNumber)
                                : new GotoLabel(variable, labelTarget, INITIALIZE,instructionNumber);
                        break;

                    case "ASSIGNMENT":
                        instruction = (label != null)
                                ? new Assignment(variable, label, vari, INITIALIZE,instructionNumber)
                                : new Assignment(variable, vari, INITIALIZE,instructionNumber);
                        break;

                    case "CONSTANT_ASSIGNMENT":
                        instruction = (label != null)
                                ? new ConstantAssignment(variable, label, constValue, INITIALIZE,instructionNumber)
                                : new ConstantAssignment(variable, constValue, INITIALIZE,instructionNumber);

                        break;

                    case "JUMP_ZERO":
                        instruction = (label != null)
                                ? new JumpZero(variable, label, labelTarget, INITIALIZE,instructionNumber)
                                : new JumpZero(variable, labelTarget,INITIALIZE,instructionNumber);
                        break;

                    case "JUMP_EQUAL_CONSTANT":
                        instruction = (label != null)
                                ? new JumpEqualConstant(variable, label, labelTarget, constValue, INITIALIZE,instructionNumber)
                                : new JumpEqualConstant(variable, labelTarget, constValue, INITIALIZE,instructionNumber);
                        break;

                    case "JUMP_EQUAL_VARIABLE":
                        instruction = (label != null)
                                ? new JumpEqualVariable(variable, label, labelTarget, vari,INITIALIZE,instructionNumber)
                                : new JumpEqualVariable(variable, labelTarget, vari, INITIALIZE,instructionNumber);
                        break;

                    case "QUOTE":
                        String quoteFunctionName = "";
                        List<Variable> quoteInputs = new ArrayList<>();

                        if (argValues.size() >= 1) {
                            quoteFunctionName = argValues.get(0);

                            for (int j = 1; j < argValues.size(); j++) {
                                Variable inputVar = parseVariable(argValues.get(j));
                                if (inputVar != null) {
                                    quoteInputs.add(inputVar);
                                }
                            }
                        }

                        instruction = (label != null)
                                ? new Quote(variable, label, quoteFunctionName, quoteInputs, INITIALIZE, instructionNumber)
                                : new Quote(variable, quoteFunctionName, quoteInputs, INITIALIZE, instructionNumber);
                        break;

                    case "COMPOSITION":
                        String firstFunc = "";
                        String secondFunc = "";
                        List<Variable> compInputs = new ArrayList<>();

                        if (argValues.size() >= 2) {
                            firstFunc = argValues.get(0);
                            secondFunc = argValues.get(1);

                            for (int j = 2; j < argValues.size(); j++) {
                                Variable inputVar = parseVariable(argValues.get(j));
                                if (inputVar != null) {
                                    compInputs.add(inputVar);
                                }
                            }
                        }

                        instruction = (label != null)
                                ? new Composition(variable, label, firstFunc, secondFunc, compInputs, INITIALIZE, instructionNumber)
                                : new Composition(variable, firstFunc, secondFunc, compInputs, INITIALIZE, instructionNumber);
                        break;

                    case "JUMP_EQUAL_FUNCTION":
                        Label jefLabel = null;
                        String jefFunctionName = "";
                        List<Variable> jefArguments = new ArrayList<>();

                        if (argValues.size() >= 2) {
                            // הארגומנט הראשון הוא התווית לקפיצה
                            jefLabel = parseLabel(argValues.get(0));

                            // הארגומנט השני הוא שם הפונקציה
                            jefFunctionName = argValues.get(1);

                            // כל הארגומנטים מהשלישי ואילך הם ארגומנטים לפונקציה
                            for (int j = 2; j < argValues.size(); j++) {
                                Variable argVar = parseVariable(argValues.get(j));
                                if (argVar != null) {
                                    jefArguments.add(argVar);
                                }
                            }
                        }

                        instruction = (label != null)
                                ? new JumpEqualFunction(variable, label, jefLabel, jefFunctionName, jefArguments, INITIALIZE, instructionNumber)
                                : new JumpEqualFunction(variable, jefLabel, jefFunctionName, jefArguments, INITIALIZE, instructionNumber);
                        break;

                    default:
                        break;
                }
                instructionNumber++;
                if (instruction != null) {
                    program.addInstruction(instruction);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private static Variable parseVariable(String text) {
        if (text == null || text.isEmpty()) return null;
        if (text.startsWith("x")) {
            int idx = Integer.parseInt(text.substring(1));
            return new VariableImpl(VariableType.INPUT, idx);
        } else if (text.startsWith("z")) {
            int idx = Integer.parseInt(text.substring(1));
            return new VariableImpl(VariableType.WORK, idx);
        } else if (text.startsWith("y")) {
            return new VariableImpl(VariableType.RESULT, 0);
        }

        return null;
    }




    private static Label parseLabel(String text) {
        if (text == null || text.isEmpty()) return null;
        int num = Integer.parseInt(text.substring(1));
        return new LabelImpl(num);
    }
}

