package voteready.ui.kit;

import javax.swing.JComponent;

/** A label, a form control and a place for an error message below the control. */
public class Field extends Column {
    private static final long serialVersionUID = 1L;
    private final JComponent control;
    private final TextBlock message = new TextBlock("", Theme.medium(14), Theme.DANGER);

    public Field(String label, JComponent control) {
        this.control = control;
        control.getAccessibleContext().setAccessibleName(label);
        place(new TextBlock(label, Theme.semibold(15), Theme.TEXT), 0);
        place(control, 4);
        place(message, 4);
        message.setVisible(false);
    }

    /** Shows the message. An empty message removes the error. */
    public void setError(String text) {
        message.setText(text);
        message.setVisible(!text.isEmpty());
        if (control instanceof ErrorState) {
            ((ErrorState) control).setError(!text.isEmpty());
        }
        if (!text.isEmpty()) {
            control.requestFocusInWindow();
        }
        revalidate();
    }
}
