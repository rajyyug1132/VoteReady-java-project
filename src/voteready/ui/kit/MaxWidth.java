package voteready.ui.kit;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JPanel;

/** Gives one component the full height, but not more than a largest width. */
public class MaxWidth extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JComponent content;
    private final int limit;

    public MaxWidth(JComponent content, int limit) {
        super(new BorderLayout());
        this.content = content;
        this.limit = limit;
        setOpaque(false);
        add(content);
    }

    @Override
    public void doLayout() {
        Insets in = getInsets();
        content.setBounds(in.left, in.top, Math.min(limit, getWidth() - in.left - in.right),
                getHeight() - in.top - in.bottom);
    }

    @Override
    public Dimension getPreferredSize() {
        Insets in = getInsets();
        Dimension size = content.getPreferredSize();
        return new Dimension(size.width + in.left + in.right,
                size.height + in.top + in.bottom);
    }
}
