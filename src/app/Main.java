package app;

import adapter.GameAdapter;
import controller.impl.GameDriver;
import view.impl.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Execute on Event Dispatch Thread for Swing safety
        SwingUtilities.invokeLater(() -> {
            try {
                // 1. Create Backend (Controller)
                GameDriver driver = new GameDriver();

                // 2. Create Adapter (Bridge)
                // Adapter takes Viewable, implements Controllable
                GameAdapter adapter = new GameAdapter(driver);

                // 3. Create Frontend (View), injecting Adapter
                // Note: SudokuGUI constructor must accept Controllable
                MainFrame gui = new MainFrame(adapter);

                // 4. Register View as Observer to Adapter
                // This allows the Adapter to push updates (like "Board Fixed Cells") back to GUI
                adapter.setObserver(gui);

                // 5. Launch
                gui.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Fatal Error during startup: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}