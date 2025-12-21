package view.impl;

import view.StyledComponents.SBtn;
import view.StyledComponents.StyleColors;
import view.api.Controllable;
import view.api.GameObserver;
import view.impl.pages.GamePanel;
import view.impl.pages.HomePanel;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class MainFrame extends JFrame implements GameObserver {
    private final Controllable controller;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private HomePanel homePanel;
    private GamePanel gamePanel;

    // -- AUDIO --
    private SoundManager soundManager;
    private SBtn btnMute;

    public MainFrame(Controllable controller) {
        this.controller = controller;
        initUI();
        initAudio();
    }

    private void initAudio() {
        soundManager = new SoundManager();

        String musicPath = null;

        // Check possible locations silently
        if (new java.io.File("bgm.wav").exists()) {
            musicPath = "bgm.wav";
        } else if (new java.io.File("bgm.wav.wav").exists()) {
            musicPath = "bgm.wav.wav";
        } else if (new java.io.File("src/bgm.wav").exists()) {
            musicPath = "src/bgm.wav";
        }

        // Only try to play if we found a path
        if (musicPath != null) {
            soundManager.playBackgroundMusic(musicPath);
        }
    }

    private void initUI() {
        setTitle("Sudoku Lab 10 [CYBER_EDITION]");
        setSize(1024, 768); // Larger default start size
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- ROBUST LAYOUT (Fixes Resizing Crash) ---
        // We use JLayeredPane with OverlayLayout.
        // This stacks panels on top of each other and AUTOMATICALLY resizes them
        // to fill the window. No manual math required.
        JLayeredPane layers = new JLayeredPane();
        layers.setLayout(new OverlayLayout(layers));
        setContentPane(layers);

        // -- LAYER 1: CONTENT (Bottom) --
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(StyleColors.BACKGROUND);

        homePanel = new HomePanel(controller, this::showGame);
        gamePanel = new GamePanel(controller, this::showHome);

        mainPanel.add(homePanel, "HOME");
        mainPanel.add(gamePanel, "GAME");

        // -- LAYER 2: HUD (Top) --
        // A transparent panel that covers the whole screen but passes clicks through
        JPanel hudPanel = new JPanel(new BorderLayout());
        hudPanel.setOpaque(false); // Transparent

        // Mute Button Container (Top-Right aligned)
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20));
        topBar.setOpaque(false);

        btnMute = new SBtn("AUDIO: ON");
        btnMute.setPreferredSize(new Dimension(100, 30));
        btnMute.addActionListener(e -> {
            soundManager.toggleMute();
            btnMute.setText(soundManager.isMuted() ? "AUDIO: OFF" : "AUDIO: ON");
            btnMute.setForeground(soundManager.isMuted() ? StyleColors.ERROR : StyleColors.ACCENT);
        });

        topBar.add(btnMute);
        hudPanel.add(topBar, BorderLayout.NORTH);

        // Add layers (Note: In OverlayLayout, the first component added is ON TOP)
        // Wait, for JLayeredPane with OverlayLayout, Z-order depends on add order.
        // Usually last added is bottom, first added is top.
        layers.add(hudPanel);  // Top
        layers.add(mainPanel); // Bottom

        showHome();
    }

    private void showHome() {
        homePanel.refreshState();
        cardLayout.show(mainPanel, "HOME");
        // Ensure HUD is visible over home
        btnMute.setVisible(true);
    }

    private void showGame() {
        cardLayout.show(mainPanel, "GAME");
    }

    @Override
    public void updateBoard(int[][] board, boolean[][] isFixed) {
        gamePanel.updateBoardData(board, isFixed);
        showGame();
    }

    @Override
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "SYSTEM MESSAGE", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showError(String error) {
        JOptionPane.showMessageDialog(this, error, "CRITICAL ERROR", JOptionPane.ERROR_MESSAGE);
    }
}