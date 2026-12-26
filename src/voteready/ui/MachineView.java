package voteready.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.IntConsumer;

import javax.swing.JPanel;

import voteready.model.BoothState;
import voteready.service.BoothMachine;
import voteready.ui.kit.Animator;
import voteready.ui.kit.FocusRing;
import voteready.ui.kit.Theme;

/** The practice voting machine: the Control Unit, the Ballot Unit and the VVPAT. */
class MachineView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final double WIDTH = 896;
    private static final double HEIGHT = 300;
    private static final double ROW = 35.5;
    private static final double FIRST_ROW = 84;
    private static final Color BODY = new Color(0xECEAE4);
    private static final Color BODY_EDGE = new Color(0xCBC8BE);
    private static final Color CABLE = new Color(0x858B94);
    private static final Color WINDOW = new Color(0x202832);
    private static final Color BLUE = new Color(0x0A60BE);
    private static final Color BLUE_DOWN = new Color(0x0D4689);
    private static final Color RED = new Color(0xE5232B);
    private static final Color GREEN = new Color(0x1F9D55);
    private static final Color LAMP_OFF = new Color(0xBEBBB1);
    private static final Rectangle2D SLIP_WINDOW = new Rectangle2D.Double(682, 82, 158, 152);
    private static final int BALLOT = 100;
    private static final int NOTHING = -1;

    private final transient BoothMachine machine;
    private final transient Animator slipAnimator = new Animator();
    private final transient FocusRing focus = new FocusRing(this);
    private final transient Runnable onBallot;
    private final transient IntConsumer onVote;
    private boolean officerHere;
    private boolean voterHere;
    private double slip;
    private int hovered = NOTHING;

    MachineView(BoothMachine machine, Runnable onBallot, IntConsumer onVote) {
        this.machine = machine;
        this.onBallot = onBallot;
        this.onVote = onVote;
        setOpaque(false);
        setFocusable(true);
        getAccessibleContext().setAccessibleName("Practice voting machine. "
                + "Press B for Ballot, and 1 to 5 to vote.");
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int button = buttonAt(e);
                if (button == BALLOT) {
                    onBallot.run();
                } else if (button != NOTHING) {
                    onVote.accept(button);
                }
                hovered = buttonAt(e);
                repaint();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                hovered = buttonAt(e);
                setCursor(Cursor.getPredefinedCursor(
                        hovered == NOTHING ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = NOTHING;
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    /** Tells the view which person can use a button now. */
    void setPlace(boolean officer, boolean voter) {
        officerHere = officer;
        voterHere = voter;
        repaint();
    }

    /** Moves the paper slip into the window, or drops it into the box. */
    void moveSlip(boolean in) {
        slipAnimator.play(in ? 700 : 420, t -> {
            slip = in ? t : 1 + t;
            repaint();
        }, null);
    }

    boolean isBallotActive() {
        return officerHere && machine.getState() == BoothState.LOCKED;
    }

    boolean isVoteActive() {
        return voterHere && machine.getState() == BoothState.READY;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension((int) WIDTH, (int) Math.round(getWidth() * HEIGHT / WIDTH));
    }

    private static RoundRectangle2D round(double x, double y, double w, double h, double r) {
        return new RoundRectangle2D.Double(x, y, w, h, r, r);
    }

    private static Shape ballotButton() {
        return round(50, 158, 150, 56, 18);
    }

    private static Shape voteButton(int i) {
        return round(556, FIRST_ROW + i * ROW + 5, 50, 23, 23);
    }

    private int buttonAt(MouseEvent e) {
        double scale = getWidth() / WIDTH;
        Point2D p = new Point2D.Double(e.getX() / scale, e.getY() / scale);
        if (isBallotActive() && ballotButton().contains(p)) {
            return BALLOT;
        }
        for (int i = 0; i < BoothMachine.CANDIDATES.length; i++) {
            if (isVoteActive() && voteButton(i).contains(p)) {
                return i;
            }
        }
        return NOTHING;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        double scale = getWidth() / WIDTH;
        g2.scale(scale, scale);
        paintZone(g2, "3rd officer's table", 0, 250, isBallotActive());
        paintZone(g2, "Voting compartment", 270, WIDTH - 270, isVoteActive());
        g2.setColor(CABLE);
        g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(612, 252, 664, 252));
        g2.draw(new CubicCurve2D.Double(720, 270, 690, 294, 640, 288, 460, 288));
        g2.draw(new CubicCurve2D.Double(460, 288, 260, 288, 160, 296, 140, 262));
        paintControlUnit(g2);
        paintBallotUnit(g2);
        paintVvpat(g2);
        if (focus.isVisible()) {
            g2.setColor(Theme.INK_700);
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(round(1.5, 1.5, WIDTH - 3, HEIGHT - 3, 28));
        }
        g2.dispose();
    }

    private static void paintZone(Graphics2D g2, String title, double x, double width,
                                  boolean active) {
        g2.setColor(Theme.SURFACE);
        g2.fill(round(x, 0, width, HEIGHT, 28));
        if (active) {
            g2.setColor(Theme.MARIGOLD);
            g2.setStroke(new BasicStroke(5));
            g2.draw(round(x + 2.5, 2.5, width - 5, HEIGHT - 5, 24));
        }
        g2.setColor(active ? Theme.INK_900 : Theme.MUTED);
        g2.setFont(Theme.semibold(16));
        g2.drawString(title, (float) x + 24, 31);
    }

    private static void paintBody(Graphics2D g2, String name, double x, double width) {
        g2.setColor(BODY_EDGE);
        g2.fill(round(x, 46, width, 226, 22));
        g2.setColor(BODY);
        g2.fill(round(x, 46, width, 221, 22));
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.semibold(16));
        g2.drawString(name, (float) x + 18, 72);
    }

    private static void paintLamp(Graphics2D g2, double x, double y, Color color) {
        if (color != LAMP_OFF) {
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));
            g2.fill(new Ellipse2D.Double(x - 4, y - 4, 22, 22));
        }
        g2.setColor(color);
        g2.fill(new Ellipse2D.Double(x, y, 14, 14));
    }

    private void paintControlUnit(Graphics2D g2) {
        paintBody(g2, "Control Unit", 24, 202);
        boolean busy = machine.getState() == BoothState.READY
                || machine.getState() == BoothState.PRINTING;
        paintLamp(g2, 50, 108, busy ? RED : LAMP_OFF);
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.medium(15));
        g2.drawString(busy ? "Busy" : "Not busy", 74, 120);
        boolean active = isBallotActive();
        g2.setColor(!active ? LAMP_OFF : hovered == BALLOT ? BLUE_DOWN : BLUE);
        g2.fill(ballotButton());
        g2.setColor(active ? Color.WHITE : Theme.MUTED);
        Theme.centerText(g2, "Ballot", Theme.bold(20), 50, 150, 158, 56);
    }

    private void paintBallotUnit(Graphics2D g2) {
        paintBody(g2, "Ballot Unit", 294, 326);
        boolean ready = machine.getState() == BoothState.READY;
        paintLamp(g2, 536, 60, ready ? GREEN : LAMP_OFF);
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.medium(15));
        g2.drawString("Ready", 558, 72);
        for (int i = 0; i < BoothMachine.CANDIDATES.length; i++) {
            double y = FIRST_ROW + i * ROW;
            g2.setColor(Theme.SURFACE);
            g2.fill(round(306, y, 236, ROW - 3, 8));
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.semibold(15));
            g2.drawString(String.valueOf(i + 1), 317, (float) y + 22);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.semibold(17));
            g2.drawString(BoothMachine.CANDIDATES[i], 340, (float) y + 22);
            paintSymbol(g2, i, 482, y + 7);
            boolean chosen = machine.getChoice() == i
                    && machine.getState() == BoothState.PRINTING;
            paintLamp(g2, 516, y + 9, chosen ? RED : LAMP_OFF);
            boolean active = isVoteActive();
            g2.setColor(hovered == i && active ? BLUE_DOWN : active || chosen ? BLUE
                    : Theme.mix(BLUE, BODY, 0.62));
            g2.fill(voteButton(i));
        }
    }

    private void paintVvpat(Graphics2D g2) {
        paintBody(g2, "VVPAT", 660, 202);
        g2.setColor(WINDOW);
        g2.fill(round(SLIP_WINDOW.getX(), SLIP_WINDOW.getY(), SLIP_WINDOW.getWidth(),
                SLIP_WINDOW.getHeight(), 14));
        BoothState state = machine.getState();
        if (machine.getChoice() >= 0 && slip > 0 && slip < 2) {
            Graphics2D paper = (Graphics2D) g2.create();
            paper.clip(round(SLIP_WINDOW.getX(), SLIP_WINDOW.getY(), SLIP_WINDOW.getWidth(),
                    SLIP_WINDOW.getHeight(), 14));
            double y = SLIP_WINDOW.getY() - 8 + (slip - 1) * 165;
            paper.setColor(Theme.SURFACE);
            paper.fill(new Rectangle2D.Double(702, y, 118, 138));
            paper.setColor(Theme.TEXT);
            int i = machine.getChoice();
            Theme.centerText(paper, "No. " + (i + 1), Theme.semibold(16), 702, 118, y + 16, 22);
            Theme.centerText(paper, BoothMachine.CANDIDATES[i], Theme.bold(18), 702, 118, y + 39,
                    26);
            paper.translate(761, y + 96);
            paper.scale(2, 2);
            paintSymbol(paper, i, -9, -9);
            paper.dispose();
        }
        g2.setColor(Theme.TEXT);
        String text = state == BoothState.PRINTING
                ? "Slip stays for " + machine.getSecondsLeft() + " s"
                : state == BoothState.DONE ? "Slip is in the box" : "The slip shows here";
        Theme.centerText(g2, text, Theme.medium(15), 660, 202, 236, 28);
    }

    /** Plain shapes, so that the machine shows no real party symbol. */
    private static void paintSymbol(Graphics2D g2, int index, double x, double y) {
        g2.setColor(Theme.TEXT);
        Path2D p = new Path2D.Double();
        switch (index) {
            case 0:
                g2.fill(new Ellipse2D.Double(x, y, 18, 18));
                break;
            case 1:
                p.moveTo(x + 9, y);
                p.lineTo(x + 19, y + 18);
                p.lineTo(x - 1, y + 18);
                p.closePath();
                g2.fill(p);
                break;
            case 2:
                g2.fill(new Rectangle2D.Double(x + 1, y + 1, 16, 16));
                break;
            case 3:
                p.moveTo(x + 9, y - 1);
                p.lineTo(x + 19, y + 9);
                p.lineTo(x + 9, y + 19);
                p.lineTo(x - 1, y + 9);
                p.closePath();
                g2.fill(p);
                break;
            default:
                g2.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(x + 2, y + 2, x + 16, y + 16));
                g2.draw(new Line2D.Double(x + 16, y + 2, x + 2, y + 16));
        }
    }
}
