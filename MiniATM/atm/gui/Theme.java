package atm.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/** One place for the colours, fonts and small helpers that give every window the same look. */
final class Theme {

    private Theme() {
    }

    // Colours
    static final Color NAVY = new Color(0x12, 0x25, 0x45);
    static final Color BLUE = new Color(0x2F, 0x6B, 0xD8);
    static final Color BG = new Color(0xF2, 0xF5, 0xFA);
    static final Color CARD = Color.WHITE;
    static final Color TEXT = new Color(0x1F, 0x29, 0x37);
    static final Color MUTED = new Color(0x6B, 0x72, 0x80);
    static final Color BORDER = new Color(0xD9, 0xE0, 0xEA);
    static final Color GREEN = new Color(0x15, 0x80, 0x3D);
    static final Color RED = new Color(0xB9, 0x1C, 0x1C);
    static final Color KEY = new Color(0xE4, 0xEA, 0xF5);

    // Fonts
    static final Font BASE = new Font("SansSerif", Font.PLAIN, 14);
    static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
    static final Font SMALL_BOLD = new Font("SansSerif", Font.BOLD, 12);
    static final Font TITLE = new Font("SansSerif", Font.BOLD, 24);

    /** Switches to the Nimbus look and feel (smoother than the default) and sets base colours. */
    static void install() {
        UIManager.put("control", BG);
        UIManager.put("nimbusSelectionBackground", BLUE);
        UIManager.put("defaultFont", BASE);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            // If Nimbus is missing the default look is used; nothing else to do.
        }
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Rounded white text box with comfortable padding. */
    static void styleField(javax.swing.text.JTextComponent f) {
        f.setFont(BASE);
        f.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
    }

    /** A small caption above a component. */
    static JPanel labeled(String caption, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(label(caption, SMALL_BOLD, MUTED), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    /** White rounded panel that holds a form. */
    static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(28, 32, 28, 32)));
        return p;
    }

    /** Text-only button that changes colour when the mouse moves over it. */
    static JButton link(String text) {
        final JButton b = new JButton(text);
        b.setFont(BOLD);
        b.setForeground(BLUE);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setForeground(NAVY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setForeground(BLUE);
            }
        });
        return b;
    }
}
