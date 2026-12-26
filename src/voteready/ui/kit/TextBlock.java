package voteready.ui.kit;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.font.LineBreakMeasurer;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.text.AttributedString;

import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.JComponent;

/** Text that wraps at the width of its parent and has comfortable line spacing. */
public class TextBlock extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final FontRenderContext CONTEXT = new FontRenderContext(null, true, true);
    private String text;
    private double spacing = 1.42;
    private int measure = Integer.MAX_VALUE;
    private String number;
    private int indent;
    private boolean balanced;

    public TextBlock(String text, Font font, Color color) {
        this.text = text;
        setFont(font);
        setForeground(color);
    }

    public void setText(String text) {
        this.text = text;
        revalidate();
        repaint();
    }

    public String getText() {
        return text;
    }

    /** Sets the longest line in pixels. Long lines are hard to read. */
    public TextBlock measure(int pixels) {
        measure = pixels;
        return this;
    }

    public TextBlock spacing(double newSpacing) {
        spacing = newSpacing;
        return this;
    }

    /** Shows a number in front of the first line and moves all lines to the right. */
    public TextBlock numbered(String newNumber, int newIndent) {
        number = newNumber;
        indent = newIndent;
        return this;
    }

    /** Makes the lines about equally long, so that no word stands alone on the last line. */
    public TextBlock balanced() {
        balanced = true;
        return this;
    }

    private int lineWidth(int width) {
        int high = Math.max(20, Math.min(width - indent, measure));
        if (!balanced) {
            return high;
        }
        int height = flow(null, high, 0);
        int low = high / 3;
        while (high - low > 2) {
            int middle = (low + high) / 2;
            if (flow(null, middle, 0) == height) {
                high = middle;
            } else {
                low = middle;
            }
        }
        return high;
    }

    /** Calculates the height. Draws the lines too if g is not null. */
    private int flow(Graphics2D g, int lineWidth, int left) {
        double lineHeight = getFont().getSize2D() * spacing;
        double y = 0;
        for (String paragraph : text.split("\n", -1)) {
            if (paragraph.isEmpty()) {
                y += lineHeight * 0.5;
                continue;
            }
            AttributedString styled = new AttributedString(paragraph);
            styled.addAttribute(TextAttribute.FONT, getFont());
            LineBreakMeasurer lines = new LineBreakMeasurer(styled.getIterator(), CONTEXT);
            while (lines.getPosition() < paragraph.length()) {
                int end = lines.nextOffset(lineWidth);
                int space = paragraph.lastIndexOf(' ', end - 1);
                if (end < paragraph.length() && space > lines.getPosition()) {
                    end = space + 1; // Break only at a space, not inside a web address.
                }
                TextLayout line = lines.nextLayout(lineWidth, end, false);
                if (g != null) {
                    line.draw(g, left, Theme.baseline(getFont(), y, lineHeight));
                }
                y += lineHeight;
            }
        }
        return (int) Math.ceil(y);
    }

    @Override
    public Dimension getPreferredSize() {
        int width = getWidth() > 0 ? getWidth() : 300;
        return new Dimension(width, flow(null, lineWidth(width), 0));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(getForeground());
        flow(g2, lineWidth(getWidth()), indent);
        if (number != null) {
            Font font = Theme.bold(getFont().getSize2D());
            g2.setFont(font);
            g2.setColor(Theme.INK_600);
            g2.drawString(number, 0,
                    Theme.baseline(font, 0, getFont().getSize2D() * spacing));
        }
        g2.dispose();
    }

    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleJComponent() {
                private static final long serialVersionUID = 1L;

                @Override
                public AccessibleRole getAccessibleRole() {
                    return AccessibleRole.LABEL;
                }

                @Override
                public String getAccessibleName() {
                    return text;
                }
            };
        }
        return accessibleContext;
    }
}
