package all.logic.instruction;

public enum InstructionData {

    INCREASE("INCREASE", 1),
    DECREASE("DECREASE", 1),
    NEUTRAL("NEUTRAL", 0),
    JUMP_NOT_ZERO("JNZ", 2),
    ZERO_VARIABLE("ZERO_VARIABLE",1),
    GOTO_LABEL("GOTO_LABEL",1),
    ASSIGNMENT("ASSIGNMENT",4),
    CONSTANT_ASSIGMENT("CONSTANT_ASSIGNMENT",2 ),
    JUMP_ZERO("JUMP_ZERO", 2),
    JUMP_EQUAL_CONSTANT("GEC", 2),
    JUMP_EQUAL_VARIABLE("JEV", 2),
    COMPOSITION("COMPOSITION", 0),
    QUOTE("QUOTE", 5),
    JUMP_EQUAL_FUNCTION("JUMP_EQUAL_FUNCTION", 6);



    private final String name;
    private  int cycles;

    InstructionData(String name, int cycles) {
        this.name = name;
        this.cycles = cycles;
    }

    public String getName() {
        return name;
    }

    public int getCycles() {
        return cycles;
    }

    public void  setCycles(int cycles) {
        this.cycles+= cycles;
    }
}
