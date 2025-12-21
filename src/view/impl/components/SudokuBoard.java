package view.impl.components;

import view.StyledComponents.StyleColors;
import view.api.UserAction;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class SudokuBoard extends JPanel {
    private final SudokuCell[][] cells = new SudokuCell[9][9];
    private SudokuCell selectedCell = null;
    private Consumer<UserAction> onUserAction;

    public SudokuBoard() {
        setLayout(new GridLayout(9, 9));
        setBackground(StyleColors.BACKGROUND);

        // THICK Neon Border around the entire board
        setBorder(BorderFactory.createLineBorder(StyleColors.ACCENT, 4));

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                SudokuCell cell = new SudokuCell(i, j);
                cells[i][j] = cell;
                add(cell);

                cell.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        selectCell(cell);
                    }
                });
            }
        }
    }

    // ... (Keep the rest of the methods exactly as they were: setOnUserAction, selectCell, etc.) ...

    public void setOnUserAction(Consumer<UserAction> listener) { this.onUserAction = listener; }

    public void selectCell(SudokuCell cell) {
        if (selectedCell != null) selectedCell.setSelected(false);
        selectedCell = cell;
        selectedCell.setSelected(true);
        this.requestFocusInWindow();
    }

    public SudokuCell getSelectedCell() { return selectedCell; }

    public void updateCell(int row, int col, int value) { cells[row][col].setValue(value); }

    public void loadBoard(int[][] board, boolean[][] isFixed) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                cells[i][j].setValue(board[i][j]);
                boolean fixed = (isFixed != null) && isFixed[i][j];
                cells[i][j].setEditable(!fixed);
                cells[i][j].setError(false);
            }
        }
    }

    public int[][] getBoardState() {
        int[][] board = new int[9][9];
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                board[i][j] = cells[i][j].getValue();
            }
        }
        return board;
    }

    public void applyErrorMask(boolean[][] isValid) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                cells[i][j].setError(!isValid[i][j]);
            }
        }
    }

    public int getEmptyCount() {
        int count = 0;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (cells[i][j].getValue() == 0) count++;
            }
        }
        return count;
    }
}