package all.logic.variable;

public class VariableImpl implements Variable {

    private final VariableType type;
    private final int number;

    public VariableImpl(VariableType type, int number) {
        this.type = type;
        this.number = number;
    }

    @Override
    public VariableType getType() {
        return type;
    }

    @Override
    public String getRepresentation() {
        return type.getVariableRepresentation(number);
    }

    public int getNumber() {
        return number;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        VariableImpl other = (VariableImpl) obj;
        return this.type == other.type && this.number == other.number;
    }

    @Override
    public int hashCode() {
        return 31 * type.hashCode() + Integer.hashCode(number);
    }

}
