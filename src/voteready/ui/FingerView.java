package voteready.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

import javax.swing.JPanel;

import voteready.ui.kit.Animator;
import voteready.ui.kit.InkStroke;
import voteready.ui.kit.Theme;

/**
 * A finger with the voter's ink mark. The mark starts at the top of the nail and ends at the
 * first joint, as on polling day. It becomes longer with each completed step.
 */
class FingerView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final double INK_TOP = 26;
    private static final double INK_BOTTOM = 334;
    private static final double DRAWING_WIDTH = 376;
    private static final Color SKIN = new Color(0xB27650);
    private static final Color SKIN_SHADE = new Color(0x97603F);
    private static final Color SKIN_LIGHT = new Color(0xC28A63);
    private static final Color NAIL = new Color(0xDFAE90);
    private static final Color NAIL_EDGE = new Color(0xF4DFCF);

    private final transient Animator animator = new Animator();
    private final int steps;
    private int done;
    private double shown;

    FingerView(int steps) {
        this.steps = steps;
    }

    /** Moves the end of the ink to the new number of completed steps. */
    void setDone(int newDone) {
        done = newDone;
        double from = shown;
        getAccessibleContext().setAccessibleName(done + " of " + steps + " steps done");
        animator.play(900, t -> {
            shown = from + (done - from) * t;
            repaint();
        }, null);
    }

    private static Path2D outline() {
        Path2D p = new Path2D.Double();
        p.moveTo(0, 0);
        p.curveTo(44, 0, 76, 34, 83, 96);
        p.curveTo(88, 142, 84, 200, 86, 238);
        p.curveTo(88, 264, 94, 282, 94, 308);
        p.curveTo(94, 338, 88, 354, 89, 394);
        p.curveTo(90, 500, 97, 660, 101, 900);
        p.lineTo(-104, 900);
        p.curveTo(-99, 660, -92, 500, -90, 396);
        p.curveTo(-89, 356, -96, 338, -96, 310);
        p.curveTo(-96, 284, -89, 266, -87, 240);
        p.curveTo(-84, 200, -89, 144, -83, 98);
        p.curveTo(-76, 34, -44, 0, 0, 0);
        p.closePath();
        return p;
    }

    private static Path2D nail() {
        Path2D p = new Path2D.Double();
        p.moveTo(-51, 82);
        p.curveTo(-50, 42, -28, 22, 0, 22);
        p.curveTo(28, 22, 50, 42, 51, 82);
        p.curveTo(52, 96, 53, 108, 52, 118);
        p.curveTo(50, 142, 28, 153, 0, 153);
        p.curveTo(-28, 153, -50, 142, -52, 118);
        p.curveTo(-53, 108, -52, 96, -51, 82);
        p.closePath();
        return p;
    }

    private static Path2D curve(double x1, double y1, double x2, double y2, double bend) {
        Path2D p = new Path2D.Double();
        p.moveTo(x1, y1);
        p.quadTo((x1 + x2) / 2, (y1 + y2) / 2 + bend, x2, y2);
        return p;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Theme.smooth(g);
        double scale = Math.min(getHeight() / 760.0, getWidth() / DRAWING_WIDTH);
        double left = (getWidth() - DRAWING_WIDTH * scale) / 2;
        g2.translate(left + 130 * scale, getHeight() * 0.15);
        g2.scale(scale, scale);
        paintFinger(g2);
        paintScale(g2);
        g2.dispose();
    }

    private void paintFinger(Graphics2D g2) {
        Path2D finger = outline();
        g2.setColor(SKIN);
        g2.fill(finger);
        Area shade = new Area(finger);
        shade.subtract(new Area(AffineTransform.getTranslateInstance(-20, 3)
                .createTransformedShape(finger)));
        g2.setColor(SKIN_SHADE);
        g2.fill(shade);
        Area light = new Area(finger);
        light.subtract(new Area(AffineTransform.getTranslateInstance(9, 3)
                .createTransformedShape(finger)));
        g2.setColor(SKIN_LIGHT);
        g2.fill(light);

        g2.setColor(SKIN_SHADE);
        g2.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(curve(-58, 288, 56, 290, -12));
        g2.draw(curve(-70, 305, 68, 307, -9));
        g2.draw(curve(-52, 321, 48, 323, -7));
        Path2D fold = new Path2D.Double();
        fold.moveTo(-61, 110);
        fold.curveTo(-60, 150, -32, 165, 0, 165);
        fold.curveTo(32, 165, 60, 150, 61, 110);
        g2.draw(fold);

        Path2D nail = nail();
        g2.setColor(NAIL);
        g2.fill(nail);
        Path2D above = curve(-60, 72, 60, 72, -70);
        above.lineTo(60, 0);
        above.lineTo(-60, 0);
        above.closePath();
        Area edge = new Area(nail);
        edge.intersect(new Area(above));
        g2.setColor(NAIL_EDGE);
        g2.fill(edge);

        if (shown > 0.02) {
            double end = INK_TOP + (INK_BOTTOM - INK_TOP) * shown / steps;
            Shape ink = InkStroke.vertical(-2, INK_TOP, end, 38);
            g2.setColor(Theme.INK_900);
            g2.fill(ink);
            Area onNail = new Area(ink);
            onNail.intersect(new Area(nail));
            g2.setColor(Theme.INK_800);
            g2.fill(onNail);
        }
    }

    /** The scale beside the finger. The label follows the end of the ink. */
    private void paintScale(Graphics2D g2) {
        double step = (INK_BOTTOM - INK_TOP) / steps;
        g2.setColor(Theme.INK_900);
        for (int i = 0; i <= steps; i++) {
            double y = INK_TOP + i * step;
            g2.setStroke(new BasicStroke(i <= shown + 0.01 ? 3.5f : 1.5f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Double(114, y, 127, y));
        }
        double y = INK_TOP + shown * step;
        g2.setFont(Theme.bold(34));
        g2.drawString(done + " of " + steps, 140, (float) (y + 12));
        g2.setFont(Theme.semibold(17));
        g2.drawString("steps done", 141, (float) (y + 34));
    }
}
