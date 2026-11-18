package com.taskflow.repository;

import java.util.Collection;

/**
 * Generic storage for objects that have an id: read operations plus write operations.
 */
public interface Repository<T extends Identifiable<ID>, ID> extends ReadOnlyRepository<T, ID> {

    // Saves a new object or replaces an existing one with the same id.
    T save(T entity);

    // Saves all given objects. Accepts a collection of T or of any subtype of T.
    void saveAll(Collection<? extends T> entities);

    // Returns true if an object with this id existed and was removed.
    boolean deleteById(ID id);
}
