package voteready.model;

/** An object that a repository can store by its id. */
public interface Identifiable {
    int getId();

    void setId(int id);
}
