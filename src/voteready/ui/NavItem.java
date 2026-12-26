package voteready.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JToggleButton;
import javax.swing.KeyStroke;

import voteready.ui.kit.FocusRing;
import voteready.ui.kit.Icons;
import voteready.ui.kit.Theme;

/** One line of the menu. The open page is marigold. */
class NavItem extends JToggleButton {
    private static final long serialVersionUID = 1L;
    private final String icon;
    private final transient FocusRing focus = new FocusRing(this);

    NavItem(PageId page) {
        super(page.getLabel());
        icon = page.getIcon();
        setFont(Theme.semibold(16));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "pressed");
        getInputMap().put(KeyStroke.getKeyStroke("released ENTER"), "released");
        setToolTipText("Ctrl+" + (page.ordinal() + 1));
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(180, 42);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        Color ink = isSelected() ? Theme.INK_900 : Theme.INK_100;
        if (isSelected() || getModel().isRollover()) {
            g2.setColor(isSelected() ? Theme.MARIGOLD : Theme.INK_800);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        }
        if (focus.isVisible()) {
            g2.setColor(isSelected() ? Theme.INK_900 : Theme.MARIGOLD);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 15, 15);
        }
        Icons.paint(g2, icon, 14, (getHeight() - 20) / 2.0, 20, ink);
        g2.setColor(ink);
        g2.setFont(getFont());
        g2.drawString(getText(), 46, Theme.baseline(getFont(), 0, getHeight()));
        g2.dispose();
    }
}
