package voteready.ui.kit;

import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

import javax.swing.JComponent;

/** Shows the focus only to people who move with the Tab key, not after a mouse click. */
public class FocusRing implements FocusListener {
    private boolean visible;

    public FocusRing(JComponent owner) {
        owner.addFocusListener(this);
    }

    public boolean isVisible() {
        return visible;
    }

    @Override
    public void focusGained(FocusEvent e) {
        visible = e.getCause() == FocusEvent.Cause.TRAVERSAL_FORWARD
                || e.getCause() == FocusEvent.Cause.TRAVERSAL_BACKWARD;
        e.getComponent().repaint();
    }

    @Override
    public void focusLost(FocusEvent e) {
        visible = false;
        e.getComponent().repaint();
    }
}
