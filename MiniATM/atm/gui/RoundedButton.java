package atm.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/**
 * A JButton that draws itself as a rounded, flat-coloured button with
 * hover and pressed effects (custom painting by overriding paintComponent).
 */
class RoundedButton extends JButton {

    private static final Color DISABLED = new Color(0xCB, 0xD3, 0xE0);

    private final Color base;

    RoundedButton(String text, Color base, Color textColor) {
        super(text);
        this.base = base;
        setForeground(textColor);
        setFont(Theme.BOLD);
        setContentAreaFilled(false);      // we paint the background ourselves
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(new EmptyBorder(10, 18, 10, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill;
        if (!isEnabled()) {
            fill = DISABLED;
        } else if (getModel().isPressed()) {
            fill = shade(base, 0.80f);
        } else if (getModel().isRollover()) {
            fill = shade(base, 0.92f);
        } else {
            fill = base;
        }
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
        g2.dispose();

        super.paintComponent(g);          // draws the text on top
    }

    private static Color shade(Color c, float factor) {
        return new Color(Math.round(c.getRed() * factor), Math.round(c.getGreen() * factor),
                Math.round(c.getBlue() * factor), c.getAlpha());
    }

    /** Convenience: fixed height, full width inside a BoxLayout. */
    RoundedButton fullWidth(int height) {
        setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        setPreferredSize(new Dimension(100, height));
        setAlignmentX(LEFT_ALIGNMENT);
        return this;
    }
}
