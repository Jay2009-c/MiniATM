package atm.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;

/** Shared visual style for the Mini ATM Swing interface. */
final class UITheme {
    static final Color BACKGROUND = new Color(244, 247, 251);
    static final Color CARD = Color.WHITE;
    static final Color INK = new Color(28, 43, 62);
    static final Color MUTED = new Color(105, 120, 139);
    static final Color ACCENT = new Color(0, 145, 132);
    static final Color ACCENT_DARK = new Color(0, 112, 103);
    static final Color BORDER = new Color(222, 230, 239);
    static final Color SOFT = new Color(233, 242, 246);

    private UITheme() { }

    static Font font(float size, int style) {
        return new Font("SansSerif", style, Math.round(size));
    }

    static void styleButton(JButton button, boolean primary) {
        button.setFont(font(13, Font.BOLD));
        button.setForeground(primary ? Color.WHITE : INK);
        button.setBackground(primary ? ACCENT : CARD);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? ACCENT : BORDER),
                BorderFactory.createEmptyBorder(9, 16, 9, 16)));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    static void styleField(JTextField field) {
        field.setFont(font(14, Font.PLAIN));
        field.setForeground(INK);
        field.setBackground(CARD);
        field.setCaretColor(ACCENT_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }
}
