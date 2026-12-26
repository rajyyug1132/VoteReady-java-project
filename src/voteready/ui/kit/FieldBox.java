package voteready.ui.kit;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** Draws the box of a text field or a list, so that all form controls look the same. */
final class FieldBox {
    static final int HEIGHT = 44;

    private FieldBox() {
    }

    static void paint(Graphics2D g, int width, int height, boolean focus, boolean error) {
        g.setColor(Theme.SURFACE);
        g.fill(new RoundRectangle2D.Double(0, 0, width, height, 20, 20));
        Color line = error ? Theme.DANGER : focus ? Theme.INK_700 : Theme.BORDER;
        double stroke = error || focus ? 2.2 : 1.2;
        g.setColor(line);
        g.setStroke(new BasicStroke((float) stroke));
        g.draw(new RoundRectangle2D.Double(stroke / 2, stroke / 2, width - stroke,
                height - stroke, 19, 19));
    }
}
