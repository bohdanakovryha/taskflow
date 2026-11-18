package com.taskflow.repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Read operations of a repository.
 * Code that only reads data (reports, planners) can depend on this smaller interface
 * and cannot modify the storage by mistake.
 */
public interface ReadOnlyRepository<T extends Identifiable<ID>, ID> {

    Optional<T> findById(ID id);

    List<T> findAll();

    // Returns all objects that match the filter.
    List<T> findAll(Predicate<? super T> filter);

    boolean existsById(ID id);

    int count();
}
