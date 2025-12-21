package view.StyledComponents;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;

public class StyleColors {
    // -- THE "CYBER" PALETTE --
    public static final Color BACKGROUND = new Color(18, 18, 24);    // Almost Black
    public static final Color CARD       = new Color(30, 30, 40);    // Dark Gray-Blue

    // "Electric Cyan" for primary actions
    public static final Color ACCENT      = new Color(0, 220, 255);
    public static final Color ACCENT_DARK = new Color(0, 160, 200);

    public static final Color TEXT       = new Color(240, 240, 255); // Crisp White
    public static final Color TEXT_MUTED = new Color(100, 100, 120);

    // Functional Colors
    public static final Color HOVER   = new Color(45, 45, 60);
    public static final Color ERROR   = new Color(255, 50, 80);  // Neon Red
    public static final Color SUCCESS = new Color(50, 255, 150); // Neon Green

    // -- Global Overrides --
    static {
        UIManager.put("TextField.caretForeground", ACCENT);

        // Dark Dialogs
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.messageForeground", TEXT);

        // Button Defaults (will be overridden by SBtn, but good fallback)
        UIManager.put("Button.background", CARD);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.select", ACCENT);
        UIManager.put("Button.focus", new ColorUIResource(new Color(0,0,0,0)));
    }

    private StyleColors() {}
}