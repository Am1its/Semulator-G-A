package all.logic.program;

import all.logic.label.Label;
import all.logic.label.LabelImpl;
import java.util.Set;
import java.util.HashSet;

public class LabelFactory {
    private int labelCounter = 1;
    private final Set<Integer> usedLabels = new HashSet<>();

    public Label nextFreeLabel(Set<Integer> forbiddenLabels) {
        while (forbiddenLabels.contains(labelCounter) || usedLabels.contains(labelCounter)) {
            labelCounter++;
        }
        usedLabels.add(labelCounter);
        Label label = new LabelImpl(labelCounter);
        labelCounter++;
        return label;
    }

    public Label nextFreeLabel() {
        while (usedLabels.contains(labelCounter)) {
            labelCounter++;
        }
        usedLabels.add(labelCounter);
        Label label = new LabelImpl(labelCounter);
        labelCounter++;
        return label;
    }

    public Label getLabel(int labelNumber) {
        usedLabels.add(labelNumber);
        return new LabelImpl(labelNumber);
    }

    public void releaseLabel(int labelNumber) {
        usedLabels.remove(labelNumber);
    }
}
