package voteready.data;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

import voteready.exception.DataLoadException;
import voteready.model.ChecklistStep;

/** Saves the completed checklist steps and the best quiz score. */
public class ProgressStore {
    private static final String BEST_SCORE = "quiz.best";
    private final Path file;
    private final Properties values = new Properties();
    private int bestScore;

    public ProgressStore(Path file) throws DataLoadException {
        this.file = file;
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                values.load(in);
                bestScore = Integer.parseInt(values.getProperty(BEST_SCORE, "0"));
            } catch (IOException | IllegalArgumentException e) {
                throw new DataLoadException("Cannot read the file " + file
                        + ". Correct the file or delete it.", e);
            }
        }
    }

    public void applyTo(List<ChecklistStep> steps) {
        for (ChecklistStep step : steps) {
            step.setDone(Boolean.parseBoolean(values.getProperty("step." + step.getId())));
        }
    }

    public void saveStep(ChecklistStep step) throws DataLoadException {
        values.setProperty("step." + step.getId(), String.valueOf(step.isDone()));
        save();
    }

    public int getBestScore() {
        return bestScore;
    }

    public void saveScore(int score) throws DataLoadException {
        if (score > bestScore) {
            bestScore = score;
            values.setProperty(BEST_SCORE, String.valueOf(score));
            save();
        }
    }

    private void save() throws DataLoadException {
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) {
                values.store(out, "VoteReady progress");
            }
        } catch (IOException e) {
            throw new DataLoadException("Cannot save the file " + file, e);
        }
    }
}
