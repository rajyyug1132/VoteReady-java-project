package voteready.data;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

import voteready.exception.DataLoadException;
import voteready.exception.VoteReadyException;
import voteready.model.Identifiable;

/** Keeps items in memory and writes them to a text file after each change. */
public abstract class FileRepository<T extends Identifiable> implements Repository<T> {
    private final Path file;
    private TreeMap<Integer, T> items = new TreeMap<>();

    /** A subclass calls load() after this constructor. */
    protected FileRepository(Path file) {
        this.file = file;
    }

    /** Changes one item to one line of text, without its id. */
    protected abstract String toLine(T item);

    /** Makes one item from the fields of its line, without its id. */
    protected abstract T fromFields(String[] fields);

    protected abstract void validate(T item) throws VoteReadyException;

    @Override
    public void add(T item) throws VoteReadyException {
        validate(item);
        item.setId(items.isEmpty() ? 1 : items.lastKey() + 1);
        put(item);
    }

    @Override
    public void update(T item) throws VoteReadyException {
        if (!items.containsKey(item.getId())) {
            throw new VoteReadyException("No record has the id " + item.getId() + ".");
        }
        validate(item);
        put(item);
    }

    @Override
    public void restore(T item) throws VoteReadyException {
        put(item);
    }

    private void put(T item) throws DataLoadException {
        TreeMap<Integer, T> changed = new TreeMap<>(items);
        changed.put(item.getId(), item);
        save(changed);
    }

    @Override
    public void delete(int id) throws VoteReadyException {
        TreeMap<Integer, T> changed = new TreeMap<>(items);
        if (changed.remove(id) == null) {
            throw new VoteReadyException("No record has the id " + id + ".");
        }
        save(changed);
    }

    @Override
    public T findById(int id) {
        return items.get(id);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    protected final void load() throws DataLoadException {
        if (!Files.exists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\t", 2);
                T item = fromFields(parts[1].split("\t", -1));
                item.setId(Integer.parseInt(parts[0]));
                items.put(item.getId(), item);
            }
        } catch (IOException | RuntimeException e) {
            throw new DataLoadException("Cannot read the file " + file
                    + ". Correct the file or delete it.", e);
        }
    }

    // Writes a temporary file first, so a failed write cannot damage the saved records.
    // The records in memory change only after the file is written.
    private void save(TreeMap<Integer, T> changed) throws DataLoadException {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (T item : changed.values()) {
                    writer.write(item.getId() + "\t" + toLine(item));
                    writer.newLine();
                }
            }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            items = changed;
        } catch (IOException e) {
            throw new DataLoadException("Cannot save the file " + file, e);
        }
    }
}
