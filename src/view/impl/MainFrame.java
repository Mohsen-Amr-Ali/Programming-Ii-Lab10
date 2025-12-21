package view.impl;

import view.StyledComponents.StyleColors;
import view.api.Controllable;
import view.api.GameObserver;
import view.impl.pages.GamePanel;
import view.impl.pages.HomePanel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements GameObserver {
    private final Controllable controller;
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private HomePanel homePanel;
    private GamePanel gamePanel;

    public MainFrame(Controllable controller) {
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setTitle("Sudoku Lab 10");
        setSize(720, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(StyleColors.BACKGROUND);

        // Initialize Pages
        homePanel = new HomePanel(controller, this::showGame);
        gamePanel = new GamePanel(controller, this::showHome);

        mainPanel.add(homePanel, "HOME");
        mainPanel.add(gamePanel, "GAME");

        add(mainPanel);

        // Initial State
        showHome();
    }

    private void showHome() {
        homePanel.refreshState();
        cardLayout.show(mainPanel, "HOME");
    }

    private void showGame() {
        cardLayout.show(mainPanel, "GAME");
    }

    // --- Observer Implementation ---

    @Override
    public void updateBoard(int[][] board, boolean[][] isFixed) {
        // When Adapter pushes new board data, we automatically switch to Game View
        gamePanel.updateBoardData(board, isFixed);
        showGame();
    }

    @Override
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Message", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showError(String error) {
        JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
    }
}