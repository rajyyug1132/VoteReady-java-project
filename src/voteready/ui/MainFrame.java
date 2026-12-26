package voteready.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import voteready.AppInfo;
import voteready.ui.kit.Column;
import voteready.ui.kit.TextBlock;
import voteready.ui.kit.Theme;

/** The main window: the menu on the left and the open page on the right. */
public class MainFrame extends JFrame implements Navigator {
    private static final long serialVersionUID = 1L;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<PageId, Page> pages = new EnumMap<>(PageId.class);
    private final Map<PageId, NavItem> menu = new EnumMap<>(PageId.class);

    public MainFrame(AppContext app) {
        super(AppInfo.TITLE);
        setIconImages(AppIcon.images());
        app.setNavigator(this);
        pages.put(PageId.HOME, new HomePage(app));
        pages.put(PageId.CHECKLIST, new ChecklistPage(app));
        pages.put(PageId.PLAN, new PlanPage(app));
        pages.put(PageId.BOOTH, new BoothPage(app));
        pages.put(PageId.QUIZ, new QuizPage(app));
        pages.put(PageId.MAP, new MapPage(app));
        pages.put(PageId.ASK, new AskPage(app));
        for (PageId id : pages.keySet()) {
            content.add(pages.get(id), id.name());
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(buildMenu(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        pack();
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        setSize(Math.min(1180, screen.width), Math.min(780, screen.height));
        setMinimumSize(new Dimension(1040, 680));
        setLocationRelativeTo(null);
        open(PageId.HOME);
    }

    private JPanel buildMenu() {
        JPanel rail = new JPanel(new BorderLayout());
        rail.setBackground(Theme.INK_900);
        rail.setBorder(BorderFactory.createEmptyBorder(26, 16, 20, 16));
        rail.setPreferredSize(new Dimension(212, 0));
        Column top = new Column();
        TextBlock name = new TextBlock("VoteReady", Theme.bold(28), Theme.SURFACE);
        JPanel nameBox = Page.clear(new BorderLayout());
        nameBox.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        nameBox.add(name);
        top.place(nameBox, 0);
        for (PageId id : PageId.values()) {
            NavItem item = new NavItem(id);
            item.addActionListener(e -> open(id));
            menu.put(id, item);
            top.place(item, id == PageId.HOME ? 18 : id.startsGroup() ? 20 : 4);
            addShortcut(id);
        }
        rail.add(top, BorderLayout.NORTH);
        Column bottom = new Column();
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        // The menu is narrow, so it shows the names without the USN.
        String names = String.join("\n", AppInfo.TEAM).replaceAll(" \\(\\w+\\)", "");
        bottom.place(new TextBlock("By " + names, Theme.medium(13), Theme.INK_200), 0);
        bottom.place(new TextBlock(AppInfo.NOTICE, Theme.regular(13), Theme.INK_300), 8);
        rail.add(bottom, BorderLayout.SOUTH);
        return rail;
    }

    private void addShortcut(PageId id) {
        KeyStroke key = KeyStroke.getKeyStroke(KeyEvent.VK_1 + id.ordinal(),
                InputEvent.CTRL_DOWN_MASK);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(key, id);
        getRootPane().getActionMap().put(id, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                open(id);
            }
        });
    }

    @Override
    public void open(PageId id) {
        for (PageId other : menu.keySet()) {
            menu.get(other).setSelected(other == id);
        }
        cards.show(content, id.name());
        pages.get(id).onShow();
    }

    public Page getPage(PageId id) {
        return pages.get(id);
    }
}
