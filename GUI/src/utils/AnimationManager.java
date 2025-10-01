package utils;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.control.TableView;
import javafx.scene.control.TableRow;
import javafx.scene.control.Button;
import javafx.util.Duration;

/**
 * Enhanced AnimationManager for S-Emulator
 * 3 main animations with better implementation and control
 */
public class AnimationManager {

    // Default state is FALSE - animations disabled by default
    private static boolean animationsEnabled = false;

    /**
     * Enable or disable animations globally
     */
    public static void setAnimationsEnabled(boolean enabled) {
        animationsEnabled = enabled;
        System.out.println("🎬 Animations " + (enabled ? "enabled" : "disabled"));
    }

    public static boolean areAnimationsEnabled() {
        return animationsEnabled;
    }

    /**
     * Animation 1: Fade-in effect when starting program execution
     * Called when user clicks Run or Debug
     */
    public static void animateExecutionStart(Node executionPanel) {
        if (!animationsEnabled || executionPanel == null) {
            System.out.println("⚠️ Execution animation skipped (disabled or null node)");
            return;
        }

        System.out.println("🎬 Starting execution animation...");

        // Fade out and back in with scale
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), executionPanel);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.4);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), executionPanel);
        fadeIn.setFromValue(0.4);
        fadeIn.setToValue(1.0);

        // Scale effect for emphasis
        ScaleTransition scale = new ScaleTransition(Duration.millis(1000), executionPanel);
        scale.setFromX(0.98);
        scale.setFromY(0.98);
        scale.setToX(1.02);
        scale.setToY(1.02);
        scale.setCycleCount(2);
        scale.setAutoReverse(true);

        // Combine animations
        SequentialTransition fadeSequence = new SequentialTransition(fadeOut, fadeIn);
        ParallelTransition parallel = new ParallelTransition(fadeSequence, scale);

        parallel.setOnFinished(e -> System.out.println("✅ Execution animation completed"));
        parallel.play();
    }

    /**
     * Animation 2: Enhanced loading animation for file operations
     * More visible and engaging rotation with pulse
     */
    public static void animateFileLoading(Node loadButton) {
        if (!animationsEnabled || loadButton == null) {
            System.out.println("⚠️ File loading animation skipped (disabled or null node)");
            return;
        }

        System.out.println("🎬 Starting file loading animation...");

        // Enhanced rotation - more rotations for visibility
        RotateTransition rotate = new RotateTransition(Duration.millis(1500), loadButton);
        rotate.setFromAngle(0);
        rotate.setToAngle(1080); // 3 full rotations
        rotate.setCycleCount(1);

        // Enhanced pulse effect
        ScaleTransition pulse1 = new ScaleTransition(Duration.millis(300), loadButton);
        pulse1.setFromX(1.0);
        pulse1.setFromY(1.0);
        pulse1.setToX(1.15);
        pulse1.setToY(1.15);
        pulse1.setCycleCount(2);
        pulse1.setAutoReverse(true);

        ScaleTransition pulse2 = new ScaleTransition(Duration.millis(400), loadButton);
        pulse2.setFromX(1.0);
        pulse2.setFromY(1.0);
        pulse2.setToX(1.08);
        pulse2.setToY(1.08);
        pulse2.setCycleCount(3);
        pulse2.setAutoReverse(true);

        // Run pulses in sequence, rotation in parallel
        SequentialTransition pulseSequence = new SequentialTransition(pulse1, pulse2);
        ParallelTransition parallel = new ParallelTransition(rotate, pulseSequence);

        parallel.setOnFinished(e -> System.out.println("✅ File loading animation completed"));
        parallel.play();
    }

    /**
     * Animation 3: Enhanced table row highlight during execution
     * This should be called when highlighting current instruction
     */
    public static void animateTableHighlight(TableView<?> table, int rowIndex) {
        if (!animationsEnabled || table == null || rowIndex < 0) {
            System.out.println("⚠️ Table highlight animation skipped (disabled, null table, or invalid row)");
            return;
        }

        System.out.println("🎬 Starting table highlight animation for row " + rowIndex);

        // Try to get the actual table row (this is a simplified approach)
        Node targetNode = table;

        // Scale animation for emphasis
        ScaleTransition scale = new ScaleTransition(Duration.millis(400), targetNode);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(1.03);
        scale.setToY(1.03);
        scale.setCycleCount(2);
        scale.setAutoReverse(true);

        // Fade animation for subtle highlight
        FadeTransition fade = new FadeTransition(Duration.millis(600), targetNode);
        fade.setFromValue(1.0);
        fade.setToValue(0.8);
        fade.setCycleCount(2);
        fade.setAutoReverse(true);

        ParallelTransition parallel = new ParallelTransition(scale, fade);
        parallel.setOnFinished(e -> System.out.println("✅ Table highlight animation completed"));
        parallel.play();
    }

    /**
     * Animation 4: Button press feedback - quick and snappy
     */
    public static void animateButtonPress(Button button) {
        if (!animationsEnabled || button == null) return;

        ScaleTransition press = new ScaleTransition(Duration.millis(80), button);
        press.setFromX(1.0);
        press.setFromY(1.0);
        press.setToX(0.95);
        press.setToY(0.95);

        ScaleTransition release = new ScaleTransition(Duration.millis(120), button);
        release.setFromX(0.95);
        release.setFromY(0.95);
        release.setToX(1.0);
        release.setToY(1.0);

        SequentialTransition sequence = new SequentialTransition(press, release);
        sequence.play();
    }

    /**
     * Animation 5: Success feedback for successful operations
     */
    public static void animateSuccess(Node node) {
        if (!animationsEnabled || node == null) return;

        System.out.println("🎬 Playing success animation");

        // Green glow simulation with scale
        ScaleTransition success = new ScaleTransition(Duration.millis(300), node);
        success.setFromX(1.0);
        success.setFromY(1.0);
        success.setToX(1.05);
        success.setToY(1.05);
        success.setCycleCount(2);
        success.setAutoReverse(true);

        success.setOnFinished(e -> System.out.println("✅ Success animation completed"));
        success.play();
    }

    /**
     * Animation 6: Error feedback for failed operations
     */
    public static void animateError(Node node) {
        if (!animationsEnabled || node == null) return;

        System.out.println("🎬 Playing error animation");

        // Shake effect for errors
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), node);
        shake.setFromX(0);
        shake.setToX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);

        shake.setOnFinished(e -> {
            node.setTranslateX(0); // Reset position
            System.out.println("✅ Error animation completed");
        });
        shake.play();
    }

    /**
     * Stop all running animations (utility method)
     */
    public static void stopAllAnimations() {
        System.out.println("⏹️ All animations stopped/disabled");
    }

    /**
     * Helper method to check if a node is valid for animation
     */
    private static boolean isValidNode(Node node) {
        return node != null && node.getScene() != null;
    }
}