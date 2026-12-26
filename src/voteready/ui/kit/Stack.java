package voteready.ui.kit;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager2;
import java.util.HashMap;
import java.util.Map;

/**
 * Puts components under each other. Each one gets the full width, and then the height that it
 * needs at that width. The constraint of a component is the space above it.
 */
public class Stack implements LayoutManager2 {
    /** Instead of a space: moves the component to the bottom if the parent has free space. */
    public static final int BOTTOM = -1;
    private final Map<Component, Integer> gaps = new HashMap<>();
    private int limit = Integer.MAX_VALUE;

    /** Sets the largest width, so that the content stays readable in a wide window. */
    public void setLimit(int pixels) {
        limit = pixels;
    }

    @Override
    public void addLayoutComponent(Component c, Object gap) {
        gaps.put(c, gap == null ? 0 : (Integer) gap);
    }

    @Override
    public void addLayoutComponent(String name, Component c) {
        gaps.put(c, 0);
    }

    @Override
    public void removeLayoutComponent(Component c) {
        gaps.remove(c);
    }

    private int arrange(Container parent, boolean move, int free) {
        Insets in = parent.getInsets();
        int width = Math.min(limit, parent.getWidth() - in.left - in.right);
        int y = in.top;
        for (Component c : parent.getComponents()) {
            if (c.isVisible()) {
                int gap = gaps.getOrDefault(c, 0);
                y += gap == BOTTOM ? free : gap;
                c.setSize(width, c.getHeight());
                int height = c.getPreferredSize().height;
                if (move) {
                    c.setBounds(in.left, y, width, height);
                }
                y += height;
            }
        }
        return y + in.bottom;
    }

    @Override
    public void layoutContainer(Container parent) {
        int needed = arrange(parent, false, 0);
        arrange(parent, true, Math.max(0, parent.getHeight() - needed));
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        return new Dimension(Math.max(1, parent.getWidth()), arrange(parent, false, 0));
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return new Dimension(1, 1);
    }

    @Override
    public Dimension maximumLayoutSize(Container parent) {
        return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    @Override
    public float getLayoutAlignmentX(Container parent) {
        return 0;
    }

    @Override
    public float getLayoutAlignmentY(Container parent) {
        return 0;
    }

    @Override
    public void invalidateLayout(Container parent) {
        // The sizes are calculated each time, so there is nothing to clear.
    }
}
