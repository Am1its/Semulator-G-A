package resources.execute.header;

import dto.ProgramDTO;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import resources.execute.ExecuteScreenController;
import java.util.function.Consumer;

/**
 * Header Controller for Execute Screen
 * Displays: Username, Program Name, Credits, Architecture Selector
 * Also includes: Expand & Collapse buttons for program expansion control
 */
public class EheaderController {

    // ==================== FXML COMPONENTS ====================
    @FXML private Label username;
    @FXML private Label programName;
    @FXML private Label credits;
    @FXML private Label currentArchitecture;
    @FXML private ComboBox<Integer> architectureSelector;

    // Expand/Collapse Buttons
    @FXML private Button expandButton;
    @FXML private Button collapseButton;
    @FXML private ComboBox<Integer> expandLevel;
    @FXML private ComboBox<Integer> collapseLevel;

    // Back Button
    @FXML private Button backButton;

    // ==================== DATA ====================
    private ExecuteScreenController parentController;
    private Consumer<Integer> onExpandAction;
    private Consumer<Integer> onCollapseAction;
    private int currentDegree = 0;

    // ==================== INITIALIZATION ====================
    @FXML
    public void initialize() {
        System.out.println("✓ EheaderController initialized");

        // Setup Architecture ComboBox (I-IV)
        if (architectureSelector != null) {
            architectureSelector.getItems().addAll(1, 2, 3, 4);
            architectureSelector.setValue(1); // Default to I
            architectureSelector.setOnAction(event -> handleArchitectureChange());
        }

        // Setup Expand ComboBox (0-4)
        if (expandLevel != null) {
            expandLevel.getItems().addAll(0, 1, 2, 3, 4);
            expandLevel.setPromptText("Select Level");
        }

        // Setup Collapse ComboBox (0-3)
        if (collapseLevel != null) {
            collapseLevel.getItems().addAll(0, 1, 2, 3);
            collapseLevel.setPromptText("Select Level");
        }

        // Setup Expand Button
        if (expandButton != null) {
            expandButton.setOnAction(event -> {
                if (expandLevel.getValue() != null && onExpandAction != null) {
                    onExpandAction.accept(expandLevel.getValue());
                }
            });
        }

        // Setup Collapse Button
        if (collapseButton != null) {
            collapseButton.setOnAction(event -> {
                if (collapseLevel.getValue() != null && onCollapseAction != null) {
                    onCollapseAction.accept(collapseLevel.getValue());
                }
            });
        }

        // Setup Back Button
        if (backButton != null) {
            backButton.setOnAction(event -> onBackToDashboard());
        }
    }

    // ==================== PUBLIC SETTERS ====================

    public void setParentController(ExecuteScreenController parent) {
        this.parentController = parent;
    }

    public void setUsername(String user) {
        if (username != null) {
            username.setText("👤 " + user);
        }
    }

    public void setProgramName(String name) {
        if (programName != null) {
            programName.setText("📋 " + name);
        }
    }

    public void setCredits(Integer credits) {
        if (this.credits != null) {
            this.credits.setText("💳 Credits: " + credits);
        }
    }

    public void setArchitectureSummary(String summary) {
        if (currentArchitecture != null) {
            currentArchitecture.setText(summary);
        }
    }

    public void setOnExpand(Consumer<Integer> action) {
        this.onExpandAction = action;
    }

    public void setOnCollapse(Consumer<Integer> action) {
        this.onCollapseAction = action;
    }

    // ==================== EVENT HANDLERS ====================

    @FXML
    private void handleArchitectureChange() {
        Integer selected = architectureSelector.getValue();
        if (selected != null && parentController != null) {
            parentController.onArchitectureChanged(selected);
            updateArchitectureDisplay(selected);
        }
    }

    private void updateArchitectureDisplay(Integer level) {
        String display = switch (level) {
            case 1 -> "Architecture I";
            case 2 -> "Architecture II";
            case 3 -> "Architecture III";
            case 4 -> "Architecture IV";
            default -> "Unknown";
        };

        if (currentArchitecture != null) {
            currentArchitecture.setText("🏗️ " + display);
        }
    }

    private void onBackToDashboard() {
        if (parentController != null) {
            parentController.onBackToDashboard();
        }
    }

    // ==================== GETTERS ====================

    public Button getBackButton() {
        return backButton;
    }

    public Integer getSelectedArchitecture() {
        return architectureSelector != null ? architectureSelector.getValue() : 1;
    }

    public void setCurrentDegree(int degree) {
        this.currentDegree = degree;
        System.out.println("✓ Current degree set to: " + degree);

        // Update collapse items only (can collapse to 0 through current-1)
        if (collapseLevel != null) {
            collapseLevel.getItems().clear();
            for (int i = 0; i < degree; i++) {
                collapseLevel.getItems().add(i);
            }
            System.out.println("  Collapse options: 0-" + (degree - 1));
        }

        // Update expand level display
        if (expandLevel != null) {
            expandLevel.setValue(degree);
            System.out.println("  Expand level set to: " + degree);
        }
    }

    public int getCurrentDegree() {
        return currentDegree;
    }
}
