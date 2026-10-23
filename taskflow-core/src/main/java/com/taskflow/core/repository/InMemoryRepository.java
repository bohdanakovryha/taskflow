package com.taskflow.core.repository;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Repository that keeps everything in memory, backed by a {@link Map}.
 *
 * <p>A {@link LinkedHashMap} is used so that {@link #findAll()} returns
 * objects in the order they were saved in.</p>
 *
 * @param <T>  stored type
 * @param <ID> identifier type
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
        entities.forEach(this::save);
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return storage.values().stream().toList();
    }

    @Override
    public List<T> findAll(Predicate<? super T> filter) {
        Objects.requireNonNull(filter, "filter must not be null");

        return storage.values().stream()
                .filter(filter)
                .toList();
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
