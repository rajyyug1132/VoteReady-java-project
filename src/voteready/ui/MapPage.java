package voteready.ui;

import java.awt.BorderLayout;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import voteready.model.Constituency;
import voteready.model.StateInfo;
import voteready.ui.kit.Column;
import voteready.ui.kit.InkButton;
import voteready.ui.kit.MaxWidth;
import voteready.ui.kit.ScrollColumn;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.TextInput;
import voteready.ui.kit.Theme;

/** A map of the states with a search for constituencies. */
public class MapPage extends Page {
    private static final long serialVersionUID = 1L;
    private final TextInput search = new TextInput("Find a constituency, for example Mysuru");
    private final TileMap map;
    private final TextBlock name = new TextBlock("", Theme.bold(28), Theme.INK_900).spacing(1.12);
    private final TextBlock facts = new TextBlock("", Theme.regular(16), Theme.TEXT);
    private final InkButton website = Links.button(InkButton.Kind.SECONDARY);
    private final MaxWidth websiteRow = new MaxWidth(website, 300);
    private final TextBlock listTitle = new TextBlock("", Theme.semibold(15), Theme.MUTED);
    private final DefaultListModel<Constituency> items = new DefaultListModel<>();
    private final JList<Constituency> list = new JList<>(items);
    private final ConstituencyRow row = new ConstituencyRow();
    private transient StateInfo selected;

    public MapPage(AppContext app) {
        super(app);
        selected = app.getData().getState("Karnataka");
        map = new TileMap(app.getData().getStates(), selected, this::openState);

        Column top = new Column();
        top.place(heading("State map"), 0);
        top.place(search, 14);
        JPanel work = clear(new BorderLayout(0, 20));
        work.add(top, BorderLayout.NORTH);
        work.add(map, BorderLayout.CENTER);
        setWork(work);

        list.setCellRenderer(row);
        list.setFixedCellHeight(ConstituencyRow.HEIGHT);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setOpaque(false);
        list.addListSelectionListener(e -> openResult());
        Column details = new Column();
        details.place(name, 0);
        details.place(facts, 8);
        details.place(websiteRow, 14);
        details.place(listTitle, 22);
        JPanel side = new JPanel(new BorderLayout(0, 6));
        side.setBorder(BorderFactory.createEmptyBorder(32, 32, 16, 24));
        side.add(details, BorderLayout.NORTH);
        side.add(ScrollColumn.scroll(list), BorderLayout.CENTER);
        setSide(side, 320, 0.372, Theme.SURFACE);

        search.getAccessibleContext().setAccessibleName("Find a constituency");
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
    }

    private boolean isSearching() {
        return search.getText().trim().length() >= 2;
    }

    private void openState(StateInfo state) {
        selected = state;
        map.setSelected(state);
        search.setText("");
        refresh();
    }

    /** Opens the state of a search result and keeps the constituency selected. */
    private void openResult() {
        Constituency c = list.getSelectedValue();
        if (c != null && isSearching()) {
            openState(app.getData().getState(c.getStateName()));
            list.setSelectedValue(c, true);
        }
    }

    private void refresh() {
        if (isSearching()) {
            showResults(app.getData().findConstituencies(search.getText()));
        } else {
            showState();
        }
        revalidate();
        repaint();
    }

    private void showResults(List<Constituency> results) {
        Set<String> stateNames = new HashSet<>();
        for (Constituency c : results) {
            stateNames.add(c.getStateName());
        }
        map.setMatches(stateNames);
        name.setText(results.isEmpty() ? "No result" : results.size()
                + (results.size() == 1 ? " result" : " results"));
        facts.setText(results.isEmpty()
                ? "No constituency has this name. Type a shorter part of the name."
                : "Choose a constituency to open its state.");
        websiteRow.setVisible(false);
        listTitle.setText("");
        row.setShowState(true);
        fillList(results);
    }

    private void showState() {
        map.setMatches(Collections.emptySet());
        name.setText(selected.getName());
        facts.setText("Capital: " + selected.getCapital()
                + "\nLok Sabha seats: " + selected.getLokSabhaSeats()
                + "\nAssembly seats: " + (selected.getVidhanSabhaSeats() == 0 ? "no assembly"
                        : selected.getVidhanSabhaSeats()));
        websiteRow.setVisible(true);
        Links.setAddress(website, selected.getCeoWebsite());
        listTitle.setText("Constituencies");
        row.setShowState(false);
        fillList(selected.getConstituencies());
    }

    private void fillList(List<Constituency> constituencies) {
        items.clear();
        for (Constituency c : constituencies) {
            items.addElement(c);
        }
        if (!items.isEmpty()) {
            list.ensureIndexIsVisible(0);
        }
    }

    @Override
    public void onShow() {
        refresh();
        map.requestFocusInWindow();
    }
}
