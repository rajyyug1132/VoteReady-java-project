package voteready.ui;

/** Opens a page. The main window does this work for all pages. */
public interface Navigator {
    void open(PageId page);
}
