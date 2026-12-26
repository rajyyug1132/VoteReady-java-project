package voteready.ui.kit;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** A drop-down list. The keyboard works as in a normal JComboBox. */
public class Select<T> extends JComboBox<T> implements ErrorState {
    private static final long serialVersionUID = 1L;
    private static final int MINIMUM_WIDTH = 66;
    private boolean error;

    public Select() {
        setFont(Theme.regular(16));
        setForeground(Theme.TEXT);
        setOpaque(false);
        setMaximumRowCount(8);
        setRenderer(new ItemRenderer());
    }

    @Override
    public void updateUI() {
        setUI(new SelectUI());
    }

    @Override
    public void setError(boolean error) {
        this.error = error;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(MINIMUM_WIDTH, FieldBox.HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    private static class ItemRenderer extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean selected, boolean focused) {
            super.getListCellRendererComponent(list, value, index, selected, false);
            setFont(Theme.regular(16));
            setForeground(Theme.TEXT);
            setBackground(selected ? Theme.INK_100 : Theme.SURFACE);
            setBorder(BorderFactory.createEmptyBorder(9, 14, 6, 26));
            return this;
        }
    }

    private class SelectUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton button = new JButton();
            button.setBorder(null);
            button.setContentAreaFilled(false);
            button.setFocusable(false);
            return button;
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                private static final long serialVersionUID = 1L;

                @Override
                protected void configureScroller() {
                    super.configureScroller();
                    scroller.getVerticalScrollBar().setUI(new SlimScrollBarUI());
                    scroller.getVerticalScrollBar().setUnitIncrement(20);
                }
            };
            popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            return popup;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = Theme.smooth(g);
            FieldBox.paint(g2, c.getWidth(), c.getHeight(),
                    c.isFocusOwner() || isPopupVisible(comboBox), error);
            Object value = comboBox.getSelectedItem();
            if (value != null) {
                g2.setFont(c.getFont());
                g2.setColor(Theme.TEXT);
                g2.drawString(Theme.fit(g2, value.toString(), c.getFont(), c.getWidth() - 48),
                        14, Theme.baseline(c.getFont(), 0, c.getHeight()));
            }
            Icons.paint(g2, "caret-down", c.getWidth() - 30, (c.getHeight() - 16) / 2.0, 16,
                    Theme.INK_700);
            g2.dispose();
        }
    }
}
