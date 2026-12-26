package voteready.ui;

import java.awt.BorderLayout;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import voteready.exception.AnswerException;
import voteready.ui.kit.Column;
import voteready.ui.kit.InkButton;
import voteready.ui.kit.MaxWidth;
import voteready.ui.kit.ScrollColumn;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.TextInput;
import voteready.ui.kit.Theme;

/** Answers questions with the online AI, or with stored answers when there is no network. */
public class AskPage extends Page {
    private static final long serialVersionUID = 1L;
    private static final String[] COMMON = {
        "How do I register?", "Which documents do I carry?", "What if my name is missing?",
        "What happens in the booth?", "When does polling close?", "How can I check my vote?"
    };
    private final ScrollColumn talk = new ScrollColumn();
    private final JScrollPane pane = ScrollColumn.scroll(talk);
    private final TextInput input = new TextInput("Type a question");
    private final InkButton send = new InkButton("Ask", InkButton.Kind.PRIMARY);
    private boolean empty = true;

    public AskPage(AppContext app) {
        super(app);
        input.addActionListener(e -> ask(input.getText()));
        send.addActionListener(e -> ask(input.getText()));
        input.getAccessibleContext().setAccessibleName("Your question");

        JPanel line = clear(new BorderLayout(10, 0));
        line.add(input, BorderLayout.CENTER);
        line.add(send, BorderLayout.EAST);
        JPanel work = clear(new BorderLayout(0, 18));
        work.add(heading("Ask"), BorderLayout.NORTH);
        showExample();
        work.add(pane, BorderLayout.CENTER);
        work.add(line, BorderLayout.SOUTH);
        setWork(new MaxWidth(work, 900));
        setSide(buildSide(), 290, 0.33, Theme.INK_100);
    }

    /** The page starts with one example, so that the user sees what an answer looks like. */
    private void showExample() {
        talk.place(new TextBlock("An example. Type your own question below, or choose one on "
                + "the right.", Theme.regular(16), Theme.MUTED), 4);
        Bubble answer = new Bubble("", false);
        try {
            String[] result = app.getQuestions().askOffline(COMMON[0]);
            answer.setAnswer(result[1], "From: " + result[0]);
        } catch (AnswerException e) {
            answer.setAnswer(e.getMessage(), "");
        }
        talk.place(new Bubble(COMMON[0], true), 14);
        talk.place(answer, 10);
    }

    private Column buildSide() {
        Column side = new Column();
        side.limitWidth(400);
        side.setBorder(BorderFactory.createEmptyBorder(34, 28, 24, 28));
        side.place(new TextBlock("Common questions", Theme.bold(20), Theme.INK_900), 0);
        int space = 12;
        for (String question : COMMON) {
            InkButton button = new InkButton(question, InkButton.Kind.SECONDARY);
            button.setHorizontalAlignment(InkButton.LEFT);
            button.addActionListener(e -> ask(question));
            side.place(button, space);
            space = 8;
        }
        side.place(new TextBlock("About the answers", Theme.semibold(16), Theme.TEXT), 28);
        side.place(new TextBlock("The VoteReady AI (Google Gemini) answers when you are online. "
                + "When you are offline, the app uses stored answers. AI can make mistakes. "
                + "For an official answer, call 1950.", Theme.regular(15), Theme.MUTED), 4);
        return side;
    }

    /** The request runs on a worker thread, so the window does not freeze. */
    public void ask(String question) {
        String text = question.trim();
        if (!send.isEnabled() || text.isEmpty()) {
            input.requestFocusInWindow();
            return;
        }
        if (empty) {
            talk.removeAll();
            empty = false;
        }
        send.setEnabled(false);
        input.setText("");
        Bubble answer = new Bubble("Looking for an answer...", false);
        talk.place(new Bubble(text, true), talk.getComponentCount() == 0 ? 4 : 22);
        talk.place(answer, 10);
        showEnd();
        new SwingWorker<String[], Void>() {
            @Override
            protected String[] doInBackground() throws Exception {
                return app.getQuestions().ask(text);
            }

            @Override
            protected void done() {
                try {
                    answer.setAnswer(get()[1], "From: " + get()[0]);
                } catch (ExecutionException e) {
                    answer.setAnswer(e.getCause().getMessage(), "");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    answer.setAnswer("The question was stopped. Ask again.", "");
                }
                send.setEnabled(true);
                showEnd();
            }
        }.execute();
    }

    private void showEnd() {
        talk.revalidate();
        talk.repaint();
        SwingUtilities.invokeLater(() ->
                pane.getVerticalScrollBar().setValue(pane.getVerticalScrollBar().getMaximum()));
    }

    @Override
    public void onShow() {
        input.requestFocusInWindow();
    }
}
