package view.impl.pages;

import view.StyledComponents.*;
import view.api.Controllable;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class HomePanel extends JPanel {
    private final Controllable controller;
    private final Runnable onStartGame;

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
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);

        // -- BIG HERO TITLE --
        // We wrap the title in a panel to give it a "Hud" border
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(StyleColors.BACKGROUND);
        titlePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 2, 0, StyleColors.ACCENT), // Top/Bottom Cyan lines
                BorderFactory.createEmptyBorder(10, 40, 10, 40)
        ));

        SLabel title = new SLabel("SUDOKU", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 72));
        title.setForeground(StyleColors.TEXT);
        titlePanel.add(title, BorderLayout.CENTER);

        add(titlePanel, gbc);

        SLabel sub = new SLabel("PROTOCOL: LAB_10_V2", SwingConstants.CENTER);
        sub.setFont(new Font("Consolas", Font.PLAIN, 16));
        sub.setForeground(StyleColors.ACCENT);
        add(sub, gbc);

        // Spacer
        add(Box.createVerticalStrut(50), gbc);

        // -- BUTTON CONTAINER --
        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 0, 20)); // 20px gaps
        btnPanel.setOpaque(false); // Transparent so grid shows through
        btnPanel.setPreferredSize(new Dimension(300, 200));

        btnContinue = new SBtn("RESUME SESSION");
        btnNewGame = new SBtn("NEW OPERATION");
        btnLoadSource = new SBtn("LOAD DATA SOURCE");

        btnPanel.add(btnContinue);
        btnPanel.add(btnNewGame);
        btnPanel.add(btnLoadSource);

        add(btnPanel, gbc);

        // Status
        add(Box.createVerticalStrut(30), gbc);
        lblStatus = new SLabel("SYSTEM STANDBY", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Consolas", Font.PLAIN, 14));
        lblStatus.setForeground(StyleColors.SUCCESS);
        add(lblStatus, gbc);

        // Listeners
        btnContinue.addActionListener(e -> handleContinue());
        btnNewGame.addActionListener(e -> handleNewGame());
        btnLoadSource.addActionListener(e -> handleLoadSource());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // 1. Draw "Cyber Grid"
        g2.setColor(new Color(35, 35, 45)); // Very subtle lighter grey
        int cellSize = 40;

        // Vertical lines
        for(int x = 0; x < getWidth(); x += cellSize) {
            g2.drawLine(x, 0, x, getHeight());
        }
        // Horizontal lines
        for(int y = 0; y < getHeight(); y += cellSize) {
            g2.drawLine(0, y, getWidth(), y);
        }

        // 2. Draw "Decorations" (Fake Tech Data)
        g2.setFont(new Font("Consolas", Font.PLAIN, 12));
        g2.setColor(new Color(60, 60, 80)); // Dim text

        String[] logs = {
                "SYS_BOOT... [OK]",
                "LOADING UI... [OK]",
                "MEMORY: 2048KB",
                "CONNECTING...",
                "USER: ADMIN"
        };

        int startY = getHeight() - 100;
        for(int i=0; i<logs.length; i++) {
            g2.drawString(logs[i], 20, startY + (i*15));
        }

        // Corner bracket decoration (Top Right)
        g2.setColor(StyleColors.ACCENT);
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(getWidth() - 30, 20, getWidth() - 20, 20); // Horiz
        g2.drawLine(getWidth() - 20, 20, getWidth() - 20, 30); // Vert
    }

    public void refreshState() {
        boolean[] cat = controller.getCatalog();
        boolean hasUnfinished = cat[0];
        btnContinue.setEnabled(hasUnfinished);

        if(hasUnfinished) {
            lblStatus.setText(">> SESSION ACTIVE <<");
            lblStatus.setForeground(StyleColors.ACCENT);
        } else {
            lblStatus.setText("SYSTEM READY");
            lblStatus.setForeground(StyleColors.SUCCESS);
        }
    }

    // ... (Keep existing handlers exactly the same) ...
    private void handleContinue() {
        try { controller.getGame('e'); }
        catch (Exception e) { SOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void handleNewGame() {
        boolean[] cat = controller.getCatalog();
        if (cat[0]) {
            int c = SOptionPane.showConfirmDialog(this, "OVERWRITE DATA?", "WARNING", JOptionPane.YES_NO_OPTION);
            if (c != JOptionPane.YES_OPTION) return;
        }
        String[] options = {"EASY", "MEDIUM", "HARD"};
        int diff = SOptionPane.showOptionDialog(this, "SELECT DIFFICULTY", "INIT",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (diff == -1) return;
        char level = (diff == 0) ? 'e' : (diff == 1) ? 'm' : 'h';
        try { controller.getGame(level); }
        catch (Exception e) { SOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void handleLoadSource() {
        SFileChooser fc = new SFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            try {
                controller.driveGames(f.getAbsolutePath());
                SOptionPane.showMessageDialog(this, "DATA IMPORTED", "SUCCESS", JOptionPane.INFORMATION_MESSAGE);
                refreshState();
            } catch (Exception e) { SOptionPane.showMessageDialog(this, e.getMessage(), "FAIL", JOptionPane.ERROR_MESSAGE); }
        }
    }
}