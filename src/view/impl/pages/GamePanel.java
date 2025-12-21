package view.impl.pages;

import common.exceptions.InvalidGame;
import view.StyledComponents.*;
import view.api.Controllable;
import view.api.UserAction;
import view.impl.components.SudokuBoard;
import view.impl.components.SudokuCell;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;

public class GamePanel extends JPanel {
    private final Controllable controller;
    private final SudokuBoard board;
    private final Runnable onBack; // Callback to MainFrame

    private SBtn btnVerify;
    private SBtn btnSolve;
    private SBtn btnUndo;
    private SBtn btnBack;

    private boolean lastVerifyPassed = false;

    public GamePanel(Controllable controller, Runnable onBack) {
        this.controller = controller;
        this.onBack = onBack;
        this.board = new SudokuBoard();

        initUI();
        setupInput();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(StyleColors.BACKGROUND);

        // -- Header --
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(StyleColors.BACKGROUND);

        // --- UPDATE: Add padding to move button away from corner ---
        // 15px Top, 20px Left, 10px Bottom, 0 Right
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 0));
        // -----------------------------------------------------------

        btnBack = new SBtn("Back");
        header.add(btnBack);
        add(header, BorderLayout.NORTH);

        // -- Board --
        JPanel boardContainer = new JPanel(new GridBagLayout()); // Center the board
        boardContainer.setBackground(StyleColors.BACKGROUND);
        boardContainer.add(board);
        add(boardContainer, BorderLayout.CENTER);

        // -- Footer --
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        footer.setBackground(StyleColors.BACKGROUND);
        // Padding for bottom buttons
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        btnUndo = new SBtn("Undo");
        btnVerify = new SBtn("Verify");
        btnSolve = new SBtn("Solve");
        btnSolve.setEnabled(false);

        footer.add(btnUndo);
        footer.add(btnVerify);
        footer.add(btnSolve);
        add(footer, BorderLayout.SOUTH);

        // -- Listeners --
        btnBack.addActionListener(e -> onBack.run());
        btnVerify.addActionListener(e -> doVerify());
        btnSolve.addActionListener(e -> doSolve());
        btnUndo.addActionListener(e -> doUndo());

        // Callback from Board when data changes
        board.setOnUserAction(action -> {
            try {
                controller.logUserAction(action);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            // Invalidate verify state on any change
            lastVerifyPassed = false;
            btnSolve.setEnabled(false);
        });
    }

    public void updateBoardData(int[][] data, boolean[][] isFixed) {
        board.loadBoard(data, isFixed);
        lastVerifyPassed = false;
        btnSolve.setEnabled(false);
    }

    private void setupInput() {
        // Handle Keyboard Input on the Board component
        board.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });
    }

    private void handleKeyPress(KeyEvent e) {
        SudokuCell cell = board.getSelectedCell();
        if (cell == null || !cell.isEditable()) return;

        char c = e.getKeyChar();
        int val = -1;

        if (Character.isDigit(c)) {
            val = Character.getNumericValue(c);
        } else if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE || e.getKeyCode() == KeyEvent.VK_DELETE) {
            val = 0;
        }

        if (val >= 0 && val <= 9) {
            int oldVal = cell.getValue();
            if (oldVal == val) return; // No change

            cell.setValue(val);

            // Log and update state
            try {
                controller.logUserAction(new UserAction(cell.getRow(), cell.getCol(), val, oldVal));
            } catch (IOException ex) {
                ex.printStackTrace();
            }

            // Interaction resets verification
            lastVerifyPassed = false;
            cell.setError(false);
            btnSolve.setEnabled(false);
        }
    }

    private void doVerify() {
        int[][] data = board.getBoardState();
        boolean[][] status = controller.verifyGame(data);

        board.applyErrorMask(status);

        // Check if fully valid (no false in status)
        boolean allValid = true;
        for(int i=0; i<9; i++) for(int j=0; j<9; j++) if(!status[i][j]) allValid = false;

        lastVerifyPassed = allValid;

        // Check Solve Condition
        int empty = board.getEmptyCount();
        btnSolve.setEnabled(lastVerifyPassed && empty <= 5);

        if (allValid) {
            SOptionPane.showMessageDialog(this, "Board is valid so far.", "Verified", JOptionPane.INFORMATION_MESSAGE);
        } else {
            SOptionPane.showMessageDialog(this, "Duplicates found (Marked in Red).", "Verification Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doSolve() {
        try {
            int[][] data = board.getBoardState();
            int[][] solved = controller.solveGame(data);
            board.loadBoard(solved, null); // Keep fixed state as is
            SOptionPane.showMessageDialog(this, "Puzzle Solved!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidGame e) {
            SOptionPane.showMessageDialog(this, e.getMessage(), "Solve Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doUndo() {
        try {
            controller.undo();
            // We do NOT need to manually update the board here.
            // The Controller (Member B) is responsible for firing
            // the Observer's updateBoard() method after the undo is complete.
        } catch (IOException e) {
            SOptionPane.showMessageDialog(this, "Undo failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}