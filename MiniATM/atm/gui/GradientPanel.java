package atm.gui;

import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

/** A panel with a navy-to-blue diagonal gradient background. */
class GradientPanel extends JPanel {

    GradientPanel(LayoutManager layout) {
        super(layout);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, Theme.NAVY, getWidth(), getHeight(), Theme.BLUE));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
