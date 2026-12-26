package voteready.ui;

/** The pages in the order of the menu. */
public enum PageId {
    HOME("Home", "house", false),
    CHECKLIST("Checklist", "list-checks", false),
    PLAN("Voting plan", "calendar-check", false),
    BOOTH("Polling booth", "hand-tap", true),
    QUIZ("Myth quiz", "exam", false),
    MAP("State map", "map-trifold", true),
    ASK("Ask", "chat-circle-text", false);

    private final String label;
    private final String icon;
    private final boolean startsGroup;

    PageId(String label, String icon, boolean startsGroup) {
        this.label = label;
        this.icon = icon;
        this.startsGroup = startsGroup;
    }

    public String getLabel() {
        return label;
    }

    public String getIcon() {
        return icon;
    }

    /** True if the menu shows a space above this page. */
    public boolean startsGroup() {
        return startsGroup;
    }
}
