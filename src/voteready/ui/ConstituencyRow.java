package voteready.ui;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;

import voteready.model.Constituency;
import voteready.ui.kit.Theme;

/** Draws one constituency: its number and name, or its name and state in a search result. */
class ConstituencyRow extends JPanel implements ListCellRenderer<Constituency> {
    static final int HEIGHT = 38;
    private static final long serialVersionUID = 1L;
    private transient Constituency item;
    private boolean selected;
    private boolean showState;

    ConstituencyRow() {
        setOpaque(false);
    }

    void setShowState(boolean showState) {
        this.showState = showState;
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Constituency> list,
            Constituency value, int index, boolean isSelected, boolean focused) {
        item = value;
        selected = isSelected;
        getAccessibleContext().setAccessibleName(value.getName() + ", " + value.getStateName());
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        if (selected) {
            g2.setColor(Theme.MARIGOLD);
            g2.fillRoundRect(0, 1, getWidth(), getHeight() - 2, 18, 18);
        }
        float base = Theme.baseline(Theme.regular(16), 0, getHeight());
        double nameWidth = getWidth() - (showState ? 24 : 54);
        g2.setColor(selected ? Theme.INK_900 : Theme.MUTED);
        g2.setFont(Theme.medium(14));
        if (showState) {
            String state = Theme.fit(g2, item.getStateName(), g2.getFont(), getWidth() * 0.4);
            double width = g2.getFont().getStringBounds(state, g2.getFontRenderContext())
                    .getWidth();
            g2.drawString(state, (float) (getWidth() - width - 12), base);
            nameWidth -= width + 12;
        } else {
            Theme.centerText(g2, String.valueOf(item.getNumber()), g2.getFont(), 6, 26, 0,
                    getHeight());
        }
        g2.setColor(selected ? Theme.INK_900 : Theme.TEXT);
        g2.setFont(Theme.regular(16));
        g2.drawString(Theme.fit(g2, item.getName(), g2.getFont(), nameWidth),
                showState ? 12 : 42, base);
        g2.dispose();
    }
}
