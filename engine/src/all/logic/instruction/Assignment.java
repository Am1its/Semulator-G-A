package all.logic.instruction;

import all.logic.execution.Execution;
import all.logic.label.FixedLabel;
import all.logic.label.Label;
import all.logic.label.LabelImpl;
import all.logic.variable.Variable;
import all.logic.variable.VariableImpl;
import all.logic.variable.VariableType;

ֿ
public class Assignment extends AbstractInstruction {
    private final Variable v;      // Destanation Var
    private final Variable vPrime; // Source Var
    private final Variable z1;     // Work Var

    private final Increase increase;
    private final Decrease decrease;
    private final Neutral neutral;
    private final JumpNotZero jnz;
    private final ZeroVariable zeroVal;
    private final Variable val;
    //private GotoLabel gotoLabel;

    public Assignment(Variable variable) {
        super(InstructionData.ASSIGNMENT, variable);
        this.increase = new Increase(variable, FixedLabel.EMPTY);
        this.decrease = new Decrease(variable, FixedLabel.EMPTY);
        this.jnz = new JumpNotZero(variable, FixedLabel.EMPTY);
        this.zeroVal = new ZeroVariable(variable, FixedLabel.EMPTY);
        this.neutral = new Neutral(variable, FixedLabel.EMPTY);
        this.val = new VariableImpl(VariableType.WORK, 1);
        //this.gotoLabel = new GotoLabel(variable, FixedLabel.EMPTY);
    }

    public Assignment(Variable variable, Label label) {
        super(InstructionData.ASSIGNMENT, variable, label);
        this.increase = new Increase(variable, label);
        this.decrease = new Decrease(variable, label);
        this.jnz = new JumpNotZero(variable, label);
        this.zeroVal = new ZeroVariable(variable, label);
        this.neutral = new Neutral(variable, label);
        this.val = new VariableImpl(VariableType.WORK, 1);
        //this.gotoLabel = new GotoLabel(variable,label);

    }

    @Override
    public Label execute(Execution context){
        return FixedLabel.EMPTY;
    }


    public Label execute(Execution context, Execution assignedVariable) {
        LabelImpl L1 = new LabelImpl(1);
        LabelImpl L2 = new LabelImpl(2);
        LabelImpl L3 = new LabelImpl(3);
        L1 = jnz.execute(assignedVariable);


        zeroVal.execute(context);   //V=0
        if (jnz.execute(assignedVariable) != FixedLabel.EMPTY) { gt.execute(context); }
        }

        GotoLabel gotoLabel = new GotoLabel(val, L1);
        gotoLabel.execute(context);


        decrease.execute(assignedVariable);
        increase.execute(context.getVariableValue(val));
        jnz.execute(assignedVariable);
        if (L != FixedLabel.EMPTY) {
            ;
        }

        L = decrease.execute(context.getVariableValue(val));   //V2
        increase.execute(context);
        increase.execute(assignedVariable);
        jnz.execute(context.getVariableValue(val));
        if (L != FixedLabel.EMPTY) {
            return L;
        }

    }
}



/*
public class Assignment extends AbstractInstruction {
    private final Variable v;      // Destanation Var
    private final Variable vPrime; // Source Var
    private final Variable z1;     // Work Var

    private final Increase incV;
    private final Increase incVPrime;
    private final Increase incZ1;
    private final Decrease decVPrime;
    private final Decrease decZ1;
    private final Neutral neutralV;

    public Assignment(Variable v, Variable vPrime, WorkVariableManager workManager, Set<Variable> forbiddenVars) {
        super(InstructionData.ASSIGNMENT, v);
        this.v = v;
        this.vPrime = vPrime;
        this.z1 = workManager.nextFreeWorkVariable(forbiddenVars);

        this.incV = new Increase(v, FixedLabel.EMPTY);
        this.incVPrime = new Increase(vPrime, FixedLabel.EMPTY);
        this.incZ1 = new Increase(z1, FixedLabel.EMPTY);

        this.decVPrime = new Decrease(vPrime, FixedLabel.EMPTY);
        this.decZ1 = new Decrease(z1, FixedLabel.EMPTY);

        this.neutralV = new Neutral(v, FixedLabel.EMPTY);
    }

    public Label execute(Execution context) {
        // V ← 0
        context.setVariableValue(v, 0);
        // IF V' ≠ 0 GOTO L1
        if (context.getVariableValue(vPrime) != 0) {
            return Label.L1;
        }
        return Label.L3;
    }

    public Label executeL1(Execution context) {
        // V' ← V' - 1
        decVPrime.execute(context);
        // z1 ← z1 + 1
        incZ1.execute(context);
        // IF V' ≠ 0 GOTO L1
        if (context.getVariableValue(vPrime) != 0) {
            return Label.L1;
        }
        return Label.L2;
    }

    public Label executeL2(Execution context) {
        // z1 ← z1 - 1
        decZ1.execute(context);
        // V ← V + 1
        incV.execute(context);
        // V' ← V' + 1
        incVPrime.execute(context);
        // IF z1 ≠ 0 GOTO L2
        if (context.getVariableValue(z1) != 0) {
            return Label.L2;
        }
        return Label.L3;
    }

    public Label executeL3(Execution context) {
        // V ← V (Neutral)
        neutralV.execute(context);
        return FixedLabel.EMPTY;
    }


    public void runFullAssignment(Execution context) {
        Label label = execute(context);
        while (label != FixedLabel.EMPTY) {
            switch (label) {
                case L1:
                    label = executeL1(context);
                    break;
                case L2:
                    label = executeL2(context);
                    break;
                case L3:
                    label = executeL3(context);
                    break;
                default:
                    throw new RuntimeException("Unknown label: " + label);
            }
        }
    }

    public Variable getZ1() {
        return z1;
    }
}
*/


