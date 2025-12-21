package view.impl.pages;

import common.exceptions.InvalidGame;
import view.StyledComponents.*;
import view.api.Controllable;
import view.api.UserAction;
import view.impl.components.SudokuBoard;
import view.impl.components.SudokuCell;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;

public class GamePanel extends JPanel {
    private final Controllable controller;
    private final SudokuBoard board;
    private final Runnable onBack;

    private SBtn btnVerify, btnSolve, btnUndo, btnBack;
    private boolean lastVerifyPassed = false;

    public GamePanel(Controllable controller, Runnable onBack) {
        this.controller = controller;
        this.onBack = onBack;
        this.board = new SudokuBoard();
        initUI();
        setupInput();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(StyleColors.BACKGROUND);

        // -- TOP BAR --
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(StyleColors.BACKGROUND);
        topBar.setBorder(new EmptyBorder(20, 40, 10, 40));

        btnBack = new SBtn("<< BACK");
        btnBack.setPreferredSize(new Dimension(120, 40));
        topBar.add(btnBack, BorderLayout.WEST);

        add(topBar, BorderLayout.NORTH);

        // -- CENTER BOARD (SCROLLABLE) --
        // We use a ScrollPane to handle small resolutions gracefully
        JPanel boardWrapper = new JPanel(new GridBagLayout());
        boardWrapper.setBackground(StyleColors.BACKGROUND);
        boardWrapper.add(board);

        JScrollPane scrollPane = new JScrollPane(boardWrapper);
        scrollPane.setBorder(null); // No border for the scroll area
        scrollPane.getViewport().setBackground(StyleColors.BACKGROUND);
        // Increase scroll speed
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // -- BOTTOM COMMANDS --
        JPanel cmdPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        cmdPanel.setBackground(StyleColors.BACKGROUND);
        cmdPanel.setBorder(new EmptyBorder(20, 0, 30, 0));

        btnUndo = new SBtn("UNDO");
        btnVerify = new SBtn("VERIFY");
        btnSolve = new SBtn("AUTO-SOLVE");

        btnUndo.setPreferredSize(new Dimension(100, 50));
        btnVerify.setPreferredSize(new Dimension(140, 50));
        btnSolve.setPreferredSize(new Dimension(140, 50));
        btnSolve.setEnabled(false);

        cmdPanel.add(btnUndo);
        cmdPanel.add(btnVerify);
        cmdPanel.add(btnSolve);
        add(cmdPanel, BorderLayout.SOUTH);

        // -- Listeners --
        btnBack.addActionListener(e -> onBack.run());
        btnVerify.addActionListener(e -> doVerify());
        btnSolve.addActionListener(e -> doSolve());
        btnUndo.addActionListener(e -> doUndo());

        board.setOnUserAction(action -> {
            try { controller.logUserAction(action); } catch (IOException ex) {}
            lastVerifyPassed = false;
            btnSolve.setEnabled(false);
        });
    }

    // ... (All logic methods remain exactly the same) ...

    public void updateBoardData(int[][] data, boolean[][] isFixed) {
        board.loadBoard(data, isFixed);
        lastVerifyPassed = false;
        btnSolve.setEnabled(false);
    }

    private void setupInput() {
        board.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { handleKeyPress(e); }
        });
    }

    private void handleKeyPress(KeyEvent e) {
        SudokuCell cell = board.getSelectedCell();
        if (cell == null || !cell.isEditable()) return;

        char c = e.getKeyChar();
        int val = -1;
        if (Character.isDigit(c)) val = Character.getNumericValue(c);
        else if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE || e.getKeyCode() == KeyEvent.VK_DELETE) val = 0;

        if (val >= 0 && val <= 9) {
            int oldVal = cell.getValue();
            if (oldVal == val) return;
            cell.setValue(val);
            try { controller.logUserAction(new UserAction(cell.getRow(), cell.getCol(), val, oldVal)); } catch (IOException ex) {}
            lastVerifyPassed = false;
            cell.setError(false);
            btnSolve.setEnabled(false);
        }
    }

    private void doVerify() {
        int[][] data = board.getBoardState();
        boolean[][] status = controller.verifyGame(data);
        board.applyErrorMask(status);
        boolean allValid = true;
        for(int i=0; i<9; i++) for(int j=0; j<9; j++) if(!status[i][j]) allValid = false;
        lastVerifyPassed = allValid;
        int empty = board.getEmptyCount();
        btnSolve.setEnabled(lastVerifyPassed && empty <= 5);

        if (allValid) SOptionPane.showMessageDialog(this, "SYSTEM INTEGRITY: VALID", "VERIFIED", JOptionPane.INFORMATION_MESSAGE);
        else SOptionPane.showMessageDialog(this, "CONFLICTS DETECTED", "ERROR", JOptionPane.ERROR_MESSAGE);
    }

    private void doSolve() {
        try {
            int[][] data = board.getBoardState();
            int[][] solved = controller.solveGame(data);
            board.loadBoard(solved, null);
        } catch (InvalidGame e) {
            SOptionPane.showMessageDialog(this, e.getMessage(), "SOLVE FAILED", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doUndo() {
        try { controller.undo(); }
        catch (IOException e) { SOptionPane.showMessageDialog(this, e.getMessage(), "UNDO ERROR", JOptionPane.ERROR_MESSAGE); }
    }
}