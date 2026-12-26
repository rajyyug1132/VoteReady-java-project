package voteready.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

import javax.swing.BorderFactory;

import voteready.ui.kit.Column;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.Theme;

/** A paper slip that shows the plan. It changes while the user fills in the form. */
class SlipView extends Column {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter LONG_DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter WEEKDAY =
            DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH);

    private final TextBlock date = new TextBlock("", Theme.bold(30), Theme.INK_900).spacing(1.1);
    private final TextBlock when = new TextBlock("", Theme.medium(16), Theme.MUTED);
    private final TextBlock name = value();
    private final TextBlock place = value();
    private final TextBlock station = value();
    private final TextBlock document = value();

    SlipView() {
        setBorder(BorderFactory.createEmptyBorder(24, 26, 28, 26));
        place(date, 0);
        place(when, 2);
        addRow("Name", name, 40);
        addRow("Constituency", place, 12);
        addRow("Polling station", station, 12);
        addRow("Carry", document, 12);
    }

    private static TextBlock value() {
        return new TextBlock("", Theme.semibold(17), Theme.TEXT).spacing(1.25);
    }

    private void addRow(String label, TextBlock value, int space) {
        place(new TextBlock(label, Theme.medium(14), Theme.MUTED), space);
        place(value, 0);
    }

    private static void fill(TextBlock block, String text, String hint) {
        boolean empty = text.trim().isEmpty();
        block.setText(empty ? hint : text.trim());
        block.setForeground(empty ? Theme.MUTED : Theme.TEXT);
        block.setFont(empty ? Theme.regular(17) : Theme.semibold(17));
    }

    /** The date can be null if the user chose a date that does not exist. */
    void show(String newName, String constituency, String state, String newStation,
              LocalDate newDate, String newDocument) {
        fill(name, newName, "Your name");
        fill(place, constituency + ", " + state, "");
        fill(station, newStation, "Your polling station");
        fill(document, newDocument, "");
        if (newDate == null) {
            date.setText("No such date");
            when.setText("Correct the polling date.");
        } else {
            date.setText(newDate.format(LONG_DATE));
            when.setText(newDate.format(WEEKDAY) + describe(newDate));
        }
        revalidate();
        repaint();
    }

    private static String describe(LocalDate day) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), day);
        if (days == 0) {
            return ", today";
        }
        if (days == 1) {
            return ", tomorrow";
        }
        return days > 0 ? ", in " + days + " days" : ", in the past";
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        double w = getWidth();
        double h = getHeight() - 8;
        double fold = when.getY() + when.getHeight() + 20;
        for (int i = 1; i <= 7; i++) {
            g2.setColor(new Color(10, 30, 55, 7));
            g2.fill(new RoundRectangle2D.Double(-i + 5, i + 1, w + 2 * i - 10, h - 2, 22, 22));
        }
        g2.setColor(Theme.SURFACE);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 22, 22));
        g2.setColor(Theme.INK_100);
        g2.fill(new Ellipse2D.Double(-10, fold - 9, 18, 18));
        g2.fill(new Ellipse2D.Double(w - 8, fold - 9, 18, 18));
        g2.setColor(Theme.INK_300);
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1,
                new float[] {1, 7}, 0));
        g2.draw(new Line2D.Double(20, fold, w - 20, fold));
        g2.dispose();
    }
}
