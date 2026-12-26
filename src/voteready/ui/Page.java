package voteready.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

import voteready.ui.kit.ScrollColumn;
import voteready.ui.kit.Stack;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.Theme;

/**
 * Parent of all pages. A page has a work area on the left and, if it needs one, a full-height
 * side panel on the right. The main window works only with this type.
 */
public abstract class Page extends JPanel {
    private static final long serialVersionUID = 1L;
    protected static final int MARGIN = 36;
    protected final transient AppContext app;
    private final JPanel left = new JPanel(new BorderLayout());

    protected Page(AppContext app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(Theme.GROUND);
        left.setOpaque(false);
        add(left, BorderLayout.CENTER);
    }

    protected void setWork(JComponent work) {
        work.setBorder(BorderFactory.createEmptyBorder(28, MARGIN, 24, MARGIN));
        left.add(work, BorderLayout.CENTER);
    }

    /** Puts a white band at the bottom. The two parts scroll if the window is too small. */
    protected void setWork(JComponent work, JComponent band) {
        work.setBorder(BorderFactory.createEmptyBorder(28, MARGIN, 24, MARGIN));
        band.setOpaque(true);
        band.setBackground(Theme.SURFACE);
        band.setBorder(BorderFactory.createEmptyBorder(24, MARGIN, 28, MARGIN));
        ScrollColumn both = new ScrollColumn();
        both.place(work, 0);
        both.place(band, Stack.BOTTOM);
        left.add(ScrollColumn.scroll(both), BorderLayout.CENTER);
    }

    /** Adds the side panel. It gets a share of the page, but not less than the minimum. */
    protected void setSide(JComponent side, int minimum, double share, Color color) {
        side.setOpaque(true);
        side.setBackground(color);
        JPanel holder = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                int width = (int) Math.round(Page.this.getWidth() * share);
                return new Dimension(Math.max(minimum, width), 0);
            }
        };
        holder.add(side);
        add(holder, BorderLayout.EAST);
    }

    protected static TextBlock heading(String text) {
        return new TextBlock(text, Theme.bold(32), Theme.INK_900).spacing(1.15);
    }

    protected static JPanel clear(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    /** Each page refreshes its own content when the user opens it. */
    public abstract void onShow();
}
