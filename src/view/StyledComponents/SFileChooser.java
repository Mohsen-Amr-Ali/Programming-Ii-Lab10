package view.StyledComponents;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.io.File;

/**
 * Styled JFileChooser with dark theme.
 * Applies consistent styling to all components recursively.
 */
public class SFileChooser extends JFileChooser {

    public SFileChooser() {
        super();
        applyDarkTheme();
    }

    public SFileChooser(String currentDirectory) {
        super(currentDirectory);
        applyDarkTheme();
    }

    public SFileChooser(File currentDirectory) {
        super(currentDirectory);
        applyDarkTheme();
    }

    /**
     * Applies dark theme styling to the file chooser and all its components.
     */
    private void applyDarkTheme() {
        // Set main component colors
        setBackground(StyleColors.BACKGROUND);
        setForeground(StyleColors.TEXT);

        // Apply custom border
        setBorder(BorderFactory.createLineBorder(StyleColors.ACCENT, 1));

        // Style all child components recursively
        styleComponentRecursively(this);
    }

    /**
     * Recursively styles all components within the file chooser.
     *
     * @param comp The component to style
     */
    private void styleComponentRecursively(Component comp) {
        // Apply base colors to all components
        comp.setBackground(StyleColors.BACKGROUND);
        comp.setForeground(StyleColors.TEXT);

        // Style specific component types
        if (comp instanceof JButton) {
            styleButton((JButton) comp);
        } else if (comp instanceof JTextField) {
            styleTextField((JTextField) comp);
        } else if (comp instanceof JComboBox) {
            styleComboBox((JComboBox<?>) comp);
        } else if (comp instanceof JList) {
            styleList((JList<?>) comp);
        } else if (comp instanceof JTable) {
            styleTable((JTable) comp);
        } else if (comp instanceof JScrollPane) {
            styleScrollPane((JScrollPane) comp);
        } else if (comp instanceof JLabel) {
            styleLabel((JLabel) comp);
        } else if (comp instanceof JPanel) {
            stylePanel((JPanel) comp);
        } else if (comp instanceof JToolBar) {
            styleToolBar((JToolBar) comp);
        } else if (comp instanceof JToggleButton) {
            styleToggleButton((JToggleButton) comp);
        }

        // Recurse into containers
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) {
                styleComponentRecursively(child);
            }
        }
    }

    /**
     * Styles JButton components.
     */
    private void styleButton(JButton button) {
        button.setBackground(StyleColors.CARD);
        button.setForeground(StyleColors.TEXT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleColors.ACCENT, 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            private Color originalBg = button.getBackground();

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                originalBg = button.getBackground();
                button.setBackground(StyleColors.ACCENT);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(originalBg.equals(StyleColors.ACCENT) ? StyleColors.CARD : originalBg);
            }
        });
    }

    /**
     * Styles JToggleButton components (view mode buttons in file chooser).
     */
    private void styleToggleButton(JToggleButton button) {
        button.setBackground(StyleColors.CARD);
        button.setForeground(StyleColors.TEXT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Styles JTextField components.
     */
    private void styleTextField(JTextField textField) {
        textField.setBackground(StyleColors.CARD);
        textField.setForeground(StyleColors.TEXT);
        textField.setCaretColor(Color.WHITE);
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleColors.ACCENT, 1),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        textField.setOpaque(true);
    }

    /**
     * Styles JComboBox components.
     */
    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setBackground(StyleColors.CARD);
        comboBox.setForeground(StyleColors.TEXT);
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboBox.setBorder(BorderFactory.createLineBorder(StyleColors.ACCENT, 1));
        comboBox.setOpaque(true);

        // Style the combo box renderer
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? StyleColors.ACCENT : StyleColors.CARD);
                setForeground(StyleColors.TEXT);
                setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
                return this;
            }
        });
    }

    /**
     * Styles JList components.
     */
    private void styleList(JList<?> list) {
        list.setBackground(StyleColors.CARD);
        list.setForeground(StyleColors.TEXT);
        list.setSelectionBackground(StyleColors.ACCENT);
        list.setSelectionForeground(StyleColors.TEXT);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    /**
     * Styles JTable components (details view in file chooser).
     */
    private void styleTable(JTable table) {
        table.setBackground(StyleColors.CARD);
        table.setForeground(StyleColors.TEXT);
        table.setSelectionBackground(StyleColors.ACCENT);
        table.setSelectionForeground(StyleColors.TEXT);
        table.setGridColor(StyleColors.HOVER);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(24);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        // Style table header
        if (table.getTableHeader() != null) {
            table.getTableHeader().setBackground(StyleColors.BACKGROUND);
            table.getTableHeader().setForeground(StyleColors.TEXT);
            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
            table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, StyleColors.ACCENT));
        }
    }

    /**
     * Styles JScrollPane components.
     */
    private void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBackground(StyleColors.BACKGROUND);
        scrollPane.getViewport().setBackground(StyleColors.CARD);
        scrollPane.setBorder(BorderFactory.createLineBorder(StyleColors.HOVER, 1));

        // Style scrollbars
        styleScrollBar(scrollPane.getVerticalScrollBar());
        styleScrollBar(scrollPane.getHorizontalScrollBar());
    }

    /**
     * Styles JScrollBar components with custom colors.
     */
    private void styleScrollBar(JScrollBar scrollBar) {
        if (scrollBar == null) return;

        scrollBar.setBackground(StyleColors.BACKGROUND);
        scrollBar.setForeground(StyleColors.ACCENT);
        scrollBar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = StyleColors.ACCENT;
                this.thumbDarkShadowColor = StyleColors.ACCENT_DARK;
                this.thumbHighlightColor = StyleColors.ACCENT;
                this.thumbLightShadowColor = StyleColors.ACCENT;
                this.trackColor = StyleColors.BACKGROUND;
                this.trackHighlightColor = StyleColors.HOVER;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
    }

    /**
     * Styles JLabel components.
     */
    private void styleLabel(JLabel label) {
        label.setForeground(StyleColors.TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    /**
     * Styles JPanel components.
     */
    private void stylePanel(JPanel panel) {
        panel.setBackground(StyleColors.BACKGROUND);
        panel.setOpaque(true);
    }

    /**
     * Styles JToolBar components.
     */
    private void styleToolBar(JToolBar toolBar) {
        toolBar.setBackground(StyleColors.BACKGROUND);
        toolBar.setFloatable(false);
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    }

    @Override
    public int showOpenDialog(Component parent) throws HeadlessException {
        applyDarkTheme();
        return super.showOpenDialog(parent);
    }

    @Override
    public int showSaveDialog(Component parent) throws HeadlessException {
        applyDarkTheme();
        return super.showSaveDialog(parent);
    }

    @Override
    public int showDialog(Component parent, String approveButtonText) throws HeadlessException {
        applyDarkTheme();
        return super.showDialog(parent, approveButtonText);
    }
}
