package voteready.ui.kit;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;
import javax.swing.KeyStroke;

/** The only push button in the application. It has three levels of importance. */
public class InkButton extends JButton {
    /** PRIMARY for the main action, SECONDARY for other actions, QUIET for small ones. */
    public enum Kind { PRIMARY, SECONDARY, QUIET }

    private static final long serialVersionUID = 1L;
    private static final int ICON = 18;
    private Kind kind;
    private String icon;
    private final transient FocusRing focus = new FocusRing(this);

    public InkButton(String text, Kind kind) {
        this(text, null, kind);
    }

    public InkButton(String text, String icon, Kind kind) {
        super(text);
        this.icon = icon;
        this.kind = kind;
        setFont(Theme.semibold(16));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "pressed");
        getInputMap().put(KeyStroke.getKeyStroke("released ENTER"), "released");
    }

    public void setKind(Kind newKind) {
        kind = newKind;
        repaint();
    }

    public void setIconName(String name) {
        icon = name;
        revalidate();
        repaint();
    }

    private double textWidth() {
        Font font = getFont();
        return font.getStringBounds(getText(), new FontRenderContext(null, true, true)).getWidth();
    }

    private double contentWidth() {
        boolean text = !getText().isEmpty();
        return (icon == null ? 0 : ICON) + (icon != null && text ? 8 : 0)
                + (text ? textWidth() : 0);
    }

    @Override
    public Dimension getPreferredSize() {
        int side = getText().isEmpty() ? 26 : kind == Kind.QUIET ? 24 : 40;
        return new Dimension((int) Math.ceil(contentWidth()) + side,
                Math.round(getFont().getSize2D() * 2.75f));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Color fill = kind == Kind.PRIMARY ? Theme.INK_700 : Theme.SURFACE;
        Color ink = kind == Kind.PRIMARY ? Color.WHITE : Theme.INK_700;
        boolean pressed = getModel().isArmed() && getModel().isPressed();
        boolean hover = getModel().isRollover();
        if (!isEnabled()) {
            fill = Theme.INK_100;
            ink = Theme.MUTED;
        } else if (kind == Kind.PRIMARY) {
            fill = pressed ? Theme.INK_900 : hover ? Theme.INK_600 : fill;
        } else {
            fill = pressed ? Theme.INK_200 : hover ? Theme.INK_100 : fill;
        }
        Graphics2D g2 = Theme.smooth(g);
        double w = getWidth();
        double h = getHeight();
        if (kind != Kind.QUIET || hover || pressed) {
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 22, 22));
        }
        if (kind == Kind.SECONDARY && isEnabled()) {
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(0.75, 0.75, w - 1.5, h - 1.5, 21, 21));
        }
        if (focus.isVisible()) {
            g2.setColor(kind == Kind.PRIMARY ? Theme.MARIGOLD : Theme.INK_700);
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(new RoundRectangle2D.Double(3, 3, w - 6, h - 6, 17, 17));
        }
        double x = getHorizontalAlignment() == LEFT ? 18
                : Math.max(14, (w - contentWidth()) / 2);
        if (icon != null) {
            Icons.paint(g2, icon, x, (h - ICON) / 2, ICON, ink);
            x += ICON + 8;
        }
        g2.setColor(ink);
        g2.setFont(getFont());
        g2.drawString(Theme.fit(g2, getText(), getFont(), w - x - 10), (float) x,
                Theme.baseline(getFont(), 0, h));
        g2.dispose();
    }
}
