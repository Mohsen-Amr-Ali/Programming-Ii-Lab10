package view.StyledComponents;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SBtn extends JButton {

    public SBtn(String text) {
        super(text);
        style();
    }

    public SBtn() {
        super();
        style();
    }

    private void style() {
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        // text is Accent color, background is transparent (Ghost look)
        setForeground(StyleColors.ACCENT);
        setBackground(StyleColors.BACKGROUND);

        setFocusPainted(false);
        setContentAreaFilled(false); // Transparent center
        setOpaque(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Sharp Cyan Border
        setBorder(BorderFactory.createLineBorder(StyleColors.ACCENT, 2));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                // On Hover: Fill with Cyan, Text becomes Black (High Contrast)
                setBackground(StyleColors.ACCENT);
                setForeground(Color.BLACK);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Return to Ghost
                setBackground(StyleColors.BACKGROUND);
                setForeground(StyleColors.ACCENT);
            }
        });
    }

    // Fix for painting transitioning correctly
    @Override
    protected void paintComponent(Graphics g) {
        if (getModel().isPressed()) {
            g.setColor(StyleColors.ACCENT_DARK);
        } else if (getModel().isRollover()) {
            g.setColor(StyleColors.ACCENT);
        } else {
            g.setColor(getBackground());
        }
        g.fillRect(0, 0, getWidth(), getHeight());
        super.paintComponent(g);
    }
}