package voteready.ui.kit;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** A thin scroll bar in the colors of the application. */
public class SlimScrollBarUI extends BasicScrollBarUI {
    @Override
    public Dimension getPreferredSize(JComponent c) {
        return new Dimension(12, 12);
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return emptyButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return emptyButton();
    }

    private static JButton emptyButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        button.setFocusable(false);
        return button;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        // The track has the same color as the page.
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(isDragging || isThumbRollover() ? Theme.INK_600 : Theme.BORDER);
        g2.fillRoundRect(r.x + 3, r.y + 3, r.width - 6, r.height - 6, 6, 6);
        g2.dispose();
    }
}
