package voteready.ui.kit;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

import javax.swing.BorderFactory;
import javax.swing.JTextField;

/** A one-line text field with a hint and an error state. */
public class TextInput extends JTextField implements ErrorState {
    private static final long serialVersionUID = 1L;
    private final String hint;
    private boolean error;

    public TextInput(String hint) {
        this.hint = hint;
        setFont(Theme.regular(16));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.INK_700);
        setSelectionColor(Theme.INK_200);
        setSelectedTextColor(Theme.TEXT);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(4, 14, 2, 14));
        addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    @Override
    public void setError(boolean error) {
        this.error = error;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(super.getPreferredSize().width, FieldBox.HEIGHT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        FieldBox.paint(g2, getWidth(), getHeight(), isFocusOwner(), error);
        if (getText().isEmpty()) {
            g2.setFont(getFont());
            g2.setColor(Theme.MUTED);
            g2.drawString(hint, 14, Theme.baseline(getFont(), 0, getHeight()));
        }
        super.paintComponent(g2);
        g2.dispose();
    }
}
