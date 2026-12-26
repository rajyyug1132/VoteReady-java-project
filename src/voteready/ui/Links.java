package voteready.ui;

import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.net.URI;

import voteready.ui.kit.InkButton;

/** Opens an official website in the browser of the computer. */
final class Links {
    private Links() {
    }

    /** Makes a button that shows the name of the website. */
    static InkButton button(InkButton.Kind kind) {
        InkButton button = new InkButton("", "arrow-square-out", kind);
        button.addActionListener(e -> open(button));
        return button;
    }

    static void setAddress(InkButton button, String address) {
        URI uri = URI.create(address.contains("://") ? address : "https://" + address);
        button.setText("Open " + uri.getHost());
        button.setActionCommand(uri.toString());
        button.setToolTipText(uri.toString());
    }

    private static void open(InkButton button) {
        String address = button.getActionCommand();
        try {
            Desktop.getDesktop().browse(URI.create(address));
        } catch (IOException | UnsupportedOperationException e) {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(address), null);
            button.setText("Address copied");
        }
    }
}
