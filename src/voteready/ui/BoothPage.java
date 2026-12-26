package voteready.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import voteready.model.BoothState;
import voteready.model.BoothStation;
import voteready.service.BoothMachine;
import voteready.ui.kit.Column;
import voteready.ui.kit.InkButton;
import voteready.ui.kit.ScrollColumn;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.Theme;

/** A walk through the polling station that ends with a practice vote. */
public class BoothPage extends Page {
    private static final long serialVersionUID = 1L;
    /** The height of the two pictures for each pixel of width, and of all other lines. */
    private static final double PICTURE_RATIO = 0.65;
    private static final int TEXT_HEIGHT = 132;
    private final transient BoothMachine machine = new BoothMachine();
    private final BoothScene scene = new BoothScene();
    private final MachineView view = new MachineView(machine, this::pressBallot, this::vote);
    private final TextBlock title = new TextBlock("", Theme.bold(24), Theme.INK_900).spacing(1.2);
    private final TextBlock text = new TextBlock("", Theme.regular(16.5f), Theme.TEXT);
    private final TextBlock status = new TextBlock("", Theme.semibold(17), Theme.TEXT);
    private final InkButton back = new InkButton("Back", InkButton.Kind.SECONDARY);
    private final InkButton next = new InkButton("Next", InkButton.Kind.PRIMARY);
    private final InkButton again = new InkButton("Vote again", InkButton.Kind.PRIMARY);
    private final InkButton sound = new InkButton("Sound on", "speaker-high",
            InkButton.Kind.QUIET);
    private final Timer slipTimer = new Timer(1000, e -> slipTick());
    private BoothStation station = BoothStation.QUEUE;

    public BoothPage(AppContext app) {
        super(app);
        back.addActionListener(e -> goTo(station.previous()));
        next.addActionListener(e -> goTo(station.next()));
        again.addActionListener(e -> voteAgain());
        sound.addActionListener(e -> toggleSound());

        JPanel buttons = clear(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(back);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(next);
        buttons.add(again);
        Column words = new Column();
        words.place(title, 0);
        words.place(text.measure(590), 4);
        JPanel top = clear(new BorderLayout(24, 0));
        top.add(words, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.EAST);
        scene.setLayout(new BorderLayout());
        scene.setBorder(BorderFactory.createEmptyBorder(18, 26, 0, 20));
        scene.add(top, BorderLayout.NORTH);

        JPanel header = clear(new BorderLayout());
        header.add(heading("Polling booth"), BorderLayout.CENTER);
        header.add(sound, BorderLayout.EAST);
        TextBlock practice = new TextBlock("This is practice only. It is not a real EVM, and "
                + "the candidates are not real.", Theme.regular(15), Theme.MUTED);

        ScrollColumn work = new ScrollColumn();
        work.place(header, 0);
        work.place(scene, 10);
        work.place(view, 14);
        work.place(status, 12);
        work.place(practice, 0);
        JScrollPane pane = ScrollColumn.scroll(work);
        pane.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int height = pane.getViewport().getHeight();
                double fitting = (height - TEXT_HEIGHT) / PICTURE_RATIO;
                work.limitWidth(Math.max(690, (int) fitting));
            }
        });
        setWork(pane);
        addKeys();
        refresh();
    }

    /** B presses Ballot, and 1 to 5 press the blue buttons. */
    private void addKeys() {
        addKey("B", this::pressBallot);
        for (int i = 0; i < BoothMachine.CANDIDATES.length; i++) {
            final int candidate = i;
            addKey(String.valueOf(i + 1), () -> vote(candidate));
        }
    }

    private void addKey(String key, Runnable action) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (isShowing()) {
                    action.run();
                }
            }
        });
    }

    private void goTo(BoothStation target) {
        station = target;
        scene.walkTo(target);
        refresh();
    }

    private void pressBallot() {
        if (view.isBallotActive() && machine.pressBallot()) {
            goTo(BoothStation.COMPARTMENT);
        }
    }

    private void vote(int candidate) {
        if (view.isVoteActive() && machine.vote(candidate)) {
            view.moveSlip(true);
            slipTimer.restart();
            refresh();
        }
    }

    private void slipTick() {
        machine.tick();
        if (machine.getState() == BoothState.DONE) {
            slipTimer.stop();
            view.moveSlip(false);
            app.getSound().beep(1200); // As in the real machine, the beep is the last event.
            refresh();
        }
        view.repaint();
    }

    private void voteAgain() {
        machine.reset();
        goTo(BoothStation.THIRD_OFFICER);
    }

    private void toggleSound() {
        boolean muted = !app.getSound().isMuted();
        app.getSound().setMuted(muted);
        sound.setText(muted ? "Sound off" : "Sound on");
        sound.setIconName(muted ? "speaker-slash" : "speaker-high");
    }

    private void refresh() {
        BoothState state = machine.getState();
        boolean done = state == BoothState.DONE;
        title.setText(done ? "You voted" : station.getTitle());
        text.setText(done ? "On polling day, the ink on your finger shows that you voted."
                : station.getText());
        back.setVisible(state == BoothState.LOCKED && !station.isFirst());
        next.setVisible(state == BoothState.LOCKED
                && station.compareTo(BoothStation.THIRD_OFFICER) < 0);
        again.setVisible(done);
        status.setText(state.getMessage());
        status.setForeground(done ? Theme.OK : Theme.TEXT);
        view.setPlace(station == BoothStation.THIRD_OFFICER,
                station == BoothStation.COMPARTMENT);
        revalidate();
        repaint();
        (next.isVisible() ? next : done ? again : view).requestFocusInWindow();
    }

    @Override
    public void onShow() {
        refresh();
    }
}
