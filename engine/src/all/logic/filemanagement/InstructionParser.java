package all.logic.filemanagement;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import all.logic.instruction.*;
import all.logic.label.*;
import all.logic.variable.*;
import org.w3c.dom.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class InstructionParser {

    public static List<Instruction> parse(File inputFile) {
        List<Instruction> list = new ArrayList<>();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputFile);

            NodeList instrNodes = doc.getElementsByTagName("S-Instruction");
    // for each S-instreuction
            for (int i = 0; i < instrNodes.getLength(); i++) {
                Element instr = (Element) instrNodes.item(i);


                String instrName = instr.getAttribute("name");

                // Variable
                Variable variable = null;
                NodeList varList = instr.getElementsByTagName("S-Variable");
                if (varList.getLength() > 0) {
                    String text = varList.item(0).getTextContent().trim();
                    variable = parseVariable(text);
                }

              // Take the label
                Label label = null;
                NodeList labelList = instr.getElementsByTagName("S-Label");
                if (labelList.getLength() > 0) {
                    String text = labelList.item(0).getTextContent().trim();
                    label = parseLabel(text);
                }

                // Arguments
                Object argObject = null;
                NodeList argsList = instr.getElementsByTagName("S-Instruction-Argument");
                if (argsList.getLength() > 0) {
                    Element argElem = (Element) argsList.item(0);
                    String value = argElem.getAttribute("value");

                    argObject = parseArgument(value);
                }




                Instruction instruction = null;

                switch (instrName) {
                    case "INCREASE":
                        instruction = (label != null)
                                ? new Increase(variable, label)
                                : new Increase(variable);
                        break;

                    case "DECREASE":
                        instruction = (label != null)
                                ? new Decrease(variable, label)
                                : new Decrease(variable);
                        break;

                    case "NEUTRAL":
                        instruction = (label != null)
                            ?    new Neutral(variable, label)
                                : new Neutral(variable);
                        break;

                    case "JUMP_NOT_ZERO":
                      instruction = (label!=null )
                             ? new JumpNotZero(variable,label,argObject)
                              : JumpNotZero(variable,argObject);
                        break;

                    case "ZERO_VARIABLE":
                        instruction = (label != null)
                                ? new ZeroVariable(variable,label)
                                : new ZeroVariable(variable);
                        break;

                    case "GOTO_LABEL":

                        instruction = (label != null)
                             ? new GotoLabel(variable, label, argObject)
                             : new GotoLabel(variable, argObject);
                        break;

                    case "ASSIGNMENT":
                        instruction = (label != null)
                                ? new Assignment(variable, label,argObject)
                                : new Assignment(variable,argObject);
                        break;

                    case "CONSTANT_ASSIGNMENT":
                        instruction = (label != null)
                                ? new ConstantAssignment(variable, label)
                                : new ConstantAssignment(variable);
                        break;

                    case "JUMP_ZERO":
                        instruction = (label != null)
                            ? new JumpZero(variable, label, argObject)
                            :new JumpZero(variable, argObject);
                        break;
                    default:

                        break;
                }

                if (instruction != null) {
                    list.add(instruction);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }



    private static Variable parseVariable(String text) {
        if (text == null || text.isEmpty()) return null;

        return new VariableImpl(VariableType.RESULT, 0);
    }

    private static Label parseLabel(String text) {
        if (text == null || text.isEmpty()) return null;
        return new LabelImpl(text);
    }
    private Object parseArgument(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        if (value.startsWith("L")) {
            //label
            int number = Integer.parseInt(value.substring(1));
            return new LabelImpl(number);
        } else if (value.matches("\\d+")) {
            // K
            return Integer.parseInt(value);
        } else {
            // variable
            return new VariableImpl(VariableType.GENERIC, value);
        }
    }

}

