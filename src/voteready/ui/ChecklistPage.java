package voteready.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import voteready.exception.DataLoadException;
import voteready.model.ChecklistStep;
import voteready.ui.kit.Column;
import voteready.ui.kit.InkButton;
import voteready.ui.kit.MaxWidth;
import voteready.ui.kit.Notice;
import voteready.ui.kit.ScrollColumn;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.Theme;

/** The steps from registration to polling day. The side panel shows the selected step. */
public class ChecklistPage extends Page {
    private static final long serialVersionUID = 1L;
    private final transient List<ChecklistStep> steps;
    private final StepList list;
    private final ScrollColumn details = new ScrollColumn();
    private final JScrollPane detailsPane = ScrollColumn.scroll(details);
    private final InkButton toggle = new InkButton("", InkButton.Kind.PRIMARY);
    private final InkButton link = Links.button(InkButton.Kind.SECONDARY);
    private final Notice notice = new Notice();

    public ChecklistPage(AppContext app) {
        super(app);
        steps = app.getData().getChecklist();
        list = new StepList(steps, this::toggleStep);
        details.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 14));
        list.addListSelectionListener(e -> showStep());
        toggle.addActionListener(e -> toggleStep());

        JPanel work = clear(new BorderLayout(0, 16));
        work.add(heading("Checklist"), BorderLayout.NORTH);
        work.add(ScrollColumn.scroll(list), BorderLayout.CENTER);
        setWork(new MaxWidth(work, 640));

        JPanel buttons = clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.add(toggle);
        buttons.add(Box.createHorizontalStrut(12));
        buttons.add(link);
        Column bottom = new Column();
        bottom.place(notice, 0);
        bottom.place(buttons, 14);
        JPanel side = new JPanel(new BorderLayout());
        side.setBorder(BorderFactory.createEmptyBorder(32, 40, 28, 20));
        side.add(detailsPane, BorderLayout.CENTER);
        side.add(bottom, BorderLayout.SOUTH);
        setSide(side, 450, 0.565, Theme.SURFACE);
    }

    private void showStep() {
        ChecklistStep step = list.getSelectedValue();
        details.removeAll();
        details.place(new TextBlock(step.getTitle(), Theme.bold(28), Theme.INK_900)
                .spacing(1.15).balanced(), 0);
        details.place(new TextBlock("Step " + (list.getSelectedIndex() + 1) + " of "
                + steps.size() + ", " + step.getCategory().toLowerCase(),
                Theme.medium(15), Theme.MUTED), 6);
        details.place(new TextBlock(step.getDescription(), Theme.regular(17), Theme.TEXT)
                .measure(560), 14);
        int number = 1;
        for (String action : step.getActions()) {
            details.place(new TextBlock(action, Theme.regular(16), Theme.TEXT)
                    .measure(530).numbered(number + ".", 28), number == 1 ? 20 : 12);
            number++;
        }
        details.revalidate();
        details.repaint();
        detailsPane.getVerticalScrollBar().setValue(0);
        Links.setAddress(link, step.getOfficialLink());
        updateToggle(step);
        notice.setVisible(false);
    }

    private void updateToggle(ChecklistStep step) {
        toggle.setText(step.isDone() ? "Mark as not done" : "Mark as done");
        toggle.setKind(step.isDone() ? InkButton.Kind.SECONDARY : InkButton.Kind.PRIMARY);
    }

    private void toggleStep() {
        ChecklistStep step = list.getSelectedValue();
        int index = list.getSelectedIndex();
        step.setDone(!step.isDone());
        try {
            app.getProgress().saveStep(step);
        } catch (DataLoadException e) {
            step.setDone(!step.isDone());
            notice.show(Notice.Kind.BAD, e.getMessage());
            return;
        }
        updateToggle(step);
        notice.setVisible(false);
        list.repaint();
        if (step.isDone()) {
            list.playInk(index, () -> goToNext(index));
        }
    }

    private int firstOpenStep() {
        for (int i = 0; i < steps.size(); i++) {
            if (!steps.get(i).isDone()) {
                return i;
            }
        }
        return -1;
    }

    private void goToNext(int from) {
        int next = firstOpenStep();
        if (next < 0) {
            notice.show(Notice.Kind.GOOD, "All steps are done. You are ready for polling day.");
        } else if (list.getSelectedIndex() == from) {
            list.setSelectedIndex(next);
        }
    }

    /** Opens the first step that is not done. */
    @Override
    public void onShow() {
        int next = firstOpenStep();
        if (list.getSelectedValue().isDone() && next >= 0) {
            list.setSelectedIndex(next);
        }
        showStep();
        list.requestFocusInWindow();
    }
}
