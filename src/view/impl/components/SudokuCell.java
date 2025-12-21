package view.impl.components;

import view.StyledComponents.SLabel;
import view.StyledComponents.StyleColors;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.MatteBorder;
import java.awt.*;

public class SudokuCell extends JPanel {
    private final int row;
    private final int col;
    private int value;
    private boolean isEditable;

    private final SLabel valueLabel;

    // -- Visual Config --
    private static final Color GRID_LINE_COLOR = new Color(45, 45, 55);
    private static final Color BOX_LINE_COLOR  = StyleColors.ACCENT;

    private static final Color FIXED_FG = new Color(90, 90, 110);
    private static final Color USER_FG  = StyleColors.ACCENT;

    private boolean isError = false;
    private boolean isSelected = false;

    public SudokuCell(int row, int col) {
        this.row = row;
        this.col = col;
        this.value = 0;
        this.isEditable = true;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(60, 60)); // Force Square
        setBackground(StyleColors.BACKGROUND);

        // --- GRID BORDER LOGIC ---
        // 1. Base Border: Thin dark lines
        Border baseBorder = new MatteBorder(0, 0, 1, 1, GRID_LINE_COLOR);

        // 2. Block Divider (Top): Thick Cyan line for row start
        if (row % 3 == 0 && row > 0) {
            Border blockTop = new MatteBorder(2, 0, 0, 0, BOX_LINE_COLOR);
            baseBorder = BorderFactory.createCompoundBorder(blockTop, baseBorder);
        }

        // 3. Block Divider (Left): Thick Cyan line for col start
        if (col % 3 == 0 && col > 0) {
            Border blockLeft = new MatteBorder(0, 2, 0, 0, BOX_LINE_COLOR);
            baseBorder = BorderFactory.createCompoundBorder(blockLeft, baseBorder);
        }

        setBorder(baseBorder);

        // --- TYPOGRAPHY & CENTERING FIX ---
        valueLabel = new SLabel("", SwingConstants.CENTER);
        valueLabel.setFont(new Font("Consolas", Font.BOLD, 32));

        // 1. Ensure true Vertical Center
        valueLabel.setVerticalAlignment(SwingConstants.CENTER);

        // 2. OPTICAL CORRECTION:
        // Numbers lack descenders (tails), so they look "high" when mathematically centered.
        // We add 5px padding to the top to push them down to the *visual* center.
        valueLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValue(int val) {
        this.value = val;
        valueLabel.setText(val == 0 ? "" : String.valueOf(val));
    }

    public int getValue() { return value; }

    public void setEditable(boolean editable) {
        this.isEditable = editable;
        valueLabel.setForeground(editable ? USER_FG : FIXED_FG);
    }

    public boolean isEditable() { return isEditable; }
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
            setBackground(StyleColors.ERROR);
            valueLabel.setForeground(Color.WHITE);
        } else if (isSelected) {
            setBackground(StyleColors.CARD);
        } else {
            setBackground(StyleColors.BACKGROUND);
            setEditable(isEditable);
        }
    }
}