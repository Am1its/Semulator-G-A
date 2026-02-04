package all.logic.instruction;

public class Pair {
    private  final String name;
    private final  boolean isFunction;

    public Pair(String name, boolean value) {
        this.name = name;
        isFunction = value;
    }
    public String getName() {
        return name;
    }
    @Override public String toString() {
        return (isFunction ? "FN" : "ARG") + ":" + name;
    }
    public boolean isFunction() {
        return isFunction;
    }
}

