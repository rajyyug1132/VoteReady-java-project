package voteready.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import voteready.exception.InvalidPlanException;
import voteready.exception.VoteReadyException;
import voteready.model.Constituency;
import voteready.model.StateInfo;
import voteready.model.VotingPlan;
import voteready.ui.kit.Column;
import voteready.ui.kit.DateInput;
import voteready.ui.kit.Field;
import voteready.ui.kit.InkButton;
import voteready.ui.kit.MaxWidth;
import voteready.ui.kit.Notice;
import voteready.ui.kit.ScrollColumn;
import voteready.ui.kit.Select;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.TextInput;
import voteready.ui.kit.Theme;

/** Creates, shows, changes and deletes voting plans. The slip shows the plan at once. */
public class PlanPage extends Page {
    private static final long serialVersionUID = 1L;
    private final TextInput name = new TextInput("As on the electoral roll");
    private final Select<StateInfo> state = new Select<>();
    private final Select<Constituency> constituency = new Select<>();
    private final TextInput station = new TextInput("For example, Government School, Room 2");
    private final DateInput date;
    private final Select<String> document = new Select<>();
    private final Map<InvalidPlanException.Field, Field> fields =
            new EnumMap<>(InvalidPlanException.Field.class);
    private final InkButton save = new InkButton("", InkButton.Kind.PRIMARY);
    private final InkButton delete = new InkButton("Delete plan", InkButton.Kind.SECONDARY);
    private final InkButton fresh = new InkButton("New plan", "plus", InkButton.Kind.QUIET);
    private final Notice notice = new Notice();
    private final SlipView slip = new SlipView();
    private final DefaultListModel<VotingPlan> saved = new DefaultListModel<>();
    private final JList<VotingPlan> list = new JList<>(saved);
    private final TextBlock savedTitle = new TextBlock("", Theme.bold(20), Theme.INK_900);

    public PlanPage(AppContext app) {
        super(app);
        int thisYear = LocalDate.now().getYear();
        date = new DateInput(thisYear, thisYear + 5);
        for (StateInfo s : app.getData().getStates()) {
            state.addItem(s);
        }
        for (String d : app.getData().getIdDocuments()) {
            document.addItem(d);
        }
        setWork(ScrollColumn.scroll(buildForm()));
        setSide(buildSide(), 390, 0.4545, Theme.INK_100);

        state.addActionListener(e -> fillConstituencies());
        constituency.addActionListener(e -> updateSlip());
        document.addActionListener(e -> updateSlip());
        date.onChange(this::updateSlip);
        DocumentListener typing = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateSlip();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateSlip();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateSlip();
            }
        };
        name.getDocument().addDocumentListener(typing);
        station.getDocument().addDocumentListener(typing);
        save.addActionListener(e -> savePlan());
        name.addActionListener(e -> savePlan());
        station.addActionListener(e -> savePlan());
        delete.addActionListener(e -> deletePlan());
        fresh.addActionListener(e -> list.clearSelection());
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });
        fillForm();
    }

    private ScrollColumn buildForm() {
        fields.put(InvalidPlanException.Field.NAME, new Field("Name", name));
        fields.put(InvalidPlanException.Field.STATION, new Field("Polling station", station));
        fields.put(InvalidPlanException.Field.DATE, new Field("Polling date", date));
        JPanel area = clear(new GridLayout(1, 2, 12, 0));
        area.add(new Field("State or union territory", state));
        area.add(new Field("Constituency", constituency));
        JPanel buttons = clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.add(save);
        buttons.add(Box.createHorizontalStrut(12));
        buttons.add(delete);

        ScrollColumn form = new ScrollColumn();
        form.limitWidth(620);
        form.place(heading("Voting plan"), 0);
        form.place(fields.get(InvalidPlanException.Field.NAME), 18);
        form.place(area, 14);
        form.place(fields.get(InvalidPlanException.Field.STATION), 14);
        form.place(fields.get(InvalidPlanException.Field.DATE), 14);
        form.place(new Field("ID document to carry", document), 14);
        form.place(buttons, 24);
        form.place(notice, 16);
        return form;
    }

    private JPanel buildSide() {
        list.setCellRenderer(new PlanRow());
        list.setFixedCellHeight(PlanRow.HEIGHT);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setOpaque(false);
        JPanel titleRow = clear(new BorderLayout());
        Column title = new Column();
        title.place(savedTitle, 8);
        titleRow.add(title, BorderLayout.CENTER);
        titleRow.add(fresh, BorderLayout.EAST);
        Column top = new Column();
        top.place(slip, 0);
        top.place(titleRow, 18);
        JPanel content = clear(new BorderLayout(0, 2));
        content.add(top, BorderLayout.NORTH);
        content.add(ScrollColumn.scroll(list), BorderLayout.CENTER);
        JPanel side = new JPanel(new BorderLayout());
        side.setBorder(BorderFactory.createEmptyBorder(32, 32, 20, 32));
        side.add(new MaxWidth(content, 520));
        return side;
    }

    private void fillConstituencies() {
        constituency.removeAllItems();
        for (Constituency c : ((StateInfo) state.getSelectedItem()).getConstituencies()) {
            constituency.addItem(c);
        }
    }

    /** Puts the selected plan into the form, or clears the form if no plan is selected. */
    private void fillForm() {
        VotingPlan plan = list.getSelectedValue();
        clearErrors();
        if (plan == null) {
            name.setText("");
            station.setText("");
            state.setSelectedItem(app.getData().getState("Karnataka"));
            date.setDate(LocalDate.now().plusMonths(1));
            document.setSelectedIndex(0);
        } else {
            name.setText(plan.getName());
            station.setText(plan.getPollingStation());
            state.setSelectedItem(app.getData().getState(plan.getState()));
            for (int i = 0; i < constituency.getItemCount(); i++) {
                if (constituency.getItemAt(i).getName().equals(plan.getConstituency())) {
                    constituency.setSelectedIndex(i);
                }
            }
            date.setDate(plan.getPollingDate());
            document.setSelectedItem(plan.getIdDocument());
        }
        name.setCaretPosition(0);
        station.setCaretPosition(0);
        save.setText(plan == null ? "Save plan" : "Save changes");
        delete.setVisible(plan != null);
        fresh.setVisible(plan != null);
        updateSlip();
    }

    private void clearErrors() {
        for (Field field : fields.values()) {
            field.setError("");
        }
    }

    private LocalDate readDate() {
        try {
            return date.getDate();
        } catch (DateTimeException e) {
            return null;
        }
    }

    private void updateSlip() {
        if (constituency.getSelectedItem() != null && document.getSelectedItem() != null) {
            slip.show(name.getText(), constituency.getSelectedItem().toString(),
                    state.getSelectedItem().toString(), station.getText(), readDate(),
                    document.getSelectedItem().toString());
        }
    }

    private void savePlan() {
        clearErrors();
        notice.setVisible(false);
        VotingPlan selected = list.getSelectedValue();
        try {
            LocalDate day = readDate();
            if (day == null) {
                throw new InvalidPlanException(InvalidPlanException.Field.DATE,
                        "This date does not exist. Choose a different day.");
            }
            VotingPlan plan = new VotingPlan(name.getText(), state.getSelectedItem().toString(),
                    constituency.getSelectedItem().toString(), station.getText(), day,
                    document.getSelectedItem().toString());
            if (selected == null) {
                app.getPlans().add(plan);
            } else {
                plan.setId(selected.getId());
                app.getPlans().update(plan);
            }
            showPlans(plan.getId());
            notice.show(Notice.Kind.GOOD, selected == null ? "Plan saved." : "Changes saved.");
        } catch (InvalidPlanException e) {
            fields.get(e.getField()).setError(e.getMessage());
        } catch (VoteReadyException e) {
            notice.show(Notice.Kind.BAD, e.getMessage());
        }
    }

    private void deletePlan() {
        VotingPlan plan = list.getSelectedValue();
        try {
            app.getPlans().delete(plan.getId());
            showPlans(0);
            notice.show(Notice.Kind.INFO, "The plan of " + plan.getName() + " is deleted.",
                    "Undo", () -> restore(plan));
        } catch (VoteReadyException e) {
            notice.show(Notice.Kind.BAD, e.getMessage());
        }
    }

    private void restore(VotingPlan plan) {
        try {
            app.getPlans().restore(plan);
            showPlans(plan.getId());
        } catch (VoteReadyException e) {
            notice.show(Notice.Kind.BAD, e.getMessage());
        }
    }

    /** Reads all plans again and selects the plan with this id, if there is one. */
    private void showPlans(int id) {
        List<VotingPlan> plans = app.getPlans().findAll();
        saved.clear();
        for (VotingPlan plan : plans) {
            saved.addElement(plan);
        }
        savedTitle.setText(plans.isEmpty() ? "" : "Saved plans");
        VotingPlan selected = app.getPlans().findById(id);
        if (selected == null) {
            list.clearSelection();
            fillForm();
        } else {
            list.setSelectedValue(selected, true);
        }
    }

    @Override
    public void onShow() {
        VotingPlan selected = list.getSelectedValue();
        if (saved.isEmpty() || selected != null) {
            showPlans(selected == null ? 0 : selected.getId());
        }
        name.requestFocusInWindow();
    }
}
