package com.taskflow.repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Read operations of a repository.
 * Code that only reads data (reports, planners) can depend on this smaller interface
 * and cannot modify the storage by mistake.
 *
 * @param <T>  the entity type; must expose its own id via {@link Identifiable}
 * @param <ID> the type of that id (e.g. Long, String)
 */
public interface ReadOnlyRepository<T extends Identifiable<ID>, ID> {

    Optional<T> findById(ID id);

    List<T> findAll();

    List<T> findAll(Predicate<? super T> filter);

    boolean existsById(ID id);

    int count();
}
