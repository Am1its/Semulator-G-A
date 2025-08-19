package test;

import all.logic.execution.ProgramExecutor;
import all.logic.execution.ProgramExecutorImpl;
import all.logic.program.ProgramImpl;
import all.logic.instruction.Instruction;
import all.logic.instruction.Decrease;
import all.logic.instruction.JumpNotZero;
import all.logic.instruction.Increase;
import all.logic.label.Label;
import all.logic.label.LabelImpl;
import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;

import java.util.Collections;

public class ProgramExecutionTest {

    public static void main(String[] args) {
        // יצירת משתנים חד-פעמית
        Variable x1 = new VariableImpl(VariableType.INPUT, 1);
        Variable y = new VariableImpl(VariableType.RESULT, 0);

        // יצירת תווית אחת בלבד שתשמש בקפיצה
        Label L1 = new LabelImpl(1);

        // יצירת הוראות כך שכל אחת מקבלת את אותו מופע משתנה ותווית
        Instruction instr1 = new Decrease(x1, L1);   // x1--
        Instruction instr2 = new JumpNotZero(x1, L1); // אם x1 != 0 קפוץ לתווית L1
        Instruction instr3 = new Increase(y);         // y++

        // יצירת תוכנית והוספת ההוראות
        ProgramImpl program = new ProgramImpl("TestProgram");
        program.addInstruction(instr1);
        program.addInstruction(instr2);
        program.addInstruction(instr3);

        // יצירת מבצע התוכנית והרצה עם קלט התחלתי x1=3
        ProgramExecutorImpl executor = new ProgramExecutorImpl(program);
        long result = executor.run(3L);

        // הדפסת התוצאה הסופית
        System.out.println("Execution finished. Result (y) = " + result);

        // הדפסת ערכי כל המשתנים לאחר הסיום
        System.out.println("Final variable states:");
        executor.variableState().forEach((var, val) ->
                System.out.println(var.getRepresentation() + " = " + val));
    }
}
