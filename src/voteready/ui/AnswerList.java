package voteready.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import voteready.service.QuizSession;
import voteready.ui.kit.Icons;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.Theme;

/** Shows if each answer was right (check mark) or wrong (cross), and the correct answer. */
class AnswerList extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int ROW = 56;
    private final TextBlock text = new TextBlock("", Theme.regular(15), Theme.TEXT).spacing(1.28);
    private transient QuizSession session;

    AnswerList() {
        setOpaque(false);
    }

    void setSession(QuizSession session) {
        this.session = session;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(getWidth(), session == null ? 0 : session.size() * ROW);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        for (int i = 0; i < session.size(); i++) {
            Boolean result = session.getResult(i);
            boolean current = !session.isFinished() && i == session.getNumber() - 1;
            double y = i * ROW;
            if (current) {
                g2.setColor(Theme.MARIGOLD);
                g2.fillRoundRect(0, (int) y + 2, getWidth(), ROW - 4, 24, 24);
            }
            if (result == null) {
                g2.setColor(current ? Theme.INK_900 : Theme.MUTED);
                Theme.centerText(g2, String.valueOf(i + 1), Theme.bold(17), 10, 26, y, ROW);
            } else {
                Icons.paint(g2, result ? "check" : "x", 13, y + (ROW - 20) / 2.0, 20,
                        result ? Theme.OK : Theme.DANGER);
            }
            if (result != null) {
                g2.setColor(current ? Theme.INK_900 : Theme.MUTED);
                Theme.centerText(g2, session.get(i).isFact() ? "True" : "False",
                        Theme.semibold(14), getWidth() - 52, 44, y, ROW);
            }
            boolean open = result != null || current;
            text.setText(open ? session.get(i).getStatement() : "");
            text.setForeground(current ? Theme.INK_900 : Theme.TEXT);
            int width = getWidth() - 106;
            text.setSize(width, ROW);
            int height = text.getPreferredSize().height;
            Graphics2D line = (Graphics2D) g2.create();
            line.translate(48, y + (ROW - height) / 2.0);
            text.setSize(width, height);
            text.paint(line);
            line.dispose();
        }
        g2.dispose();
    }
}
