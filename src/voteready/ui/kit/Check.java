package voteready.ui.kit;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JCheckBox;

/** A check box in the colors of the application. */
public class Check extends JCheckBox {
    private static final long serialVersionUID = 1L;
    private final transient FocusRing focus = new FocusRing(this);

    public Check(String text, boolean selected) {
        super(text, selected);
        setFont(Theme.regular(16));
        setForeground(Theme.TEXT);
        setOpaque(false);
        setFocusPainted(false);
        setIconTextGap(10);
        setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setIcon(new Box());
        setSelectedIcon(new Box());
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        return new Dimension(size.width + 6, size.height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        super.paintComponent(g2);
        g2.dispose();
    }

    private static class Box implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Check box = (Check) c;
            boolean ring = box.focus.isVisible();
            Graphics2D g2 = Theme.smooth(g);
            RoundRectangle2D shape = new RoundRectangle2D.Double(x + 1, y + 1, 20, 20, 8, 8);
            g2.setColor(box.isSelected() ? Theme.INK_700 : Theme.SURFACE);
            g2.fill(shape);
            g2.setColor(ring ? Theme.MARIGOLD
                    : box.isSelected() ? Theme.INK_700 : Theme.BORDER);
            g2.setStroke(new BasicStroke(ring ? 3f : 1.5f));
            g2.draw(shape);
            if (box.isSelected()) {
                Icons.paint(g2, "check", x + 4, y + 4, 14, Theme.SURFACE);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 22;
        }

        @Override
        public int getIconHeight() {
            return 22;
        }
    }
}
