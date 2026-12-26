package voteready.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;

import voteready.model.ChecklistStep;
import voteready.ui.kit.Animator;
import voteready.ui.kit.Icons;
import voteready.ui.kit.InkStroke;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.Theme;

/** The list of steps. Each step has a nail, and a completed step has ink on its nail. */
class StepList extends JList<ChecklistStep> {
    private static final long serialVersionUID = 1L;
    private static final int ROW = 66;
    private final transient Animator animator = new Animator();
    private int hovered = -1;
    private int inked = -1;
    private double inkLength;

    StepList(List<ChecklistStep> steps, Runnable onSpace) {
        super(steps.toArray(new ChecklistStep[0]));
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFixedCellHeight(ROW);
        setOpaque(false);
        setCellRenderer(new Row());
        setSelectedIndex(0);
        getInputMap().put(KeyStroke.getKeyStroke("SPACE"), "toggle");
        getActionMap().put("toggle", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                onSpace.run();
            }
        });
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                setHovered(locationToIndex(e.getPoint()));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setHovered(-1);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private void setHovered(int index) {
        if (index != hovered) {
            hovered = index;
            repaint();
        }
    }

    /** Draws the ink on the nail of one step, then runs the action. */
    void playInk(int index, Runnable after) {
        inked = index;
        animator.play(420, t -> {
            inkLength = t;
            repaint();
        }, () -> {
            inked = -1;
            after.run();
        });
    }

    private class Row extends JPanel implements ListCellRenderer<ChecklistStep> {
        private static final long serialVersionUID = 1L;
        private final TextBlock title =
                new TextBlock("", Theme.semibold(16.5f), Theme.TEXT).spacing(1.25)
                        .balanced();
        private int index;
        private boolean selected;
        private boolean done;

        Row() {
            setOpaque(false);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends ChecklistStep> list,
                ChecklistStep step, int newIndex, boolean isSelected, boolean focused) {
            index = newIndex;
            selected = isSelected;
            done = step.isDone();
            title.setText(step.getTitle());
            title.setForeground(isSelected ? Theme.INK_900 : done ? Theme.MUTED : Theme.TEXT);
            getAccessibleContext().setAccessibleName(step.getTitle()
                    + (done ? ", done" : ", not done"));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            if (selected || index == hovered) {
                g2.setColor(selected ? Theme.MARIGOLD : Theme.INK_100);
                g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 26, 26);
            }
            paintNail(g2, 16, 11);
            title.setSize(getWidth() - 78, 100);
            Dimension size = title.getPreferredSize();
            title.setSize(size);
            g2.translate(64, (getHeight() - size.height) / 2);
            title.paint(g2);
            g2.dispose();
        }

        private void paintNail(Graphics2D g2, int x, int y) {
            Path2D nail = new Path2D.Double();
            nail.moveTo(x, y + 18);
            nail.curveTo(x, y + 4, x + 7, y, x + 16, y);
            nail.curveTo(x + 25, y, x + 32, y + 4, x + 32, y + 18);
            nail.lineTo(x + 32, y + 30);
            nail.curveTo(x + 32, y + 40, x + 25, y + 44, x + 16, y + 44);
            nail.curveTo(x + 7, y + 44, x, y + 40, x, y + 30);
            nail.closePath();
            g2.setColor(Theme.SURFACE);
            g2.fill(nail);
            g2.setColor(selected ? Theme.INK_900 : Theme.BORDER);
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(nail);
            double length = index == inked ? inkLength : done ? 1 : 0;
            if (length < 1) {
                g2.setColor(selected ? Theme.INK_900 : Theme.INK_700);
                Theme.centerText(g2, String.valueOf(index + 1), Theme.bold(18), x, 32, y, 44);
            }
            if (length > 0.05) {
                g2.setColor(Theme.INK_700);
                g2.fill(InkStroke.vertical(x + 16, y + 2, y + 2 + 39 * length, 17));
            }
            if (length == 1) {
                Icons.paint(g2, "check", x + 9.5, y + 14, 13, Color.WHITE);
            }
        }
    }
}
