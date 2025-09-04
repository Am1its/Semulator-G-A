package all.logic.program;

import all.logic.label.Label;
import all.logic.label.LabelImpl;

import java.util.Set;
import java.util.HashSet;

public class LabelFactory {
    private static int labelCounter = 1;
    private final Set<Label> usedLabels = new HashSet<>();

    public Label nextFreeLabel(Set<Label> forbiddenLabels) {
        Label label;
        /*do {
            label = new LabelImpl(labelCounter);
            labelCounter++;
        } while (forbiddenLabels.contains(label) || usedLabels.contains(label));
        usedLabels.add(label);
        return label;*/
        return new LabelImpl(labelCounter++);
    }

    public void reset() {
        labelCounter = 1;
        usedLabels.clear();
    }
}
