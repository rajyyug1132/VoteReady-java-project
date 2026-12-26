package voteready.ui.kit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** A message in the page: good news, a problem or information. It has no pop-up window. */
public class Notice extends JPanel {
    /** The meaning of the message. An icon shows the meaning too, not only the color. */
    public enum Kind {
        GOOD(Theme.OK, Theme.OK_SOFT, "check-circle"),
        BAD(Theme.DANGER, Theme.DANGER_SOFT, "warning-circle"),
        INFO(Theme.INK_700, Theme.INK_100, "check-circle");

        private final Color ink;
        private final Color fill;
        private final String icon;

        Kind(Color ink, Color fill, String icon) {
            this.ink = ink;
            this.fill = fill;
            this.icon = icon;
        }
    }

    private static final long serialVersionUID = 1L;
    private final TextBlock text = new TextBlock("", Theme.medium(16), Theme.TEXT);
    private final InkButton action = new InkButton("", InkButton.Kind.QUIET);
    private Kind kind = Kind.INFO;
    private transient Runnable work;

    public Notice() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(12, 48, 11, 16));
        add(text, BorderLayout.CENTER);
        action.addActionListener(e -> {
            setVisible(false);
            work.run();
        });
        setVisible(false);
    }

    public void show(Kind newKind, String message) {
        show(newKind, message, null, null);
    }

    /** Shows a message with one button, for example Undo. */
    public void show(Kind newKind, String message, String actionName, Runnable newWork) {
        kind = newKind;
        work = newWork;
        remove(action);
        if (actionName != null) {
            action.setText(actionName);
            add(action, BorderLayout.EAST);
        }
        text.setText(message);
        setVisible(true);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int side = 64 + (action.getParent() == null ? 0 : action.getPreferredSize().width);
        text.setSize(Math.max(40, getWidth() - side), text.getHeight());
        return new Dimension(getWidth(), text.getPreferredSize().height + 23);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(kind.fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
        Icons.paint(g2, kind.icon, 14, 12, 23, kind.ink);
        g2.dispose();
    }
}
