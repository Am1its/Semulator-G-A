package all.logic.filemanagement;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import all.logic.instruction.*;
import all.logic.label.*;
import all.logic.program.Function;
import all.logic.program.Program;
import all.logic.program.ProgramImpl;
import all.logic.variable.*;
import org.w3c.dom.*;

import java.io.File;
import java.util.*;

/**
 * InstructionParser
 * - קורא S-Program XML
 * - הוראות ראשיות מה-<S-Instructions> העליון (ילדים ישירים)
 * - פונקציות מ-<S-Functions> (ילדים ישירים), לכל פונקציה הוראותיה
 * - תמיכה בגרסאות v1/v2 לשמות ארגומנטים
 * - functionArguments מפוצל ברמת-על; ביטויים מקוננים מדולגים (ללא AST)
 */
public class InstructionParser {

    private static final Instruction INITIALIZE = null;

    public static void parse(String inputFile, ProgramImpl program) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(inputFile));
            Element root = doc.getDocumentElement(); // <S-Program>

            // ===== הוראות ראשיות: רק ה-S-Instructions הישיר מתחת ל-root =====
            Element topInstr = findDirectChild(root, "S-Instructions");
            if (topInstr != null) {
                int instructionNumber = 1;
                NodeList kids = topInstr.getChildNodes();
                for (int i = 0; i < kids.getLength(); i++) {
                    Node n = kids.item(i);
                    if (n.getNodeType() == Node.ELEMENT_NODE &&
                            "S-Instruction".equals(((Element) n).getTagName())) {

                        Element instrEl = (Element) n;
                        Instruction ins = parseInstructionElement(instrEl, program, instructionNumber++);
                        if (ins != null) {
                            program.addInstruction(ins);
                        }
                    }
                }
            }

            // ===== פונקציות =====
            Element funcsEl = findDirectChild(root, "S-Functions");
            if (funcsEl != null) {
                NodeList fnChildren = funcsEl.getChildNodes();
                for (int i = 0; i < fnChildren.getLength(); i++) {
                    Node fnNode = fnChildren.item(i);
                    if (fnNode.getNodeType() == Node.ELEMENT_NODE &&
                            "S-Function".equals(((Element) fnNode).getTagName())) {

                        Element fEl = (Element) fnNode;
                        String fname = fEl.getAttribute("name");
                        String userStr = fEl.getAttribute("user-string"); // אופציונלי

                        Function f = new Function(fname, userStr);

                        Element fInstrs = findDirectChild(fEl, "S-Instructions");
                        if (fInstrs != null) {
                            int fnInstrNum = 1;
                            NodeList finKids = fInstrs.getChildNodes();
                            for (int j = 0; j < finKids.getLength(); j++) {
                                Node in = finKids.item(j);
                                if (in.getNodeType() == Node.ELEMENT_NODE &&
                                        "S-Instruction".equals(((Element) in).getTagName())) {

                                    Element instrEl = (Element) in;
                                    // מעבירים את ה-Function כ-context כדי ש-addInputVariable יירשם בפונקציה
                                    Instruction ins = parseInstructionElement(instrEl, f, fnInstrNum++);
                                    if (ins != null) {
                                        f.addInstruction(ins);
                                    }
                                }
                            }
                        }

                        // הוספה לתוכנית
                        program.addFunction(f);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== ליבת פירסור של הוראה בודדת; programContext יכול להיות ProgramImpl או Function =====
    private static Instruction parseInstructionElement(Element instr, Program programContext, int instructionNumber) {
        String instrName = instr.getAttribute("name");

        // Variable יחיד (אם קיים)
        Variable variable = null;
        Element varEl = findDirectChild(instr, "S-Variable");
        if (varEl != null) {
            String text = varEl.getTextContent().trim();
            variable = parseVariable(text);
        }

        // Label יחיד (אם קיים)
        Label label = null;
        Element labelEl = findDirectChild(instr, "S-Label");
        if (labelEl != null) {
            String text = labelEl.getTextContent().trim();
            label = parseLabel(text);
        }

        // ארגומנטים לפי שם (name="...") → value="..."
        Map<String, String> argsByName = readArgs(instr);

        // הוספת משתני קלט x* ל-context (תוכנית או פונקציה)
        for (String v : argsByName.values()) {
            for (String tok : splitTopLevelArgs(v)) {
                String t = tok.trim();
                if (t.startsWith("(")) continue;   // ביטוי מקונן – לא נתמך כרגע
                if (t.startsWith("x")) {
                    Variable inputVar = parseVariable(t);
                    if (inputVar != null) {
                        programContext.addInputVariable(inputVar);
                    }
                }
            }
        }

        // מטרות עזר
        Label labelTarget = null;
        Variable vari = null;
        int constValue = 0;

        // חילוץ מקרים נפוצים לפי שמות ארגומנט
        String valJNZ  = argsByName.getOrDefault("JNZLabel", null);
        String valJZ   = argsByName.getOrDefault("JZLabel", null);
        String valGoto = argsByName.getOrDefault("gotoLabel", null);
        String valAssigned = argsByName.getOrDefault("assignedVariable", null);
        String valConst = argsByName.getOrDefault("constantValue", null);

        if (valJNZ != null)  labelTarget = parseLabelOrExit(valJNZ);
        if (valJZ  != null)  labelTarget = parseLabelOrExit(valJZ);
        if (valGoto!= null)  labelTarget = parseLabelOrExit(valGoto);
        if (valAssigned != null) vari = parseVariable(valAssigned);
        if (valConst != null && valConst.matches("\\d+")) constValue = Integer.parseInt(valConst);

        // ===== בניית Instruction לפי instrName =====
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

            case "ZERO_VARIABLE":
                instruction = (label != null)
                        ? new ZeroVariable(variable, label, INITIALIZE,instructionNumber)
                        : new ZeroVariable(variable, INITIALIZE,instructionNumber);
                break;

            case "JUMP_NOT_ZERO":
                instruction = (label != null)
                        ? new JumpNotZero(variable, label , labelTarget, INITIALIZE,instructionNumber)
                        : new JumpNotZero(variable, labelTarget, INITIALIZE,instructionNumber);
                break;

            case "JUMP_ZERO":
                instruction = (label != null)
                        ? new JumpZero(variable, label, labelTarget, INITIALIZE,instructionNumber)
                        : new JumpZero(variable, labelTarget,INITIALIZE,instructionNumber);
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

            case "JUMP_EQUAL_CONSTANT": {
                String lbl = firstNonNull(
                        argsByName.get("JEConstantLabel"), // v1
                        argsByName.get("JECLabel"),        // וריאציות אחרות
                        argsByName.get("JZLabel"),
                        argsByName.get("JNZLabel")
                );
                if (lbl != null) labelTarget = parseLabelOrExit(lbl);
                String c  = argsByName.get("constantValue");
                if (c != null && c.matches("\\d+")) constValue = Integer.parseInt(c);

                instruction = (label != null)
                        ? new JumpEqualConstant(variable, label, labelTarget, constValue, INITIALIZE,instructionNumber)
                        : new JumpEqualConstant(variable,        labelTarget, constValue, INITIALIZE,instructionNumber);
                break;
            }

            case "JUMP_EQUAL_VARIABLE": {
                // תמיכה ב-v1: JEVariableLabel + variableName
                String lbl = firstNonNull(
                        argsByName.get("JEVariableLabel"), // v1
                        argsByName.get("JEVLabel"),        // וריאציות אפשריות
                        argsByName.get("JEVarLabel"),
                        argsByName.get("JZLabel"),
                        argsByName.get("JNZLabel")
                );
                if (lbl != null) labelTarget = parseLabelOrExit(lbl);

                String v = firstNonNull(
                        argsByName.get("variableName"), // v1
                        argsByName.get("JEVariable")
                );
                if (v != null) vari = parseVariable(v);

                instruction = (label != null)
                        ? new JumpEqualVariable(variable, label, labelTarget, vari, INITIALIZE,instructionNumber)
                        : new JumpEqualVariable(variable,        labelTarget, vari, INITIALIZE,instructionNumber);
                break;
            }

            case "JUMP_EQUAL_FUNCTION": {
                Label jefLabel = parseLabelOrExit(firstNonNull(
                        argsByName.get("JEFunctionLabel"), // v2
                        argsByName.get("JEFLabel"),
                        argsByName.get("JZLabel"),
                        argsByName.get("JNZLabel")
                ));
                String jefFunctionName = argsByName.getOrDefault("functionName", "");
                String spec = argsByName.get("functionArguments");

                List<Variable> jefInputs = new ArrayList<>();
                for (String tok : splitTopLevelArgs(spec)) {
                    if (!tok.startsWith("(")) { // מקונן? מדלגים כרגע
                        Variable v = parseVariable(tok);
                        if (v != null) jefInputs.add(v);
                    }
                }

                instruction = (label != null)
                        ? new JumpEqualFunction(variable, label, jefLabel, jefFunctionName, jefInputs, INITIALIZE, instructionNumber)
                        : new JumpEqualFunction(variable,        jefLabel, jefFunctionName, jefInputs, INITIALIZE, instructionNumber);
                break;
            }

            case "COMPOSITION": {
                String firstFunc = "";
                String secondFunc = "";
                String spec = argsByName.get("functionArguments");

                firstFunc  = firstNonNull(argsByName.get("firstFunction"), firstFunc);
                secondFunc = firstNonNull(argsByName.get("secondFunction"), secondFunc);

                List<String> parts = new ArrayList<>();
                if (spec != null && !spec.isBlank()) parts = splitTopLevelArgs(spec);
                if (firstFunc.isBlank()  && parts.size() >= 1) firstFunc  = parts.get(0);
                if (secondFunc.isBlank() && parts.size() >= 2) secondFunc = parts.get(1);

                List<Variable> compInputs = new ArrayList<>();
                for (int j = 2; j < parts.size(); j++) {
                    String tok = parts.get(j);
                    if (!tok.startsWith("(")) {
                        Variable v = parseVariable(tok);
                        if (v != null) compInputs.add(v);
                    }
                }

                instruction = (label != null)
                        ? new Composition(variable, label, firstFunc, secondFunc, compInputs, INITIALIZE, instructionNumber)
                        : new Composition(variable,        firstFunc, secondFunc, compInputs, INITIALIZE, instructionNumber);
                break;
            }

            case "QUOTE": {
                String quoteFunctionName = argsByName.getOrDefault("functionName", "");
                String spec = argsByName.get("functionArguments");

                List<Variable> quoteInputs = new ArrayList<>();
                for (String tok : splitTopLevelArgs(spec)) {
                    if (!tok.startsWith("(")) { // אם מקונן – מדלגים כרגע
                        Variable v = parseVariable(tok);
                        if (v != null) quoteInputs.add(v);
                    }
                }

                instruction = (label != null)
                        ? new Quote(variable, label, quoteFunctionName, quoteInputs, INITIALIZE, instructionNumber)
                        : new Quote(variable,        quoteFunctionName, quoteInputs, INITIALIZE, instructionNumber);
                break;
            }

            default:
                // לא מזוהה – מתעלמים
                break;
        }

        return instruction;
    }

    // ===== עזרים =====

    private static Element findDirectChild(Element parent, String tag) {
        NodeList nl = parent.getChildNodes();
        for (int i = 0; i < nl.getLength(); i++) {
            Node n = nl.item(i);
            if (n.getNodeType() == Node.ELEMENT_NODE && tag.equals(((Element) n).getTagName())) {
                return (Element) n;
            }
        }
        return null;
    }

    private static Map<String, String> readArgs(Element instrEl) {
        Map<String, String> m = new HashMap<>();
        NodeList nl = instrEl.getElementsByTagName("S-Instruction-Argument");
        for (int i = 0; i < nl.getLength(); i++) {
            Node n = nl.item(i);
            if (n.getNodeType() != Node.ELEMENT_NODE) continue;
            Element e = (Element) n;
            String name = e.getAttribute("name");
            String val  = e.getAttribute("value");
            if (name != null && !name.isEmpty()) {
                m.put(name, val == null ? "" : val);
            }
        }
        return m;
    }

    /**
     * פיצול רשימת ארגומנטים ברמת־על (מתחשב בסוגריים).
     * דוגמאות:
     *  "z3,x2"                → ["z3","x2"]
     *  "(Minus,x1,x2)"        → ["(Minus,x1,x2)"]
     *  "(A,x),(B,(C,y))"      → ["(A,x)","(B,(C,y))"]
     */
    private static List<String> splitTopLevelArgs(String s) {
        List<String> out = new ArrayList<>();
        if (s == null || s.isBlank()) return out;
        int depth = 0;
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(') { depth++; cur.append(c); }
            else if (c == ')') { depth--; cur.append(c); }
            else if (c == ',' && depth == 0) { out.add(cur.toString().trim()); cur.setLength(0); }
            else { cur.append(c); }
        }
        if (cur.length() > 0) out.add(cur.toString().trim());
        return out;
    }

    private static String firstNonNull(String... opts) {
        if (opts == null) return null;
        for (String s : opts) if (s != null && !s.isBlank()) return s;
        return null;
    }

    private static Variable parseVariable(String text) {
        if (text == null) return null;
        text = text.trim();
        if (text.isEmpty()) return null;
        if (text.startsWith("x")) {
            int idx = Integer.parseInt(text.substring(1));
            return new VariableImpl(VariableType.INPUT, idx);
        } else if (text.startsWith("z")) {
            int idx = Integer.parseInt(text.substring(1));
            return new VariableImpl(VariableType.WORK, idx);
        } else if (text.equals("y")) {
            return new VariableImpl(VariableType.RESULT, 0);
        }
        return null;
    }

    private static Label parseLabel(String text) {
        if (text == null) return null;
        text = text.trim();
        if (text.isEmpty()) return null;
        int num = Integer.parseInt(text.substring(1));
        return new LabelImpl(num);
    }

    private static Label parseLabelOrExit(String val) {
        if (val == null || val.isBlank()) return null;
        String t = val.trim();
        if ("EXIT".equalsIgnoreCase(t)) return FixedLabel.EXIT;
        return parseLabel(t);
    }
}
