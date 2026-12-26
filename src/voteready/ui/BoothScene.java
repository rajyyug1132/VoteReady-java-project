package voteready.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;

import voteready.model.BoothStation;
import voteready.ui.kit.Animator;
import voteready.ui.kit.Icons;
import voteready.ui.kit.Theme;

/** A picture of the polling station. You wear the marigold shirt and walk to each station. */
class BoothScene extends JPanel {
    static final double WIDTH = 896;
    static final double HEIGHT = 282;
    private static final long serialVersionUID = 1L;
    private static final double FLOOR = 232;
    private static final double[] STATION_X = {84, 276, 446, 616, 800};
    private static final double[] YOU_X = {128, 190, 360, 530, 716};
    private static final Color HAIR = new Color(0x2A1D18);
    private static final Color SKIN_1 = new Color(0xB27650);
    private static final Color SKIN_2 = new Color(0x8A5637);
    private static final Color SKIN_3 = new Color(0xC68F66);
    private static final Color STEEL = new Color(0xDEDCD5);
    private static final Color BUTTON = new Color(0x0A60BE);

    private final transient Animator animator = new Animator();
    private BoothStation station = BoothStation.QUEUE;
    private double youX = YOU_X[0];
    private double step;

    BoothScene() {
        setOpaque(false);
        getAccessibleContext().setAccessibleName("Picture of the polling station");
    }

    void walkTo(BoothStation target) {
        station = target;
        double from = youX;
        double to = YOU_X[target.ordinal()];
        double distance = Math.abs(to - from);
        animator.play((int) (260 + distance * 2.2), t -> {
            youX = from + (to - from) * t;
            step = Math.sin(t * Math.PI * Math.round(distance / 34)) * (1 - t * t);
            repaint();
        }, null);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension((int) WIDTH, (int) Math.round(getWidth() * HEIGHT / WIDTH));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        double scale = getWidth() / WIDTH;
        g2.scale(scale, scale);
        g2.clip(new RoundRectangle2D.Double(0, 0, WIDTH, HEIGHT, 28, 28));
        g2.setColor(Theme.INK_100);
        g2.fill(new Rectangle2D.Double(0, 0, WIDTH, HEIGHT));
        g2.setColor(Theme.INK_200);
        g2.fill(new Rectangle2D.Double(0, FLOOR - 14, WIDTH, HEIGHT));

        paintPerson(g2, 30, FLOOR + 2, SKIN_2, Theme.INK_600, 0);
        paintPerson(g2, 78, FLOOR + 2, SKIN_3, Theme.INK_300, 0);
        paintOfficer(g2, STATION_X[1], SKIN_3, Theme.INK_700);
        paintOfficer(g2, STATION_X[2], SKIN_2, Theme.INK_600);
        paintOfficer(g2, STATION_X[3], SKIN_1, Theme.INK_700);
        paintRoll(g2, STATION_X[1]);
        paintInk(g2, STATION_X[2]);
        paintControlUnit(g2, STATION_X[3]);
        paintCompartment(g2, STATION_X[4]);
        paintPerson(g2, youX, FLOOR + 8, SKIN_1, Theme.MARIGOLD, step);
        if (station.compareTo(BoothStation.SECOND_OFFICER) >= 0) {
            g2.setColor(Theme.INK_700);
            g2.fill(new Ellipse2D.Double(youX - 24.5 + 8 * step, FLOOR - 40, 7, 7));
        }
        paintLabels(g2);
        g2.dispose();
    }

    private static void box(Graphics2D g2, Color color, double x, double y, double w, double h,
                            double round) {
        g2.setColor(color);
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, round, round));
    }

    private static void paintHead(Graphics2D g2, double x, double y, Color skin) {
        box(g2, skin, x - 5, y + 8, 10, 12, 4);
        g2.setColor(skin);
        g2.fill(new Ellipse2D.Double(x - 12, y - 13, 24, 27));
        g2.setColor(HAIR);
        g2.fill(new Arc2D.Double(x - 13, y - 16, 26, 28, 0, 180, Arc2D.CHORD));
        g2.fill(new Rectangle2D.Double(x - 13, y - 3, 4, 6));
        g2.fill(new Rectangle2D.Double(x + 9, y - 3, 4, 6));
    }

    private static void paintPerson(Graphics2D g2, double x, double feet, Color skin, Color shirt,
                                    double stride) {
        g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.INK_900);
        g2.draw(new Line2D.Double(x - 7, feet - 44, x - 7 - 9 * stride, feet - 6));
        g2.draw(new Line2D.Double(x + 7, feet - 44, x + 7 + 9 * stride, feet - 6));
        g2.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(skin);
        g2.draw(new Line2D.Double(x - 19, feet - 76, x - 21 + 8 * stride, feet - 46));
        g2.draw(new Line2D.Double(x + 19, feet - 76, x + 21 - 8 * stride, feet - 46));
        box(g2, shirt, x - 18, feet - 86, 36, 48, 16);
        g2.setStroke(new BasicStroke(11, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(x - 17, feet - 78, x - 20, feet - 66));
        g2.draw(new Line2D.Double(x + 17, feet - 78, x + 20, feet - 66));
        paintHead(g2, x, feet - 104, skin);
    }

    /** An officer who sits behind a table with a white cloth. */
    private static void paintOfficer(Graphics2D g2, double x, Color skin, Color shirt) {
        box(g2, shirt, x - 23, FLOOR - 94, 46, 60, 22);
        paintHead(g2, x, FLOOR - 112, skin);
        box(g2, Theme.SURFACE, x - 54, FLOOR - 50, 108, 52, 6);
        box(g2, Theme.INK_300, x - 58, FLOOR - 54, 116, 7, 5);
    }

    private static void paintRoll(Graphics2D g2, double x) {
        box(g2, Theme.SURFACE, x - 40, FLOOR - 62, 40, 8, 3);
        box(g2, Theme.INK_300, x - 40, FLOOR - 58, 40, 1.5, 0);
        box(g2, Theme.MARIGOLD, x + 14, FLOOR - 62, 24, 8, 3);
    }

    private static void paintInk(Graphics2D g2, double x) {
        box(g2, Theme.INK_900, x + 16, FLOOR - 76, 9, 6, 2);
        box(g2, Theme.INK_700, x + 12, FLOOR - 71, 17, 17, 6);
        box(g2, Theme.SURFACE, x + 15, FLOOR - 65, 11, 6, 2);
        box(g2, Theme.SURFACE, x - 40, FLOOR - 61, 36, 7, 3);
    }

    private static void paintControlUnit(Graphics2D g2, double x) {
        box(g2, STEEL, x - 26, FLOOR - 70, 52, 16, 5);
        box(g2, BUTTON, x + 4, FLOOR - 66, 16, 7, 6);
        g2.setColor(new Color(0xE5232B));
        g2.fill(new Ellipse2D.Double(x - 20, FLOOR - 65, 6, 6));
    }

    private static void paintCompartment(Graphics2D g2, double x) {
        g2.setColor(Theme.INK_300);
        g2.fill(new Rectangle2D.Double(x - 46, FLOOR - 40, 6, 42));
        g2.fill(new Rectangle2D.Double(x + 40, FLOOR - 40, 6, 42));
        box(g2, Theme.INK_300, x - 58, FLOOR - 46, 116, 7, 5);
        Path2D wing = new Path2D.Double();
        wing.moveTo(x - 60, FLOOR - 116);
        wing.lineTo(x - 38, FLOOR - 126);
        wing.lineTo(x - 38, FLOOR - 46);
        wing.lineTo(x - 60, FLOOR - 46);
        wing.closePath();
        g2.setColor(Theme.INK_600);
        g2.fill(wing);
        wing.reset();
        wing.moveTo(x + 60, FLOOR - 116);
        wing.lineTo(x + 38, FLOOR - 126);
        wing.lineTo(x + 38, FLOOR - 46);
        wing.lineTo(x + 60, FLOOR - 46);
        wing.closePath();
        g2.fill(wing);
        g2.setColor(Theme.INK_700);
        g2.fill(new Rectangle2D.Double(x - 38, FLOOR - 126, 76, 80));
        Icons.paint(g2, "hand-tap", x - 18, FLOOR - 106, 36, Theme.SURFACE);
    }

    private void paintLabels(Graphics2D g2) {
        for (BoothStation s : BoothStation.values()) {
            boolean here = s == station;
            double x = STATION_X[s.ordinal()] - (s == BoothStation.QUEUE ? 14 : 0);
            if (here) {
                double width = Theme.semibold(16).getStringBounds(s.getLabel(),
                        g2.getFontRenderContext()).getWidth() + 28;
                box(g2, Theme.MARIGOLD, x - width / 2, HEIGHT - 35, width, 27, 27);
            }
            g2.setColor(Theme.INK_900);
            Theme.centerText(g2, s.getLabel(), Theme.semibold(16), x - 80, 160, HEIGHT - 35, 27);
        }
    }
}
