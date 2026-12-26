package voteready.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.function.Consumer;

import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import voteready.model.StateInfo;
import voteready.ui.kit.FocusRing;
import voteready.ui.kit.Theme;

/** A map with one tile for each state. A darker tile has more Lok Sabha seats. */
class TileMap extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int COLUMNS = 8;
    private static final int ROWS = 8;
    private static final double LEGEND_HEIGHT = 54;
    private static final int[] LIMITS = {2, 9, 20, 40, 80};
    private static final String[] LEGEND = {"1-2", "3-9", "10-20", "21-40", "41-80"};
    private static final Color[] SHADES = {
        new Color(0xD2E1F5), new Color(0xA3C0E6), new Color(0x749CD1), new Color(0x2861A5),
        new Color(0x113764)
    };

    private final transient Collection<StateInfo> states;
    private final transient Consumer<StateInfo> onSelect;
    private final transient FocusRing focus = new FocusRing(this);
    private transient StateInfo selected;
    private transient StateInfo hovered;
    private transient Set<String> matches = Collections.emptySet();

    TileMap(Collection<StateInfo> states, StateInfo first, Consumer<StateInfo> onSelect) {
        this.states = states;
        this.selected = first;
        this.onSelect = onSelect;
        setOpaque(false);
        setFocusable(true);
        getAccessibleContext().setAccessibleName("Map of the states. Use the arrow keys.");
        addArrow("LEFT", -1, 0);
        addArrow("RIGHT", 1, 0);
        addArrow("UP", 0, -1);
        addArrow("DOWN", 0, 1);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                StateInfo state = stateAt(e.getX(), e.getY());
                if (state != null) {
                    onSelect.accept(state);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                setHovered(stateAt(e.getX(), e.getY()));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setHovered(null);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    void setSelected(StateInfo state) {
        selected = state;
        repaint();
    }

    /** Marks the states that have a search result. */
    void setMatches(Set<String> names) {
        matches = names;
        repaint();
    }

    private void setHovered(StateInfo state) {
        if (state != hovered) {
            hovered = state;
            setToolTipText(state == null ? null : state.getName());
            setCursor(Cursor.getPredefinedCursor(
                    state == null ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
            repaint();
        }
    }

    private void addArrow(String key, int dx, int dy) {
        getInputMap().put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                StateInfo next = nearest(dx, dy);
                if (next != null) {
                    onSelect.accept(next);
                }
            }
        });
    }

    /** Finds the closest tile in one direction. A step to the side costs more. */
    private StateInfo nearest(int dx, int dy) {
        StateInfo best = null;
        int bestCost = Integer.MAX_VALUE;
        for (StateInfo s : states) {
            int x = s.getMapColumn() - selected.getMapColumn();
            int y = s.getMapRow() - selected.getMapRow();
            int forward = x * dx + y * dy;
            int aside = Math.abs(x * dy) + Math.abs(y * dx);
            if (forward > 0 && forward + 3 * aside < bestCost) {
                bestCost = forward + 3 * aside;
                best = s;
            }
        }
        return best;
    }

    private double tileSize() {
        return Math.min((double) getWidth() / COLUMNS, (getHeight() - LEGEND_HEIGHT) / ROWS);
    }

    private RoundRectangle2D tile(StateInfo s) {
        double size = tileSize();
        return new RoundRectangle2D.Double((s.getMapColumn() - 1) * size, s.getMapRow() * size,
                size - 6, size - 6, 20, 20);
    }

    private StateInfo stateAt(int x, int y) {
        for (StateInfo s : states) {
            if (tile(s).contains(x, y)) {
                return s;
            }
        }
        return null;
    }

    private static int shade(int seats) {
        int i = 0;
        while (seats > LIMITS[i]) {
            i++;
        }
        return i;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        for (StateInfo s : states) {
            RoundRectangle2D box = tile(s);
            int shade = shade(s.getLokSabhaSeats());
            boolean chosen = s == selected;
            g2.setColor(chosen ? Theme.MARIGOLD : SHADES[shade]);
            g2.fill(box);
            if (matches.contains(s.getName()) || s == hovered
                    || chosen && focus.isVisible()) {
                g2.setColor(s == hovered || chosen ? Theme.INK_900 : Theme.MARIGOLD);
                g2.setStroke(new BasicStroke(3.5f));
                g2.draw(new RoundRectangle2D.Double(box.getX() + 1.7, box.getY() + 1.7,
                        box.getWidth() - 3.4, box.getHeight() - 3.4, 17, 17));
            }
            g2.setColor(chosen || shade < 3 ? Theme.INK_900 : Color.WHITE);
            double h = box.getHeight();
            Theme.centerText(g2, s.getCode(), Theme.bold(19), box.getX(), box.getWidth(),
                    box.getY() + h * 0.14, h * 0.40);
            Theme.centerText(g2, String.valueOf(s.getLokSabhaSeats()), Theme.semibold(15),
                    box.getX(), box.getWidth(), box.getY() + h * 0.52, h * 0.32);
        }
        paintLegend(g2);
        g2.dispose();
    }

    private void paintLegend(Graphics2D g2) {
        double y = tileSize() * ROWS + 8;
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.semibold(15));
        g2.drawString("Lok Sabha seats", 0, (float) y + 12);
        double x = 0;
        for (int i = 0; i < SHADES.length; i++) {
            g2.setColor(SHADES[i]);
            g2.fill(new RoundRectangle2D.Double(x, y + 23, 16, 16, 7, 7));
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.medium(15));
            g2.drawString(LEGEND[i], (float) x + 23, (float) y + 36);
            x += 23 + g2.getFont().getStringBounds(LEGEND[i], g2.getFontRenderContext())
                    .getWidth() + 18;
        }
    }
}
