package voteready.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import voteready.exception.DataLoadException;
import voteready.service.QuizSession;
import voteready.ui.kit.Column;
import voteready.ui.kit.InkButton;
import voteready.ui.kit.MaxWidth;
import voteready.ui.kit.Notice;
import voteready.ui.kit.ScrollColumn;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.Theme;

/** Ten statements about voting. The user decides if each one is true or false. */
public class QuizPage extends Page {
    private static final long serialVersionUID = 1L;
    /** Space for the buttons or the explanation, so that the statement moves very little. */
    private static final int BOTTOM_HEIGHT = 150;
    private transient QuizSession session;
    private final TextBlock counter = new TextBlock("", Theme.semibold(16), Theme.INK_900);
    private final TextBlock statement =
            new TextBlock("", Theme.bold(42), Theme.INK_900).spacing(1.12).balanced();
    private final InkButton yes = new InkButton("True", InkButton.Kind.PRIMARY);
    private final InkButton no = new InkButton("False", InkButton.Kind.PRIMARY);
    private final InkButton next = new InkButton("", InkButton.Kind.PRIMARY);
    private final JPanel choices = clear(new GridLayout(1, 2, 12, 0));
    private final JPanel nextRow = clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final Notice feedback = new Notice();
    private final AnswerList answers = new AnswerList();
    private final TextBlock score = new TextBlock("", Theme.bold(20), Theme.INK_900);

    public QuizPage(AppContext app) {
        super(app);
        yes.addActionListener(e -> answer(true));
        no.addActionListener(e -> answer(false));
        next.addActionListener(e -> goOn());
        yes.setFont(Theme.semibold(20));
        no.setFont(Theme.semibold(20));

        JPanel board = new JPanel(new BorderLayout(0, 10)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.MARIGOLD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
                g2.dispose();
            }
        };
        board.setOpaque(false);
        board.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                float size = Math.max(34, Math.min(68, board.getWidth() / 13f));
                statement.setFont(Theme.bold(size));
            }
        });
        board.setBorder(BorderFactory.createEmptyBorder(26, 32, 26, 32));
        board.add(counter, BorderLayout.NORTH);
        board.add(statement, BorderLayout.CENTER);

        choices.add(yes);
        choices.add(no);
        nextRow.add(next);
        Column bottom = new Column() {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                Dimension size = super.getPreferredSize();
                return new Dimension(size.width, Math.max(BOTTOM_HEIGHT, size.height));
            }
        };
        bottom.place(choices, 0);
        bottom.place(feedback, 0);
        bottom.place(nextRow, 14);
        JPanel work = clear(new BorderLayout(0, 16));
        work.add(heading("Myth quiz"), BorderLayout.NORTH);
        work.add(board, BorderLayout.CENTER);
        work.add(bottom, BorderLayout.SOUTH);
        setWork(work);

        JPanel side = new JPanel(new BorderLayout(0, 12));
        side.setBorder(BorderFactory.createEmptyBorder(34, 24, 16, 20));
        JPanel scoreBox = clear(new BorderLayout());
        scoreBox.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        scoreBox.add(score);
        side.add(scoreBox, BorderLayout.NORTH);
        side.add(new MaxWidth(ScrollColumn.scroll(answers), 520), BorderLayout.CENTER);
        setSide(side, 330, 0.39, Theme.SURFACE);
        addKey("T", true);
        addKey("F", false);
        start();
    }

    /** The keys T and F give the answer. */
    private void addKey(String key, boolean value) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (isShowing() && choices.isVisible()) {
                    answer(value);
                }
            }
        });
    }

    private void start() {
        session = new QuizSession(app.getData().getQuiz());
        answers.setSession(session);
        showStatement();
    }

    private void showStatement() {
        counter.setText("Statement " + session.getNumber() + " of " + session.size());
        statement.setText(session.current().getStatement());
        feedback.setVisible(false);
        setAnswering(true);
        yes.requestFocusInWindow();
    }

    private void setAnswering(boolean answering) {
        choices.setVisible(answering);
        nextRow.setVisible(!answering);
        score.setText("Your score: " + session.getScore());
        answers.repaint();
        revalidate();
    }

    private void answer(boolean value) {
        boolean correct = session.answer(value);
        feedback.show(correct ? Notice.Kind.GOOD : Notice.Kind.BAD,
                (correct ? "Correct. " : "Not correct. ") + session.current().getExplanation());
        next.setText(session.getNumber() == session.size() ? "See my result" : "Next statement");
        setAnswering(false);
        next.requestFocusInWindow();
    }

    private void goOn() {
        if (session.isFinished()) {
            start();
        } else if (session.next()) {
            showStatement();
        } else {
            finish();
        }
    }

    private void finish() {
        feedback.setVisible(false);
        try {
            app.getProgress().saveScore(session.getScore());
        } catch (DataLoadException e) {
            feedback.show(Notice.Kind.BAD, e.getMessage());
        }
        boolean perfect = session.getScore() == session.size();
        counter.setText("Best score: " + app.getProgress().getBestScore() + " of "
                + session.size());
        statement.setText("You got " + session.getScore() + " of " + session.size() + ".\n"
                + (perfect ? "No myth can fool you." : "Look at the lines with a cross."));
        next.setText("Try again");
        setAnswering(false);
        next.requestFocusInWindow();
    }

    @Override
    public void onShow() {
        (choices.isVisible() ? yes : next).requestFocusInWindow();
    }
}
