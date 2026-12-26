package voteready.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import voteready.model.ChecklistStep;
import voteready.model.VotingPlan;
import voteready.service.EligibilityResult;
import voteready.ui.kit.Check;
import voteready.ui.kit.Column;
import voteready.ui.kit.DateInput;
import voteready.ui.kit.InkButton;
import voteready.ui.kit.Notice;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.Theme;

/** Shows the one next thing to do, the user's progress and the eligibility check. */
public class HomePage extends Page {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
    private static final int SHORT_WINDOW = 700;
    private static final int NARROW_PAGE = 900;

    private final TextBlock title =
            new TextBlock("", Theme.bold(46), Theme.INK_900).spacing(1.08).balanced();
    private final TextBlock intro = new TextBlock("", Theme.regular(17), Theme.MUTED);
    private final TextBlock nextTitle = new TextBlock("", Theme.semibold(20), Theme.INK_900)
            .spacing(1.25).balanced();
    private final InkButton go = new InkButton("", InkButton.Kind.PRIMARY);
    private final DateInput birthDate;
    private final Check citizen = new Check("I am a citizen of India", true);
    private final Check resident = new Check("I ordinarily live in my constituency", true);
    private final Notice result = new Notice();
    private final Column work = new Column();
    private final Column ageCheck = new Column();
    private final TextBlock nextText = new TextBlock("", Theme.regular(17), Theme.MUTED);
    private final TextBlock hint = new TextBlock(
            "Each step you finish adds ink to this finger, as on polling day.",
            Theme.semibold(17), Theme.INK_900).spacing(1.3).balanced();
    private final TextBlock plan = new TextBlock("", Theme.regular(16), Theme.TEXT);
    private final FingerView finger;
    private PageId target = PageId.CHECKLIST;

    public HomePage(AppContext app) {
        super(app);
        int thisYear = LocalDate.now().getYear();
        birthDate = new DateInput(thisYear, thisYear - 100);
        birthDate.setDate(LocalDate.of(thisYear - 18, 1, 1));
        finger = new FingerView(app.getData().getChecklist().size());
        go.addActionListener(e -> app.open(target));

        work.place(title, 0);
        work.place(intro.measure(500), 10);
        work.place(nextTitle, 20);
        work.place(nextText.measure(500), 6);
        work.place(row(go), 18);
        work.place(plan.measure(500), 18);
        setWork(work, ageCheck);
        buildAgeCheck();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                title.setFont(Theme.bold(getWidth() < NARROW_PAGE ? 42 : 46));
                showNextText();
            }
        });
        finger.setLayout(new BorderLayout());
        finger.setBorder(BorderFactory.createEmptyBorder(28, 30, 0, 40));
        finger.add(hint, BorderLayout.NORTH);
        setSide(finger, 372, 0.405, Theme.MARIGOLD);
    }

    private void buildAgeCheck() {
        InkButton check = new InkButton("Check my age", InkButton.Kind.SECONDARY);
        check.addActionListener(e -> check());
        ageCheck.limitWidth(620);
        ageCheck.place(new TextBlock("Can I register now?", Theme.bold(24), Theme.INK_900), 0);
        ageCheck.place(new TextBlock("Date of birth", Theme.semibold(15), Theme.TEXT), 8);
        ageCheck.place(birthDate, 4);
        ageCheck.place(citizen, 10);
        ageCheck.place(resident, 0);
        ageCheck.place(result, 12);
        ageCheck.place(row(check), 12);
    }

    /** A short window has no space for the description of the next step. */
    private void showNextText() {
        nextText.setVisible(nextTitle.isVisible() && getHeight() >= SHORT_WINDOW);
    }

    /** Keeps a button at its own width inside a column. */
    private static JPanel row(InkButton button) {
        JPanel row = clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.add(button);
        return row;
    }

    private void check() {
        try {
            EligibilityResult r = app.getEligibility().check(birthDate.getDate(),
                    citizen.isSelected(), resident.isSelected(), LocalDate.now());
            result.show(r.isEligible() ? Notice.Kind.GOOD : Notice.Kind.BAD, r.getMessage());
        } catch (DateTimeException e) {
            result.show(Notice.Kind.BAD, "This date does not exist. Correct the date of birth.");
        }
        SwingUtilities.invokeLater(() -> ageCheck.scrollRectToVisible(
                new Rectangle(ageCheck.getWidth(), ageCheck.getHeight())));
    }

    @Override
    public void onShow() {
        int done = 0;
        ChecklistStep next = null;
        for (ChecklistStep step : app.getData().getChecklist()) {
            if (step.isDone()) {
                done++;
            } else if (next == null) {
                next = step;
            }
        }
        int left = app.getData().getChecklist().size() - done;
        target = next == null ? PageId.BOOTH : PageId.CHECKLIST;
        nextTitle.setVisible(next != null && done > 0);
        showNextText();
        intro.setVisible(!nextTitle.isVisible());
        hint.setVisible(done == 0);
        if (next == null) {
            title.setText("You are ready\nto vote.");
            intro.setText("All steps are done. Practise one more time before polling day.");
            go.setText("Open the polling booth");
        } else {
            title.setText(done == 0 ? "Just turned 18?\nGet ready to vote."
                    : left + (left == 1 ? " step to go." : " steps to go."));
            intro.setText("Eight short steps take you from registration to polling day.");
            nextTitle.setText("Next: " + next.getTitle());
            nextText.setText(next.getDescription());
            int number = app.getData().getChecklist().indexOf(next) + 1;
            go.setText("Open step " + number);
        }
        showPlan();
        finger.setDone(done);
        work.scrollRectToVisible(new Rectangle(1, 1));
        go.requestFocusInWindow();
    }

    /** Shows the plan with the nearest polling date. */
    private void showPlan() {
        VotingPlan nearest = null;
        for (VotingPlan p : app.getPlans().findAll()) {
            boolean later = !p.getPollingDate().isBefore(LocalDate.now());
            if (later && (nearest == null
                    || p.getPollingDate().isBefore(nearest.getPollingDate()))) {
                nearest = p;
            }
        }
        plan.setVisible(nearest != null);
        if (nearest != null) {
            plan.setText("Your plan: " + nearest.getPollingDate().format(DATE) + ", "
                    + nearest.getPollingStation() + ".");
        }
    }
}
