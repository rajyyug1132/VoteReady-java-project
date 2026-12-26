package voteready.ui;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;

import voteready.ui.kit.TextBlock;
import voteready.ui.kit.Theme;

/** One message in the conversation. Questions are on the right and answers are on the left. */
class Bubble extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int SIDE = 18;
    private static final int TOP = 13;
    private static final int LARGEST = 540;
    private final boolean question;
    private final TextBlock text;
    private final TextBlock source = new TextBlock("", Theme.medium(14), Theme.MUTED);

    Bubble(String message, boolean question) {
        super(null);
        this.question = question;
        setOpaque(false);
        text = new TextBlock(message, question ? Theme.semibold(16.5f) : Theme.regular(16.5f),
                question ? Theme.INK_900 : Theme.TEXT);
        add(text);
        add(source);
    }

    void setAnswer(String message, String from) {
        text.setText(message);
        source.setText(from);
        revalidate();
        repaint();
    }

    private int bubbleWidth() {
        double natural = text.getFont().getStringBounds(text.getText(),
                new FontRenderContext(null, true, true)).getWidth();
        int largest = Math.min(LARGEST, getWidth() - 40);
        return question ? (int) Math.min(largest, Math.ceil(natural) + 2 * SIDE + 2) : largest;
    }

    @Override
    public void doLayout() {
        int width = bubbleWidth();
        int x = question ? getWidth() - width : 0;
        text.setSize(width - 2 * SIDE, 10);
        text.setBounds(x + SIDE, TOP, width - 2 * SIDE, text.getPreferredSize().height);
        source.setSize(width - 2 * SIDE, 10);
        source.setBounds(x + SIDE, TOP + text.getHeight() + 4, width - 2 * SIDE,
                source.getText().isEmpty() ? 0 : source.getPreferredSize().height);
    }

    @Override
    public Dimension getPreferredSize() {
        doLayout();
        int extra = source.getText().isEmpty() ? 0 : source.getHeight() + 4;
        return new Dimension(getWidth(), text.getHeight() + extra + 2 * TOP);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        double width = bubbleWidth();
        double x = question ? getWidth() - width : 0;
        g2.setColor(question ? Theme.MARIGOLD : Theme.SURFACE);
        g2.fill(new RoundRectangle2D.Double(x, 0, width, getHeight(), 28, 28));
        if (!question) {
            g2.setColor(Theme.LINE);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Double(0.6, 0.6, width - 1.2, getHeight() - 1.2, 27, 27));
        }
        g2.dispose();
    }
}
