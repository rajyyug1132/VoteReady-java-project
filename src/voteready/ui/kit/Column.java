package voteready.ui.kit;

import java.awt.Component;

import javax.swing.JPanel;

/** A transparent panel that puts its components under each other. */
public class Column extends JPanel {
    private static final long serialVersionUID = 1L;

    public Column() {
        super(new Stack());
        setOpaque(false);
    }

    public void limitWidth(int pixels) {
        ((Stack) getLayout()).setLimit(pixels);
        revalidate();
    }

    /** Adds a component with a space above it, in pixels. */
    public void place(Component c, int spaceAbove) {
        add(c, Integer.valueOf(spaceAbove));
    }
}
