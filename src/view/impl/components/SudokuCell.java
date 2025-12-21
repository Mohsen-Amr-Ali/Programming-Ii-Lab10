package view.impl.components;

import view.StyledComponents.SLabel;
import view.StyledComponents.StyleColors;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

public class SudokuCell extends JPanel {
    private final int row;
    private final int col;
    private int value;
    private boolean isEditable;

    // Internal Component for Text
    private final SLabel valueLabel;

    // State Colors
    private final Color defaultBg;
    private static final Color ERROR_BG = new Color(180, 60, 60);
    private static final Color SELECTED_BG = new Color(80, 80, 110);
    private static final Color FIXED_FG = new Color(180, 180, 180); // Dimmed
    private static final Color USER_FG = Color.WHITE; // Bright

    private boolean isError = false;
    private boolean isSelected = false;

    public SudokuCell(int row, int col) {
        this.row = row;
        this.col = col;
        this.value = 0;
        this.isEditable = true;

        setLayout(new BorderLayout());

        // Calculate Checkerboard Background (3x3 grid pattern)
        boolean darkBlock = ((row / 3) + (col / 3)) % 2 == 0;
        this.defaultBg = darkBlock ? StyleColors.CARD : StyleColors.HOVER;
        setBackground(defaultBg);

        // --- BORDER & PADDING UPDATE ---

        // 1. The outer border (Grid lines)
        int top = (row % 3 == 0 && row > 0) ? 2 : 1;
        int left = (col % 3 == 0 && col > 0) ? 2 : 1;
        int bottom = 1;
        int right = 1;
        Border outerBorder = new MatteBorder(top, left, bottom, right, StyleColors.ACCENT_DARK);

        // 2. The inner border (Padding)
        // INCREASED Horizontal Padding (20) to fix "squished" look
        // DECREASED Vertical Padding (8) slightly to balance the aspect ratio
        Border innerPadding = new EmptyBorder(8, 20, 8, 20);

        // 3. Combine them
        setBorder(new CompoundBorder(outerBorder, innerPadding));

        // --- END UPDATE ---

        // Label setup
        valueLabel = new SLabel("", SwingConstants.CENTER);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValue(int val) {
        this.value = val;
        valueLabel.setText(val == 0 ? "" : String.valueOf(val));
    }

    public int getValue() {
        return value;
    }

    public void setEditable(boolean editable) {
        this.isEditable = editable;
        valueLabel.setForeground(editable ? USER_FG : FIXED_FG);
    }

    public boolean isEditable() {
        return isEditable;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    public void setError(boolean error) {
        this.isError = error;
        updateColor();
    }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
        updateColor();
    }

    private void updateColor() {
        if (isError) {
            setBackground(ERROR_BG);
        } else if (isSelected) {
            setBackground(SELECTED_BG);
        } else {
            setBackground(defaultBg);
        }
    }
}