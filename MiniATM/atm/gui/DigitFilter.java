package atm.gui;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.text.JTextComponent;

/**
 * KeyListener (through the KeyAdapter helper class): lets only digits through,
 * optionally one '.', and stops typing after maxLength characters.
 * consume() cancels the key before it reaches the text box.
 */
class DigitFilter extends KeyAdapter {

    private final boolean allowDot;
    private final int maxLength;

    DigitFilter(boolean allowDot, int maxLength) {
        this.allowDot = allowDot;
        this.maxLength = maxLength;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        char c = e.getKeyChar();
        if (c == KeyEvent.VK_BACK_SPACE || c == KeyEvent.VK_DELETE) {
            return;
        }
        JTextComponent field = (JTextComponent) e.getComponent();
        String text = field.getText();

        boolean ok = Character.isDigit(c) || (allowDot && c == '.' && text.indexOf('.') == -1);
        if (ok && text.length() >= maxLength && field.getSelectedText() == null) {
            ok = false;
        }
        if (!ok) {
            e.consume();
        }
    }
}
