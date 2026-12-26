package voteready.ui;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;

import voteready.model.VotingPlan;
import voteready.ui.kit.Theme;

/** Draws one saved plan in the list: the date on the left, the name and the place beside it. */
class PlanRow extends JPanel implements ListCellRenderer<VotingPlan> {
    static final int HEIGHT = 64;
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter MONTH =
            DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);
    private transient VotingPlan plan;
    private boolean selected;

    PlanRow() {
        setOpaque(false);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends VotingPlan> list,
            VotingPlan newPlan, int index, boolean isSelected, boolean focused) {
        plan = newPlan;
        selected = isSelected;
        getAccessibleContext().setAccessibleName("Plan of " + plan.getName() + ", "
                + plan.getPollingDate());
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        if (selected) {
            g2.setColor(Theme.MARIGOLD);
            g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 24, 24);
        }
        g2.setColor(Theme.INK_900);
        Theme.centerText(g2, String.valueOf(plan.getPollingDate().getDayOfMonth()),
                Theme.bold(24), 12, 40, 6, 32);
        Theme.centerText(g2, plan.getPollingDate().format(MONTH), Theme.semibold(14),
                12, 40, 34, 20);
        double width = getWidth() - 84.0;
        g2.setFont(Theme.semibold(17));
        g2.drawString(Theme.fit(g2, plan.getName(), g2.getFont(), width), 68, 28);
        g2.setColor(selected ? Theme.INK_900 : Theme.MUTED);
        g2.setFont(Theme.regular(15));
        g2.drawString(Theme.fit(g2, plan.getPollingStation() + ", " + plan.getConstituency(),
                g2.getFont(), width), 68, 49);
        g2.dispose();
    }
}
