package voteready.ui.kit;

import java.awt.Dimension;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

import javax.swing.JPanel;

/** Three lists for the day, the month and the year. The user cannot type a wrong format. */
public class DateInput extends JPanel implements ErrorState {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 8;
    private final Select<Integer> day = new Select<>();
    private final Select<String> month = new Select<>();
    private final Select<Integer> year = new Select<>();

    public DateInput(int firstYear, int lastYear) {
        super(null);
        setOpaque(false);
        for (int d = 1; d <= 31; d++) {
            day.addItem(d);
        }
        for (Month m : Month.values()) {
            month.addItem(m.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }
        int direction = firstYear <= lastYear ? 1 : -1;
        for (int y = firstYear; y != lastYear + direction; y += direction) {
            year.addItem(y);
        }
        day.getAccessibleContext().setAccessibleName("Day");
        month.getAccessibleContext().setAccessibleName("Month");
        year.getAccessibleContext().setAccessibleName("Year");
        add(day);
        add(month);
        add(year);
    }

    /** The month gets the most space, because its names are long. */
    @Override
    public void doLayout() {
        int free = getWidth() - 2 * GAP;
        int dayWidth = (int) (free * 0.25);
        int monthWidth = (int) (free * 0.45);
        day.setBounds(0, 0, dayWidth, getHeight());
        month.setBounds(dayWidth + GAP, 0, monthWidth, getHeight());
        year.setBounds(dayWidth + monthWidth + 2 * GAP, 0, free - dayWidth - monthWidth,
                getHeight());
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(3 * day.getPreferredSize().width + 2 * GAP, FieldBox.HEIGHT);
    }

    /** Throws DateTimeException if the date does not exist, for example 31 February. */
    public LocalDate getDate() throws DateTimeException {
        return LocalDate.of((Integer) year.getSelectedItem(), month.getSelectedIndex() + 1,
                (Integer) day.getSelectedItem());
    }

    public void setDate(LocalDate date) {
        day.setSelectedItem(date.getDayOfMonth());
        month.setSelectedIndex(date.getMonthValue() - 1);
        year.setSelectedItem(date.getYear());
    }

    public void onChange(Runnable action) {
        day.addActionListener(e -> action.run());
        month.addActionListener(e -> action.run());
        year.addActionListener(e -> action.run());
    }

    @Override
    public void setError(boolean error) {
        day.setError(error);
        month.setError(error);
        year.setError(error);
    }
}
