package voteready.data;

import java.util.List;

import voteready.exception.VoteReadyException;
import voteready.model.Identifiable;

/** Create, read, update and delete operations for any object that has an id. */
public interface Repository<T extends Identifiable> {
    void add(T item) throws VoteReadyException;

    void update(T item) throws VoteReadyException;

    void delete(int id) throws VoteReadyException;

    /** Puts a deleted item back with its old id. */
    void restore(T item) throws VoteReadyException;

    T findById(int id);

    List<T> findAll();
}
