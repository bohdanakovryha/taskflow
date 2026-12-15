package com.taskflow.repository;

import java.util.Collection;

/**
 * Generic storage for objects that have an id: read operations plus write operations.
 *
 * @param <T>  the entity type; must expose its own id via {@link Identifiable}
 * @param <ID> the type of that id (e.g. Long, String)
 */
public interface Repository<T extends Identifiable<ID>, ID> extends ReadOnlyRepository<T, ID> {

    // Saves a new object or replaces an existing one with the same id.
    T save(T entity);

    void saveAll(Collection<? extends T> entities);

    // Returns true if an object with this id existed and was removed.
    boolean deleteById(ID id);
}
