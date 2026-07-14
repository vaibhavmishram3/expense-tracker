import theme.ThemeManager;
import ui.LoginFrame;
import utils.FileManager;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        // Ensure data directories exist
        FileManager.ensureDirectories();

        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // fall back to default
        }

        // Apply dark theme defaults before anything renders
        ThemeManager.setTheme("DARK");
        ThemeManager.applyGlobalDefaults();

        // Launch on EDT
        SwingUtilities.invokeLater(() -> {
            System.out.println("=== ExpenseTrackerProMax Starting ===");
            new LoginFrame();
        });
    }
}