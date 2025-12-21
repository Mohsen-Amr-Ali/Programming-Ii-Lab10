package view.impl.pages;

import view.StyledComponents.*;
import view.api.Controllable;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class HomePanel extends JPanel {
    private final Controllable controller;
    private final Runnable onStartGame; // Callback to MainFrame to switch screens

    private SBtn btnContinue;
    private SBtn btnNewGame;
    private SBtn btnLoadSource;
    private SLabel lblStatus;

    public HomePanel(Controllable controller, Runnable onStartGame) {
        this.controller = controller;
        this.onStartGame = onStartGame;

        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        setBackground(StyleColors.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        SLabel title = new SLabel("SUDOKU", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 48));
        title.setForeground(StyleColors.ACCENT);
        add(title, gbc);

        gbc.insets = new Insets(30, 0, 10, 0); // Spacer

        // Buttons
        btnContinue = new SBtn("Continue Game");
        btnNewGame = new SBtn("New Game");
        btnLoadSource = new SBtn("Load Source File");

        add(btnContinue, gbc);
        add(btnNewGame, gbc);
        add(btnLoadSource, gbc);

        lblStatus = new SLabel("", SwingConstants.CENTER);
        add(lblStatus, gbc);

        // Actions
        btnContinue.addActionListener(e -> handleContinue());
        btnNewGame.addActionListener(e -> handleNewGame());
        btnLoadSource.addActionListener(e -> handleLoadSource());
    }

    public void refreshState() {
        // Check Catalog to enable/disable Continue
        boolean[] cat = controller.getCatalog();
        boolean hasUnfinished = cat[0];
        btnContinue.setEnabled(hasUnfinished);

        if (hasUnfinished) {
            lblStatus.setText("Game in progress...");
        } else {
            lblStatus.setText("Ready");
        }
    }

    private void handleContinue() {
        // Assuming 'c' triggers logic for current game or specific method in backend
        try {
            // Note: In strict interface, we might need a specific trigger or assume 'e'/'m'/'h'
            // loads "unfinished" if it exists.
            // For this impl, we will request the board update which happens via Observer.
            // We'll try loading 'e' as a placeholder, expecting backend to prioritize current.
            controller.getGame('e');
            // The MainFrame observer will catch the update and switch screens.
        } catch (Exception e) {
            SOptionPane.showMessageDialog(this, "Error resuming: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleNewGame() {
        boolean[] cat = controller.getCatalog();
        if (cat[0]) { // Has unfinished
            int choice = SOptionPane.showConfirmDialog(this,
                    "An unfinished game exists. Starting a new game will delete it.\nProceed?",
                    "Warning", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;
        }

        // Difficulty Selection
        String[] options = {"Easy", "Medium", "Hard"};
        int diff = SOptionPane.showOptionDialog(this, "Select Difficulty", "New Game",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (diff == -1) return;

        char level = (diff == 0) ? 'e' : (diff == 1) ? 'm' : 'h';

        try {
            controller.getGame(level);
            // Observer handles transition
        } catch (Exception e) {
            SOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLoadSource() {
        SFileChooser fc = new SFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            try {
                controller.driveGames(f.getAbsolutePath());
                SOptionPane.showMessageDialog(this, "Games generated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshState();
            } catch (Exception e) {
                SOptionPane.showMessageDialog(this, "Invalid File: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}