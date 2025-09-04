package all.logic.label;

import all.logic.variable.VariableImpl;

import java.util.Objects;

public class LabelImpl implements Label {
    private final String label;

    public LabelImpl(int number) {
        label = "L" + number;
    }

    @Override
    public String getLabelRepresentation() {
        return label;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        LabelImpl other = (LabelImpl) obj;
        return this.getLabelRepresentation().equals(other.getLabelRepresentation());
    }

    @Override
    public int hashCode() {return Objects.hash(this.getLabelRepresentation());}
}
