package com.taskflow.core.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Generic storage for objects that have an id.
 *
 * @param <T>  stored type
 * @param <ID> identifier type
 */
public interface Repository<T extends Identifiable<ID>, ID> {

    /**
     * Saves a new object, or replaces an existing one with the same id.
     */
    T save(T entity);

    /**
     * Saves all given objects.
     */
    void saveAll(Collection<? extends T> entities);

    Optional<T> findById(ID id);

    List<T> findAll();

    /**
     * Returns only the objects that match the given filter.
     */
    List<T> findAll(Predicate<? super T> filter);

    boolean existsById(ID id);

    /**
     * @return {@code true} if an object with this id existed and was removed
     */
    boolean deleteById(ID id);

    int count();
}
