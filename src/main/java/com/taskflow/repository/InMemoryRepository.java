package com.taskflow.repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Simple repository that just keeps everything in a Map in memory - no database involved.
 * We use a LinkedHashMap so findAll() returns items in the order they were saved.
 */
public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {

    private final Map<ID, T> storage = new LinkedHashMap<>();

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity, "entity must not be null");
        Objects.requireNonNull(entity.getId(), "entity id must not be null");

        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public void saveAll(Collection<? extends T> entities) {
        Objects.requireNonNull(entities, "entities must not be null");
        for (T entity : entities) {
            save(entity);
        }
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        // List.copyOf also makes the list read-only, so callers can't sneak changes into our storage.
        return List.copyOf(storage.values());
    }

    @Override
    public List<T> findAll(Predicate<? super T> filter) {
        Objects.requireNonNull(filter, "filter must not be null");

        List<T> result = new ArrayList<>();
        for (T entity : storage.values()) {
            if (filter.test(entity)) {
                result.add(entity);
            }
        }
        return List.copyOf(result);
    }

    @Override
    public boolean existsById(ID id) {
        return storage.containsKey(id);
    }

    @Override
    public boolean deleteById(ID id) {
        return storage.remove(id) != null;
    }

    @Override
    public int count() {
        return storage.size();
    }
}
