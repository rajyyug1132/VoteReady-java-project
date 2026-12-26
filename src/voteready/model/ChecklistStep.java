package voteready.model;

import java.util.Collections;
import java.util.List;

/** One step of the voter checklist. */
public class ChecklistStep {
    private final String id;
    private final String title;
    private final String category;
    private final String description;
    private final String officialLink;
    private final List<String> actions;
    private boolean done;

    public ChecklistStep(String id, String title, String category, String description,
                         String officialLink, List<String> actions) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.description = description;
        this.officialLink = officialLink;
        this.actions = actions;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getOfficialLink() {
        return officialLink;
    }

    public List<String> getActions() {
        return Collections.unmodifiableList(actions);
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}
